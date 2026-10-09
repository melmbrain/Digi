package digi.core

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.fail

/** LcdFrame comparison: on failure, shows both screens side by side in ASCII */
internal fun assertFrame(expected: LcdFrame, actual: LcdFrame, what: String = "") {
    // Compare images only (touch choices are checked separately)
    if (expected.width != actual.width || !expected.rows.contentEquals(actual.rows)) {
        val e = expected.toAscii().lines()
        val a = actual.toAscii().lines()
        val side = e.indices.joinToString("\n") { "${e[it]}   ${a[it]}" }
        fail("Screens differ $what\nexpected${" ".repeat(27)}actual\n$side")
    }
}

/** For debugging: print the screen */
@Suppress("unused")
internal fun LcdFrame.dump(label: String = "") = println("── $label\n${toAscii()}")

/** Builds expected screens for tests (original coordinates → LCD column = original column + 8, computed by hand) */
internal object Expect {
    /** Sprite shifted right by offset (left if negative), down by dy */
    fun place(s: Sprite, offset: Int, dy: Int = 0, mirror: Boolean = false, width: Int = LcdFrame.WIDTH): LcdFrame {
        val rows = LongArray(16)
        for (r in 0 until 16) for (c in 0 until 32) {
            if (!s.isOn(r, c)) continue
            val col = (if (mirror) 15 - c else c) + offset
            val row = r + dy
            if (row in 0..15 && col in 0 until width) rows[row] = rows[row] or (1L shl col)
        }
        return LcdFrame(rows, width)
    }

    fun or(vararg f: LcdFrame) =
        LcdFrame(LongArray(16) { r -> f.fold(0L) { acc, x -> acc or x.rows[r] } }, f.maxOf { it.width })
}

class DigiviceTest {
    private val data = TestAssets.data
    private val utc = LocalClock { ((it / 3600) % 24).toInt() }

    /** Noon (UTC) — a time when Greymon (bedtime 21:00) is awake */
    private val t0 = (19_700L * 86_400L + 12 * 3_600L) * 1000L

    private val stay = EvolutionRule { _, _, _ -> EvolutionDecision.Stay }

    private fun greymon() = Pet(
        number = 56, stage = 4, weight = 40, hunger = 2, strength = 2, dp = 10, life = 1000, age = 3,
        hungerTimer = 3600, strengthTimer = 7200, power = 100,
    ).also { it.pastEvo[4] = 56 }

    private fun device(
        pet: Pet = greymon(), rule: EvolutionRule = stay, seed: Int = 1, extra: List<PetSlot> = emptyList(),
        clock: LocalClock = utc,
    ): Digivice {
        val save = SaveGame()
        save.pets += PetSlot("a", pet, t0 / 1000)
        save.pets += extra
        return Digivice(save, "a", data, clock, Rng.of(Random(seed)), rule).also { it.tick(t0) }
    }

    private fun spr(n: Int, k: SpriteKind) = data.sprite(n, k)
    private fun sys(name: String) = data.system(name)

    // ── Menus ──

    @Test
    fun aCyclesIconsAndCReturnsToIdle() {
        val d = device()
        assertTrue(d.screen.idle)
        assertNull(d.screen.icons.selected)
        for (i in 0..6) {
            d.press(Button.A, t0 + 100L * (i + 1))
            assertEquals(i, d.screen.icons.selected)
            assertFalse(d.screen.idle)
        }
        d.press(Button.A, t0 + 800)
        assertNull(d.screen.icons.selected) // original: after the 7th comes no selection
        assertTrue(d.screen.idle)

        // Enter the status screen, then C → default screen with only the icon selected → C → fully default screen
        d.press(Button.A, t0 + 900)
        d.press(Button.B, t0 + 1000)
        assertFrame(Expect.place(sys("status"), 0).let { Expect.or(it, Expect.place(sys("bigNumber3"), 19, 1), Expect.place(sys("bigNumber0"), 19, 9), Expect.place(sys("bigNumber4"), 14, 9)) }, d.screen.lcd, "status page 0 (age 3, weight 40)")
        d.press(Button.C, t0 + 1100)
        assertEquals(0, d.screen.icons.selected)
        assertFalse(d.screen.idle)
        d.press(Button.C, t0 + 1200)
        assertNull(d.screen.icons.selected)
        assertTrue(d.screen.idle)
    }

    @Test
    fun selectMenuEqualsAPressesThenB() {
        for (i in 0..7) {
            val viaButtons = device()
            var t = t0
            repeat(i + 1) { t += 100; viaButtons.press(Button.A, t) }
            t += 100
            viaButtons.press(Button.B, t)

            val viaTouch = device()
            viaTouch.selectMenu(i, t)

            assertFrame(viaButtons.screen.lcd, viaTouch.screen.lcd, "icon $i")
            assertEquals(viaButtons.screen.icons, viaTouch.screen.icons, "icon $i")
            assertEquals(viaButtons.screen.idle, viaTouch.screen.idle, "icon $i")
            assertEquals(viaButtons.slot.pet, viaTouch.slot.pet, "icon $i state change")
        }
    }

    @Test
    fun backReturnsAllTheWayToIdleSoTapOpensGrid() {
        // Touch UI: menu → one ◀ returns to the default screen (icon selection cleared too) → the next tap doesn't reopen the menu
        val d = device()
        d.selectMenu(1, t0 + 100) // feed
        assertFalse(d.screen.idle)
        d.back(t0 + 200)
        assertTrue(d.screen.idle)
        assertNull(d.screen.icons.selected)
        d.press(Button.B, t0 + 300)
        assertTrue(d.screen.idle, "B on the default screen with no selection does nothing")
    }

    @Test
    fun statusPagesCycleWithAAndB() {
        val d = device()
        d.selectMenu(0, t0 + 100)
        d.press(Button.A, t0 + 200)
        // Page 1: 2 hunger hearts
        val hungry = Expect.or(
            Expect.place(sys("hungry"), 0),
            Expect.place(sys("heartFull"), 0, 9), Expect.place(sys("heartFull"), 8, 9),
            Expect.place(sys("heartEmpty"), 16, 9), Expect.place(sys("heartEmpty"), 24, 9),
        )
        assertFrame(hungry, d.screen.lcd, "hunger")
        d.press(Button.B, t0 + 300) // B also goes to the next page
        assertFrame(
            Expect.or(
                Expect.place(sys("strength"), 0),
                Expect.place(sys("heartFull"), 0, 9), Expect.place(sys("heartFull"), 8, 9),
                Expect.place(sys("heartEmpty"), 16, 9), Expect.place(sys("heartEmpty"), 24, 9),
            ),
            d.screen.lcd, "strength",
        )
    }

    @Test
    fun tenSecondsWithoutInputReturnsToIdle() {
        val d = device()
        d.selectMenu(0, t0 + 1000)
        assertFalse(d.screen.idle)
        d.tick(t0 + 1000 + 9_900)
        assertEquals(0, d.screen.icons.selected)
        assertFalse(d.screen.idle)
        d.tick(t0 + 1000 + 10_000)
        assertTrue(d.screen.idle)
        assertNull(d.screen.icons.selected)
    }

    @Test
    fun menuTimeoutFollowsSetting() {
        // Setting: 5 s
        val d = device()
        d.save.settings.menuTimeoutSeconds = 5
        d.selectMenu(0, t0 + 1000)
        d.tick(t0 + 1000 + 4_900)
        assertFalse(d.screen.idle)
        d.tick(t0 + 1000 + 5_000)
        assertTrue(d.screen.idle)
        // Off (0): menu stays even after a long time
        val off = device()
        off.save.settings.menuTimeoutSeconds = 0
        off.selectMenu(0, t0 + 1000)
        off.tick(t0 + 1000 + 120_000)
        assertFalse(off.screen.idle)
        // Options cycle off, 5, 10, …, 30: 25 → 30 → off → 5
        val s = Settings(menuTimeoutSeconds = 25)
        s.menuTimeoutSeconds = s.nextMenuTimeout(); assertEquals(30, s.menuTimeoutSeconds)
        s.menuTimeoutSeconds = s.nextMenuTimeout(); assertEquals(0, s.menuTimeoutSeconds)
        s.menuTimeoutSeconds = s.nextMenuTimeout(); assertEquals(5, s.menuTimeoutSeconds)
        s.menuTimeoutSeconds = s.previousMenuTimeout(); assertEquals(0, s.menuTimeoutSeconds)
    }

    // ── Multiple pets ──

    @Test
    fun otherPetsAgeInBackgroundAndCanBeSwitchedTo() {
        // Original rule: the call starts when hunger decreases once more at 0
        val other = PetSlot("b", greymon().apply { hungerTimer = 5; hunger = 0 }, t0 / 1000)
        val d = device(extra = listOf(other))
        // Even with only a on screen, b's time passes → call after 5 s
        d.tick(t0 + 7_000)
        assertTrue(d.save.pets.single { it.id == "b" }.pet.alarmHungerActive)
        val badges = d.screen.slots
        assertEquals(listOf(true, false), badges.map { it.current })
        assertTrue(badges[1].calling, "b is calling")
        assertTrue(d.screen.anyCalling)
        assertTrue(Cue.ALARM in d.drainCues(), "another pet's call also vibrates")
        // Switch
        d.switchTo("b", t0 + 7_100)
        assertEquals("b", d.slotId)
        assertEquals(listOf(false, true), d.screen.slots.map { it.current })
        assertEquals(SlotState.ALIVE, d.slots()[1].state)
    }

    @Test
    fun careNeedsListAllStates() {
        val other = PetSlot(
            "b",
            greymon().apply {
                asleep = true; lightOn = true; alarmSleepActive = true
                sick = true; injured = true; hunger = 0; alarmHungerActive = true; strength = 0; poop = 3
            },
            t0 / 1000,
        )
        val d = device(extra = listOf(other))
        val needs = d.slots().single { it.id == "b" }.needs
        assertEquals(
            listOf(CareNeed.ASLEEP, CareNeed.SICK, CareNeed.INJURED, CareNeed.HUNGRY, CareNeed.WEAK, CareNeed.LIGHTS, CareNeed.POOP),
            needs.map { it.need },
        )
        assertEquals(setOf(CareNeed.HUNGRY, CareNeed.LIGHTS), needs.filter { it.urgent }.map { it.need }.toSet())
        assertTrue(d.slots().single { it.id == "a" }.needs.isEmpty(), "healthy Greymon shows nothing")
        // Awake with lights off → lit bulb (informational)
        d.save.pets.single { it.id == "a" }.pet.lightOn = false
        assertEquals(listOf(NeedBadge(CareNeed.LIGHTS_ON, false)), d.slots().single { it.id == "a" }.needs)
        assertFalse(d.needIcon(CareNeed.LIGHTS)!!.isEmpty)
        assertFalse(d.needIcon(CareNeed.LIGHTS_ON)!!.isEmpty)
        // Icons are original dot art
        assertFalse(d.needIcon(CareNeed.HUNGRY)!!.isEmpty)
        assertNull(d.needIcon(CareNeed.DYING))
        // Sickness icon: closed speech bubble (top edge cols 2..6 + original diseaseMenu one row lower)
        val bubble = d.needIcon(CareNeed.SICK)!!
        assertEquals(0b1111100L, bubble.rows[0])
        assertEquals(sys("diseaseMenu").rows[0], bubble.rows[1])
    }

    @Test
    fun sleepingPetShowsSleepThumbnail() {
        val other = PetSlot("b", greymon().apply { asleep = true; lightOn = false }, t0 / 1000)
        val d = device(extra = listOf(other))
        val b = d.slots().single { it.id == "b" }
        assertTrue(b.sleeping)
        assertFalse(d.slots().single { it.id == "a" }.sleeping)
        val expected = Expect.or(Expect.place(spr(56, SpriteKind.SLEEP0), 8), Expect.place(sys("sleep0"), 24))
        assertFrame(expected, b.thumbnail, "sleeping pose + Zz")
    }

    @Test
    fun addPetUpToThreeOpensEggSelect() {
        val d = device()
        val id2 = d.addPet(t0 + 100)
        assertEquals(id2, d.slotId)
        assertEquals(SlotState.EGG_SELECT, d.slots().single { it.id == id2 }.state)
        assertFalse(d.screen.idle, "egg selection screen")
        val id3 = d.addPet(t0 + 200)
        assertEquals(3, d.save.pets.size)
        assertNull(d.addPet(t0 + 300), "max 3 pets")
        assertEquals(3, d.save.pets.map { it.id }.toSet().size)
        assertEquals(id3, d.slotId)
    }

    @Test
    fun releasePetFreesSlotAndKeepsMemory() {
        val other = PetSlot("b", greymon().apply { power = 777 }, t0 / 1000)
        val d = device(extra = listOf(other))
        d.switchTo("b", t0 + 100)
        d.releasePet("b", t0 + 200)
        assertEquals(listOf("a"), d.save.pets.map { it.id })
        assertEquals("a", d.slotId, "releasing the viewed pet switches to the remaining pet")
        assertEquals(777L, d.save.memories[56]?.power, "Champion Greymon → Digi-Memories record")
        // Releasing the last pet → new egg selection
        d.releasePet("a", t0 + 300)
        assertEquals(1, d.save.pets.size)
        assertEquals(SlotState.EGG_SELECT, d.slots().single().state)
    }

    // ── Feeding ──

    @Test
    fun feedingMeatChangesHungerAndPlaysMeatFrames() {
        val d = device()
        val start = t0 + 1000
        d.selectMenu(1, start)
        assertFrame(
            Expect.or(
                Expect.place(sys("arrow"), 0, -1), Expect.place(sys("meat"), 8, -1), Expect.place(sys("capsule1"), 8, 8),
                Expect.place(sys("diseaseMenu"), 24, width = 34), Expect.place(sys("kega"), 24, 8, width = 34),
            ),
            d.screen.lcd, "feed menu",
        )
        val b = start + 100
        d.press(Button.B, b)
        // Results first: hunger +1, weight +1 immediately
        assertEquals(3, d.slot.pet.hunger)
        assertEquals(41, d.slot.pet.weight)
        // Original callMenu2_2 (:2069~2101): move0 + meat1(-8,0) 1 s → cry + meat1(-8,8) → (Champion, so meat2 skipped) → move1+meat3 → cry+meat3 → move1+meat4
        val n = 56
        assertFrame(Expect.or(Expect.place(spr(n, SpriteKind.MOVE0), 8), Expect.place(sys("meat1"), 0)), d.screen.lcd, "meat 1")
        d.tick(b + 999)
        assertFrame(Expect.or(Expect.place(spr(n, SpriteKind.MOVE0), 8), Expect.place(sys("meat1"), 0)), d.screen.lcd, "meat 1 end")
        d.tick(b + 1000)
        assertFrame(Expect.or(Expect.place(spr(n, SpriteKind.CRY), 8), Expect.place(sys("meat1"), 0, 8)), d.screen.lcd, "meat 2")
        d.tick(b + 1500)
        assertFrame(Expect.or(Expect.place(spr(n, SpriteKind.MOVE1), 8), Expect.place(sys("meat3"), 0, 8)), d.screen.lcd, "meat 3")
        d.tick(b + 2000)
        assertFrame(Expect.or(Expect.place(spr(n, SpriteKind.CRY), 8), Expect.place(sys("meat3"), 0, 8)), d.screen.lcd, "meat 4")
        d.tick(b + 2500)
        assertFrame(Expect.or(Expect.place(spr(n, SpriteKind.MOVE1), 8), Expect.place(sys("meat4"), 0, 8)), d.screen.lcd, "meat 5")
        // When done, back to the feed menu (original callMenu2)
        d.tick(b + 3000)
        assertFrame(
            Expect.or(
                Expect.place(sys("arrow"), 0, -1), Expect.place(sys("meat"), 8, -1), Expect.place(sys("capsule1"), 8, 8),
                Expect.place(sys("diseaseMenu"), 24, width = 34), Expect.place(sys("kega"), 24, 8, width = 34),
            ),
            d.screen.lcd, "back to feed menu",
        )
    }

    @Test
    fun feedMenuShowsAllItemsAndTouchZonesFollowPictureShape() {
        val d = device()
        d.selectMenu(1, t0 + 1000)
        val f = d.screen.lcd
        assertEquals(34, f.width, "medicine icon's 9 cells not clipped + 1 cell margin at the right edge")
        // Every dot of the meat image is choice 0; blank cells outside the image (even within the same rectangle) are not a choice
        val meat = sys("meat")
        for (r in 0..7) for (c in 0..7) {
            if (meat.isOn(r, c)) assertEquals(0, f.zoneAt(r - 1, c + 8)?.choice, "meat dot ($r,$c) — raised one row")
        }
        assertFalse(meat.isOn(0, 0))
        assertNull(f.zoneAt(-1, 8), "blank cell at the meat image's top left is not a choice area")
        // The meat's top row is drawn in the top margin row
        assertTrue((0..7).any { c -> meat.isOn(0, c) && f.isOn(-1, c + 8) })
        assertEquals(listOf(0, 1, 2, 3), f.zones.map { it.choice })
        // Medicine bubble: touching the screen's top row with no top edge, its inside (blank cells) is still a choice area
        val pill = sys("diseaseMenu")
        val inside = (1..6).flatMap { r -> (1..7).map { r to it } }.first { (r, c) -> !pill.isOn(r, c) && pill.isOn(r, 0) }
        assertEquals(2, f.zoneAt(inside.first, inside.second + 24)?.choice, "inside of bubble $inside")
        // The bubble's top edge is drawn in the top margin row (row -1) to close it (the original has no top edge). The top edge is also a choice area
        for (c in 2..6) {
            assertTrue(f.isOn(-1, 24 + c), "top edge ($c)")
            assertEquals(2, f.zoneAt(-1, 24 + c)?.choice)
        }
        assertFalse(f.isOn(-1, 24 + 1))
        assertEquals(0L, f.below)
        // Tapping the meat = cursor move + confirm → eats
        d.choose(0, t0 + 1100)
        assertEquals(3, d.slot.pet.hunger, "meat chosen → hunger +1")
    }

    @Test
    fun fullPetRefusesMeatWithHeadShake() {
        val d = device(greymon().apply { hunger = 24 })
        d.selectMenu(1, t0 + 100)
        d.press(Button.B, t0 + 200)
        assertEquals(24, d.slot.pet.hunger)
        assertTrue(Cue.REFUSE in d.drainCues())
        assertFrame(Expect.or(Expect.place(spr(56, SpriteKind.BU), 8), Expect.place(sys("meat1"), 0)), d.screen.lcd, "refuse 1")
        d.tick(t0 + 1200)
        assertFrame(Expect.or(Expect.place(spr(56, SpriteKind.BU), 8, mirror = true), Expect.place(sys("meat1"), 0, 8)), d.screen.lcd, "refuse 2 (mirrored)")
    }

    @Test
    fun cCancelsFeedingAnimationButResultStays() {
        val d = device()
        d.selectMenu(1, t0 + 100)
        d.press(Button.B, t0 + 200)
        d.press(Button.C, t0 + 300)
        assertEquals(3, d.slot.pet.hunger)
        assertEquals(1, d.screen.icons.selected)
    }

    // ── Default screen motion ──

    @Test
    fun idleMotionScriptMatchesOriginalForVaccineType() {
        // Greymon M_Type 1 → original stage_1 :1400~ script: 0:(0,move0) 1:(-2,move1) 2:(-4,move0) 3:(-2,move0 mirrored) 10:(-8,cry)
        val d = device()
        val n = 56
        fun at(motion: Int): LcdFrame { d.tick(t0 + motion * 500L); return d.screen.lcd }
        assertFrame(Expect.place(spr(n, SpriteKind.MOVE0), 8), at(0), "motion 0")
        assertFrame(Expect.place(spr(n, SpriteKind.MOVE1), 6), at(1), "motion 1")
        assertFrame(Expect.place(spr(n, SpriteKind.MOVE0), 4), at(2), "motion 2")
        assertFrame(Expect.place(spr(n, SpriteKind.MOVE0), 6, mirror = true), at(3), "motion 3 (facing right)")
        assertFrame(Expect.place(spr(n, SpriteKind.CRY), 0), at(10), "motion 10")
        assertFrame(Expect.place(spr(n, SpriteKind.CRY), 16, mirror = true), at(26), "motion 26")
        // Back to the start after 33 steps (0..32)
        assertFrame(Expect.place(spr(n, SpriteKind.MOVE0), 8), at(33), "one loop")
    }

    @Test
    fun idleMotionScriptForDataTypeAndPoopShift() {
        // Species 8: M_Type 2 → 48-step script. 1:(0,happy) 7:(2,cry mirrored) 47:(0,move0 mirrored)
        val pet = Pet(number = 8, stage = 4, weight = 20, hunger = 2, strength = 2, dp = 5, life = 100,
            hungerTimer = 99999, strengthTimer = 99999).also { it.pastEvo[4] = 8 }
        val d = device(pet)
        fun at(motion: Int): LcdFrame { d.tick(t0 + motion * 500L); return d.screen.lcd }
        assertFrame(Expect.place(spr(8, SpriteKind.HAPPY), 8), at(1), "motion 1")
        assertFrame(Expect.place(spr(8, SpriteKind.CRY), 10, mirror = true), at(7), "motion 7")
        assertFrame(Expect.place(spr(8, SpriteKind.MOVE0), 8, mirror = true), at(47), "motion 47")
        assertFrame(Expect.place(spr(8, SpriteKind.MOVE0), 8), at(48), "one loop (48 steps)")
    }

    @Test
    fun poopPushesPetLeftAndDrawsPoop() {
        // 1 poop: getSideMoveByShit = 8 → motion 0 is pm -8, even motions have shit1 at (16,8)
        val d = device(greymon().apply { poop = 1 })
        assertFrame(Expect.or(Expect.place(spr(56, SpriteKind.MOVE0), 0), Expect.place(sys("shit1"), 24, 8)), d.screen.lcd, "motion 0 + poop")
        d.tick(t0 + 500)
        assertFrame(Expect.or(Expect.place(spr(56, SpriteKind.MOVE1), -2), Expect.place(sys("shit0"), 24, 8)), d.screen.lcd, "motion 1 + poop")
    }

    @Test
    fun lightsOffScreen() {
        val d = device()
        d.selectMenu(4, t0 + 100) // clean/lights
        assertFrame(Expect.or(Expect.place(sys("TL"), 0), Expect.place(sys("arrow"), 0)), d.screen.lcd, "clean menu")
        d.press(Button.A, t0 + 200)
        d.press(Button.B, t0 + 300) // lights menu
        assertFrame(Expect.or(Expect.place(sys("arrow"), 0), Expect.place(sys("on"), 8), Expect.place(sys("off"), 8, 8)), d.screen.lcd, "lights menu")
        d.press(Button.A, t0 + 400)
        d.press(Button.B, t0 + 500) // off
        assertFalse(d.slot.pet.lightOn)
        d.tick(t0 + 1000)
        assertTrue(d.slot.pet.let { !it.lightOn })
        assertTrue(d.screen.lcd.rows.all { it == 0xFFFFFFFFL }, "lights-off screen is all black (original lightoff)")
        // Top/bottom margin rows are lit too, so no border appears
        assertEquals(0xFFFFFFFFL, d.screen.lcd.above)
        assertEquals(0xFFFFFFFFL, d.screen.lcd.below)
        // With lights off the feed menu doesn't open (original runMenu case 2)
        d.press(Button.C, t0 + 1100)
        d.selectMenu(1, t0 + 1200)
        assertTrue(d.screen.lcd.rows.all { it == 0xFFFFFFFFL })
    }

    @Test
    fun sleepingWithLightOnShowsZzz() {
        // Fixed at 10 PM (after bedtime 21:00, so keeps sleeping)
        val d = device(greymon().apply { asleep = true }, clock = LocalClock { 22 })
        // Sleep + lights on: sleep0/sleep1 every 2 s (original :1631, extra 1.5 s wait)
        val f0 = d.screen.lcd
        assertFrame(Expect.or(Expect.place(spr(56, SpriteKind.SLEEP1), 8), Expect.place(sys("sleep1"), 24)), f0, "sleep 0")
        d.tick(t0 + 1900)
        assertFrame(f0, d.screen.lcd, "unchanged for 2 s")
        d.tick(t0 + 2000)
        assertFrame(Expect.or(Expect.place(spr(56, SpriteKind.SLEEP0), 8), Expect.place(sys("sleep0"), 24)), d.screen.lcd, "sleep 1")
    }

    @Test
    fun cleaningWipesAndResetsPoop() {
        val d = device(greymon().apply { poop = 2 })
        d.selectMenu(4, t0 + 100)
        d.press(Button.B, t0 + 200)
        assertEquals(0, d.slot.pet.poop)
        // After 31 cells × 40ms, happy dance (move1 at pm 0)
        d.tick(t0 + 200 + 31 * 40)
        assertFrame(Expect.place(spr(56, SpriteKind.MOVE1), 8), d.screen.lcd, "happy after cleaning")
        assertTrue(Cue.HAPPY in d.drainCues())
    }

    // ── Death ──

    @Test
    fun deathScreenWobblesEverySixSeconds() {
        val d = device(greymon().apply { stage = Pet.STAGE_DEAD })
        assertFrame(Expect.place(sys("death"), 8), d.screen.lcd, "grave")
        assertFalse(d.screen.idle)
        d.tick(t0 + 5_000)
        assertFrame(Expect.place(sys("death"), 9), d.screen.lcd, "grave wobble (motion 125)")
        d.tick(t0 + 5_500)
        assertFrame(Expect.place(sys("death"), 8), d.screen.lcd, "grave")
        // B = toggle status screen
        d.press(Button.B, t0 + 6_000)
        assertNotEquals(Expect.place(sys("death"), 8), d.screen.lcd)
        d.press(Button.B, t0 + 6_100)
        assertFrame(Expect.place(sys("death"), 8), d.screen.lcd, "grave again")
    }

    @Test
    fun dyingShowsDisease1AndRapidTapsRevive() {
        val d = device(greymon().apply { dying = true; dyingSeconds = 30; deathCount = 15 })
        assertFrame(Expect.place(spr(56, SpriteKind.DISEASE1), 8), d.screen.lcd, "near death")
        assertTrue(Cue.DYING in d.drainCues())
        // Like the original sensor, only taps ≥100ms apart count → 99 taps at 0.1 s intervals
        repeat(99) { d.reviveTap(t0 + 100 + it * 100L) }
        d.reviveTap(t0 + 100 + 98 * 100L + 50) // taps within 100ms are ignored
        assertTrue(d.slot.pet.dying)
        d.reviveTap(t0 + 100 + 99 * 100L)
        assertFalse(d.slot.pet.dying, "revived by the 100th tap (original M_click > 99)")
        assertFalse(d.slot.pet.isDead)
    }

    @Test
    fun dyingWithoutTapsDiesAfterWindow() {
        val d = device(greymon().apply { dying = true; dyingSeconds = 30; deathCount = 15 })
        for (s in 1..31) d.tick(t0 + s * 1000L)
        assertTrue(d.slot.pet.isDead)
        assertTrue(Cue.DEATH in d.drainCues())
        assertFrame(Expect.place(sys("death"), 8), d.screen.lcd, "grave")
    }

    // ── Egg ──

    @Test
    fun eggSelectionFlow() {
        val save = SaveGame()
        save.pets += PetSlot("a", Pet(), t0 / 1000) // new slot: egg 24, life 0
        val d = Digivice(save, "a", data, utc, Rng.of(Random(1)), stay)
        d.tick(t0)
        fun eggScreen(egg: Int) = Expect.or(
            Expect.place(spr(egg, SpriteKind.MOVE1), 8),
            Expect.place(sys("arrow"), 24, 4),
            Expect.place(sys("arrow"), -8, 4, mirror = true), // original addArray(-16,4) mirrored: column = 15 - c - 16 + 8
        )
        assertFrame(eggScreen(24), d.screen.lcd, "egg 24")
        assertFalse(d.screen.idle)
        d.press(Button.A, t0 + 100)
        assertFrame(eggScreen(25), d.screen.lcd, "egg 25")
        d.press(Button.A, t0 + 200)
        d.press(Button.A, t0 + 300)
        d.press(Button.A, t0 + 400)
        assertFrame(eggScreen(24), d.screen.lcd, "one loop (4 basic eggs)")
        d.press(Button.A, t0 + 500)
        d.press(Button.B, t0 + 600)
        val pet = d.slot.pet
        assertEquals(25, pet.number)
        assertEquals(1L, pet.life)
        assertTrue(pet.isEgg)
        // Egg wobble: move0 / move1 alternating every 500ms
        assertFrame(Expect.place(spr(25, SpriteKind.MOVE0), 8), d.screen.lcd, "egg move0")
        d.tick(t0 + 1100)
        assertFrame(Expect.place(spr(25, SpriteKind.MOVE1), 8), d.screen.lcd, "egg move1")
        // After 60 s it hatches → hatching animation (64 frames of 40ms shaking + cracked egg 2 s)
        val hatchAt = t0 + 600 + 61_000
        d.tick(hatchAt)
        assertEquals(1, pet.stage)
        assertTrue(Cue.HATCH in d.drainCues())
        assertFrame(Expect.place(spr(25, SpriteKind.MOVE1), 8), d.screen.lcd, "hatching animation first frame")
        d.tick(hatchAt + 64 * 40)
        assertFrame(Expect.place(spr(25, SpriteKind.MOVE2), 8), d.screen.lcd, "cracked egg")
        d.tick(hatchAt + 64 * 40 + 2000)
        assertTrue(d.screen.idle)
        assertFrame(Expect.place(spr(110, SpriteKind.MOVE0), 8), d.screen.lcd, "hatched In-Training motion 0")
    }

    @Test
    fun deadPetCanChooseNewEgg() {
        val d = device(greymon().apply { stage = Pet.STAGE_DEAD })
        d.press(Button.A, t0 + 100)
        d.press(Button.A, t0 + 200)
        d.press(Button.B, t0 + 300)
        assertEquals(25, d.slot.pet.number)
        assertTrue(d.slot.pet.isEgg)
        assertEquals(1L, d.slot.pet.life)
    }

    // ── Evolution ──

    @Test
    fun evolutionPlaysAfterStateChanged() {
        val pet = greymon().apply { life = 223_200 }
        val rule = EvolutionRule { _, _, _ -> EvolutionDecision.Evolve(214) }
        val d = device(pet, rule)
        d.tick(t0 + 5000)
        assertEquals(214, d.slot.pet.number, "results first")
        val cues = d.drainCues()
        assertTrue(Cue.EVOLUTION in cues)
        assertFalse(d.screen.idle)
        // First evolution frame: previous form's bu wobbling at pm 0/1
        assertFrame(Expect.place(spr(56, SpriteKind.BU), 8), d.screen.lcd, "evolution wobble")
        // Final scene: new form happy + delight
        var t = t0 + 5000
        while (!d.screen.idle && t < t0 + 30_000) { t += 100; d.tick(t) }
        assertTrue(d.screen.idle, "default screen after the evolution animation ends")
    }

    // ── Training ──

    @Test
    fun gaugeTrainingStopAtTen() {
        val d = device()
        d.selectMenu(2, t0 + 100)
        d.press(Button.B, t0 + 200) // start gauge
        assertFrame(Expect.or(Expect.place(sys("power"), 1), Expect.place(sys("percent"), 0), Expect.place(sys("bigNumber0"), 20, 8)), d.screen.lcd, "gauge 0")
        // The original pause is in 100ms units → 200ms per value. 10 is 2000ms~2300ms
        d.tick(t0 + 200 + 2_050)
        assertFrame(
            Expect.or(
                Expect.place(sys("power"), 1), Expect.place(sys("percent"), 0),
                Expect.place(sys("bigNumber1"), 4, 8), Expect.place(sys("bigNumber0"), 12, 8), Expect.place(sys("bigNumber0"), 20, 8),
            ),
            d.screen.lcd, "gauge 10",
        )
        d.press(Button.B, t0 + 200 + 2_100)
        val p = d.slot.pet
        assertEquals(1, p.trainingCount)
        assertEquals(9, p.dp)
        assertEquals(3, p.strength)
        assertEquals(101, p.power)
    }

    @Test
    fun shakeTrainingCountsTapsOnlyInFourSecondWindow() {
        val d = device()
        d.selectMenu(2, t0 + 100)
        d.press(Button.A, t0 + 200)
        d.press(Button.B, t0 + 300) // shake training: 3 s prep
        assertFrame(Expect.place(sys("tranningReady"), 0), d.screen.lcd, "prep")
        assertNull(d.screen.prompt, "not a tap window during the 3 s prep")
        d.shake(t0 + 1_000) // taps during prep don't count (original tranning = false)
        d.tick(t0 + 300 + 3_000)
        assertFrame(Expect.place(sys("tranningCount"), 0), d.screen.lcd, "shake")
        assertEquals(Prompt.TAP, d.screen.prompt)
        // Consecutive taps within 100ms count once (original senGap)
        d.shake(t0 + 3_500); d.shake(t0 + 3_550)
        // Greymon megahit 4: 4 total → mega hit
        d.shake(t0 + 3_700); d.shake(t0 + 3_900); d.shake(t0 + 4_100)
        assertTrue(d.drainCues().count { it == Cue.SHAKE } == 4)
        // For the left/right screen display: counted taps and time remaining
        assertEquals(4, d.screen.tap?.count)
        assertEquals(300L + 7_000 - 4_100, d.screen.tap?.remainingMs)
        d.tick(t0 + 300 + 7_000)
        d.shake(t0 + 300 + 7_100) // taps after the window ends don't count
        val p = d.slot.pet
        assertEquals(1, p.trainingCount)
        assertEquals(104, p.power, "mega hit: training points +4")
        assertFalse(d.screen.idle)
    }

    @Test
    fun speedHackRunsTimeFastWhileHeld() {
        val d = device(greymon().apply { hungerTimer = 1_000_000; strengthTimer = 1_000_000 })
        d.holdSpeedHack(true, t0 + 100)
        d.tick(t0 + 5_000)
        d.holdSpeedHack(false, t0 + 5_000)
        assertEquals(0L, d.slot.clockOffsetSeconds, "hack not unlocked: holding C does nothing")

        d.save.settings.speedHack = true
        d.holdSpeedHack(true, t0 + 10_000)
        assertTrue(d.fastForwarding)
        d.tick(t0 + 11_000)
        assertEquals(Digivice.SPEED_HACK_RATE, d.slot.clockOffsetSeconds, "held 1 s: 300× time has passed")
        d.tick(t0 + 13_000)
        assertEquals(3 * Digivice.SPEED_HACK_RATE, d.slot.clockOffsetSeconds, "keeps flying while held")
        d.holdSpeedHack(false, t0 + 13_000)
        assertFalse(d.fastForwarding)
        d.tick(t0 + 20_000)
        assertEquals(3 * Digivice.SPEED_HACK_RATE, d.slot.clockOffsetSeconds, "released: stops at once")

        // A call stops it right there: hunger runs out ~100 game seconds in
        d.slot.pet.hunger = 0
        d.slot.pet.hungerTimer = 100
        val before = d.slot.clockOffsetSeconds
        d.holdSpeedHack(true, t0 + 20_000)
        d.tick(t0 + 21_000)
        val ran = d.slot.clockOffsetSeconds - before
        assertTrue(ran in 90L..110L, "stopped at the call, not after 300 s: $ran")
        assertFalse(d.fastForwarding)
        assertTrue(d.slot.pet.alarmHungerActive)
        assertTrue(Cue.ALARM in d.drainCues(), "the call plays live")
        d.holdSpeedHack(false, t0 + 21_500)
        d.holdSpeedHack(true, t0 + 22_000)
        d.tick(t0 + 25_000)
        assertEquals(before + ran, d.slot.clockOffsetSeconds, "refused while a call is active")
        assertEquals(d.slot.gameEpoch(t0 + 25_000), d.slot.simulatedUntilEpoch, "the pet stays ahead of real time")
    }

    @Test
    fun pedometerEncountersCollectInAList() {
        val d = device(greymon().apply { hungerTimer = 1_000_000; strengthTimer = 1_000_000 })
        d.addSteps(Digivice.ENCOUNTER_STEPS_MIN - 1L, t0 + 100)
        d.tick(t0 + 100)
        assertTrue(d.save.encounters.isEmpty(), "not enough steps yet")
        d.addSteps(3L * Digivice.ENCOUNTER_STEPS_MAX, t0 + 200)
        d.tick(t0 + 200)
        assertTrue(d.save.encounters.size >= 3, "one per distance walked: ${d.save.encounters}")
        assertTrue(d.save.encounters.all { data.species(it).stage == 4 }, "same stage as the pet (Champion)")
        assertEquals(d.save.encounters.size, d.screen.encounters, "home screen badge")
        assertTrue(d.screen.idle, "collected: nothing pops up")
        d.addSteps(100L * Digivice.ENCOUNTER_STEPS_MAX, t0 + 300)
        assertEquals(SaveGame.MAX_ENCOUNTERS, d.save.encounters.size, "capped")
    }

    private fun openWild(d: Digivice, at: Long) {
        d.selectMenu(3, at)
        d.press(Button.A, at + 100)
        d.press(Button.A, at + 200) // 3rd page: WILD
        d.press(Button.B, at + 300)
    }

    @Test
    fun wildListShowsTheOpponentsAndYouPickOne() {
        val d = device(greymon().apply { hungerTimer = 1_000_000; strengthTimer = 1_000_000; dp = 40 })
        d.save.encounters += listOf(7, 8, 6)
        openWild(d, t0 + 100)
        assertEquals("WILD 1/3", d.screen.title)
        fun withArrows(n: Int) = Expect.or(
            Expect.place(spr(n, SpriteKind.MOVE0), 8),
            Expect.place(sys("arrow"), 24, 4),
            Expect.place(sys("arrow"), -8, 4, mirror = true),
        )
        assertFrame(withArrows(7), d.screen.lcd, "first opponent")
        d.choose(Scenes.PICK_NEXT, t0 + 600)
        assertEquals("WILD 2/3", d.screen.title)
        assertFrame(withArrows(8), d.screen.lcd, "next opponent")
        d.choose(Scenes.PICK_OK, t0 + 700) // fight Meramon
        assertEquals(listOf(7, 6), d.save.encounters, "picked one leaves the list")
        assertNull(d.screen.title)
        d.tick(t0 + 700 + 7_000)
        assertEquals(1, d.slot.pet.battleTotal)
        assertTrue(8 in d.save.seen)
        // Battle animation over → back to the list
        var t = t0 + 700 + 7_000
        while (d.screen.title == null && t < t0 + 60_000) { t += 250; d.tick(t) }
        assertEquals("WILD 1/2", d.screen.title)
    }

    @Test
    fun wildListBackAndEmpty() {
        val d = device(greymon().apply { hungerTimer = 1_000_000; strengthTimer = 1_000_000; dp = 40 })
        openWild(d, t0 + 100)
        d.tick(t0 + 10_000)
        assertNull(d.screen.title, "nothing collected: refused")
        assertEquals(0, d.slot.pet.battleTotal)
        d.save.encounters += 7
        openWild(d, t0 + 20_000)
        assertEquals("WILD 1/1", d.screen.title)
        d.back(t0 + 20_500)
        assertTrue(d.screen.idle)
        assertEquals(listOf(7), d.save.encounters, "backing out keeps them")
    }

    @Test
    fun nextAlertIsTheNextCallAndLinesSayWhatsNeeded() {
        // Hunger runs out in 100 s → the call starts then
        val d = device(greymon().apply { hunger = 0; hungerTimer = 100; strengthTimer = 1_000_000 })
        val at = assertNotNull(d.nextAlertAtMillis(t0 + 1_000))
        assertTrue(at in t0 + 90_000..t0 + 110_000, "around 100 s from the start: ${at - t0}")
        assertTrue(d.alertLines().isEmpty(), "nothing yet")
        d.tick(at + 1_000)
        assertEquals(listOf("${data.species(56).name}: hungry"), d.alertLines())
    }

    @Test
    fun nextAlertFollowsAPetsClockOffset() {
        val d = device(greymon().apply { hunger = 0; hungerTimer = 100; strengthTimer = 1_000_000 })
        d.slot.clockOffsetSeconds = 3_600
        d.slot.simulatedUntilEpoch += 3_600
        val at = assertNotNull(d.nextAlertAtMillis(t0 + 1_000))
        assertTrue(at in t0 + 90_000..t0 + 110_000, "still ~100 real seconds away: ${at - t0}")
    }

    @Test
    fun stepsBecomeMiles() {
        val d = device(greymon())
        d.addSteps(25, t0 + 100)
        assertEquals(2, d.save.miles, "10 steps = 1 mile")
        d.addSteps(5, t0 + 200)
        assertEquals(3, d.save.miles, "the leftover 5 steps carry over")
        d.addSteps(1_000_000, t0 + 300)
        assertEquals(SaveGame.MAX_MILES, d.save.miles, "capped")
    }

    private fun openMiles(d: Digivice, at: Long) {
        d.selectMenu(2, at)
        repeat(3) { d.press(Button.A, at + 100 + it * 100L) } // 4th page: MILES
        d.press(Button.B, at + 500)
    }

    @Test
    fun milesBuyDpWildAndEvolution() {
        val p = greymon().apply { hungerTimer = 1_000_000; strengthTimer = 1_000_000; dp = 0; life = 1000 }
        val d = device(p)
        d.save.miles = 500
        openMiles(d, t0 + 100) // no DP still opens the training menu
        assertEquals("MILES 500", d.screen.title)
        // Items in order: TRAIN, WILD, DP+2, EVO
        d.choose(Scenes.PICK_NEXT, t0 + 1_000)
        d.choose(Scenes.PICK_NEXT, t0 + 1_100) // DP+2
        d.choose(Scenes.PICK_OK, t0 + 1_200)
        assertEquals(2, d.slot.pet.dp)
        assertEquals(480, d.save.miles)
        d.choose(Scenes.PICK_PREV, t0 + 1_300) // WILD
        d.choose(Scenes.PICK_OK, t0 + 1_400)
        assertEquals(1, d.save.encounters.size)
        assertEquals(430, d.save.miles)
        d.choose(Scenes.PICK_NEXT, t0 + 1_500)
        d.choose(Scenes.PICK_NEXT, t0 + 1_600) // EVO
        val before = d.slot.pet.life
        d.choose(Scenes.PICK_OK, t0 + 1_700)
        assertEquals(before + Digivice.MILE_EVO_SECONDS, d.slot.pet.life)
        assertEquals(330, d.save.miles)
        assertEquals("MILES 330", d.screen.title)
    }

    @Test
    fun milesTrainAndNotEnoughMiles() {
        val d = device(greymon().apply { hungerTimer = 1_000_000; strengthTimer = 1_000_000; dp = 10 })
        d.save.miles = 40
        openMiles(d, t0 + 100)
        d.choose(Scenes.PICK_OK, t0 + 1_000) // TRAIN
        assertEquals(1, d.slot.pet.trainingCount)
        assertEquals(9, d.slot.pet.dp, "a training costs 1 DP")
        assertEquals(10, d.save.miles)
        assertFalse(d.screen.idle, "training animation, then back to the shop")
        var t = t0 + 1_000
        while (d.screen.title == null && t < t0 + 60_000) { t += 250; d.tick(t) }
        assertEquals("MILES 10", d.screen.title)
        d.drainCues()
        d.choose(Scenes.PICK_OK, t + 100) // 10 < 30
        assertTrue(Cue.REFUSE in d.drainCues())
        assertEquals(10, d.save.miles)
    }

    @Test
    fun milesEvolutionNeverOvershoots() {
        val sp = data.species(56)
        val d = device(greymon().apply { hungerTimer = 1_000_000; strengthTimer = 1_000_000; life = sp.life - 10L })
        d.save.miles = 300
        openMiles(d, t0 + 100)
        d.choose(Scenes.PICK_PREV, t0 + 1_000) // EVO (wraps)
        d.choose(Scenes.PICK_OK, t0 + 1_100)
        assertEquals(sp.life + 1L, d.slot.pet.life, "just past the evolution time")
        d.drainCues()
        d.choose(Scenes.PICK_OK, t0 + 1_200)
        assertEquals(200, d.save.miles, "nothing left to shorten: refused")
    }

    @Test
    fun encounterOpponentIsSameStageAndBattleCapable() {
        val rng = Rng.of(Random(3))
        repeat(50) {
            val n = assertNotNull(Battle.encounterOpponent(data, 4, rng))
            assertEquals(4, data.species(n).stage)
            assertTrue(data.species(n).battle)
        }
    }

    @Test
    fun selectAndSearchBannersAreClosedOnTop() {
        val d = device()
        d.selectMenu(2, t0 + 100)
        val full = (1L shl LcdFrame.WIDTH) - 1
        for (k in 0 until 3) {
            assertEquals(full, d.screen.lcd.above, "training menu page $k: top margin row lit")
            d.press(Button.A, t0 + 200 + k * 100L)
        }
    }

    @Test
    fun megahitImageIsRandomEachTime() {
        val shown = (1..10).map { run ->
            val d = device()
            d.selectMenu(2, t0 + 100)
            d.press(Button.A, t0 + 200)
            d.press(Button.B, t0 + 300)
            for (k in 0 until 4) d.shake(t0 + 3_500 + k * 200L) // Greymon megahit 4 → mega hit
            d.tick(t0 + 300 + 7_000)
            d.tick(t0 + 300 + 7_000 + 9_600 + 100) // 5 rounds × (800 + 14 × 80) ms, then the result screen
            val name = Scenes.MEGAHIT_IMAGES.firstOrNull { Expect.place(sys(it), 0).rows.contentEquals(d.screen.lcd.rows) }
            assertNotNull(name, "run $run: megahit image on screen\n${d.screen.lcd.toAscii()}")
        }
        println("megahit images over 10 mega hits: $shown")
        assertTrue(shown.toSet().size > 1, "not always the same image: $shown")
    }

    // ── Battle ──

    private fun battleCode(): String {
        // A code whose last 5 digits % 752 is a battle-capable species
        for (k in 0 until 752) {
            val code = "49000" + (10_000 + k).toString().padStart(5, '0')
            val idx = Barcode.opponentIndex(code)
            val s = data.species(idx)
            if (s.battle && idx !in Barcode.EXCLUDED) return code
        }
        error("no code found")
    }

    @Test
    fun barcodeBattleReplayEndsWithResultFrame() {
        for (seed in 1..6) {
            val d = device(seed = seed)
            d.selectMenu(2, t0 + 100)
            d.press(Button.A, t0 + 200)
            d.press(Button.A, t0 + 300)
            d.press(Button.B, t0 + 400) // barcode battle: input request after 7 s of prep/shaking
            d.tick(t0 + 400 + 7_000)
            assertEquals(Prompt.BARCODE, d.screen.prompt)
            val before = d.slot.pet.battleTotal
            val wins = d.slot.pet.battleWin
            d.submitBarcode(battleCode(), t0 + 8_000)
            assertNull(d.screen.prompt)
            val p = d.slot.pet
            assertEquals(before + 1, p.battleTotal, "result recorded first")
            val won = p.battleWin == wins + 1
            // Advance to the end of the animation and check the final result scene
            var t = t0 + 8_000
            var last = d.screen.lcd
            var resultSeen = false
            val corners = listOf(24 to 0, 24 to 8, 0 to 0, 0 to 8)
            val winFrame = Expect.or(Expect.place(spr(56, SpriteKind.HAPPY), 8), *corners.map { (x, y) -> Expect.place(sys("delight"), x, y) }.toTypedArray())
            val loseFrame = Expect.or(Expect.place(spr(56, SpriteKind.DISEASE1), 8), *corners.map { (x, y) -> Expect.place(sys("kega"), x, y) }.toTypedArray())
            while (!d.screen.idle && t < t0 + 120_000) {
                t += 50
                d.tick(t)
                if (d.screen.lcd == (if (won) winFrame else loseFrame)) resultSeen = true
                if (!d.screen.idle) last = d.screen.lcd
            }
            assertTrue(resultSeen, "seed $seed: ${if (won) "win" else "loss"} scene should appear")
            if (won) assertFrame(winFrame, last, "win final scene")
            assertTrue(d.screen.idle)
        }
    }

    @Test
    fun battleSceneEndsWithWinOrLoseFrame() {
        val scenes = Scenes(data)
        val win = scenes.battle(56, 214, listOf(1, 5, 2))
        val corners = listOf(24 to 0, 24 to 8, 0 to 0, 0 to 8)
        assertFrame(
            Expect.or(Expect.place(spr(56, SpriteKind.HAPPY), 8), *corners.map { (x, y) -> Expect.place(sys("delight"), x, y) }.toTypedArray()),
            win.frames.last().lcd, "win",
        )
        val lose = scenes.battle(56, 214, listOf(3, 4))
        // Loss: disease1 + 4 kega → pushed out 31 cells like cleaning
        val beforeWipe = lose.frames[lose.frames.size - 32].lcd
        assertFrame(
            Expect.or(Expect.place(spr(56, SpriteKind.DISEASE1), 8), *corners.map { (x, y) -> Expect.place(sys("kega"), x, y) }.toTypedArray()),
            beforeWipe, "loss",
        )
        // Opponent appears: opponent bu mirrored (original enterArray(-8) + motion 100: column = 7 - c → LCD 15 - c)
        val intro = win.frames[10].lcd
        assertFrame(Expect.or(Expect.place(spr(214, SpriteKind.BU), 0, mirror = true), Expect.place(spr(56, SpriteKind.BU), 16)), intro, "opponent appears")
    }

    @Test
    fun petVsPetBattleThroughBattleMenu() {
        val other = PetSlot("b", greymon(), t0 / 1000)
        val d = device(extra = listOf(other))
        d.selectMenu(3, t0 + 100)
        assertFrame(Expect.or(Expect.place(sys("BJ"), 0), Expect.place(sys("arrow"), 0)), d.screen.lcd, "battle menu")
        d.press(Button.B, t0 + 200) // versus → choose partner (only 1, so no arrows)
        assertFrame(Expect.place(spr(56, SpriteKind.MOVE0), 8), d.screen.lcd, "partner")
        d.press(Button.B, t0 + 300)
        d.tick(t0 + 300 + 7_000)
        assertEquals(1, d.slot.pet.battleTotal)
        assertEquals(1, other.pet.battleTotal)
        assertFalse(d.screen.idle)
    }

    @Test
    fun partnerPickTouchArrowsAndVsTitle() {
        val b = PetSlot("b", greymon(), t0 / 1000)
        val c = PetSlot("c", greymon().copy(number = 8).also { it.pastEvo[4] = 8 }, t0 / 1000)
        val d = device(extra = listOf(b, c))
        d.selectMenu(3, t0 + 100)
        assertNull(d.screen.title, "no title on the battle menu")
        d.press(Button.B, t0 + 200)
        assertEquals("VS", d.screen.title)
        val lcd = d.screen.lcd
        assertEquals(setOf(Scenes.PICK_OK, Scenes.PICK_PREV, Scenes.PICK_NEXT), lcd.zones.map { it.choice }.toSet())
        assertEquals(Scenes.PICK_NEXT, lcd.zoneAt(8, 28)?.choice, "right arrow")
        assertEquals(Scenes.PICK_PREV, lcd.zoneAt(8, 3)?.choice, "left arrow")
        fun withArrows(n: Int) = Expect.or(
            Expect.place(spr(n, SpriteKind.MOVE0), 8),
            Expect.place(sys("arrow"), 24, 4),
            Expect.place(sys("arrow"), -8, 4, mirror = true),
        )
        assertFrame(withArrows(56), lcd, "first partner")
        d.choose(Scenes.PICK_PREV, t0 + 300) // wraps to the last
        assertFrame(withArrows(8), d.screen.lcd, "prev wraps")
        d.choose(Scenes.PICK_NEXT, t0 + 400)
        assertFrame(withArrows(56), d.screen.lcd, "next")
        d.choose(Scenes.PICK_OK, t0 + 500)
        assertNull(d.screen.title, "title gone after confirming")
        d.tick(t0 + 500 + 7_000)
        assertEquals(1, b.pet.battleTotal)
        assertEquals(0, c.pet.battleTotal)
    }

    @Test
    fun allMegahitImagesExist() {
        assertEquals(7, Scenes.MEGAHIT_IMAGES.toSet().size)
        for (name in Scenes.MEGAHIT_IMAGES) assertFalse(data.system(name).isEmpty, name)
    }

    @Test
    fun jogressWithMemoryPartner() {
        // WarGreymon (69) + MetalGarurumon (70) record → Omegamon (88)
        val pet = Pet(number = 69, stage = 6, weight = 30, hunger = 4, strength = 4, dp = data.species(69).maxDp, life = 100,
            hungerTimer = 99999, strengthTimer = 99999).also { it.pastEvo[6] = 69 }
        val save = SaveGame()
        save.pets += PetSlot("a", pet, t0 / 1000)
        save.memories[70] = DigiMemory(power = 5)
        val d = Digivice(save, "a", data, utc, Rng.of(Random(1)), stay)
        d.tick(t0)
        d.selectMenu(3, t0 + 100)
        d.press(Button.A, t0 + 200)
        d.press(Button.B, t0 + 300)
        assertFrame(Expect.place(spr(70, SpriteKind.MOVE0), 8), d.screen.lcd, "partner: MetalGarurumon record")
        d.press(Button.B, t0 + 400)
        assertEquals(88, d.slot.pet.number, "results first")
        assertTrue(Cue.JOGRESS in d.drainCues())
        assertFrame(Expect.place(sys("jogress1"), 0), d.screen.lcd, "Jogress animation")
    }

    @Test
    fun asciiRoundTrip() {
        val f = Expect.place(spr(56, SpriteKind.MOVE0), 8)
        assertEquals(f, lcdFrameOfAscii(f.toAscii()))
        assertEquals(16, f.toAscii().lines().size)
    }
}
