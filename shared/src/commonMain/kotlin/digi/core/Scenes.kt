package digi.core

/** One animation step: show this frame for [ms], emitting [cues] at the start */
internal class Frame(val lcd: LcdFrame, var ms: Long, val cues: List<Cue>)

/**
 * Animation played over time (a frame list instead of the original's Thread + pause).
 * @param cancelable can be aborted with C (animations that check the original cancel flag)
 * @param skippable can be skipped with B (B during the original feeding animation)
 */
internal class Anim(val frames: List<Frame>, val cancelable: Boolean = false, val skippable: Boolean = false) {
    val totalMs: Long = frames.sumOf { it.ms }
}

/** Helper that draws frames by modifying a single dot buffer (past), as in the original */
internal class AnimBuilder {
    val d = Dots()
    val frames = ArrayList<Frame>()
    private val pending = ArrayList<Cue>()

    fun cue(c: Cue) {
        pending += c
    }

    /** Shows the current buffer for [ms] (original pause(ms) / Thread.sleep(ms)) */
    fun snap(ms: Long) {
        frames += Frame(d.frame(), ms, pending.toList())
        pending.clear()
    }

    /** Shows the last frame for [ms] more */
    fun hold(ms: Long) {
        if (frames.isEmpty()) snap(ms) else frames.last().ms += ms
    }

    fun build(cancelable: Boolean = false, skippable: Boolean = false) = Anim(frames.toList(), cancelable, skippable)
}

/**
 * Collection of the original screen drawing. Still screens (menus/status) are built with [Dots], animations with [Anim].
 * Coordinates and timings are as in the original; each function notes the original line numbers.
 */
internal class Scenes(private val data: GameData) {
    companion object {
        /** Touch choices on selection screens ([pick], [eggSelect]) */
        const val PICK_OK = 100
        const val PICK_PREV = 101
        const val PICK_NEXT = 102

        /** The original's 7 megahit images (index 0 = default theme) */
        val MEGAHIT_IMAGES = listOf("megahit7", "megahit", "megahit2", "megahit3", "megahit4", "megahit5", "megahit6")
    }


    fun sys(name: String): Sprite = data.system(name)
    fun spr(number: Int, kind: SpriteKind): Sprite = data.sprite(number, kind)

    /** Original SystemPix.bar = {0,0,1,0}: 2-cell vertical bar (missing from system_sprites.json, original SystemPix:96) */
    private val bar = Sprite(LongArray(16).also { it[0] = 1L; it[1] = 1L })

    private fun big(n: Int) = sys("bigNumber$n")
    private fun small(n: Int) = sys("smallNumber$n")

    // ── Default screen (stage_0 / stage_1 / dead) ───────────────────────

    /** Kind of default screen. When it changes, motion restarts from 0 (the original resets motion to 0/1 in the lights-off/sickness branches) */
    fun idleKind(pet: Pet): Int = when {
        pet.isDead -> 0
        pet.isEgg -> 1
        pet.dying -> 2
        !(pet.sick || pet.injured || pet.asleep) && !pet.lightOn -> 3
        pet.sick || pet.injured || pet.asleep -> 4 + (if (pet.asleep) 1 else 0) + (if (pet.lightOn) 2 else 0)
        else -> 10
    }

    /**
     * One default-screen frame. [elapsed] = ms since entering this kind of default screen.
     */
    fun idle(pet: Pet, elapsed: Long): Dots {
        val d = Dots()
        val n = pet.number
        when {
            pet.isDead -> {
                // Original runDot (:846~853): cycles motion 115..125 every 500ms, wobbling with pm 1 for 0.5 s only at 125 → 6-second period
                val t = elapsed % 6000
                d.enter(if (t in 5000 until 5500) 1 else 0, sys("death"))
            }
            pet.isEgg -> {
                // stage_0 (:1229~1233): D_maxMotion 1 → alternate move0 / move1
                val m = ((elapsed / Motion.DELAY_MS) % 2).toInt()
                d.enter(0, spr(n, if (m == 0) SpriteKind.MOVE0 else SpriteKind.MOVE1))
            }
            pet.dying -> d.enter(0, spr(n, SpriteKind.DISEASE1)) // near death (:1336)
            !(pet.sick || pet.injured || pet.asleep) -> {
                if (!pet.lightOn) {
                    d.enter(-8, sys("lightoff")) // :1394
                } else {
                    val type = data.species(n).type
                    val script = Motion.script(type)
                    val motion = ((elapsed / Motion.DELAY_MS) % script.size).toInt()
                    val step = script[motion]
                    d.enter(step.pm - Motion.sideMoveByPoop(pet.poop), spr(n, step.kind), Motion.mirrored(type, motion))
                    poopOverlay(d, pet.poop, motion % 2 == 1)
                }
            }
            else -> {
                // Sickness/injury/sleep (:1612~1663). Sleep rests 1.5 s more each frame (:1665) → changes every 2 s
                val period = if (pet.asleep) 2000L else Motion.DELAY_MS
                val odd = (elapsed / period) % 2 == 1L
                val temp = Motion.sideMoveSickOrSleep(pet.poop)
                if (pet.asleep) {
                    if (pet.lightOn) {
                        d.enter(-temp, spr(n, if (odd) SpriteKind.SLEEP0 else SpriteKind.SLEEP1))
                        d.add(16 - temp, 0, sys(if (odd) "sleep0" else "sleep1"))
                    } else {
                        d.enter(-8, sys(if (odd) "sleeping0" else "sleeping1"))
                    }
                } else if (pet.lightOn) {
                    d.enter(-temp, spr(n, if (odd) SpriteKind.DISEASE0 else SpriteKind.DISEASE1))
                    d.add(16 - temp, 0, sys(if (pet.sick) "disease" else "kega"))
                } else {
                    d.enter(-8, sys("lightoff"))
                }
                if (pet.lightOn) poopOverlay(d, pet.poop, odd)
            }
        }
        return d
    }

    /** Original shitMotion0 (odd motion) / shitMotion1 (:2205~2258) */
    fun poopOverlay(d: Dots, poop: Int, odd: Boolean) {
        val s = sys(if (odd) "shit0" else "shit1")
        for (i in 0 until poop.coerceAtMost(8)) {
            val (x, y) = Motion.POOP_POSITIONS[i]
            d.add(x, y, s)
        }
    }

    /** Egg selection (original DigimonActivity:4087~4093): egg move1 + left/right arrows */
    fun eggSelect(egg: Int): Dots = Dots().apply {
        zone(PICK_OK) { enter(0, spr(egg, SpriteKind.MOVE1)) }
        pickArrows()
    }

    /** Digimon selection screen (original callMenu7 :3574): move0 + left/right arrows if 2 or more */
    fun pick(number: Int, many: Boolean): Dots = Dots().apply {
        zone(PICK_OK) { enter(0, spr(number, SpriteKind.MOVE0)) }
        if (many) pickArrows()
    }

    /** New (watch): the arrows are tap targets — ◀ previous, ▶ next */
    private fun Dots.pickArrows(y: Int = 4) {
        zone(PICK_NEXT) { add(16, y, sys("arrow")) }
        zone(PICK_PREV) { add(-16, y, sys("arrow"), mirror = true) }
    }

    // ── Menu screens ─────────────────────────────────────────

    /** 8 status pages (original viewStatus :1355, callMenu1 :1455~2016) */
    fun status(pet: Pet, page: Int): Dots {
        val d = Dots()
        val sp = data.species(pet.number)
        val st = Care.status(pet, sp)
        when (page) {
            0 -> {
                d.enter(-8, sys("status"))
                twoDigitsBig(d, pet.age, 1)
                twoDigitsBig(d, pet.weight, 9)
            }
            1, 2 -> {
                d.enter(-8, sys(if (page == 1) "hungry" else "strength"))
                val full = if (page == 1) st.hungerHearts else st.strengthHearts
                for (k in 0 until 4) d.add(-8 + k * 8, 9, sys(if (k < full) "heartFull" else "heartEmpty"))
            }
            3 -> {
                d.enter(-8, sys("dpStatus"))
                tensSmall(d, st.dpShown, 4, 3)
                d.add(8, 3, small(st.dpShown % 10))
                tensSmall(d, st.maxDpShown, 16, 3)
                d.add(20, 3, small(st.maxDpShown % 10))
                for (i in 0 until st.dpBar) d.add(i * 2 - 5, 12, bar)
            }
            4 -> {
                if (pet.battleWin == 999) {
                    d.enter(-8, sys("champ"))
                    d.add(-8, 9, big(1)); d.add(0, 9, big(0)); d.add(8, 9, big(0))
                } else {
                    d.enter(-8, sys("battleRatio"))
                    threeDigitsSmall(d, pet.battleWin, -4)
                    threeDigitsSmall(d, pet.battleTotal, 12)
                    val r = st.winRate
                    when {
                        r == 100 -> { d.add(-8, 9, big(1)); d.add(0, 9, big(0)); d.add(8, 9, big(0)) }
                        r > 9 -> { d.add(0, 9, big((r / 10) % 10)); d.add(8, 9, big(r % 10)) }
                        r in 0..9 -> d.add(8, 9, big(r))
                    }
                }
                d.add(-8, 0, sys("percent"))
            }
            5 -> {
                d.enter(-8, sys("etc"))
                d.add(1, 9, sys(if (sp.battle) "okay" else "no"))
                d.add(17, 9, sys(if (sp.jogress) "okay" else "no"))
                d.add(14, 0, sys(when (sp.type) { 1 -> "type1"; 2 -> "type2"; 3 -> "type3"; else -> "type4" }))
            }
            6 -> {
                d.enter(-8, sys("evo"))
                val bars = st.evolutionBar
                if (bars == null) {
                    d.add(-8, 0, sys("cantEvo"))
                } else {
                    d.add(-8, 0, sys("dpGage"))
                    for (i in 0 until bars) d.add(i * 2 - 5, 12, bar)
                }
            }
            else -> {
                d.enter(-8, sys("moneyInfo"))
                val m = pet.money
                d.add(9, 11, small(m % 10))
                if (9 < m) d.add(5, 11, small((m / 10) % 10))
                if (99 < m) d.add(1, 11, small((m / 100) % 10))
                if (999 < m) d.add(-3, 11, small((m / 1000) % 10))
                if (9999 < m) d.add(-7, 11, small((m / 10000) % 10))
            }
        }
        return d
    }

    /** Age/weight: ones digit at (11,y), tens digit at (6,y) if 10 or more. At 100+ the original doesn't draw the tens digit either */
    private fun twoDigitsBig(d: Dots, v: Int, y: Int) {
        d.add(11, y, big(((v % 10) + 10) % 10))
        if (9 < v && v < 100) d.add(6, y, big(v / 10))
    }

    /** DP: tens digit only for 10..99 (original `10 == x - x%10` … `90 ==`) */
    private fun tensSmall(d: Dots, v: Int, x: Int, y: Int) {
        if (v in 10..99) d.add(x, y, small(v / 10))
    }

    /** Wins/battles: hundreds, tens, and ones digits (original :1890~1960) */
    private fun threeDigitsSmall(d: Dots, v: Int, x: Int) {
        d.add(x, 3, small((v / 100) % 10))
        d.add(x + 4, 3, small((v / 10) % 10))
        d.add(x + 8, 3, small(v % 10))
    }

    /** Feed menu (original callMenu2 :2018): 4 arrow positions */
    fun feedMenu(cursor: Int): Dots = Dots().apply {
        clear()
        fitAll = true // the medicine icon (9 cells) was clipped by 1 in the original
        // New (user decision): raise the top row (meat, medicine) by one into the top margin row → top-row arrows also -1
        val (x, y) = listOf(-8 to -1, -8 to 8, 8 to -1, 8 to 8)[cursor]
        add(x, y, sys("arrow"))
        // Touch choices = each image's dot area (cursor order: meat, protein, medicine, bandage)
        zone(0) { add(0, -1, sys("meat")) }
        zone(1) { add(0, 8, sys("capsule1")) }
        zone(2) {
            add(16, 0, sys("diseaseMenu"))
            // New (user decision): the original bubble has no top edge (only corner dots on the top row) → draw the top edge in the top margin row to close it
            for (c in 2..6) put(-1, 16 + c)
        }
        zone(3) { add(16, 8, sys("kega")) }
    }

    /** Training menu (original callMenu3 :2743): gauge / shake / barcode */
    fun trainMenu(cursor: Int, miles: Int = 0): Dots = Dots().apply {
        when (cursor) {
            0 -> { enter(-8, sys("select")); add(-5, 9, sys("classical")); closeBannerTop() }
            1 -> { enter(-8, sys("select")); add(-8, 9, sys("pendulum")); closeBannerTop() }
            2 -> { enter(-8, sys("search")); closeBannerTop() }
            else -> { // new: mileage shop (page 4), centred dot-font text
                text("MILES", 8 - 5 * 3, 0)
                val m = "$miles".takeLast(5)
                text(m, 8 - m.length * 3, 9)
            }
        }
    }

    /**
     * New: one mileage item: name across the top, cost (miles) below between the arrows (tap the text to buy).
     * The arrows sit on the bottom line here so the name can use the full width.
     */
    fun mileItem(label: String, cost: Int): Dots = Dots().apply {
        zone(PICK_OK) {
            text(label, 8 - label.length * 3, 0)
            text("$cost", 8 - "$cost".length * 3, 9)
        }
        pickArrows(y = 8)
    }

    /**
     * New (watch): the "select" banner (also at the top of "search") is inverted and its letters reach row 0, so on a light theme the top edge looks open.
     * Light the top margin row (row -1) across the screen to close the banner.
     */
    private fun Dots.closeBannerTop() {
        for (c in -8..23) put(-1, c)
    }

    /** Gauge (original callMenu3_1 :2779~2851): power + % + value */
    fun gauge(value: Int): Dots = Dots().apply {
        enter(-7, sys("power"))
        add(-8, 0, sys("percent"))
        when (value) {
            0 -> add(12, 8, big(0))
            10 -> { add(-4, 8, big(1)); add(4, 8, big(0)); add(12, 8, big(0)) }
            else -> { add(4, 8, big(value)); add(12, 8, big(0)) }
        }
    }

    /** Two-row menu (battle BJ / clean-lights TL, original callMenu4 :3517, callMenu5 :3534) */
    fun twoLineMenu(sprite: String, cursor: Int): Dots = Dots().apply {
        enter(-8, sys(sprite))
        add(-8, if (cursor == 0) 0 else 8, sys("arrow"))
    }

    /** Lights on/off (original callMenu6 :3551) */
    fun lightMenu(cursor: Int): Dots = Dots().apply {
        clear()
        add(-8, if (cursor == 0) 0 else 8, sys("arrow"))
        add(0, 0, sys("on"))
        add(0, 8, sys("off"))
    }

    /** Digi-Memories action choice (original callMenu7_2 :3596): search / battle */
    fun memoryAction(cursor: Int): Dots = Dots().enter(-8, sys(if (cursor == 0) "search" else "battle"))

    fun full(name: String): Dots = Dots().enter(-8, sys(name))

    /**
     * New: Battle menu page 3, "WILD" with the number of waiting encounters (dot font, arrow like the other menu pages).
     * 2-line menus put the arrow on the selected line; this page has one item, so the arrow sits on the first line.
     */
    fun wildMenu(count: Int): Dots = Dots().apply {
        add(-8, 0, sys("arrow"))
        text("WILD", 0, 0)
        text("x$count", 4, 9)
    }

    /** Dot-font text at original column [x] (LCD column x+8), row [y] */
    private fun Dots.text(s: String, x: Int, y: Int) {
        s.forEachIndexed { i, ch ->
            val g = DotFont.glyph(ch)
            for (r in 0 until DotFont.H) for (c in 0 until DotFont.W) if (g[r][c] == '#') put(y + r, x + i * (DotFont.W + 1) + c)
        }
    }

    /** Barcode wait screen: the "search" image with its banner closed at the top */
    fun search(): Dots = Dots().apply { enter(-8, sys("search")); closeBannerTop() }

    // ── Animations ─────────────────────────────────────────────

    /** Status icon (disease if sick, else kega if injured) — original deny etc. (:3684) */
    private fun conditionOverlay(d: Dots, sick: Boolean, injured: Boolean) {
        if (sick) d.add(16, 0, sys("disease")) else if (injured) d.add(16, 0, sys("kega"))
    }

    /** Refusal (original deny :3674): head shake, 7 frames × 500ms */
    fun deny(n: Int, sick: Boolean, injured: Boolean): Anim = AnimBuilder().run {
        for (i in 0 until 7) {
            d.enter(0, spr(n, SpriteKind.BU), mirror = i % 2 == 1)
            conditionOverlay(d, sick, injured)
            snap(500)
        }
        build()
    }

    /** Egg hatching (original stage_0 :1236~1279): 64 frames of 40ms shaking → cracked egg 2 s */
    fun hatch(egg: Int): Anim = AnimBuilder().run {
        cue(Cue.HATCH) // original sendBroadcast(born) → sound 18
        val move1 = spr(egg, SpriteKind.MOVE1)
        repeat(8) {
            for (t in listOf(0, -1, -2, -1, 0, 1, 2, 1)) {
                d.enter(t, move1)
                snap(40)
            }
        }
        d.enter(0, spr(egg, SpriteKind.MOVE2))
        snap(2000)
        build()
    }

    /** Checkered curtain (original evolution2 :2000~2030): erase rows ≤ i and checkerboard rows 0..i */
    private fun curtain(d: Dots, i: Int) {
        d.removeRowsUpTo(i)
        for (r in 0..i) for (c in 0 until 32) if (c % 2 == (r + i + 1) % 2) d.put(r, c - 8)
    }

    /**
     * Evolution (original evolution2 :1931~2190). If lights are off, a dark screen for 5 s.
     * State has already changed (results first) — here we only draw the change from [from]'s look to [to].
     */
    fun evolution(from: Int, to: Int, lightOn: Boolean): Anim = AnimBuilder().run {
        if (!lightOn) {
            cue(Cue.EVOLUTION)
            d.enter(-8, sys("lightoff"))
            snap(5000)
            return@run build()
        }
        cue(Cue.POOP) // original sendBroadcast(shitCall) → sound 9
        cue(Cue.EVOLUTION)
        for (i in 0 until 8) {
            d.enter(i % 2, spr(from, SpriteKind.BU))
            snap(250)
        }
        d.enter(0, spr(from, SpriteKind.HAPPY))
        snap(1000)
        for (i in 0 until 16) { curtain(d, i); snap(50) }
        hold(500)
        for (i in 15 downTo -1) { d.enter(-8, sys("lightoff")); curtain(d, i); snap(50) }
        for (i in 0 until 16) { curtain(d, i); snap(50) }
        hold(500)
        cue(Cue.EVOLUTION)
        for (i in 15 downTo -1) { d.enter(0, spr(to, SpriteKind.HAPPY)); curtain(d, i); snap(50) }
        hold(1000)
        d.enter(0, spr(to, SpriteKind.MOVE1)); snap(1000)
        for (k in 0 until 4) {
            d.enter(0, spr(to, SpriteKind.HAPPY)); d.add(16, 0, sys("delight")); snap(500)
            if (k < 3) { d.enter(0, spr(to, SpriteKind.MOVE1)); snap(500) }
        }
        build()
    }

    /**
     * Pooping (original stage_1 :1679~1757). [before] = count before pooping.
     * If lights are off, a dark screen for 3 s (:1770).
     */
    fun poop(n: Int, before: Int, after: Int, lightOn: Boolean): Anim = AnimBuilder().run {
        cue(Cue.POOP)
        if (!lightOn) {
            d.enter(-8, sys("lightoff")); snap(3000)
            return@run build()
        }
        val temp = Motion.sideMoveWhilePooping(before)
        for (i in 0 until 8) {
            d.enter(i % 2 - temp, spr(n, SpriteKind.BU))
            poopOverlay(d, before, (i / 2) % 2 == 0)
            snap(250)
        }
        for (i in 0 until 3) {
            d.enter(-temp, spr(n, SpriteKind.HAPPY))
            poopOverlay(d, after, i % 2 == 0)
            snap(500)
        }
        build()
    }

    /** Happy dance: move1 / happy+delight 4 times (original in many places, e.g. :1814~1856) */
    private fun AnimBuilder.happyDance(n: Int) {
        for (k in 0 until 4) {
            d.enter(0, spr(n, SpriteKind.MOVE1)); snap(500)
            d.enter(0, spr(n, SpriteKind.HAPPY)); d.add(16, 0, sys("delight")); snap(500)
        }
    }

    /** Angry: [base]/angry + rage0/rage1 4 times (original :2470, :3057) */
    private fun AnimBuilder.angryDance(n: Int, base: SpriteKind) {
        for (k in 0 until 4) {
            d.enter(0, spr(n, base)); d.add(16, 0, sys("rage0")); snap(500)
            d.enter(0, spr(n, SpriteKind.ANGRY)); d.add(16, 0, sys("rage1")); snap(500)
        }
    }

    /** Clean: attach cleaning to the current screen and push 31 cells left (original :1789~1801); happy if there was poop (:1802) */
    fun clean(start: Dots, n: Int, hadPoop: Boolean): Anim = AnimBuilder().run {
        wipe(this, start.copy())
        if (hadPoop) {
            cue(Cue.HAPPY) // shitClean → sound 7
            happyDance(n)
        }
        build(cancelable = true)
    }

    private fun wipe(b: AnimBuilder, start: Dots) {
        val d = start
        d.add(25, 0, sys("cleaning"))
        for (j in 0 until 31) {
            d.shiftLeft()
            b.frames += Frame(d.frame(), 40, emptyList())
        }
    }

    // ── Feeding ──

    /** Eating meat (original callMenu2_2 :2069~2101). Below Rookie there's an extra meat2 step */
    fun eatMeat(n: Int, stage: Int): Anim = eat(n, stage, "meat1", "meat2", "meat3", "meat4", sick = false)

    /** Eating protein (original :2264~2329). If sick, disease0 + sickness icon */
    fun eatProtein(n: Int, stage: Int, sick: Boolean): Anim = eat(n, stage, "capsule1", "capsule2", "capsule3", null, sick)

    private fun eat(n: Int, stage: Int, f1: String, f2: String, f3: String, f4: String?, sick: Boolean): Anim =
        AnimBuilder().run {
            fun ov() { if (sick) d.add(16, 0, sys("disease")) }
            d.enter(0, spr(n, if (sick) SpriteKind.DISEASE0 else SpriteKind.MOVE0)); d.add(-8, 0, sys(f1)); ov(); snap(1000)
            d.enter(0, spr(n, SpriteKind.CRY)); d.add(-8, 8, sys(f1)); ov(); snap(500)
            if (stage < 3) {
                d.enter(0, spr(n, SpriteKind.MOVE1)); d.add(-8, 8, sys(f2)); ov(); snap(500)
                d.enter(0, spr(n, SpriteKind.CRY)); d.add(-8, 8, sys(f2)); ov(); snap(500)
            }
            d.enter(0, spr(n, SpriteKind.MOVE1)); d.add(-8, 8, sys(f3)); ov(); snap(500)
            d.enter(0, spr(n, SpriteKind.CRY)); d.add(-8, 8, sys(f3)); ov(); snap(500)
            d.enter(0, spr(n, SpriteKind.MOVE1)); if (f4 != null) d.add(-8, 8, sys(f4)); ov(); snap(500)
            build(cancelable = true, skippable = true)
        }

    /**
     * Food refusal / unneeded medicine (original :2105~2171, :2330~2410, :2499~2540, :2650~2700):
     * shakes the head left and right with the food image (if any). First frame 1 s, remaining 6 frames 500ms.
     */
    fun refuse(n: Int, food: String?, sick: Boolean, injured: Boolean, firstSickPose: Boolean): Anim = AnimBuilder().run {
        cue(Cue.REFUSE)
        d.enter(0, spr(n, if (firstSickPose && sick) SpriteKind.DISEASE0 else SpriteKind.BU))
        if (food != null) d.add(-8, 0, sys(food))
        conditionOverlay(d, sick, injured)
        snap(1000)
        for (i in 0 until 6) {
            d.enter(0, spr(n, SpriteKind.BU), mirror = i % 2 == 0)
            if (food != null) d.add(-8, 8, sys(food))
            conditionOverlay(d, sick, injured)
            snap(500)
        }
        build(cancelable = true, skippable = true)
    }

    /** Cure success (original :2433~2466) */
    fun cured(n: Int): Anim = AnimBuilder().run {
        cue(Cue.HAPPY)
        happyDance(n)
        build(cancelable = true, skippable = true)
    }

    /** Cure failure (original :2468~2498) */
    fun cureFailed(n: Int): Anim = AnimBuilder().run {
        cue(Cue.ANGRY)
        for (k in 0 until 4) {
            d.enter(0, spr(n, SpriteKind.BU)); d.add(16, 0, sys("rage0")); snap(500)
            d.enter(0, spr(n, SpriteKind.ANGRY)); d.add(16, 0, sys("rage1")); snap(500)
        }
        build(cancelable = true, skippable = true)
    }

    // ── Training ──

    /** Gauge result (original callMenu3_2 :3228~3410): hitting the rock → happy if broken (10), otherwise angry */
    fun gaugeResult(n: Int, value: Int): Anim = AnimBuilder().run {
        val full = value == 10
        cue(Cue.TRAINING) // sound 17
        for (x in listOf(8, 0)) {
            d.enter(-8, sys("rock")); d.add(16, 0, spr(n, SpriteKind.ATTACK)); d.add(x, 0, spr(n, SpriteKind.WEAPON))
            if (full) d.add(x, 8, spr(n, SpriteKind.WEAPON))
            snap(500)
        }
        // The original Activity.pause sleeps in 100ms units → pause(150) = 200ms (:3661)
        repeat(2) {
            d.enter(-8, sys("tranningEffect0")); snap(200)
            d.enter(-8, sys("tranningEffect1")); snap(200)
        }
        d.enter(-8, sys("tranningEffect0")); snap(200)
        if (full) {
            d.enter(-8, sys("rockBroken")); d.add(16, 0, spr(n, SpriteKind.ATTACK)); snap(500)
            cue(Cue.HAPPY)
            happyDance(n)
        } else {
            d.enter(-8, sys("rock")); d.add(16, 0, spr(n, SpriteKind.ATTACK)); snap(500)
            cue(Cue.ANGRY)
            angryDance(n, SpriteKind.MOVE0)
        }
        build(cancelable = true)
    }

    /** HP cells (original battle :2986): top two if 3, middle if 2, bottom always */
    private fun hpBar(d: Dots, hp: Int) {
        if (2 < hp) { d.add(22, 1, sys("hp")); d.add(22, 6, sys("hp")) } else if (1 < hp) d.add(22, 6, sys("hp"))
        d.add(22, 11, sys("hp"))
    }

    /**
     * Shake training result animation (original callMenu3_1 imsi 1, :2895~3110).
     * 5 rounds: ready 800ms → weapon 14 cells × 80ms (two shots on a hit). Result screen → angry/happy.
     */
    fun shake(n: Int, result: Training.ShakeResult, megahit: Int, megahitStyle: Int = 0): Anim = AnimBuilder().run {
        val mh = megahit.coerceAtLeast(1).toLong()
        val clicks = result.effectiveClicks
        for (i in 1..5) {
            d.enter(4, spr(n, SpriteKind.BU)); hpBar(d, 3); snap(800)
            val hit = result.megahit || (clicks != 0L && 11 > (clicks * i * mh) % 23)
            for (j in -4 downTo -17) {
                d.enter(4, spr(n, SpriteKind.ATTACK)); hpBar(d, 3)
                d.add(j, 0, spr(n, SpriteKind.WEAPON))
                if (hit) d.add(j, 8, spr(n, SpriteKind.WEAPON))
                if (j == -4) cue(Cue.ATTACK) // sound 6 (hit) / 5
                snap(80)
            }
        }
        if (result.hits == 5) {
            // The original picks one of 7 megahit images by theme (:3004~3022). Watch: [megahitStyle] (random per hit)
            d.enter(-8, sys(MEGAHIT_IMAGES[megahitStyle.mod(MEGAHIT_IMAGES.size)]))
        } else {
            d.enter(-8, sys("superhit")); d.add(8, 10, sys("multi")); d.add(-4, 8, spr(n, SpriteKind.WEAPON))
            d.add(16, 9, big(result.hits))
        }
        snap(1000)
        if (result.hits == 0) {
            cue(Cue.ANGRY)
            angryDance(n, SpriteKind.MOVE0)
        } else {
            cue(Cue.HAPPY)
            hold(500)
            happyDance(n)
        }
        build(cancelable = true)
    }

    // ── Battle ──

    /** Search failed (original searchFailed :1099): battle1/battle2 5 times → error 2 s */
    fun searchFailed(): Anim = AnimBuilder().run {
        repeat(5) {
            cue(Cue.BATTLE)
            d.enter(-8, sys("battle1")); snap(500)
            d.enter(-8, sys("battle2")); snap(500)
        }
        cue(Cue.REFUSE)
        d.enter(-8, sys("error")); snap(2000)
        build()
    }

    /**
     * Battle playback (original DigimonService.battle :2906~3230). [mine] = species of my side's image (recorded species in Digi-Memories battles),
     * [opp] = opponent species, [rounds] = BattleReport.rounds codes 1~8.
     */
    fun battle(mine: Int, opp: Int, rounds: List<Int>): Anim = AnimBuilder().run {
        repeat(5) {
            cue(Cue.BATTLE) // battleR
            d.enter(-8, sys("battle1")); snap(500)
            d.enter(-8, sys("battle2")); snap(500)
        }
        cue(Cue.BATTLE) // battleO
        repeat(2) {
            d.enter(-8, spr(opp, SpriteKind.BU), mirror = true); d.add(8, 0, spr(mine, SpriteKind.BU)); snap(500)
            d.enter(-8, spr(opp, SpriteKind.ATTACK), mirror = true); d.add(8, 0, spr(mine, SpriteKind.ATTACK)); snap(500)
        }
        d.enter(-8, sys("battleOk")); snap(1500)
        var hp = 3
        val myWeapon = spr(mine, SpriteKind.WEAPON)
        val oppWeapon = spr(opp, SpriteKind.WEAPON)
        for (code in rounds) {
            d.enter(4, spr(mine, SpriteKind.BU)); hpBar(d, hp); snap(1000)
            val myDouble = code == 2 || code == 6 || code == 7 || code == 8
            cue(Cue.ATTACK) // attack1 / attack0
            for (j in -4 downTo -17) {
                d.enter(4, spr(mine, SpriteKind.ATTACK)); hpBar(d, hp)
                d.add(j, 0, myWeapon)
                if (myDouble) d.add(j, 8, myWeapon)
                snap(90)
            }
            hold(150)
            val oppDouble = code == 4 || code == 8 || code == 5 || code == 6
            for (j in -25 until -12) {
                d.enter(4, spr(mine, SpriteKind.BU)); hpBar(d, hp)
                d.add(j, 0, oppWeapon, mirror = true)
                if (oppDouble) d.add(j, 8, oppWeapon, mirror = true)
                snap(90)
            }
            val dmg = when (code) { 3, 7 -> 1; 4, 8 -> 2; else -> 0 }
            if (dmg > 0) {
                hp -= dmg
                cue(Cue.HIT) // hit1 / hit0
                // Service.pause is also in 100ms units → pause(150) = 200ms (original DigimonService:2320)
                repeat(3) {
                    d.enter(-8, sys("battleEffect0")); snap(200)
                    d.enter(-8, sys("battleEffect1")); snap(200)
                }
                d.enter(-8, sys("battleEffect0")); snap(200)
            } else {
                d.enter(4, spr(mine, SpriteKind.BU), mirror = true); hpBar(d, hp); snap(1000)
            }
        }
        val corners = listOf(16 to 0, 16 to 8, -8 to 0, -8 to 8)
        d.enter(0, spr(mine, SpriteKind.MOVE0)); snap(1000)
        if (hp > 0) {
            cue(Cue.HAPPY)
            d.enter(0, spr(mine, SpriteKind.HAPPY)); corners.forEach { (x, y) -> d.add(x, y, sys("delight")) }; snap(1000)
            repeat(2) {
                d.enter(0, spr(mine, SpriteKind.HAPPY)); snap(500)
                cue(Cue.HAPPY)
                d.enter(0, spr(mine, SpriteKind.HAPPY)); corners.forEach { (x, y) -> d.add(x, y, sys("delight")) }; snap(500)
            }
        } else {
            cue(Cue.ANGRY)
            d.enter(0, spr(mine, SpriteKind.DISEASE1)); corners.forEach { (x, y) -> d.add(x, y, sys("kega")) }; snap(1000)
            repeat(2) {
                d.enter(0, spr(mine, SpriteKind.DISEASE1)); snap(500)
                cue(Cue.ANGRY)
                d.enter(0, spr(mine, SpriteKind.DISEASE1)); corners.forEach { (x, y) -> d.add(x, y, sys("kega")) }; snap(500)
            }
            wipe(this, d.copy())
        }
        build()
    }

    /** Jogress (original jogEvo :2852~2890): jogress1/2 5 times. Head shake if mismatch */
    fun jogress(n: Int, mismatch: Boolean): Anim = AnimBuilder().run {
        repeat(5) {
            cue(Cue.JOGRESS)
            // Original pause(401L) — Service.pause works in 100ms units, so actually 500ms
            d.enter(-8, sys("jogress1")); snap(500)
            d.enter(-8, sys("jogress2")); snap(500)
        }
        if (mismatch) {
            cue(Cue.REFUSE)
            d.enter(-8, sys("mismatch")); snap(2000)
            d.enter(0, spr(n, SpriteKind.BU)); snap(1000)
            for (i in 0 until 6) { d.enter(0, spr(n, SpriteKind.BU), mirror = i % 2 == 0); snap(500) }
        }
        build()
    }

    /** Prep 3 s → 4-second shake screen (original tranningReady / tranningCount, :2869~2880) */
    fun ready(countPhase: Boolean): Dots = full(if (countPhase) "tranningCount" else "tranningReady")
}
