package digi.core

import kotlin.random.Random

/**
 * Virtual Digivice: the original DigimonActivity (buttons/menus) + DigimonService's animation threads combined.
 *
 * The watch UI uses only this class.
 * - Input: [press] (A/B/C buttons), [selectMenu] (touch menu), [tick] (time passing),
 *   [submitBarcode] (barcode number entry), [shake]/[reviveTap] (shake substitute: rapid screen taps)
 * - Output: [screen] (32×16 LCD + menu icon state + input request), [drainCues] (sound/vibration cues)
 *
 * No threads or timers. If the UI calls tick(now) every refresh interval (e.g. 100ms),
 * animations progress on time. Game state lives in [SaveGame]; time simulation is done by [Engine].
 *
 * Results first, animation later (PORTING_PLAN ch. 5 item 7): feeding/training/battle/Jogress change state via Care/Training/
 * Battle/Jogress the moment the button is pressed, then the original animation plays. If the app closes mid-animation, the result remains.
 *
 * Menu structure (original runMenu, DigimonActivity:963 — icon i is original runMenu(i+1)):
 * 0 status / 1 feed / 2 training / 3 battle (versus/Jogress) / 4 clean/lights / 5 (coming soon) / 6 Digi-Memories / 7 call indicator (not selectable)
 */
class Digivice(
    val save: SaveGame,
    slotId: String,
    val data: GameData,
    private val clock: LocalClock,
    private val rng: Rng,
    private val evolution: EvolutionRule = OriginalEvolution,
) {
    /** Pet slot currently shown. Changing it resets menu/animation state */
    var slotId: String = slotId
        set(value) {
            field = value
            save.currentSlotId = value
            resetUi()
        }

    /** Current screen. Re-read after tick/press */
    var screen: Screen = Screen.BLANK
        private set

    private val cues = ArrayList<Cue>()
    private val scenes = Scenes(data)

    val slot: PetSlot get() = save.pets.first { it.id == slotId }
    private val pet: Pet get() = slot.pet

    // ── UI state ──────────────────────────────────────
    private var mode: Mode = Mode.Idle
    /** Selected icon 0..6 (original select_menu - 1). null = no selection */
    private var icon: Int? = null
    /** Feed menu cursor (original imsi2: reset to 0 only by pressing C) */
    private var feedCursor = 0
    /** Clean/lights menu cursor (original imsi3: never reset) */
    private var cleanCursor = 0
    /** Time of last button input (original countDown = 10 → default screen after 10 s) */
    private var lastInput = 0L

    /** Speed hack: whether the C key is being held, and up to when (real ms) time has been fast-forwarded */
    private var hackHeld = false
    private var hackLastMs = 0L
    private var started = false
    /** Reference time for default-screen motion (motion = (now - anchor) / 500) */
    private var idleAnchor = 0L
    private var idleKind = -1
    private var lastRenderedIdle = false
    /** Original M_click: shake count (4-second shake window, near-death revive, egg pendulum) */
    private var clicks = 0L
    /** Time of the last counted tap (original sensor senGap 100ms) */
    private var lastShakeAt = Long.MIN_VALUE / 2
    private var wasDying = false
    private var nextDyingCue = 0L
    private val pending = ArrayDeque<Queued>()

    private class Queued(val anim: Anim, val interrupt: Boolean)

    private sealed interface Purpose {
        data object Shake : Purpose
        data object Barcode : Purpose
        data class Memory(val species: Int) : Purpose
        data class PetBattle(val partnerSlotId: String) : Purpose
        data class Encounter(val opponent: Int) : Purpose
    }

    private class PartnerOption(val number: Int, val partner: Jogress.Partner)

    private sealed interface Mode {
        data object Idle : Mode
        data class Status(val page: Int) : Mode
        data object DeadStatus : Mode
        data class Feed(val cursor: Int) : Mode
        data class Train(val cursor: Int) : Mode
        data class Gauge(val start: Long, val stepMs: Long, val holdMs: Long) : Mode
        data class Ready(val purpose: Purpose, val start: Long) : Mode
        data class AwaitBarcode(val purpose: Purpose, val clicks: Long) : Mode
        data class BattleMenu(val cursor: Int) : Mode
        data class Partners(val jogress: Boolean, val options: List<PartnerOption>, val cursor: Int) : Mode
        data class Clean(val cursor: Int) : Mode
        data class Light(val cursor: Int) : Mode
        data class Memories(val list: List<Int>, val cursor: Int) : Mode
        data class MemoryAction(val species: Int, val cursor: Int) : Mode
        data class EggSelect(val cursor: Int) : Mode
        /** Mileage shop (Training → MILES); [cursor] indexes [MileItem] */
        data class Miles(val cursor: Int) : Mode
        /** Pedometer encounters to pick from (Battle menu → WILD); [cursor] indexes [SaveGame.encounters] */
        data class Wild(val cursor: Int) : Mode
        class Playing(val anim: Anim, val start: Long, val next: (Long) -> Mode) : Mode {
            var cueIndex = 0
        }
    }

    // ── Public API ─────────────────────────────────────

    /**
     * Time passing. [nowMillis] is epoch milliseconds.
     * Advances game time via Engine.advance, handles animation/menu timing, then updates the screen.
     * @return true if the screen changed
     */
    fun tick(nowMillis: Long): Boolean {
        update(nowMillis)
        return render(nowMillis)
    }

    /** Button input (original button1~3, DigimonActivity:3770~4120) */
    fun press(button: Button, nowMillis: Long) {
        update(nowMillis)
        cues += Cue.BUTTON // original vibrate(10) + sound(1)
        when (button) {
            Button.A -> onA(nowMillis)
            Button.B -> onB(nowMillis)
            Button.C -> onC(nowMillis)
        }
        update(nowMillis)
        render(nowMillis)
    }

    // ── Multiple pets (new) ─────────────────────────────

    /** Pet list for the switch screen/dot indicators (save order) */
    fun slots(): List<SlotSummary> = save.pets.map { s ->
        val p = s.pet
        SlotSummary(
            id = s.id,
            current = s.id == slotId,
            calling = calling(p),
            sleeping = p.asleep && !p.isDead,
            needs = needs(p),
            state = when {
                p.isDead -> SlotState.DEAD
                p.isEgg && p.life == 0L -> SlotState.EGG_SELECT
                p.isEgg -> SlotState.EGG
                else -> SlotState.ALIVE
            },
            thumbnail = thumbnail(p),
        )
    }

    /** Switch to another pet. Menu/animation state resets */
    fun switchTo(id: String, nowMillis: Long) {
        if (id == slotId || save.pets.none { it.id == id }) return
        slotId = id
        update(nowMillis)
        render(nowMillis)
    }

    /**
     * Add a new egg in an empty slot (up to [SaveGame.MAX_PETS]) and switch to that pet → egg selection screen.
     * @return new slot id, or null if no room
     */
    fun addPet(nowMillis: Long): String? {
        if (save.pets.size >= SaveGame.MAX_PETS) return null
        var id: String
        do {
            id = "pet-" + (0 until 8).joinToString("") { HEX[rng.nextInt(16)].toString() }
        } while (save.pets.any { it.id == id })
        save.pets += PetSlot(id, Pet(), nowMillis / 1000)
        switchTo(id, nowMillis)
        return id
    }

    /**
     * Release a pet (new, empties the slot). If Rookie or later, a Digi-Memories record is left like on death in the original.
     * If it was the pet being viewed, switch to the first remaining pet, or to new egg selection if none remain.
     */
    fun releasePet(id: String, nowMillis: Long) {
        val target = save.pets.firstOrNull { it.id == id } ?: return
        Lifecycle.judgeDigiMemory(target.pet, save)
        save.pets.remove(target)
        if (save.pets.isEmpty()) save.pets += PetSlot(id, Pet(), nowMillis / 1000)
        if (slotId == id || save.pets.none { it.id == slotId }) slotId = save.pets.first().id
        update(nowMillis)
        render(nowMillis)
    }

    /** List of states needing care (for the switch screen). None for egg/dead */
    private fun needs(p: Pet): List<NeedBadge> {
        if (p.isDead || p.isEgg) return emptyList()
        val out = ArrayList<NeedBadge>()
        if (p.dying) out += NeedBadge(CareNeed.DYING, true)
        if (p.asleep) out += NeedBadge(CareNeed.ASLEEP, false)
        if (p.sick) out += NeedBadge(CareNeed.SICK, false)
        if (p.injured) out += NeedBadge(CareNeed.INJURED, false)
        if (p.hunger <= 0) out += NeedBadge(CareNeed.HUNGRY, p.alarmHungerActive)
        if (p.strength <= 0) out += NeedBadge(CareNeed.WEAK, p.alarmStrengthActive)
        if (p.asleep && p.lightOn) out += NeedBadge(CareNeed.LIGHTS, p.alarmSleepActive)
        // Awake but lights are off → can't feed etc. (no call in the original; informational)
        if (!p.asleep && !p.lightOn) out += NeedBadge(CareNeed.LIGHTS_ON, false)
        if (p.poop > 0) out += NeedBadge(CareNeed.POOP, p.poop >= 8)
        return out
    }

    /** Original dot art to use as the state icon (null when about to die → UI uses the original call icon) */
    fun needIcon(need: CareNeed): Sprite? = when (need) {
        CareNeed.SICK -> closedBubble
        CareNeed.LIGHTS -> BULB_OFF
        CareNeed.LIGHTS_ON -> BULB_ON
        else -> need.sprite?.let { data.system(it) }
    }

    /**
     * Sickness icon: the original diseaseMenu speech bubble has no top edge (only corner dots on the top row), and disease lacks even the right edge.
     * Shift down one row and fill the top edge (cols 2..6) to make a closed bubble (same shape as the feed menu bubble fix)
     */
    private val closedBubble: Sprite by lazy {
        val src = data.system("diseaseMenu")
        Sprite(LongArray(16) { r -> if (r == 0) 0b1111100L else src.rows[r - 1] })
    }

    private fun calling(p: Pet): Boolean =
        p.alarmHungerActive || p.alarmStrengthActive || p.alarmSleepActive || p.dying

    private fun thumbnail(p: Pet): LcdFrame = when {
        p.isDead -> LcdFrame.of(data.system("death"), 8)
        // Sleeping: sleeping pose + Zz on the right like the original sleep screen (Scenes sleep :1612~1663; pose visible regardless of lights)
        p.asleep -> {
            val body = LcdFrame.of(data.sprite(p.number, SpriteKind.SLEEP0), 8)
            val zz = LcdFrame.of(data.system("sleep0"), 24)
            LcdFrame(LongArray(16) { r -> body.rows[r] or zz.rows[r] })
        }
        else -> LcdFrame.of(data.sprite(p.number, SpriteKind.MOVE0), 8)
    }

    /**
     * For touch UI: directly select menu icon [index] (0..7).
     * Same result as pressing A (index+1) times in the original to move the icon, then confirming with B.
     * 7 (call icon) can't be selected in the original, so it's "no selection + B" (= nothing happens, callMenu0).
     * If called inside a menu, first closes the menu like C. Ignored during animations and on egg/dead screens.
     */
    fun selectMenu(index: Int, nowMillis: Long) {
        require(index in 0..7)
        update(nowMillis)
        cues += Cue.BUTTON
        val p = pet
        if (p.dying) {
            shake(nowMillis)
            return
        }
        if (mode is Mode.Playing || p.isDead || p.isEgg) {
            render(nowMillis)
            return
        }
        if (mode != Mode.Idle) closeMenu()
        lastInput = nowMillis
        icon = if (index in 0..6) index else null
        icon?.let { runMenu(it, nowMillis) }
        update(nowMillis)
        render(nowMillis)
    }

    /**
     * Touch UI: tap a choice on the LCD ([TouchZone.choice]) directly. Same as moving the cursor with A then confirming with B in the original.
     * Used in the feed menu (0 meat, 1 protein, 2 medicine, 3 bandage) and on selection screens
     * (partner / Digi-Memories / egg: [Scenes.PICK_OK] confirm, [Scenes.PICK_PREV] / [Scenes.PICK_NEXT] arrows).
     */
    fun choose(choice: Int, nowMillis: Long) {
        update(nowMillis)
        val m = mode
        when {
            m is Mode.Feed -> {
                feedCursor = choice.coerceIn(0, 3)
                mode = Mode.Feed(feedCursor)
                press(Button.B, nowMillis)
            }
            choice == Scenes.PICK_OK -> press(Button.B, nowMillis)
            choice == Scenes.PICK_NEXT -> press(Button.A, nowMillis)
            choice == Scenes.PICK_PREV -> {
                when (m) {
                    is Mode.Partners -> mode = m.copy(cursor = (m.cursor + m.options.size - 1) % m.options.size)
                    is Mode.Memories -> mode = m.copy(cursor = (m.cursor + m.list.size - 1) % m.list.size)
                    is Mode.Wild -> {
                        val n = save.encounters.size.coerceAtLeast(1)
                        mode = Mode.Wild((m.cursor + n - 1) % n)
                    }
                    is Mode.Miles -> mode = Mode.Miles((m.cursor + MileItem.entries.size - 1) % MileItem.entries.size)
                    is Mode.EggSelect -> {
                        val n = Lifecycle.eggChoices(save).size
                        mode = Mode.EggSelect((m.cursor + n - 1) % n)
                    }
                    else -> Unit
                }
                lastInput = nowMillis
                cues += Cue.BUTTON
                render(nowMillis)
            }
            else -> render(nowMillis)
        }
    }

    /**
     * Touch UI ◀ back: returns all the way to the default screen (no icon selected) at once.
     * In the original, one C only closed the menu and left the icon selected (closeMenu), so C had to be pressed twice.
     * In the 3×3 grid UI the icon selection isn't visible, so leaving it would make a tap (B) reopen the same menu.
     */
    fun back(nowMillis: Long) {
        press(Button.C, nowMillis)
        if (mode == Mode.Idle && icon != null) press(Button.C, nowMillis)
    }

    /**
     * Barcode number entry result (original onActivityResult :1134). Only valid when [screen].prompt is [Prompt.BARCODE].
     * Both the training menu barcode battle and Digi-Memories search continue through this.
     */
    fun submitBarcode(code: String, nowMillis: Long) {
        update(nowMillis)
        val m = mode as? Mode.AwaitBarcode ?: return
        lastInput = nowMillis
        val nowEpoch = nowMillis / 1000
        val p = pet
        val out = when (val pp = m.purpose) {
            is Purpose.Memory -> Battle.memoryBattle(save, p, pp.species, data, code, nowEpoch, m.clicks, rng)
            else -> Battle.barcodeBattle(save, p, data, code, nowEpoch, m.clicks, rng)
        }
        val mine = (m.purpose as? Purpose.Memory)?.species ?: p.number
        when (out) {
            is BattleOutcome.NotReady -> play(scenes.deny(p.number, p.sick, p.injured), nowMillis)
            is BattleOutcome.MemoryCooldown -> { cues += Cue.REFUSE; mode = Mode.Idle }
            is BattleOutcome.SearchFailed -> play(scenes.searchFailed(), nowMillis)
            is BattleOutcome.Fought -> play(scenes.battle(mine, out.report.opponent, out.report.rounds), nowMillis)
        }
        update(nowMillis)
        render(nowMillis)
    }

    /**
     * One shake (original accelerometer → M_click +1, DigimonActivity:565).
     * On the watch, rapid screen taps replace shaking (user decision). The UI calls this per tap when [screen].prompt == [Prompt.TAP].
     * Counts only when the original counted shakes: 4-second shake window (excluding 3 s prep), near death (revive if over 100 within 30 s),
     * egg (pendulum if over 100). Like the original sensor, consecutive inputs within 100ms count once (senGap, :568).
     */
    fun shake(nowMillis: Long) {
        update(nowMillis)
        val p = pet
        if (nowMillis - lastShakeAt < SHAKE_GAP_MS) return
        val counted = p.dying || (p.isEgg && p.life != 0L) || isCounting(nowMillis)
        if (!counted) return
        lastShakeAt = nowMillis
        cues += Cue.SHAKE // original vibrate(30) + sound(19)
        when {
            p.dying -> {
                clicks++
                // Original stage_1 death sequence: revive if M_click > 99 (:1338)
                if (clicks > 99) {
                    Lifecycle.revive(p)
                    clicks = 0
                    cues += Cue.HAPPY
                }
            }
            p.isEgg && p.life != 0L -> {
                clicks++
                if (clicks > 99) p.pendulum = true // original stage_0: on hatching, M_click > 99 → D_pendulum (:1240)
            }
            else -> clicks++
        }
        render(nowMillis)
    }

    /** If in a tap window, the count so far and time remaining (new: shown on the watch screen's left/right, user decision) */
    private fun tapInfo(now: Long): TapInfo? {
        val p = pet
        val m = mode
        val remaining = when {
            p.dying -> p.dyingSeconds * 1000L
            p.isEgg && p.life != 0L -> (Lifecycle.HATCH_LIFE - p.life).coerceAtLeast(0) * 1000L
            isCounting(now) && m is Mode.Ready -> m.start + READY_MS + COUNT_MS - now
            else -> return null
        }
        return TapInfo(clicks.toInt(), remaining.coerceAtLeast(0))
    }

    /** Whether in the 4-second shake window (after 3 s prep) — original tranning = true period */
    private fun isCounting(now: Long): Boolean {
        val m = mode
        return m is Mode.Ready && now - m.start in READY_MS until READY_MS + COUNT_MS
    }

    /** Near-death revive taps (= [shake]). Calling more than 100 times within 30 s triggers Lifecycle.revive */
    fun reviveTap(nowMillis: Long) = shake(nowMillis)

    /** Takes out sound/vibration cues (UI plays them, then clears) */
    fun drainCues(): List<Cue> = cues.toList().also { cues.clear() }

    // ── Time handling ────────────────────────────────────

    private fun resetUi() {
        mode = Mode.Idle
        icon = null
        pending.clear()
        started = false
        idleKind = -1
        clicks = 0
    }

    private fun update(now: Long) {
        if (!started) {
            started = true
            idleAnchor = now
            lastInput = now
        }
        val events = Engine.advance(slot, save, slot.gameEpoch(now), clock, rng, data, evolution)
        events.forEach { onEvent(it, now) }
        // Pets not on screen also advance to the same time (multiple pets). Only results and vibration cues, no animation
        for (other in save.pets) {
            if (other.id == slotId) continue
            Engine.advance(other, save, other.gameEpoch(now), clock, rng, data, evolution).forEach { onBackgroundEvent(it, other, now) }
        }
        runSpeedHack(now)
        val p = pet

        var guard = 0
        while (guard++ < 64) {
            val m = mode
            if (m is Mode.Playing) {
                emitCues(m, now)
                val end = m.start + m.anim.totalMs
                if (now < end) break
                mode = m.next(end)
                continue
            }
            if (m is Mode.Ready && now - m.start >= READY_MS + COUNT_MS) {
                finishReady(m, m.start + READY_MS + COUNT_MS)
                continue
            }
            val q = pending.firstOrNull()
            if (q != null && (q.interrupt || m == Mode.Idle) && !p.dying) {
                pending.removeFirst()
                if (q.interrupt) icon = null
                play(q.anim, now)
                continue
            }
            break
        }

        // Near death / dead / egg selection override the menu
        if (mode !is Mode.Playing) {
            when {
                p.dying -> { mode = Mode.Idle; icon = null }
                p.isDead && mode != Mode.DeadStatus && mode !is Mode.EggSelect -> { mode = Mode.Idle; icon = null }
                p.isEgg && p.life == 0L && mode !is Mode.EggSelect -> {
                    mode = Mode.EggSelect(Lifecycle.eggChoices(save).indexOf(p.number).coerceAtLeast(0))
                    icon = null
                }
            }
        }

        // Near-death sound: 2 s×5, 1 s×10, 0.5 s×20 (original stage_1 :1339~1370)
        if (p.dying) {
            if (!wasDying) { clicks = 0; nextDyingCue = now }
            if (now >= nextDyingCue) {
                cues += Cue.DYING
                val elapsed = Lifecycle.DYING_WINDOW_SECONDS - p.dyingSeconds
                nextDyingCue = now + when {
                    elapsed < 10 -> 2000
                    elapsed < 20 -> 1000
                    else -> 500
                }
            }
        }
        wasDying = p.dying

        // No input for 10 s → default screen (original countDown, DigimonService:801)
        val timeoutMs = save.settings.menuTimeoutSeconds * 1000L
        if (timeoutMs > 0 && !p.isEgg && !p.isDead && now - lastInput >= timeoutMs && isTimeoutable(mode)) {
            closeMenu()
            icon = null
        }

    }

    private fun isTimeoutable(m: Mode): Boolean = when (m) {
        Mode.Idle -> icon != null
        is Mode.Status, is Mode.Feed, is Mode.Train, is Mode.Gauge, is Mode.BattleMenu, is Mode.Partners,
        is Mode.Clean, is Mode.Light, is Mode.Memories, is Mode.MemoryAction, is Mode.Wild, is Mode.Miles -> true
        else -> false
    }

    private fun emitCues(m: Mode.Playing, now: Long) {
        var t = m.start
        val frames = m.anim.frames
        for (i in frames.indices) {
            if (t > now) break
            if (i >= m.cueIndex) {
                cues += frames[i].cues
                m.cueIndex = i + 1
            }
            t += frames[i].ms
        }
    }

    /** Original sendBroadcast points → sound cue; schedule animation if a real-time event */
    /** Events of pets not on screen: only real-time events as vibration cues (calls, death, etc.). Checked on the switch screen */
    private fun onBackgroundEvent(e: PetEvent, owner: PetSlot, now: Long) {
        if (owner.gameEpoch(now) * 1000 - e.atEpoch * 1000 > LIVE_MS) return
        when (e) {
            is PetEvent.CallStarted, is PetEvent.Dying -> cues += Cue.ALARM
            is PetEvent.Died -> cues += Cue.DEATH
            is PetEvent.Evolved -> cues += Cue.EVOLUTION
            else -> Unit
        }
    }

    private fun onEvent(e: PetEvent, now: Long) {
        // Past events caught up after the app was closed for a long time: results only, no animation/vibration (only within 5 s counts as real-time)
        val live = slot.gameEpoch(now) * 1000 - e.atEpoch * 1000 <= LIVE_MS
        if (!live) return
        val p = pet
        when (e) {
            is PetEvent.CallStarted -> cues += Cue.ALARM // alarm0 → sound 3
            is PetEvent.Pooped -> pending += Queued(
                scenes.poop(p.number, (e.count - 1).coerceAtLeast(0), e.count, p.lightOn),
                interrupt = false,
            )
            is PetEvent.Hatched -> pending += Queued(scenes.hatch(p.pastEvo[0] ?: Pet.DEFAULT_EGG), interrupt = true)
            is PetEvent.Evolved -> if (!e.skipAnimation) {
                pending += Queued(scenes.evolution(e.from, e.to, p.lightOn), interrupt = true)
            }
            is PetEvent.Dying -> clicks = 0
            is PetEvent.Died -> cues += Cue.DEATH // death → sound 0
            else -> Unit
        }
    }

    private fun play(anim: Anim, start: Long, next: (Long) -> Mode = { Mode.Idle }) {
        val m = Mode.Playing(anim, start, next)
        mode = m
    }

    // ── Buttons ─────────────────────────────────────────

    private fun onA(now: Long) {
        val p = pet
        if (p.dying) { shake(now); return }
        lastInput = now
        when (val m = mode) {
            is Mode.Playing -> Unit
            Mode.Idle -> when {
                p.isDead -> mode = Mode.EggSelect(0) // new: A on the death screen = choose a new egg (original: long-press R to reset)
                p.isEgg -> Unit
                // Original menuControl (:271~320): each A selects the next icon; after the last (6), no selection
                else -> icon = when (val i = icon) { null -> 0; 6 -> null; else -> i + 1 }
            }
            is Mode.Status -> mode = Mode.Status((m.page + 1) % 8)
            Mode.DeadStatus -> Unit
            is Mode.Feed -> { feedCursor = (m.cursor + 1) % 4; mode = Mode.Feed(feedCursor) }
            is Mode.Train -> mode = Mode.Train((m.cursor + 1) % 4)
            is Mode.Miles -> mode = Mode.Miles((m.cursor + 1) % MileItem.entries.size)
            is Mode.Gauge -> stopGauge(m, now)
            is Mode.Ready, is Mode.AwaitBarcode -> Unit
            is Mode.Wild -> mode = Mode.Wild((m.cursor + 1) % save.encounters.size.coerceAtLeast(1))
            is Mode.BattleMenu -> mode = Mode.BattleMenu((m.cursor + 1) % 3)
            is Mode.Partners -> mode = m.copy(cursor = (m.cursor + 1) % m.options.size)
            is Mode.Clean -> { cleanCursor = (m.cursor + 1) % 2; mode = Mode.Clean(cleanCursor) }
            is Mode.Light -> mode = Mode.Light((m.cursor + 1) % 2)
            is Mode.Memories -> mode = m.copy(cursor = (m.cursor + 1) % m.list.size)
            is Mode.MemoryAction -> mode = m.copy(cursor = (m.cursor + 1) % 2)
            is Mode.EggSelect -> mode = Mode.EggSelect((m.cursor + 1) % Lifecycle.eggChoices(save).size)
        }
    }

    private fun onB(now: Long) {
        val p = pet
        if (p.dying) { shake(now); return }
        lastInput = now
        when (val m = mode) {
            is Mode.Playing -> if (m.anim.skippable) mode = m.next(now)
            Mode.Idle -> when {
                p.isDead -> mode = Mode.DeadStatus // original: B on the death screen toggles the status screen (:4108)
                p.isEgg -> Unit
                else -> icon?.let { runMenu(it, now) } // no selection → callMenu0 (nothing happens)
            }
            is Mode.Status -> mode = Mode.Status((m.page + 1) % 8) // in the original B also goes to the next page (:3900)
            Mode.DeadStatus -> mode = Mode.Idle
            is Mode.Feed -> feed(m.cursor, now)
            is Mode.Train -> train(m.cursor, now)
            is Mode.Gauge -> stopGauge(m, now)
            is Mode.Ready, is Mode.AwaitBarcode -> Unit
            is Mode.Miles -> useMiles(MileItem.entries[m.cursor], m.cursor, now)
            is Mode.Wild -> {
                // Fight this one: it leaves the list
                val opponent = save.encounters.removeAt(m.cursor.coerceIn(0, save.encounters.lastIndex))
                startReady(Purpose.Encounter(opponent), now)
            }
            is Mode.BattleMenu -> battleMenu(m.cursor, now)
            is Mode.Partners -> partner(m, now)
            is Mode.Clean -> if (m.cursor == 0) clean(now) else mode = Mode.Light(0)
            is Mode.Light -> {
                Care.setLight(p, m.cursor == 0) // original :4033~4041
                mode = Mode.Idle
            }
            is Mode.Memories -> {
                val s = m.list[m.cursor]
                val mem = save.memories[s]
                // Original: sound(21) if 12 hours haven't passed (:4047~4063)
                if (mem != null && Battle.memoryAvailable(mem, now / 1000)) mode = Mode.MemoryAction(s, 0)
                else cues += Cue.REFUSE
            }
            is Mode.MemoryAction -> if (m.cursor == 0) {
                startReady(Purpose.Memory(m.species), now)
            } else {
                // Original netDM = online battle → not in the watch version
                play(scenes.deny(p.number, p.sick, p.injured), now)
            }
            is Mode.EggSelect -> {
                val egg = Lifecycle.eggChoices(save)[m.cursor]
                // Original :4076~4082: reset → egg number → M_life = 1 (sound 2)
                Lifecycle.startEgg(p, egg)
                slot.simulatedUntilEpoch = slot.gameEpoch(now)
                clicks = 0
                mode = Mode.Idle
                idleKind = -1
            }
        }
    }

    private fun onC(now: Long) {
        val p = pet
        if (p.dying) { shake(now); return }
        lastInput = now
        when (val m = mode) {
            is Mode.Playing -> if (m.anim.cancelable) mode = Mode.Idle
            Mode.Idle -> icon = null // original menuControl 8: all icons off
            is Mode.EggSelect -> if (p.isDead) mode = Mode.Idle
            Mode.DeadStatus -> mode = Mode.Idle
            else -> closeMenu()
        }
    }

    /**
     * New: C-button speed hack, recreating the classic Pendulum trick (short the C contact, then C fast-forwards time).
     * While the C key is held ([down] = true) on the home screen, this pet's time runs at [SPEED_HACK_RATE]× real time
     * (and its walking speeds up to match); releasing it stops at once. Played out in [update].
     * Any event (call, poop, sleep, evolution, …) stops it so it plays out normally; press again to continue.
     * Refused while something needs attention (call, poop, sickness, sleep, near death) — deal with it first.
     */
    fun holdSpeedHack(down: Boolean, nowMillis: Long) {
        update(nowMillis)
        if (!down) {
            hackHeld = false
        } else if (save.settings.speedHack && mode == Mode.Idle && icon == null && !speedHackBlocked()) {
            hackHeld = true
            hackLastMs = nowMillis
            lastInput = nowMillis
            cues += Cue.BUTTON
        } else {
            cues += Cue.REFUSE
        }
        render(nowMillis)
    }

    /** True while the speed hack is fast-forwarding (for the UI) */
    val fastForwarding: Boolean get() = hackHeld

    private fun speedHackBlocked(): Boolean {
        val p = pet
        return p.isDead || (p.isEgg && p.life == 0L) || p.asleep || p.dying || p.sick || p.poop > 0 ||
            p.alarmHungerActive || p.alarmStrengthActive || p.alarmSleepActive
    }

    /** Fast-forwards while C is held: moves this pet's clock ahead one second at a time, stopping at the first event */
    private fun runSpeedHack(now: Long) {
        if (!hackHeld) return
        if (mode != Mode.Idle || speedHackBlocked()) {
            hackHeld = false
            return
        }
        val due = (now - hackLastMs) * SPEED_HACK_RATE / 1000
        if (due <= 0L) return
        val spentMs = due * 1000 / SPEED_HACK_RATE
        hackLastMs += spentMs
        // Walking speeds up too, so you can see time flying
        idleAnchor -= spentMs * (SPEED_HACK_WALK - 1)
        for (k in 0 until due) {
            slot.clockOffsetSeconds += 1
            val events = Engine.advance(slot, save, slot.gameEpoch(now), clock, rng, data, evolution)
            if (events.isNotEmpty()) {
                hackHeld = false
                events.forEach { onEvent(it, now) }
                return
            }
        }
    }

    // ── Mileage (new) ───────────────────────────────────

    /** What miles buy (Training → MILES) */
    enum class MileItem(val label: String, val cost: Int) {
        /** A pendulum (shake) training without shaking: the shake count is rolled */
        TRAIN("TRAIN", 30),
        /** Call a wild opponent into the WILD list */
        WILD("WILD", 50),
        /** +2 DP (one more battle) */
        DP("DP+2", 20),
        /** Evolution comes [MILE_EVO_SECONDS] sooner */
        EVO("EVO", 100),
    }

    private fun useMiles(item: MileItem, cursor: Int, now: Long) {
        val p = pet
        val sp = data.species(p.number)
        // After the training animation, back to the shop (its menu timeout starts again)
        val back = { end: Long -> lastInput = end; Mode.Miles(cursor) }
        fun refuse() { cues += Cue.REFUSE }
        if (save.miles < item.cost) return refuse()
        when (item) {
            MileItem.TRAIN -> {
                if (p.dp <= 0 || p.sick || p.injured) return play(scenes.deny(p.number, p.sick, p.injured), now)
                save.miles -= item.cost
                val r = Training.applyShake(p, sp, 1L + rng.nextInt(sp.megahit.coerceAtLeast(1) * 2))
                play(scenes.shake(p.number, r, sp.megahit, Random.nextInt(Scenes.MEGAHIT_IMAGES.size)), now, back)
            }
            MileItem.WILD -> {
                if (save.encounters.size >= SaveGame.MAX_ENCOUNTERS) return refuse()
                val opponent = Battle.encounterOpponent(data, p.stage.coerceIn(3, 6), rng) ?: return refuse()
                save.miles -= item.cost
                save.encounters += opponent
                cues += Cue.HAPPY
            }
            MileItem.DP -> {
                if (p.dp >= sp.maxDp) return refuse()
                save.miles -= item.cost
                p.dp = (p.dp + 2).coerceAtMost(sp.maxDp)
                cues += Cue.HAPPY
            }
            MileItem.EVO -> {
                // Only while an evolution is still ahead (In-Training .. Ultimate, not stuck); never past the evolution time itself
                val threshold = if (p.stage == 1) 3_600L else sp.life.toLong()
                val left = threshold - p.life
                if (p.isEgg || p.isDead || p.stage !in 1..5 || p.cantEvolve || p.evolutionPending || left <= 0) return refuse()
                save.miles -= item.cost
                p.life += minOf(MILE_EVO_SECONDS, left + 1)
                cues += Cue.HAPPY
            }
        }
    }

    // ── Call notifications (new) ────────────────────────

    /**
     * When the next thing worth a notification happens to any pet (call, near death, poop, sickness), in real epoch ms,
     * assuming nobody touches the watch until then; null if nothing within [ALERT_HORIZON_SECONDS].
     * Original rules: calls at night count too, so they're notified too.
     */
    fun nextAlertAtMillis(nowMillis: Long): Long? {
        update(nowMillis)
        return save.pets.mapNotNull { s ->
            Engine.predictNotifications(s, save, clock, data, evolution, ALERT_HORIZON_SECONDS)
                .map { (it.atEpoch - s.clockOffsetSeconds) * 1000 }
                .firstOrNull { it > nowMillis }
        }.minOrNull()
    }

    /** What needs attention right now, one line per pet ("アグモン: hungry"), for the notification text */
    fun alertLines(): List<String> = save.pets.mapNotNull { s ->
        val p = s.pet
        if (p.isDead || (p.isEgg && p.life == 0L)) return@mapNotNull null
        val needs = buildList {
            if (p.dying) add("dying!")
            if (p.alarmHungerActive) add("hungry")
            if (p.alarmStrengthActive) add("weak")
            if (p.alarmSleepActive) add("lights off")
            if (p.sick) add("sick")
            if (p.poop > 0) add("poop")
        }
        if (needs.isEmpty()) null else "${data.species(p.number).name}: ${needs.joinToString(", ")}"
    }

    // ── Pedometer (new) ─────────────────────────────────

    /**
     * Steps walked since the last call. Every few hundred steps ([ENCOUNTER_STEPS_MIN]..[ENCOUNTER_STEPS_MAX]) a wild opponent
     * (same stage as the current pet; Rookie if it's younger) joins the list, up to [SaveGame.MAX_ENCOUNTERS].
     * They don't interrupt: Battle menu → WILD shows them and you pick which to fight.
     */
    fun addSteps(steps: Long, nowMillis: Long) {
        if (steps <= 0) return
        update(nowMillis)
        val walked = save.mileSteps + steps
        save.miles = (save.miles + walked / SaveGame.STEPS_PER_MILE).coerceAtMost(SaveGame.MAX_MILES.toLong()).toInt()
        save.mileSteps = (walked % SaveGame.STEPS_PER_MILE).toInt()
        if (save.stepsToEncounter <= 0) save.stepsToEncounter = nextEncounterDistance()
        val stage = pet.stage.coerceIn(3, 6) // Rookie..Mega
        var left = steps
        while (left >= save.stepsToEncounter) {
            left -= save.stepsToEncounter
            if (save.encounters.size < SaveGame.MAX_ENCOUNTERS) Battle.encounterOpponent(data, stage, rng)?.let { save.encounters += it }
            save.stepsToEncounter = nextEncounterDistance()
        }
        save.stepsToEncounter -= left.toInt()
        // The next tick shows the new count (the UI refreshes on tick)
        update(nowMillis)
    }

    private fun nextEncounterDistance(): Int = ENCOUNTER_STEPS_MIN + rng.nextInt(ENCOUNTER_STEPS_MAX - ENCOUNTER_STEPS_MIN + 1)

    /** WILD list: after a fight, back to the list while there are more */
    private fun wildList(cursor: Int = 0): Mode =
        if (save.encounters.isEmpty()) Mode.Idle else Mode.Wild(cursor.coerceIn(0, save.encounters.lastIndex))

    /** Original C (:4100~4120): process_stage = 0, imsi = 0, imsi2 = 0. Icon selection remains */
    private fun closeMenu() {
        if (mode is Mode.Feed) feedCursor = 0
        mode = Mode.Idle
    }

    // ── Menu actions ────────────────────────────────────

    /** Original runMenu(icon + 1) (DigimonActivity:963) */
    private fun runMenu(icon: Int, now: Long) {
        val p = pet
        when (icon) {
            0 -> mode = Mode.Status(0)
            1 -> if (p.lightOn) mode = Mode.Feed(feedCursor)
            2 -> if (p.lightOn) {
                val entry = Training.enter(p) // wake-up (care mistake) + DP/sickness/injury checks
                // New: out of DP still opens the menu (MILES can restore DP); the training items check DP themselves
                if (entry.allowed || entry.denied == Training.Denied.NO_DP) mode = Mode.Train(0)
                else if (entry.denied != Training.Denied.LIGHTS_OFF) play(scenes.deny(p.number, p.sick, p.injured), now)
            }
            3 -> if (p.lightOn) mode = Mode.BattleMenu(0)
            4 -> mode = Mode.Clean(cleanCursor)
            5 -> Unit // original: "coming soon" toast
            6 -> if (save.memories.isNotEmpty()) {
                mode = Mode.Memories(save.memories.keys.sorted(), 0)
            } else {
                cues += Cue.REFUSE // sound 21
            }
        }
    }

    /** Feed confirmed (original callMenu2_2 :2063) → back to the feed menu after the animation */
    private fun feed(cursor: Int, now: Long) {
        val p = pet
        val sp = data.species(p.number)
        val n = p.number
        val anim = when (cursor) {
            0 -> {
                val r = Care.feedMeat(p, sp)
                when (r.outcome) {
                    Care.FeedOutcome.ATE -> scenes.eatMeat(n, p.stage)
                    Care.FeedOutcome.REFUSED_FULL, Care.FeedOutcome.REFUSED_SICK, Care.FeedOutcome.REFUSED_INJURED ->
                        scenes.refuse(n, "meat1", p.sick, p.injured, firstSickPose = true)
                    else -> null
                }
            }
            1 -> {
                val r = Care.feedProtein(p, sp)
                when (r.outcome) {
                    Care.FeedOutcome.REFUSED_INJURED -> scenes.refuse(n, "capsule1", p.sick, p.injured, firstSickPose = true)
                    Care.FeedOutcome.ATE, Care.FeedOutcome.REFUSED_SICK -> scenes.eatProtein(n, p.stage, p.sick)
                    else -> null
                }
            }
            2 -> when (Care.giveMedicine(p, rng).outcome) {
                Care.CureOutcome.CURED -> scenes.cured(n)
                Care.CureOutcome.FAILED -> scenes.cureFailed(n)
                Care.CureOutcome.NOT_NEEDED -> scenes.refuse(n, null, sick = false, injured = p.injured, firstSickPose = false)
                else -> null
            }
            else -> when (Care.giveBandage(p, rng).outcome) {
                Care.CureOutcome.CURED -> scenes.cured(n)
                Care.CureOutcome.FAILED -> scenes.cureFailed(n)
                Care.CureOutcome.NOT_NEEDED -> scenes.refuse(n, null, sick = p.sick, injured = false, firstSickPose = false)
                else -> null
            }
        } ?: return
        play(anim, now) { Mode.Feed(cursor) }
    }

    /** Training confirmed (original button2 process_stage 3 :3940~3975, callMenu3_1 :2761) */
    private fun train(cursor: Int, now: Long) {
        val p = pet
        if (cursor == 3) {
            mode = Mode.Miles(0)
            return
        }
        if (p.dp <= 0) {
            play(scenes.deny(p.number, p.sick, p.injured), now)
            return
        }
        when (cursor) {
            0 -> startGauge(now)
            1 -> startReady(Purpose.Shake, now)
            else -> if (p.injured || p.dp < 1) {
                play(scenes.deny(p.number, p.sick, p.injured), now) // original :3108
            } else {
                startReady(Purpose.Barcode, now)
            }
        }
    }

    private fun startGauge(now: Long) {
        val g = Training.gaugeParams(rng)
        // Original Activity.pause sleeps in 100ms units, so pause(120~200) is always 200ms and pause(step/2) is 100ms (:3661)
        val step = roundUp100(g.stepMillis.toLong())
        val hold = roundUp100(g.holdAtMaxExtraMillis.toLong())
        mode = Mode.Gauge(now, step, hold)
        lastInput = now
    }

    private fun roundUp100(ms: Long): Long = ((ms + 99) / 100) * 100

    /** Gauge value 0..10 (original callMenu3_1: each value takes step; 10 stays step + hold, then back to 0) */
    private fun gaugeValue(m: Mode.Gauge, now: Long): Int {
        val cycle = 11 * m.stepMs + m.holdMs
        val t = (now - m.start).coerceAtLeast(0) % cycle
        return (t / m.stepMs).toInt().coerceAtMost(10)
    }

    /** Gauge stop (original callMenu3_2 :3228) → gauge again if DP remains */
    private fun stopGauge(m: Mode.Gauge, now: Long) {
        val p = pet
        val v = gaugeValue(m, now)
        Training.applyGauge(p, data.species(p.number), v)
        play(scenes.gaugeResult(p.number, v), now) { t ->
            if (pet.dp <= 0) {
                Mode.Idle
            } else {
                startGauge(t)
                mode
            }
        }
    }

    /** 3 s prep + 4 s shaking (original tranningReady / tranningCount, e.g. :2869~2884) */
    private fun startReady(purpose: Purpose, now: Long) {
        clicks = 0
        cues += Cue.TRAINING // sound 4
        mode = Mode.Ready(purpose, now)
    }

    private fun finishReady(m: Mode.Ready, at: Long) {
        val count = clicks
        clicks = 0
        lastInput = at
        val p = pet
        when (val pp = m.purpose) {
            Purpose.Shake -> {
                val sp = data.species(p.number)
                val r = Training.applyShake(p, sp, count)
                // Megahit image: one of the 7 at random (user decision). Kept off the game Rng so results stay reproducible
                play(scenes.shake(p.number, r, sp.megahit, Random.nextInt(Scenes.MEGAHIT_IMAGES.size)), at)
            }
            Purpose.Barcode, is Purpose.Memory -> mode = Mode.AwaitBarcode(pp, count)
            is Purpose.PetBattle -> {
                val other = save.pets.firstOrNull { it.id == pp.partnerSlotId }
                if (other == null) {
                    play(scenes.deny(p.number, p.sick, p.injured), at)
                    return
                }
                Engine.advance(other, save, other.gameEpoch(at), clock, rng, data, evolution)
                when (val out = Battle.petBattle(p, other.pet, data, count, rng)) {
                    is BattleOutcome.Fought -> play(scenes.battle(p.number, other.pet.number, out.report.rounds), at)
                    else -> play(scenes.deny(p.number, p.sick, p.injured), at)
                }
            }
            is Purpose.Encounter -> when (val out = Battle.encounterBattle(save, p, data, pp.opponent, count, rng)) {
                // Back to the WILD list while there are more (and the pet can still fight)
                is BattleOutcome.Fought -> play(scenes.battle(p.number, pp.opponent, out.report.rounds), at) { end ->
                    lastInput = end // the list's menu timeout starts again
                    if (Battle.readyForPetBattle(pet, data.species(pet.number)) == null) wildList() else Mode.Idle
                }
                else -> {
                    save.encounters.add(0, pp.opponent) // couldn't fight: it stays on the list
                    play(scenes.deny(p.number, p.sick, p.injured), at)
                }
            }
        }
    }

    /** Battle menu confirmed (original button2 process_stage 4 :4002 → callNetwork :3453) */
    private fun battleMenu(cursor: Int, now: Long) {
        val p = pet
        val sp = data.species(p.number)
        Care.wakeIfAsleep(p) // original: wake if asleep + care mistake
        if (p.injured || p.dp < 1 || !sp.battle) {
            play(scenes.deny(p.number, p.sick, p.injured), now)
            return
        }
        if (cursor == 2) {
            // New: WILD — the opponents met while walking; pick one to fight
            if (save.encounters.isEmpty()) play(scenes.deny(p.number, p.sick, p.injured), now) else mode = Mode.Wild(0)
            return
        }
        val others = save.pets.filter { it.id != slotId && !it.pet.isEgg && !it.pet.isDead }
        if (cursor == 0) {
            // New: my-Digimon-vs-my-Digimon battle (in place of the original online battle)
            if (others.isEmpty()) {
                play(scenes.deny(p.number, p.sick, p.injured), now)
            } else {
                mode = Mode.Partners(false, others.map { PartnerOption(it.pet.number, Jogress.Partner.Slot(it.id)) }, 0)
            }
        } else {
            // New: solo Jogress (partner = another pet or Digi-Memories)
            val options = others.map { PartnerOption(it.pet.number, Jogress.Partner.Slot(it.id)) } +
                save.memories.keys.sorted().map { PartnerOption(it, Jogress.Partner.Memory(it)) }
            if (Jogress.readiness(p, sp) != null || options.isEmpty()) {
                play(scenes.deny(p.number, p.sick, p.injured), now)
            } else {
                mode = Mode.Partners(true, options, 0)
            }
        }
    }

    private fun partner(m: Mode.Partners, now: Long) {
        val opt = m.options[m.cursor]
        if (!m.jogress) {
            val slotPartner = opt.partner as Jogress.Partner.Slot
            startReady(Purpose.PetBattle(slotPartner.slotId), now)
            return
        }
        val p = pet
        (opt.partner as? Jogress.Partner.Slot)?.let { sp ->
            save.pets.firstOrNull { it.id == sp.slotId }?.let { Engine.advance(it, save, it.gameEpoch(now), clock, rng, data, evolution) }
        }
        val from = p.number
        when (val r = Jogress.attempt(save, slotId, opt.partner, data, now / 1000)) {
            is Jogress.JogressResult.Denied -> play(scenes.deny(p.number, p.sick, p.injured), now)
            Jogress.JogressResult.Mismatch -> play(scenes.jogress(p.number, mismatch = true), now)
            is Jogress.JogressResult.Success -> {
                Jogress.apply(save, slotId, r, data)
                val a = scenes.jogress(from, mismatch = false)
                val b = scenes.evolution(from, r.resultSpecies, p.lightOn)
                play(Anim(a.frames + b.frames), now)
            }
        }
    }

    /**
     * Clean (original :4024 → DigimonService cleaning animation :1786): only with lights on + awake.
     * The original only sets the cleaning flag, and runDot pushes the current past (= clean/lights menu screen) out with cleaning attached.
     */
    private fun clean(now: Long) {
        val p = pet
        if (!(p.lightOn && !p.asleep)) return
        val start = scenes.twoLineMenu("TL", 0)
        val had = Care.clean(p)
        play(scenes.clean(start, p.number, had), now)
    }

    // ── Drawing ───────────────────────────────────────

    private fun render(now: Long): Boolean {
        val p = pet
        val m = mode
        val kind = scenes.idleKind(p)
        val isIdleMode = m == Mode.Idle
        if (kind != idleKind || (isIdleMode && !lastRenderedIdle)) {
            idleKind = kind
            idleAnchor = now
        }
        lastRenderedIdle = isIdleMode
        val lcd = when (m) {
            is Mode.Playing -> frameAt(m, now)
            Mode.Idle -> scenes.idle(p, now - idleAnchor).frame()
            is Mode.Status -> scenes.status(p, m.page).frame()
            Mode.DeadStatus -> scenes.status(p, 0).frame()
            is Mode.Feed -> scenes.feedMenu(m.cursor).frame()
            is Mode.Train -> scenes.trainMenu(m.cursor, save.miles).frame()
            is Mode.Miles -> MileItem.entries[m.cursor].let { scenes.mileItem(it.label, it.cost).frame() }
            is Mode.Gauge -> scenes.gauge(gaugeValue(m, now)).frame()
            is Mode.Ready -> scenes.ready(now - m.start >= READY_MS).frame()
            is Mode.AwaitBarcode -> scenes.search().frame()
            is Mode.Wild -> scenes.pick(save.encounters[m.cursor.coerceIn(0, save.encounters.lastIndex)], save.encounters.size > 1).frame()
            is Mode.BattleMenu -> if (m.cursor < 2) scenes.twoLineMenu("BJ", m.cursor).frame() else scenes.wildMenu(save.encounters.size).frame()
            is Mode.Partners -> scenes.pick(m.options[m.cursor].number, m.options.size > 1).frame()
            is Mode.Clean -> scenes.twoLineMenu("TL", m.cursor).frame()
            is Mode.Light -> scenes.lightMenu(m.cursor).frame()
            is Mode.Memories -> scenes.pick(m.list[m.cursor], m.list.size > 1).frame()
            is Mode.MemoryAction -> scenes.memoryAction(m.cursor).frame()
            is Mode.EggSelect -> scenes.eggSelect(Lifecycle.eggChoices(save)[m.cursor]).frame()
        }
        val next = Screen(
            lcd = lcd,
            icons = IconBar(
                selected = icon,
                attention = p.alarmHungerActive || p.alarmStrengthActive || p.alarmSleepActive,
            ),
            idle = m == Mode.Idle && icon == null && !p.dying && !p.isDead && pending.isEmpty(),
            prompt = when {
                m is Mode.AwaitBarcode -> Prompt.BARCODE
                // Tap windows: near death, unhatched egg (pendulum bonus, user decision), 4-second shake window
                p.dying || (p.isEgg && p.life != 0L) || isCounting(now) -> Prompt.TAP
                else -> null
            },
            tap = tapInfo(now),
            title = when {
                m is Mode.Partners && !m.jogress -> "VS"
                m is Mode.Wild -> "WILD ${m.cursor + 1}/${save.encounters.size}"
                m is Mode.Miles -> "MILES ${save.miles}"
                else -> null
            },
            encounters = save.encounters.size,
            slots = save.pets.map { SlotBadge(it.id == slotId, calling(it.pet)) },
        )
        val changed = next != screen
        screen = next
        return changed
    }

    private fun frameAt(m: Mode.Playing, now: Long): LcdFrame {
        var t = now - m.start
        for (f in m.anim.frames) {
            if (t < f.ms) return f.lcd
            t -= f.ms
        }
        return m.anim.frames.lastOrNull()?.lcd ?: LcdFrame(LongArray(16))
    }

    companion object {
        private const val HEX = "0123456789abcdef"

        /** String dot art → Sprite ('#' on) */
        private fun spriteOf(vararg rows: String): Sprite =
            Sprite(LongArray(16) { r -> rows.getOrNull(r)?.foldIndexed(0L) { c, acc, ch -> if (ch == '#') acc or (1L shl c) else acc } ?: 0L })

        /** Unlit bulb 11×13: glass outline + filament (M shape + two wires) + base. "Turn the light off" */
        private val BULB_OFF = spriteOf(
            "...#####...",
            "..#.....#..",
            ".#.......#.",
            "#.........#",
            "#..##.##..#",
            "#..#.#.#..#",
            "#...#.#...#",
            ".#..#.#..#.",
            "..#.#.#.#..",
            "..#######..",
            "...#####...",
            "..#######..",
            "....###....",
        )

        /** Lit bulb 15×14: filled glass with filament as blanks (engraved), light rays. "Turn the light on" */
        private val BULB_ON = spriteOf(
            ".#.....#.....#.",
            ".....#####.....",
            "....#######....",
            "...#########...",
            "#.###########.#",
            "..###..#..###..",
            "#.###.#.#.###.#",
            "..####.#.####..",
            "...###.#.###...",
            "....##.#.##....",
            "....#######....",
            ".....#####.....",
            "....#######....",
            "......###......",
        )

        /** Minimum tap interval (original sensor senGap 100ms) */
        const val SHAKE_GAP_MS = 100L
        /** Prep screen 3 s (original pause(3000)) */
        const val READY_MS = 3_000L
        /** 4 s of shake counting (original pause(4000)) */
        const val COUNT_MS = 4_000L
        /** Events older than this are skipped without animation */
        const val LIVE_MS = 5_000L

        /** Mileage: how much sooner one EVO purchase brings evolution (1 h 12 min: 10,000 steps ≈ 12 h) */
        const val MILE_EVO_SECONDS = 4_320L

        /** How far ahead the next notification is looked for (the schedule is refreshed every time the app or complication runs) */
        const val ALERT_HORIZON_SECONDS = 12L * 3600

        /** Pedometer: steps between random encounters (picked at random in this range) */
        const val ENCOUNTER_STEPS_MIN = 400
        const val ENCOUNTER_STEPS_MAX = 1_200


        /** Speed hack: game seconds per real second while C is held (5 game minutes per second) */
        const val SPEED_HACK_RATE = 300L

        /** Speed hack: how much faster the pet walks while time is flying */
        const val SPEED_HACK_WALK = 32L
    }
}

enum class Button { A, B, C }

/**
 * Sound/vibration cues (original raw/e00~e22 playback points, DigimonActivity:190~265).
 * BUTTON=sound1, ALARM=3(alarm0), POOP=9, HAPPY=7, EVOLUTION=10, DEATH=0, ATTACK=5/6, HIT=13/14,
 * REFUSE=20/21, BATTLE=11/12, TRAINING=4/17, ANGRY=8, DYING=15, HATCH=18(born), JOGRESS=22
 */
enum class Cue { BUTTON, ALARM, POOP, HAPPY, EVOLUTION, DEATH, ATTACK, HIT, REFUSE, BATTLE, TRAINING, ANGRY, DYING, HATCH, JOGRESS, SHAKE }

/**
 * States where the Digimon wants care (per the original).
 * [sprite] = original system dot art for the icon, [side] = switch screen card left (state)/right (to-do)
 */
enum class CareNeed(val sprite: String?, val side: Side) {
    /** About to die: revive with 100 taps */
    DYING(null, Side.RIGHT),
    /** Sleeping (info) */
    ASLEEP("sleep0", Side.LEFT),
    /** Sick → medicine (icon is the closed speech bubble, [Digivice.needIcon]) */
    SICK("diseaseMenu", Side.LEFT),
    /** Injured → bandage */
    INJURED("kega", Side.LEFT),
    /** Hunger hearts 0 → meat (call 10 min) */
    HUNGRY("meat", Side.RIGHT),
    /** Strength hearts 0 → protein (call 10 min) */
    WEAK("capsule1", Side.RIGHT),
    /** Asleep with lights on → turn lights off (call 30 min). Icon = unlit bulb */
    LIGHTS(null, Side.RIGHT),
    /** Awake with lights off → turn lights on (informational). Icon = lit bulb */
    LIGHTS_ON(null, Side.RIGHT),
    /** Poop → clean (sick at 8) */
    POOP("shit0", Side.RIGHT),
    ;

    enum class Side { LEFT, RIGHT }
}

/** One state. [urgent] = call time currently running or dangerous (shown in orange) */
data class NeedBadge(val need: CareNeed, val urgent: Boolean)

/** One dot at the top of the screen */
data class SlotBadge(val current: Boolean, val calling: Boolean)

enum class SlotState { EGG_SELECT, EGG, ALIVE, DEAD }

/** One pet cell on the switch screen */
data class SlotSummary(
    val id: String,
    val current: Boolean,
    val calling: Boolean,
    /** Sleeping (shows Zz on the switch screen) */
    val sleeping: Boolean,
    /** States needing care */
    val needs: List<NeedBadge>,
    val state: SlotState,
    /** 32×16 preview (Digimon move0 / egg / grave in the center) */
    val thumbnail: LcdFrame,
)

/** Tap progress: count so far, milliseconds remaining until the window ends */
data class TapInfo(val count: Int, val remainingMs: Long)

/** Input the UI must take outside the LCD */
enum class Prompt {
    /** Barcode number entry → [Digivice.submitBarcode] (cancel with C) */
    BARCODE,
    /** Screen tap window (original shaking): [Digivice.shake] per tap */
    TAP,
}

/**
 * The whole Digivice screen.
 * @param idle whether on the default screen outside menus (Digimon wandering). The watch UI opens the 3×3 menu on tap when idle
 * @param prompt input request outside the LCD (barcode entry etc.). null if none
 */
data class Screen(
    val lcd: LcdFrame,
    val icons: IconBar,
    val idle: Boolean = true,
    val prompt: Prompt? = null,
    /** Tap count/time remaining in a tap window. null outside tap windows */
    val tap: TapInfo? = null,
    /** Pedometer encounters waiting (home screen badge) */
    val encounters: Int = 0,
    /** Short heading shown above the LCD in place of the slot dots (e.g. "VS" when picking a battle partner) */
    val title: String? = null,
    /** Pets being raised (save order): whether currently viewed, whether calling — for the dot indicators on top */
    val slots: List<SlotBadge> = emptyList(),
) {
    /** At least one pet, current or other, is calling */
    val anyCalling: Boolean get() = icons.attention || slots.any { it.calling }
    companion object {
        val BLANK = Screen(LcdFrame(LongArray(16)), IconBar())
    }
}

/**
 * The original's 8 icons around the LCD (top 4: status/feed/training/battle, bottom 4: clean/…/Digi-Memories/call).
 * @param selected selected icon 0..6, null if none (the original keeps the selection shown even inside menus)
 * @param attention call icon (original 8th icon, lit on alarm0)
 */
data class IconBar(val selected: Int? = null, val attention: Boolean = false)

/**
 * Touch choice on the LCD (new, watch touch UI). The area follows the image shape, not a rectangle:
 * the image's dots + cells enclosed by its outline (silhouette). [mask] is in frame coordinates, bit c of row r.
 * If a tapped cell belongs to a choice, the UI passes it to [Digivice.choose].
 */
class TouchZone(val choice: Int, val mask: LongArray) {
    init {
        require(mask.size == LcdFrame.HEIGHT + 2) // top margin row (-1) + 16 rows + bottom margin row (16)
    }

    fun contains(row: Int, col: Int): Boolean =
        row in -1..LcdFrame.HEIGHT && col in 0..63 && (mask[row + 1] shr col) and 1L == 1L

    override fun equals(other: Any?): Boolean = other is TouchZone && choice == other.choice && mask.contentEquals(other.mask)
    override fun hashCode(): Int = 31 * choice + mask.contentHashCode()
    override fun toString(): String = "TouchZone($choice)"
}

/**
 * One 32×16 screen. Bit c of row r = dot (r, c) on.
 * [above]/[below] are dots drawn on the watch screen's top/bottom margin rows (rows -1, 16) — for fixing original art (e.g. medicine bubble top edge).
 */
class LcdFrame(
    val rows: LongArray,
    val width: Int = WIDTH,
    val zones: List<TouchZone> = emptyList(),
    val above: Long = 0L,
    val below: Long = 0L,
) {
    init {
        require(rows.size == 16)
        require(width in WIDTH..64)
    }

    fun isOn(row: Int, col: Int): Boolean {
        if (col !in 0 until width) return false
        val bits = when (row) {
            -1 -> above
            HEIGHT -> below
            in 0 until HEIGHT -> rows[row]
            else -> return false
        }
        return (bits shr col) and 1L == 1L
    }

    /** Touch choice whose image covers cell (row, col). null if none */
    fun zoneAt(row: Int, col: Int): TouchZone? = zones.firstOrNull { it.contains(row, col) }

    override fun equals(other: Any?): Boolean =
        other is LcdFrame && width == other.width && zones == other.zones && rows.contentEquals(other.rows) &&
            above == other.above && below == other.below
    override fun hashCode(): Int =
        ((31 * rows.contentHashCode() + width) * 31 + zones.hashCode()) * 31 + (above xor below).hashCode()
    override fun toString(): String = toAscii()

    companion object {
        /** Original screen width. Paused screens like menus may be wider so everything fits ([width]) */
        const val WIDTH = 32
        const val HEIGHT = 16

        /**
         * Draws the sprite shifted by offset columns. Same image as original enterArray(pm, …) uses offset = pm + 8
         * (the original screen draws at column + 8, ActivityView:113). E.g. Digimon default position pm 0 → offset 8,
         * system art pm -8 → offset 0.
         */
        fun of(sprite: Sprite, offset: Int = 0): LcdFrame = LcdFrame(LongArray(16) { r ->
            val row = sprite.rows[r]
            if (offset >= 0) (row shl offset) and 0xFFFFFFFFL else (row ushr -offset)
        })
    }
}
