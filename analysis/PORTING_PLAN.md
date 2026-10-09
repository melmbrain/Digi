# Digimon Unlimited (DU 1.28) → Apple Watch Port Design

Source: `DU1.28` compatibility-edition APK (package `bulzipke.Digimon.Digifes`, original author bulzipke)
Method: jadx 1.5.6 decompile → static analysis (no server access)

---

## 1. Original App Structure Summary

| Component | Details |
|---|---|
| Core code | `DigimonService` (~6000 lines, pet simulation), `DigimonActivity` (~5200 lines, screens/input), `RoomActivity` (~1500 lines, online lobby) |
| Data | `assets/Digimon0~751.DB` 752 species + `Digimon.DB` (checksum table). AES-128/ECB, fixed key `key[i]=(byte)(i*929)`, contents are Java serialization |
| Display | 32×16 dot LCD, Digimon sprites are 16×16. Sprite = list of "lit pixels [row,col,row,col…]" |
| Input | Button A (move) / B (confirm) / C (cancel), R long-press (reset), device shake (accelerometer) |
| Online | `bulzipke.iptime.org:27266` raw TCP + Java serialization (Netty). **Server presumed effectively dead** |
| QR | Actually a "barcode battle" — scan any barcode to derive an opponent number, all computed locally |

Decrypted data: `analysis/data/digimon_db.json` (all 752 species, checksum verification passed)
Decryption script: `analysis/tools/digidb.py` (`python -I digidb.py <file.DB> --render` prints sprites as ASCII)

---

## 2. Core Game Logic (to be ported)

**State**: age, weight (minGiga~99), hunger, strength (0~4), DP/MaxDP, wins/battle record, training points, poop (0~8), money, care mistakes (penalty), death count, sick/injured/sleep/light flags, evolution history (pastEvo)

**Time flow** (original runs a 1-second loop and processes elapsed delta in bulk)
- Hunger −1 / `callCycle` s, strength −1 / 2×`callCycle` s → call when it hits 0; care mistake if not answered within 600 s
- Sleep: from `sleeptime` o'clock for 8 hours (care mistakes delay waking by up to 6h); light left on for 1800 s → care mistake
- Poop: every 1150 s at stage 1, every 10800 s at stage 2+. 8 or more → sick
- Evolution: judged after `life` seconds elapse. Death: death count > 15
- Age +1 / 86400 s

**7 menus**: Status / Feed (meat·protein·medicine·bandage) / Training (gauge·shake·barcode battle) / Battle (online) / Clean·Light / (unimplemented) / DigiMemories

**Evolution**: `evolution()` is ~2500 lines of hard-coded ifs → **to be extracted into a table (JSON) via script**
Based on training count, care mistakes, battle count/win rate. Ultimate and above require 30+ battles + a probability roll.

**Battle**: 3 HP, per-round hit check → animation playback. Type advantage 1>2>3>1 (loser ×0.8)

**Verified (not a bug)**: jadx output looks like integer division but the bytecode does float division.
- Barcode battle round win chance = `training / (opponent CP + training) × 100`
- `advanceEvo` (only on some Ultimate/Mega routes, usually conditional on pastEvo[3]): 30+ battles, rolled once.
  Probability = win-rate bonus (100%:60 / >79:50 / >69:40 / >39:20) + digitama (death count >0:10 / >4:20 / >9:30) + pendulum 10 (+ AndroGochi 10 → excluded/optional on watch).
  On failure: cannot evolve + death count 15.
- **Caution**: when porting, cross-check divisions/casts in normal jadx output against the `--fallback` output (bytecode).

---

## 3. watchOS Design

### Tech stack (Wear OS + Apple Watch developed together)
```
Digi/
├─ shared/      Kotlin Multiplatform — game logic + data (written once)
│               Targets: Android (Wear OS), watchOS, JVM (for testing on Windows)
├─ wearApp/     Wear OS app — Jetpack Compose for Wear OS
└─ watchApp/    Apple Watch app — SwiftUI, uses shared as a framework
```
- Porting from Java → Kotlin makes moving the logic easiest
- **On Windows**: shared unit tests, real play testing on the Wear OS emulator
- **On GitHub Actions (macOS)**: watchOS build → simulator screenshots + TestFlight upload
- Apple Watch app is standalone (Watch-only) + minimal iOS shell (for TestFlight install)

### Time handling (the biggest structural change)
Watch apps cannot keep running in the background.
- Store all state relative to a "last updated time" → on app open, **batch-simulate** the elapsed time (fits well, same as the original's delta handling)
- Precompute times for hunger/strength reaching 0, bedtime, and poop, and schedule **local notifications** (vibration + notification)
- Watch face **complication**: Digimon dots + hunger/strength hearts

### Screen (UI)
```
┌─────────────────────┐
│ [Stat][Feed][Train][Battle] │  ← icon row (selected one inverted)
│                     │
│   ▓▓ 32×16 dot LCD ▓▓  │  ← fills screen width, original theme background color
│                     │
│ [Clean][Light][   ][Memory] │
└─────────────────────┘
```
| Original | Watch |
|---|---|
| A button (move) | Digital Crown rotation |
| B button (confirm) | Screen tap |
| C button (cancel) | Left swipe or small button at bottom of screen |
| R long-press (reset) | "Reset" inside settings screen (two-step confirmation) |
| Shake | Wrist shake (CoreMotion) — alternative: spin the crown fast |
| Sound effects | Mostly haptics, sound optional |

LCD rendering: draw 32×16 cells in a SwiftUI `Canvas` — background color → faint grid → lit pixels. 500 ms animation timer.

### Per-feature handling
| Feature | Handling |
|---|---|
| Care·training·evolution·death | Port as-is |
| Barcode battle | Handled by one shared function `barcodeBattle(code: String)` (original rules as-is: 6+ characters, last 5 characters → concatenate digits or char codes → `% 752`, 3-hour cooldown per code, battle-disabled/4 specific species (233,194,723,724) fail the search).<br>**Phase 1**: enter barcode digits directly on the watch (the 13 digits under a product barcode → same opponent as scanning)<br>**Phase 2**: scan barcode/QR in a phone app → send to watch (iOS: VisionKit + WatchConnectivity / Android: CameraX + ML Kit + Wearable Data Layer) |
| DigiMemories | Port as-is |
| Online battle·jogress·chat·ranking | **Excluded** from v1. Reimplement later with our own HTTPS server if needed |
| Digifes registration code, anti-cheat, device ID encryption | Removed |
| Existing saves | Cannot migrate (encrypted with the Android device ID) |

---

## 4. Work Order

1. **Data conversion** — convert `digimon_db.json` to a lightweight app format *(Windows)*
2. **Write shared** — port state/time/care/evolution/battle logic to Kotlin + unit tests *(Windows)*
3. **Wear OS app** — LCD renderer, menus, crown (rotary)/tap input, notifications, tiles·complications → play test on emulator *(Windows)*
4. **Apple Watch app** — same screens in SwiftUI, hook up shared
5. **Set up CI** — private GitHub repo + Actions: watchOS build → simulator screenshots → TestFlight upload
6. **Real-device testing** — Galaxy Watch (direct install), Apple Watch (TestFlight)

### User prerequisites
- Install **Android Studio** + Wear OS emulator image — before step 3
- Join Apple Developer Program ($99/year) — before step 5
- GitHub account (private repo) — `gh` CLI already logged in
- iPhone + Apple Watch, (if available) a Wear OS watch

### Caution
- Original author's app + Bandai IP. Use **for personal use only (TestFlight internal testing)**. No public App Store distribution.
- GitHub repo must be **private**.

---

## 5. Phone → Watch Transition Risks

### 🔴 Design change required
1. **No jogress result table** — the result species (M_JogInfo) is decided by the server (RoomActivity:281 → DigimonService.jogEvo:2852). The client has no combination table → must decide between restoring from external sources / designing our own / excluding from v1.
2. **Battle-count-dependent evolution** — advanceEvo 30 battles, perfect >39, ulti >79, ultEvo ≥100. Online battles are gone → must be filled using only barcode battles/DigiMemories. Input UX must be convenient; consider preventing abuse with arbitrary numbers (EAN check-digit validation etc.). Online battle results were also computed by the server.
3. **No background execution** — 1-second service loop → timestamp-based catch-up (process events in chronological order). The 600 s call response window makes pre-scheduling local notifications mandatory (iOS limit of 64, Wear OS Doze delays). After a long absence the pet may die as soon as the app opens (the original also kills instantly if delta>60s).

### 🟠 Gameplay changes
4. **Shaking** (>99 times within 25 s to revive, >99 for egg, shake training) — wrist shaking is a burden + lowering the wrist deactivates the app. Replace with continuous crown rotation/rapid tapping; shaking optional. Recalibrate axes/thresholds.
5. **Screen** — Wear OS round screen → LCD in the inscribed rectangle. 8 icons can't be tapped → crown select + tap confirm. Alternative input for devices without crown/bezel. On Wear OS right swipe = back → no horizontal-swipe game input. OLED → dark default theme.
6. **Timing games** — gauge interval 120~200 ms. Timers slow down in low-power/AOD → advance only while the screen is active.
7. **Interruption during animations** — split into: finalize and save result, then play animation.

### 🟡 Operations
8. Sleep judgment on time zone/DST changes; guard against clock going backwards (negative delta).
9. Data loss on device replacement/deletion → phone backup later.
10. TestFlight builds expire after 90 days → scheduled re-upload via Actions.
11. Complication/tile update rate limits → static image + precomputed timeline.
12. No speaker/silent mode → haptics by default.
13. 7 MB JSON data → compressed binary + lazy loading.
14. Verify KMP watchOS target (arm64_32 = watchosArm64); test that float/RNG behavior matches across platforms.

---

## 6. Cross-check Against Guide Materials (DigiChart_HD.png / evolution-conditions chart image)

### Jogress combination table (DigiChart top center → DB number mapping)
| # | Material A | Material B | Result | In DB |
|---|---|---|---|---|
| 1 | XV-mon 205 | Stingmon 675 / Tyranomon 135 | Paildramon 206 | ✅ |
| 2 | Greymon 56 | Tailmon 83 | Dinobeemon | ❌ no result |
| 3 | WarGreymon 69 | MetalGarurumon 70 | Omegamon 88 | ✅ |
| 4 | Raptordramon | DarkTyranomon 165 | BlackMegaloGrowmon 360 | ⚠️ material A missing |
| 5 | BlackMegaloGrowmon 360 | Knightmon 65 | ChaosDukemon 361 | ✅ |
| 6 | Greymon 56 | Coredramon (Blue) 340 / Devidramon 167 / XV-mon 205 | SkullGreymon 143 | ✅ |
| 7 | Paildramon 206 | Dinobeemon | Imperialdramon FM | ❌ |
| 8 | Imperialdramon FM | Omegamon 88 | Imperialdramon PM | ❌ |
| 9 | BlackMegaloGrowmon 360 | Megadramon 67 | BlackWarGreymon 184 | ✅ |
| 10 | Gigadramon 658 | Cerberumon 303 | BlackMetalGarurumon 427 | ✅ |
| 11 | BlackWarGreymon 184 | BlackMetalGarurumon 427 | Omegamon Zwart 434 | ✅ |

- Dinobeemon, Raptordramon, Imperialdramon FM/PM are not in the v1.28 DB (752 species) → the chart is likely based on a later version.
- 442 species have the jogress flag set in the DB, but only the 11 combinations above have defined results on the chart → the rest are presumably handled as "mismatch" (failure), same as the original.

### Evolution condition cross-check
| Stage | Chart notation | Code (authoritative) |
|---|---|---|
| In-Training II | A training>5 / B 3~5 / C <3 | Matches |
| Rookie | A care mistakes<3 / B 3~5 / C >5 | Matches (0–2 / 3–5 / 6+) |
| Champion | training>25, care mistakes<3 | **training ≥25, care mistakes ≤3** (`champEvo`: `24<`, `4>`) |
| Ultimate | battles>40, care mistakes<3 | **battles ≥40, care mistakes ≤3** (`perfectEvo`: `39<`, `4>`) |
| Mega | battles>80, care mistakes<2 | **battles ≥80, care mistakes ≤2** (`ultiEvo`: `79<`, `3>`) |
| Probability bonus | win rate/shake/Digimon memory | Matches (memory = D_digitama in code, thresholds >0/>4/>9) |

→ Chart thresholds are approximate. The fan-cafe post (25↑/3↓, 40↑/3↓) matches the code exactly. **Port follows the code.**
→ The chart's full evolution tree is used to verify the evolution() extraction results.

---

## 7. Confirmed Design Decisions (2026-10-08)

| Item | Decision |
|---|---|
| Simultaneous raising | **Up to 3 pets**. Switch via crown/vertical pages. Notifications sent bundled |
| Battles between my own Digimon | Allowed. Uses the barcode battle formula; naturally limited by DP cost (1~2) as in the original |
| Jogress | Partner = another Digimon being raised or a DigiMemories record. Combination table per section 6 (7 implementable) |
| Partner after jogress | DigiMemories record → remains / Digimon currently being raised → merged and disappears |
| Shake → pedometer | CMPedometer (iOS) / Health Services (Wear OS), accumulates even when the app is closed |
| ├ Egg pendulum bonus | Reach a step count while in egg state (egg hatch time needs extending) |
| ├ Shake training | Training that spends step points (wrist shake optional) |
| ├ Revive near death | Rapid screen tapping / continuous crown rotation (25 s) |
| ├ Battle mega-hit check (M_click) | Based on step count |
| └ New | Random encounter battle every N steps (like the original pedometer Digivice) |
| Theme | Changeable in settings. Default dark background + 9 original themes |
| AndroGochi bonus | **Removed** |
| Barcode battle | Phase 1 digit entry on watch, phase 2 phone scan integration |

### Undecided (balance while implementing)
- Steps → points conversion rate, steps per random encounter, egg hatch time/required steps

---

## 8. Progress (2026-10-08)

### Done: shared game logic (Kotlin, 104 JVM tests passing)
| File | Contents |
|---|---|
| GameData.kt | Loading species.json / sprites.bin / system_sprites.json |
| Pet.kt, Core.kt | State model (SaveGame with up to 3 pets), Rng/LocalClock/PetEvent/EvolutionRule |
| Engine.kt | 1-second tick catch-up simulation (7 days ≈ 11 ms), 30-day cap, notification prediction `predictNotifications` |
| Lifecycle.kt | Egg selection/hatching/applying evolution/setDefault/death/revival/DigiMemory recording |
| Evolution.kt, EvolutionTable.kt | Auto-extracted from original evolution() (241 species); human-readable table: analysis/evolution_table.md |
| Care.kt / Training.kt | Feeding·medicine·cleaning·light·waking, gauge/shake training |
| Battle.kt / Jogress.kt | Barcode battle, DigiMemories battle, battles between my pets, solo jogress (7 combinations) |

Build: `JAVA_HOME=C:\Users\josh2\.digi-tools\jdk21 ./gradlew :shared:jvmTest`
(Because of the Korean characters in the path, build outputs go to `%USERPROFILE%\.digi-build`)

### Quirks ported as-is from the original (awaiting user confirmation)
- MetalTyranomon (172) dead end: evolves only when pastEvo[4] is Tyranomon/DarkTyranomon
- If a sleep-with-light-on call triggers, any ongoing hunger/strength call fails immediately
- Jogress DP condition is actually `≥ MaxDP-1` (confirmed in bytecode); the battle-enabled flag is also required
- Egg hatches in 60 s (needs extending for the pedometer pendulum bonus)

### Next
1. LCD animation (original stage_1 motion scripts, menu/status screens) → 32×16 frame generator in shared
2. Wear OS app (after installing Android Studio) → emulator play test
3. Pedometer integration, notifications, saving
4. watchOS app + GitHub Actions

### Additional decisions (2026-10-08)
- MetalTyranomon dead end / other calls fail immediately on sleep call / choosing the battle menu (battle·jogress) wakes a sleeping pet and adds care mistake +1 → **as in the original**
- DigiMemories partner jogress cooldown → **none**
- New: **evolution route preview** (`EvolutionPreview.of`) — every path in the decision tree + conditions + judgment against current state (met/unmet/probability %) + time remaining until evolution. No state changes or RNG. Verified to match actual judgment via an exhaustive test over all 241 species
- New: **Dex** (`Dex`) — species raised (raised) / met in battle (seen) / DigiMemories → discovery progress
- Evolution preview spoilers → **silhouettes**: undiscovered species show "???" + a filled silhouette (`Dex.silhouette`), revealed once raised or met in battle
- Watch controls (user suggestion): default screen shows the LCD large → **tap opens a 3×3 menu grid** (the original 8 icons + ◀ back at bottom right). Tapping an icon = same as moving with original A + confirming with B (`Digivice.selectMenu`). Inside menus, tap = B, crown = A, ◀ = C

### Wear OS app (2026-10-08)
- `wearApp/` module builds successfully (AGP 8.13.2, Compose for Wear OS 1.5.6, minSdk 30)
- Korean-path workaround: `android.overridePathCheck=true` + build outputs in `%USERPROFILE%\.digi-build`
- APK: `%USERPROFILE%\.digi-build\_wearApp\outputs\apk\debug\wearApp-debug.apk`
- Confirmed running on Wear OS emulator (Wear_OS_Large_Round, API 37): egg selection → hatching → 3×3 menu → status (age/weight/Hungry hearts) → feeding (meat-eating animation) works. Screenshots in `analysis/screenshots/`
- Virtual Digivice (Digivice/Scenes/Motion/Lcd) port complete, 142 JVM tests passing
- Remaining UI: barcode digit entry screen, 3-pet switching screen, time advance for other pets, notification scheduling, pedometer (steps:shake ratio), settings (theme/sound/vibration)
- Pendulum (shake) → **rapid screen tapping** (user decision). Original rules as-is: count only for 4 s after a 3 s ready period, consecutive inputs within 100 ms count once (original sensor senGap), 100 taps near death to revive. Spinning the crown fast also counts as tapping. During `Screen.prompt == Prompt.TAP`, the UI calls `Digivice.shake`
  - Tap count → result (original): 0 = all weak attacks / a multiple of the species' megahit = all 5 shots strong (mega hit) / otherwise strong hit in a round if (count×round×megahit) % 23 < 11
  - megahit distribution: 2 (10 species) 3 (66) 4 (173) 5 (126) 6 (110) 7 (66) 8 (80) 9 (77)
- Pendulum special-move number (megahit) → **kept hidden as in the original**
- Egg pendulum bonus → **tapping** (tapping the LCD while in egg state before hatching = tapping; over 100 taps gives +10% evolution probability)
- Feed menu: the medicine icon (9 cells) gets cut off by 1 cell in the original 32 cells → static menu screens are widened (33 cells) so all content fits, and the UI draws smaller cells (`Dots.fitAll`, `LcdFrame.width`)
- Feed selection → **touch the picture directly**: hit area = the picture's actual shape (for each row, from the picture's left edge to right edge, not a rectangle; also includes the inside of the medicine speech bubble that has no top edge). On screens with choices, taps outside the pictures are ignored (`TouchZone`, `Digivice.choose`)
- Menu auto-return (original fixed at 10 s) → **adjustable in settings**: off, 5, 10, 15, 20, 25, 30 s. The grid's 6th icon (original "coming soon") is used for the settings screen
- Add one blank row above and below the LCD when drawing (user suggestion; display only is 18 rows, game coordinates stay 16 rows). On menu screens, if a picture touches the edge column, add 1 cell of horizontal margin
- Medicine speech bubble (diseaseMenu): the original data has no top edge → draw a 5-cell top edge in the upper margin row to make a closed bubble (user decision, `LcdFrame.above`)
- Move the feed menu's top row (meat·medicine) and its arrow up one row (user decision): the meat and the bubble's top edge start side by side in the upper margin row
- Saving: besides onPause, **auto-save right after input + every 30 s** (fixes bug where input was lost on force-quit). On the lights-off screen (top and bottom rows fully lit), also light the upper and lower margin rows
- Tapping windows (egg·near death·4 s shake window): show the counted taps on the left of the LCD and seconds remaining on the right (user decision, `Screen.tap`)
- Back icon candidates: user's drawing (8×7 ↩) ≈ Pixelarticons "undo" (MIT). `analysis/screenshots/back_icon_samples.png`
- Back icon → **Pixelarticons "undo" dots (9×8)** (MIT, attribution in `wearApp/src/main/res/drawable/ic_back.xml`). Applied to the 9th grid cell, the in-menu back button, and the settings screen
- Settings icon: original #6 (floppy disk "coming soon") → **10×10 dot gear** (`ic_settings.xml`, hand-drawn). Pixelarticons has no gear/wrench
- **Multi-pet switching** (user suggestion): grid #8 (original call indicator, a cell that couldn't be selected) → **switch button (dot ⇄)**, orange if any of the 3 pets is calling
- **C-button speed hack** (user request, recreating the classic Pendulum contact-short trick): Unlocked as a homage: Settings scroll smoothly (raw crown pixels) and rubber-band at both ends; stretch past the bottom beyond a threshold (finger or crown) and it flicks over to the back-cover page, which springs into the center (pull it down the same way to flick back), tap out its 5 screws (4 case + battery door), then on the board (capacitor, red wire, spring plates) pencil the gap between the two gold pads with a finger until "C SHORTED!" — rubbing it again cleans it off. Then on the home screen a pixel "C" key appears; while the C key is held, the current pet runs at 300× real time (5 game minutes per second) and walks 32× faster; releasing stops at once (`PetSlot.clockOffsetSeconds`, game time = real + offset, bedtime follows game time) and stops at the first event (call, poop, sleep, evolution…). Refused while a call/poop/sickness/sleep/near death is pending. A game-speed multiplier was considered and dropped.
- **Watch face follows the pet** (user request): the pushed face is keyed by species + look (`FaceArt.Look`: AWAKE walk / SLEEP pose+Zz / SLEEP_DARK / DARK light-off) + LCD theme. Themes: `lcd_bg.png` becomes the scenery with the faint dot grid; lit dots in the walk GIF use one colour (theme dot blended over the scenery average) since GIF has no partial alpha; the always-on thumbnail keeps the bright default. The app syncs it (30 s debounce) and prebuilds the pet's other looks; while the app is closed the status complication (every 5 min) swaps the look (pets fall asleep/wake on their own). Template LCD background switched from GIF to PNG.
- **Pedometer random encounters** (user request): hardware step counter (`TYPE_STEP_COUNTER`, ACTIVITY_RECOGNITION permission; keeps counting while the app is closed). Every 400–1200 steps a wild opponent (same stage as the current pet, Rookie if younger; battle-capable, not the barcode exclusions) is collected into `SaveGame.encounters` (up to 9) — nothing pops up; the home screen shows "!N". Battle menu page 3 **WILD** (arrow + "WILD xN") opens the list: flip through the opponents (◀ ▶ / crown, title "WILD i/N"), tap one to fight it (READY/COUNT → battle with the barcode-battle formula and results, DP −2, no cooldown/specials); afterwards it returns to the list while there are more. Back leaves them collected.
- **Step mileage** (user decision): 10 steps = 1 mile (`SaveGame.miles`, cap 9999), alongside the encounters. Training menu page 4 **MILES** (shows the balance) opens the shop: TRAIN 30 (a pendulum training with a rolled shake count, costs 1 DP like a real one), WILD 50 (adds an opponent to the WILD list), DP+2 20, EVO 100 (evolution 100 min sooner — 1 mile = 1 min, 10,000 steps ≈ 16.7 h, never past the evolution time; In-Training..Ultimate only). Out of DP still opens the training menu so DP can be bought. Egg-hatch bonus and barcode phase 2 (phone scanning) dropped.
- **Call notifications** (user decision: original rules, calls at night count too): `Digivice.nextAlertAtMillis` predicts the next call / near death / poop / sickness of any pet (12 h ahead, per-pet clock offset applied); one exact alarm (`AlertScheduler`, falls back to a 3-min window) fires `AlertReceiver`, which posts "N Digimon call" with one line per pet ("アグモン: hungry, poop") and schedules the next. Scheduled when the app goes away and on every status-complication update, cancelled while the app is on screen, rebooted via `BootReceiver`. Settings → ALERTS turns it off. Permissions: POST_NOTIFICATIONS, SCHEDULE_EXACT_ALARM, RECEIVE_BOOT_COMPLETED.
- **Sound effects**: our own piezo-style square-wave tunes per cue (`Chiptune`, shared so iOS can reuse), synthesized into static AudioTracks (`SoundFx`); Settings → SOUND (off by default).
  - Switch screen: a mini LCD card per pet (current pet = bright border, calling pet = orange), empty slots show "+ new egg"
  - Top of the main screen: instead of the call icon, **pet dots (●○○)** — current pet larger, calling pet orange. Tapping the dots also opens the switch screen (works even when LCD taps are tapping input, e.g. before egg hatch or near death)
  - Pets not on screen also advance time every tick; real-time calls·death·evolution vibrate
  - Last viewed pet is saved (`SaveGame.currentSlotId`)
  - Switch screen: show the original call icon (orange) to the right of a calling pet's card (user decision)
  - **Release**: long-press a card on the switch screen → "Release?" + Yes / No two cells (user decision). Yes empties the slot; Rookie or above gets a DigiMemories record; if it was the last pet, choose a new egg (`Digivice.releasePet`)
  - Switch screen → **crown-rotated carousel** (user decision): the focused card in the center at normal size, neighbors smaller and dimmer behind it. The crown cycles through (including "+ new egg" for empty slots). Tap center = switch, long-press = release, tap a small card = focus
- Crown sensitivity: one emulator notch = 128 px. Once 64 px accumulate, advance **exactly one step** and discard the rest (fixes bug where it jumped several steps; also applied to menu A movement). Test with `adb shell input rotaryencoder scroll --axis SCROLL,-1`
  - Sleeping pet display (user decision): card picture = original sleeping pose (SLEEP0) + Zz, dot Zz icon left of the card (left = sleep, right = call)
  - **Show all care states** (user decision, `CareNeed`): original dot art used as icons. Card left = status (sleep Zz·sick bubble·injury bandage), right = to-do (near-death call icon·hunger meat·strength capsule·light off "OFF"·poop). Orange if a call timer is running or it's dangerous (8 poops)
  - Sick icon: instead of the original disease icon (right side·no top edge), use diseaseMenu shifted down one row with the top edge filled as a **closed bubble**; status icon cell shrunk to 15×11 dp
  - Light-related icons (user decision): fell asleep with light on → **unlit bulb 11×13, with filament** (please turn off the light, a call); awake with light off → **lit bulb 15×14, filled + engraved filament + rays** (please turn on the light, informational only; the original has no call for this)
- 5×7 dot font (`wearApp/.../DotText.kt`, hand-drawn): applied to Release? / Yes / No
- **Barcode entry**: no separate cell; kept in the original locations (Training → SEARCH, DigiMemories). After READY + 4 s of tapping, a number pad (1~9, 0, delete/cancel, OK). OK enabled from 6 digits, max 14 digits, dot font (`BarcodePad.kt`)
  - Delete button: dot ⌫ icon 17×12 (tag shape with a hollow X, `ic_backspace.xml`). When input is empty, shows the back (cancel) icon

---

## 9. Watch Face (research results, 2026-10-08)

- The old approach (AndroidX/Jetpack Watch Face, Kotlin renderer) **can no longer be installed on Wear OS devices as of 2026-01-14** → code we built registers but cannot be selected as a watch face (confirmed on emulator)
- Solution: **WFF (Watch Face Format, XML·resource-only APK) + Watch Face Push (Wear OS 6+)**
  - Play the original walking motion with WFF `PartAnimatedImage` (AGIF); always-on display uses a static `Thumbnail` picture
  - The app installs·updates·activates its own watch face via `WatchFacePushManager` (no Play needed). A `validator-push-android` token is required before install; the same APK needs no re-validation (tokens don't expire)
  - Frequently changing state (calls·3 pets) goes in the app's complications (not deprecated)
- Phases: ① build-time generated WFF prototype (fixed Digimon) → ② status complication → ③ app regenerates WFF on the watch on evolution/switch + Push

### Lightweight design
**Watch face animation (direct GIF encoding, shared Kotlin)**
- 4-color palette (background/LCD/unlit dot/lit dot) → 2-bit LZW; scale the original 32×18 cells by an integer factor so nothing blurs
- Merge identical consecutive frames into one and just extend the delay (original motions repeat the same picture a lot)
- Store only the rectangle that changed from the previous frame (GIF partial frames + keep previous frame) → a few KB per species expected
- `AnimationController play=ON_VISIBLE`: play only when visible, 2 fps (original 500 ms), static thumbnail for always-on
- Regenerate **only when the species changes** (hatch·evolution·switch·death), 30 s debounce, (species → APK+token) cache so the same species is reused without re-validation

**Complications**
- No polling; request updates only when state changes, schedule the next update time with `Engine.predictNotifications` (no unnecessary wakeups)

**App**
- Run the screen refresh loop only while the screen is visible (lifecycle STARTED); if nothing changes, wait until the next change time (fixed 100 ms → adaptive)
- Redraw the LCD bitmap only when the frame changes
- Auto-save only when content changed
- Advancing other pets' time once per second is enough (no need every 100 ms)
- Release build R8 shrinking·resource shrinking

### Phase 1 results (WFF prototype, 2026-10-08)
- `wearFace/` module (code-free WFF APK) + `:shared:generateFaceAssets -Pspecies=N` generates the pictures → **confirmed Greymon moving with its original walking motion on the emulator watch face**
- Structure: LCD background grid (static GIF 1.3 KB) + transparent GIF of lit dots only (`PartAnimatedImage`, `repeat=TRUE`, plays only when visible) + always-on uses the thumbnail only
- Size experiment: an original-resolution GIF (cell = 1 px) is 3 KB, but **WFF smooths it when scaling up, blurring the dots** → keep cell = 10 px, ≈ 1:1 with screen pixels (25~55 KB per species, generated·cached only when the species changes)
- Removed the old-style watch face code in the app (DigiWatchFaceService)
- Further size-reduction candidate: store only the changed area per frame (needs handling for the transparent overlay) → ~40% savings expected

### Phase 2 results (status complication, 2026-10-08)
- Two complications in the app: `StatusComplicationService` (pet dots + current pet's status icons, 240×40 image, includes a dark image for always-on), `OpenAppComplicationService` (transparent over the LCD, tap → app)
- Two slots placed in the watch face XML; `DefaultProviderPolicy` makes our app the default provider + `SAFE_WATCH_FACES` → shows immediately without setup (confirmed on emulator)
- Updates: the app calls `requestUpdateAll` **only when** state (pet dots·calls·status icons) changes; every 5 min when the app is closed. The complication service reads the save file and advances time in memory only (only the app saves)
- Confirmed: tap LCD → app opens; switching pets in the app → watch face dots change immediately
- Remaining (phase 3): the walking Digimon on the watch face is still fixed to Greymon → replace with the current pet's species via Watch Face Push

### Phase 3 results (Watch Face Push, 2026-10-08)
- The app builds the watch face for the current pet's species **on the watch** and swaps it in → confirmed on the emulator that the watch face changed from Motimon → (after switching) #726
- Flow (`wearApp/.../face/`): template APK (`:wearFace` build output copied into assets) → replace only the 3 images + keep only allowed files (remove classes.dex) → apksig v2/v3 signing with a dedicated AndroidKeyStore key → `validator-push-android` token → `WatchFacePushManager` add/update → `setWatchFaceAsActive` only the first time
- Requirements (things that actually blocked us): package `digi.wear.watchfacepush.digivice`, permissions `PUSH_WATCH_FACES` (granted at install) + `SET_PUSHED_WATCH_FACE_AS_ACTIVE` (**requires user consent**, requested on first app launch), app minSdk 33, WFF XML spec (`Variant` not allowed inside `Font` → checked on PC with the official `wff-validator.jar`)
- Lightweight: only after the species changes and stays unchanged for 30 s; per-species APK+token cache (last 6 species); activate only once; on failure retry 30 s → doubling → max 10 min (transient watch service connection failures actually occurred)
- Remaining work: debug APK is 55 MB (the validator bundles Glide·Guava) → needs release R8 shrinking. Always-on·sleep·lights-off states are not yet reflected because the watch face image is per species (shown in the status strip instead)

### Settings·release (2026-10-08)
- Settings screen revamp: page up/down with the crown. Menu auto-return / **theme** (0 = dark default, 1~9 = original landscapes gbg0~8 + semi-transparent black dots as in the original, with preview) / **vibration** on·off / **call alerts** on·off (`Settings.alarms`, to be applied in the notification feature)
- Release build: R8 + resource shrinking → **55.5 MB (debug) → 12.4 MB**. Excluded the validator's dependencies not needed at runtime (AutoValue processor)
  - What actually broke and the rules (`wearApp/proguard-rules.pro`): Xerces is loaded by name (keep org.apache.xerces etc.); renaming the XML standard interfaces bundled with Xerces conflicts with system classes (keep org.w3c / org.xml / javax.xml)
  - Confirmed watch face generation·validation·replacement succeeds end-to-end in release
- Phone bedtime mode: syncs to the watch as Do Not Disturb → regular notifications are silenced by the system automatically. Whether to pause game call timers (bedtime protection) awaits user decision
- **All on-screen text in English + dot font** (user decision): settings (SETTINGS / MENU TIMEOUT / THEME / VIBRATION / ALERTS / ON·OFF / 10S), switch "+ NEW EGG", tap count·seconds remaining, system names (Digi status, Open Digi, Digi Digivice). Dot font data moved to `shared/.../DotFont.kt`, shared by the app and the watch face
- Watch face clock also uses the dot font: WFF `BitmapFonts` (0~9, colon PNGs, `dot` for the active screen / `dotdim` for always-on)
- When the template changes (app update), clear the watch face cache and rebuild·replace it for the current pet's species (detected via CRC)

## 10. Apple Watch (started)

- No Mac: build on GitHub Actions `macos-26` (manual `workflow_dispatch`, `.github/workflows/watchos.yml`), TestFlight later (needs Apple Developer Program + the paired iPhone's TestFlight app).
- Kotlin 2.2.21 (first version compatible with Xcode 26, required for App Store uploads since 2026-04). `shared` builds `DigiCore.xcframework` for `watchosArm64` (S4–S8), `watchosDeviceArm64` (S9+ on watchOS 26) and `watchosSimulatorArm64`; `./gradlew :shared:assembleDigiCoreReleaseXCFramework` (macOS only; skipped on Windows).
- `shared/src/watchosMain/.../WatchGame.kt`: Swift entry point (assets as String/NSData, save JSON in/out, cue names, `appleClock`).
- `watch/project.yml` (XcodeGen, watch-only app `WKWatchOnly` + WidgetKit extension + iPhone shell for sideload experiments), SwiftUI sources in `watch/DigiWatch/`: LCD canvas with cell taps and LCD themes (gbg scenery + translucent dots), 3×3 menu with the original icons, crown = A, pixel-font titles/keys (DotFont via `WatchGame.dotRows`), settings (theme, sound, vibration, alerts, menu timeout), pet switching (raise / release / new egg), barcode pad, speed hack (back cover at the end of settings + hold-C key), haptics, chiptune sound (`SoundFx`, AVAudioEngine square waves from `Chiptune`), CMPedometer → `addSteps` (mileage + WILD), local notification at `nextAlertMillis` when leaving the foreground, autosave in the App Group `group.com.melmbrain.digi`.
- `watch/DigiWidgets/`: complications (accessoryRectangular / Circular / Inline / Corner) showing the current pet and how many are calling; reloaded when the app goes to the background, otherwise every 15 min.
- CI screenshots: the app accepts `-demo home|grid|settings|switch|theme`.
- Installing on a real watch: free routes from Windows fail (free provisioning can't register the watch / iPhone Watch-app channel rejects free profiles; community tools depend on sign-in identity spoofing, not pursued). Options: TestFlight (Apple Developer Program) or a local Mac with Xcode (free, 7-day).
- CI v1: XCFramework → xcodegen → simulator build (no signing) → launch → screenshot artifact.
