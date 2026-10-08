# Evolution table (extracted from original DigimonService.evolution)

Auto-generated: `python -I analysis/tools/extract_evolution.py ...` — do not edit by hand. 241 species.

Helper function rules (original :5757-5830):
- **rookieEvo(a,b,c)** (In-Training II -> Rookie): lucemon flag -> ルーチェモン(233), impmon flag -> インプモン(194), otherwise care mistakes 0-2 -> a / 3-5 -> b / 6+ -> c
- **champEvo(a,b,c,d)**: training≥25 ? (mistakes≤3 ? a : b) : (mistakes≤3 ? c : d)
- **perfectEvo(a,b,c,d)**: battles≥40 ? (mistakes≤3 ? a : b) : (mistakes≤3 ? c : d)
- **ultiEvo(a,b,c,d)**: battles≥80 ? (mistakes≤2 ? a : b) : (mistakes≤2 ? c : d)
- **advanceEvo**: battles<30 or already judged (cantEvo) -> fail (not consumed). Otherwise deathCount=15, cantEvo=true, then success if rand(100) < winRateBonus+digitama+pendulum10
- **ultEvo**: cantEvo -> fail. Otherwise cantEvo=true, deathCount=15, then battles≥100 AND mistakes≤1
- Conditions are checked top to bottom (advanceEvo is rolled only once). `pastEvo[k]` = species at stage k (pastEvo[0] = egg number). pastEvo comparison rows of the same species are else-if alternatives.
- If advanceEvo fails or is unavailable (<30 battles / already judged), no evolution occurs — those rows are omitted. A "pastEvo[k]=other" row applies when none of the branches match.
- [n] next to a species is its stage in species.json (7-10 are special stages).

| Current (stage) | Condition | Evolves to (stage) |
|---|---|---|
| ピコデビモン(5) [3] | training≥25, mistakes≤3 | デビモン(10) [4] |
|  | training≥25, mistakes≥4 | デビドラモン(167) [4] |
|  | training≤24, mistakes≤3 | ドクグモン(12) [4] |
|  | training≤24, mistakes≥4 | ドッグモン(410) [4] |
| ハヌモン(6) [4] | advanceEvo AND battles≥40, mistakes≤3 | キャプテンフックモン(685) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | マンモン(13) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ジャガモン(101) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
| ガルルモン(7) [4] | advanceEvo AND battles≥40, mistakes≤3 | マッハガオガモン(244) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | ワーガルルモン(14) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ミノタルモン(680) [4] |
|  | advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
| メラモン(8) [4] | advanceEvo AND battles≥40, mistakes≤3 | フレアモン(465) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | デスメラモン(15) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ヴォルクドラモン(378) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
| デビモン(10) [4] | pastEvo[3]=ツカイモン(654) AND advanceEvo AND battles≥40, mistakes≤3 | ホーリーエンジェモン(86) [5] |
|  | pastEvo[3]=ツカイモン(654) AND advanceEvo AND battles≥40, mistakes≥4 | ホーリーエンジェモン(86) [5] |
|  | pastEvo[3]=ツカイモン(654) AND advanceEvo AND battles≤39, mistakes≤3 | ヴァンデモン(17) [5] |
|  | pastEvo[3]=ツカイモン(654) AND advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≥40, mistakes≤3 | ヴァンデモン(17) [5] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≥40, mistakes≥4 | ギガドラモン(658) [5] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≤39, mistakes≤3 | アルケニモン(419) [5] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| バケモン(11) [4] | advanceEvo AND battles≥40, mistakes≤3 | インフェルモン(222) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | スカルサタモン(404) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ファントモン(18) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
| ドクグモン(12) [4] | advanceEvo AND battles≥40, mistakes≤3 | ヴァンデモン(17) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | ギガドラモン(658) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | アルケニモン(419) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
| マンモン(13) [5] | advanceEvo AND battles≥80, mistakes≤2 | オレーグモン(701) [10] |
|  | advanceEvo AND battles≥80, mistakes≥3 | スカルマンモン(20) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | エルドラディモン(364) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
| ワーガルルモン(14) [5] | advanceEvo AND battles≥80, mistakes≤2 | ミラージュガオガモン(245) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | メタルガルルモン(70) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | カリスモン(681) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
| デスメラモン(15) [5] | advanceEvo AND battles≥80, mistakes≤2 | アポロモン(466) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | ボルトモン(21) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | スピノモン(379) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
| ヴァンデモン(17) [5] | pastEvo[3]=ツカイモン(654) AND advanceEvo AND battles≥80, mistakes≤2 | デーモン(23) [6] |
|  | pastEvo[3]=ツカイモン(654) AND advanceEvo AND battles≥80, mistakes≥3 | セラフィモン(181) [6] |
|  | pastEvo[3]=ツカイモン(654) AND advanceEvo AND battles≤79, mistakes≤2 | ヴェノムヴァンデモン(72) [6] |
|  | pastEvo[3]=ツカイモン(654) AND advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≥80, mistakes≤2 | ヴェノムヴァンデモン(72) [6] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≥80, mistakes≥3 | キャノンドラモン(192) [6] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≤79, mistakes≤2 | パラサイモン(734) [6] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| ファントモン(18) [5] | advanceEvo AND battles≥80, mistakes≤2 | ディアボロモン(223) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | バルバモン(405) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | ピエモン(22) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
| デジタマ（No.24）(24) [0] | hatch | ボタモン(705) [1] |
| デジタマ（No.25）(25) [0] | hatch | ピチモン(110) [1] |
| ブイドラモン(34) [4] | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≥40, mistakes≤3 | エアロブイドラモン(41) [5] |
|  | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≥40, mistakes≥4 | エアロブイドラモン(41) [5] |
|  | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≤39, mistakes≤3 | ウイングドラモン(341) [5] |
|  | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
|  | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≥40, mistakes≤3 | メタルグレイモン(62) [5] |
|  | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≥40, mistakes≥4 | エアロブイドラモン(41) [5] |
|  | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≤39, mistakes≤3 | メタルティラノモン(172) [5] |
|  | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| エアロブイドラモン(41) [5] | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≥80, mistakes≤2 | ウォーグレイモン(69) [6] |
|  | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≥80, mistakes≥3 | アルフォースブイドラモン(183) [6] |
|  | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≤79, mistakes≤2 | ラストティラノモン(691) [6] |
|  | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
|  | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≥80, mistakes≤2 | アルフォースブイドラモン(183) [6] |
|  | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≥80, mistakes≥3 | アルフォースブイドラモン(183) [6] |
|  | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≤79, mistakes≤2 | スレイヤードラモン(342) [6] |
|  | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| グレイモン(56) [4] | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≥40, mistakes≤3 | メタルグレイモン(62) [5] |
|  | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≥40, mistakes≥4 | エアロブイドラモン(41) [5] |
|  | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≤39, mistakes≤3 | メタルティラノモン(172) [5] |
|  | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≥40, mistakes≤3 | ライズグレイモン(350) [5] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≥40, mistakes≥4 | メタルグレイモン(62) [5] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≤39, mistakes≤3 | グラウンドラモン(344) [5] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| サンダーボールモン(58) [4] | advanceEvo AND battles≥40, mistakes≤3 | ホエーモン(123) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | メガシードラモン(124) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ナノモン(173) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
| メタルグレイモン(62) [5] | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≥80, mistakes≤2 | ウォーグレイモン(69) [6] |
|  | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≥80, mistakes≥3 | アルフォースブイドラモン(183) [6] |
|  | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≤79, mistakes≤2 | ラストティラノモン(691) [6] |
|  | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≥80, mistakes≤2 | シャイングレイモン(351) [6] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≥80, mistakes≥3 | ウォーグレイモン(69) [6] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≤79, mistakes≤2 | ブレイクドラモン(345) [6] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| サイバードラモン(64) [5] | pastEvo[3]=コカブテリモン(305) AND advanceEvo AND battles≥80, mistakes≤2 | タイラントカブテリモン(308) [6] |
|  | pastEvo[3]=コカブテリモン(305) AND advanceEvo AND battles≥80, mistakes≥3 | ガンドラモン(703) [6] |
|  | pastEvo[3]=コカブテリモン(305) AND advanceEvo AND battles≤79, mistakes≤2 | ザミエールモン(699) [10] |
|  | pastEvo[3]=コカブテリモン(305) AND advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≥80, mistakes≤2 | ジャスティモン(188) [6] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≥80, mistakes≥3 | ドルビックモン(468) [10] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≤79, mistakes≤2 | キャノンドラモン(192) [6] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| ナイトモン(65) [5] | pastEvo[3]=レオルモン(293) AND advanceEvo AND battles≥80, mistakes≤2 | バンチョーレオモン(296) [6] |
|  | pastEvo[3]=レオルモン(293) AND advanceEvo AND battles≥80, mistakes≥3 | サーベルレオモン(108) [6] |
|  | pastEvo[3]=レオルモン(293) AND advanceEvo AND battles≤79, mistakes≤2 | ロードナイトモン(190) [6] |
|  | pastEvo[3]=レオルモン(293) AND advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
|  | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≥80, mistakes≤2 | ゴクモン(406) [6] |
|  | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≥80, mistakes≥3 | ロードナイトモン(190) [6] |
|  | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≤79, mistakes≤2 | ザンバモン(420) [6] |
|  | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| ビッグマメモン(66) [5] | advanceEvo AND battles≥80, mistakes≤2 | ブラストモン(238) [10] |
|  | advanceEvo AND battles≥80, mistakes≥3 | バンチョーゴーレモン(714) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | デッカードラモン(707) [10] |
|  | advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
| メガドラモン(67) [5] | pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≥80, mistakes≤2 | メタルシードラモン(130) [6] |
|  | pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≥80, mistakes≥3 | ムゲンドラモン(71) [6] |
|  | pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≤79, mistakes≤2 | バッカスモン(713) [6] |
|  | pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≥80, mistakes≤2 | スレイヤードラモン(342) [6] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≥80, mistakes≥3 | ブレイクドラモン(345) [6] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≤79, mistakes≤2 | ムゲンドラモン(71) [6] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| ワルもんざえモン(68) [5] | advanceEvo AND battles≥80, mistakes≤2 | メタルエテモン(109) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | タイタモン(689) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | デビタマモン(185) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
| リボルモン(74) [4] | advanceEvo AND battles≥40, mistakes≤3 | メタリフェクワガーモン(307) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | サイバードラモン(64) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | スコピオモン(676) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
| アグモン(77) [3] | pastEvo[0]=デジタマ（No.736）(736) | アグモン博士(720) [3] |
|  | pastEvo[0]=デジタマ（No.24）(24) AND training≥25, mistakes≤3 | グレイモン(56) [4] |
|  | pastEvo[0]=デジタマ（No.24）(24) AND training≥25, mistakes≥4 | ブイドラモン(34) [4] |
|  | pastEvo[0]=デジタマ（No.24）(24) AND training≤24, mistakes≤3 | ティラノモン(135) [4] |
|  | pastEvo[0]=デジタマ（No.24）(24) AND training≤24, mistakes≥4 | ヌメモン(137) [4] |
|  | pastEvo[0]=other | — (no evolution) |
| レオモン(80) [4] | advanceEvo AND battles≥40, mistakes≤3 | ローダーレオモン(295) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | パンジャモン(369) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ナイトモン(65) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
| エンジェモン(82) [4] | advanceEvo AND battles≥40, mistakes≤3 | ホーリーエンジェモン(86) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | ホーリーエンジェモン(86) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ヴァンデモン(17) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
| テイルモン(83) [4] | advanceEvo AND battles≥40, mistakes≤3 | クレシェモン(258) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | エンジェウーモン(87) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ピッコロモン(103) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
| アシュラモン(84) [5] | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≥80, mistakes≤2 | ゴクモン(406) [6] |
|  | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≥80, mistakes≥3 | ロードナイトモン(190) [6] |
|  | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≤79, mistakes≤2 | ザンバモン(420) [6] |
|  | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≥80, mistakes≤2 | ケルビモン（善）(389) [6] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≥80, mistakes≥3 | ケルビモン（悪）(392) [6] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≤79, mistakes≤2 | ザンバモン(420) [6] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| ホーリーエンジェモン(86) [5] | advanceEvo AND battles≥80, mistakes≤2 | デーモン(23) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | セラフィモン(181) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | ヴェノムヴァンデモン(72) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
| エンジェウーモン(87) [5] | advanceEvo AND battles≥80, mistakes≤2 | ディアナモン(259) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | ホーリードラモン（No.107）(107) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | マリンエンジェモン(129) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
| モチモン(90) [2] | lucemon flag | ルーチェモン(233) [3] |
|  | impmon flag | インプモン(194) [3] |
|  | care mistakes 0-2 | テントモン(91) [3] |
|  | care mistakes 3-5 | ゴツモン(92) [3] |
|  | care mistakes 6+ | コカブテリモン(305) [3] |
| テントモン(91) [3] | training≥25, mistakes≤3 | カブテリモン(94) [4] |
|  | training≥25, mistakes≥4 | クワガーモン(98) [4] |
|  | training≤24, mistakes≤3 | トータモン(95) [4] |
|  | training≤24, mistakes≥4 | ヌメモン(137) [4] |
| ゴツモン(92) [3] | training≥25, mistakes≤3 | アイスモン(236) [4] |
|  | training≥25, mistakes≥4 | ゴーレモン(708) [4] |
|  | training≤24, mistakes≤3 | モノクロモン(96) [4] |
|  | training≤24, mistakes≥4 | ヌメモン(137) [4] |
| オタマモン(93) [3] | training≥25, mistakes≤3 | ゲコモン(99) [4] |
|  | training≥25, mistakes≥4 | クワガーモン(98) [4] |
|  | training≤24, mistakes≤3 | ガワッパモン(253) [4] |
|  | training≤24, mistakes≥4 | カラツキヌメモン(175) [4] |
| カブテリモン(94) [4] | advanceEvo AND battles≥40, mistakes≤3 | アトラーカブテリモン（赤）(100) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | オオクワモン(104) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ジャガモン(101) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
| トータモン(95) [4] | pastEvo[3]=テントモン(91) AND advanceEvo AND battles≥40, mistakes≤3 | アトラーカブテリモン（赤）(100) [5] |
|  | pastEvo[3]=テントモン(91) AND advanceEvo AND battles≥40, mistakes≥4 | オオクワモン(104) [5] |
|  | pastEvo[3]=テントモン(91) AND advanceEvo AND battles≤39, mistakes≤3 | ジャガモン(101) [5] |
|  | pastEvo[3]=テントモン(91) AND advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≥40, mistakes≤3 | シャウジンモン(254) [5] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≥40, mistakes≥4 | ジャガモン(101) [5] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≤39, mistakes≤3 | スーパースターモン(179) [5] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=コエモン(731) AND advanceEvo AND battles≥40, mistakes≤3 | キャプテンフックモン(685) [5] |
|  | pastEvo[3]=コエモン(731) AND advanceEvo AND battles≥40, mistakes≥4 | マンモン(13) [5] |
|  | pastEvo[3]=コエモン(731) AND advanceEvo AND battles≤39, mistakes≤3 | ジャガモン(101) [5] |
|  | pastEvo[3]=コエモン(731) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| モノクロモン(96) [4] | advanceEvo AND battles≥40, mistakes≤3 | インセキモン(237) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | ビッグマメモン(66) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | トリケラモン(102) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
| スターモン(97) [4] | pastEvo[3]=アルマジモン(309) AND advanceEvo AND battles≥40, mistakes≤3 | ブラキモン(370) [5] |
|  | pastEvo[3]=アルマジモン(309) AND advanceEvo AND battles≥40, mistakes≥4 | ギロモン(155) [5] |
|  | pastEvo[3]=アルマジモン(309) AND advanceEvo AND battles≤39, mistakes≤3 | スーパースターモン(179) [5] |
|  | pastEvo[3]=アルマジモン(309) AND advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≥40, mistakes≤3 | シャウジンモン(254) [5] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≥40, mistakes≥4 | ジャガモン(101) [5] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≤39, mistakes≤3 | スーパースターモン(179) [5] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| クワガーモン(98) [4] | pastEvo[3]=テントモン(91) AND advanceEvo AND battles≥40, mistakes≤3 | アトラーカブテリモン（赤）(100) [5] |
|  | pastEvo[3]=テントモン(91) AND advanceEvo AND battles≥40, mistakes≥4 | オオクワモン(104) [5] |
|  | pastEvo[3]=テントモン(91) AND advanceEvo AND battles≤39, mistakes≤3 | ジャガモン(101) [5] |
|  | pastEvo[3]=テントモン(91) AND advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≥40, mistakes≤3 | トノサマゲコモン(105) [5] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≥40, mistakes≥4 | オオクワモン(104) [5] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≤39, mistakes≤3 | シャウジンモン(254) [5] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| ゲコモン(99) [4] | advanceEvo AND battles≥40, mistakes≤3 | トノサマゲコモン(105) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | オオクワモン(104) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | シャウジンモン(254) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
| アトラーカブテリモン（赤）(100) [5] | advanceEvo AND battles≥80, mistakes≤2 | ヘラクルカブテリモン(106) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | グランクワガーモン(212) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | エルドラディモン(364) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
| ジャガモン(101) [5] | pastEvo[3]=テントモン(91) AND advanceEvo AND battles≥80, mistakes≤2 | ヘラクルカブテリモン(106) [6] |
|  | pastEvo[3]=テントモン(91) AND advanceEvo AND battles≥80, mistakes≥3 | グランクワガーモン(212) [6] |
|  | pastEvo[3]=テントモン(91) AND advanceEvo AND battles≤79, mistakes≤2 | エルドラディモン(364) [6] |
|  | pastEvo[3]=テントモン(91) AND advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≥80, mistakes≤2 | ジャンボガメモン(255) [6] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≥80, mistakes≥3 | エルドラディモン(364) [6] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≤79, mistakes≤2 | プリンスマメモン(178) [6] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=コエモン(731) AND advanceEvo AND battles≥80, mistakes≤2 | オレーグモン(701) [10] |
|  | pastEvo[3]=コエモン(731) AND advanceEvo AND battles≥80, mistakes≥3 | スカルマンモン(20) [6] |
|  | pastEvo[3]=コエモン(731) AND advanceEvo AND battles≤79, mistakes≤2 | エルドラディモン(364) [6] |
|  | pastEvo[3]=コエモン(731) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| トリケラモン(102) [5] | advanceEvo AND battles≥80, mistakes≤2 | ブラストモン(238) [10] |
|  | advanceEvo AND battles≥80, mistakes≥3 | バンチョーゴーレモン(714) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | デッカードラモン(707) [10] |
|  | advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
| ピッコロモン(103) [5] | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≥80, mistakes≤2 | ヴァイクモン(180) [6] |
|  | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≥80, mistakes≥3 | プレシオモン(131) [6] |
|  | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≤79, mistakes≤2 | マリンエンジェモン(129) [6] |
|  | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=ルナモン(256) AND advanceEvo AND battles≥80, mistakes≤2 | ディアナモン(259) [6] |
|  | pastEvo[3]=ルナモン(256) AND advanceEvo AND battles≥80, mistakes≥3 | ホーリードラモン（No.107）(107) [6] |
|  | pastEvo[3]=ルナモン(256) AND advanceEvo AND battles≤79, mistakes≤2 | マリンエンジェモン(129) [6] |
|  | pastEvo[3]=ルナモン(256) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| オオクワモン(104) [5] | pastEvo[3]=テントモン(91) AND advanceEvo AND battles≥80, mistakes≤2 | ヘラクルカブテリモン(106) [6] |
|  | pastEvo[3]=テントモン(91) AND advanceEvo AND battles≥80, mistakes≥3 | グランクワガーモン(212) [6] |
|  | pastEvo[3]=テントモン(91) AND advanceEvo AND battles≤79, mistakes≤2 | エルドラディモン(364) [6] |
|  | pastEvo[3]=テントモン(91) AND advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≥80, mistakes≤2 | プクモン(132) [6] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≥80, mistakes≥3 | グランクワガーモン(212) [6] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≤79, mistakes≤2 | ジャンボガメモン(255) [6] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| トノサマゲコモン(105) [5] | advanceEvo AND battles≥80, mistakes≤2 | プクモン(132) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | グランクワガーモン(212) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | ジャンボガメモン(255) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
| ピチモン(110) [1] | training>5 | プカモン(111) [2] |
|  | NOT training>5 AND training>2 | チャップモン(251) [2] |
|  | NOT training>5 AND NOT training>2 | ムンモン(710) [2] |
| プカモン(111) [2] | lucemon flag | ルーチェモン(233) [3] |
|  | impmon flag | インプモン(194) [3] |
|  | care mistakes 0-2 | ゴマモン(112) [3] |
|  | care mistakes 3-5 | スイムモン(719) [3] |
|  | care mistakes 6+ | シャコモン(114) [3] |
| ゴマモン(112) [3] | training≥25, mistakes≤3 | イッカクモン(115) [4] |
|  | training≥25, mistakes≥4 | ルカモン(116) [4] |
|  | training≤24, mistakes≤3 | ユキダルモン(142) [4] |
|  | training≤24, mistakes≥4 | カラツキヌメモン(175) [4] |
| ガニモン(113) [3] | training≥25, mistakes≤3 | シェルモン(152) [4] |
|  | training≥25, mistakes≥4 | エビドラモン(119) [4] |
|  | training≤24, mistakes≤3 | ルカモン(116) [4] |
|  | training≤24, mistakes≥4 | カラツキヌメモン(175) [4] |
| シャコモン(114) [3] | training≥25, mistakes≤3 | オクタモン(121) [4] |
|  | training≥25, mistakes≥4 | ゲソモン(120) [4] |
|  | training≤24, mistakes≤3 | シェルモン(152) [4] |
|  | training≤24, mistakes≥4 | カラツキヌメモン(175) [4] |
| イッカクモン(115) [4] | advanceEvo AND battles≥40, mistakes≤3 | ズドモン(122) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | ホエーモン(123) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ピッコロモン(103) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
| ルカモン(116) [4] | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≥40, mistakes≤3 | ズドモン(122) [5] |
|  | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≥40, mistakes≥4 | ホエーモン(123) [5] |
|  | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≤39, mistakes≤3 | ピッコロモン(103) [5] |
|  | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≥40, mistakes≤3 | アノマロカリモン(125) [5] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≥40, mistakes≥4 | ハンギョモン(126) [5] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≤39, mistakes≤3 | ホエーモン(123) [5] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| シードラモン(117) [4] | pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≥40, mistakes≤3 | メガシードラモン(124) [5] |
|  | pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≥40, mistakes≥4 | メガドラモン(67) [5] |
|  | pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≤39, mistakes≤3 | エクスティラノモン(144) [5] |
|  | pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
|  | pastEvo[3]=スイムモン(719) AND advanceEvo AND battles≥40, mistakes≤3 | ホエーモン(123) [5] |
|  | pastEvo[3]=スイムモン(719) AND advanceEvo AND battles≥40, mistakes≥4 | メガシードラモン(124) [5] |
|  | pastEvo[3]=スイムモン(719) AND advanceEvo AND battles≤39, mistakes≤3 | ナノモン(173) [5] |
|  | pastEvo[3]=スイムモン(719) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| シーラモン(118) [4] | advanceEvo AND battles≥40, mistakes≤3 | ホエーモン(123) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | メガシードラモン(124) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ナノモン(173) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
| エビドラモン(119) [4] | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≥40, mistakes≤3 | アノマロカリモン(125) [5] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≥40, mistakes≥4 | ハンギョモン(126) [5] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≤39, mistakes≤3 | ホエーモン(123) [5] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≥40, mistakes≤3 | ハンギョモン(126) [5] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≥40, mistakes≥4 | オロチモン(467) [5] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≤39, mistakes≤3 | ギガドラモン(658) [5] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| ゲソモン(120) [4] | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≥40, mistakes≤3 | ダゴモン(128) [5] |
|  | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≥40, mistakes≥4 | マリンデビモン(127) [5] |
|  | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≤39, mistakes≤3 | アノマロカリモン(125) [5] |
|  | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=アルカディモン成長期(394) AND advanceEvo AND battles≥40, mistakes≤3 | アルカディモン完全体(396) [5] |
|  | pastEvo[3]=アルカディモン成長期(394) AND advanceEvo AND battles≥40, mistakes≥4 | キメラモン(197) [5] |
|  | pastEvo[3]=アルカディモン成長期(394) AND advanceEvo AND battles≤39, mistakes≤3 | マリンデビモン(127) [5] |
|  | pastEvo[3]=アルカディモン成長期(394) AND advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| オクタモン(121) [4] | advanceEvo AND battles≥40, mistakes≤3 | ダゴモン(128) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | マリンデビモン(127) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | アノマロカリモン(125) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
| ズドモン(122) [5] | advanceEvo AND battles≥80, mistakes≤2 | ヴァイクモン(180) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | プレシオモン(131) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | マリンエンジェモン(129) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
| ホエーモン(123) [5] | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≥80, mistakes≤2 | ヴァイクモン(180) [6] |
|  | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≥80, mistakes≥3 | プレシオモン(131) [6] |
|  | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≤79, mistakes≤2 | マリンエンジェモン(129) [6] |
|  | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=スイムモン(719) AND advanceEvo AND battles≥80, mistakes≤2 | ネプトゥーンモン(202) [6] |
|  | pastEvo[3]=スイムモン(719) AND advanceEvo AND battles≥80, mistakes≥3 | メタルシードラモン(130) [6] |
|  | pastEvo[3]=スイムモン(719) AND advanceEvo AND battles≤79, mistakes≤2 | イーバモン(186) [6] |
|  | pastEvo[3]=スイムモン(719) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≥80, mistakes≤2 | サーフィモン(718) [6] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≥80, mistakes≥3 | スプラッシュモン(711) [10] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≤79, mistakes≤2 | プレシオモン(131) [6] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| メガシードラモン(124) [5] | pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≥80, mistakes≤2 | メタルシードラモン(130) [6] |
|  | pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≥80, mistakes≥3 | ムゲンドラモン(71) [6] |
|  | pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≤79, mistakes≤2 | バッカスモン(713) [6] |
|  | pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
|  | pastEvo[3]=スイムモン(719) AND advanceEvo AND battles≥80, mistakes≤2 | ネプトゥーンモン(202) [6] |
|  | pastEvo[3]=スイムモン(719) AND advanceEvo AND battles≥80, mistakes≥3 | メタルシードラモン(130) [6] |
|  | pastEvo[3]=スイムモン(719) AND advanceEvo AND battles≤79, mistakes≤2 | イーバモン(186) [6] |
|  | pastEvo[3]=スイムモン(719) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| アノマロカリモン(125) [5] | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≥80, mistakes≤2 | プクモン(132) [6] |
|  | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≥80, mistakes≥3 | リヴァイアモン(203) [6] |
|  | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≤79, mistakes≤2 | サーフィモン(718) [6] |
|  | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≥80, mistakes≤2 | サーフィモン(718) [6] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≥80, mistakes≥3 | スプラッシュモン(711) [10] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≤79, mistakes≤2 | プレシオモン(131) [6] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| ハンギョモン(126) [5] | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≥80, mistakes≤2 | サーフィモン(718) [6] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≥80, mistakes≥3 | スプラッシュモン(711) [10] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≤79, mistakes≤2 | プレシオモン(131) [6] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≥80, mistakes≤2 | スプラッシュモン(711) [10] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≥80, mistakes≥3 | ドルビックモン(468) [10] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≤79, mistakes≤2 | キャノンドラモン(192) [6] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| マリンデビモン(127) [5] | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≥80, mistakes≤2 | プクモン(132) [6] |
|  | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≥80, mistakes≥3 | リヴァイアモン(203) [6] |
|  | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≤79, mistakes≤2 | サーフィモン(718) [6] |
|  | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=アルカディモン成長期(394) AND advanceEvo AND battles≥80, mistakes≤2 | アルカディモン究極体(397) [6] |
|  | pastEvo[3]=アルカディモン成長期(394) AND advanceEvo AND battles≥80, mistakes≥3 | デスモン(193) [6] |
|  | pastEvo[3]=アルカディモン成長期(394) AND advanceEvo AND battles≤79, mistakes≤2 | リヴァイアモン(203) [6] |
|  | pastEvo[3]=アルカディモン成長期(394) AND advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| ダゴモン(128) [5] | advanceEvo AND battles≥80, mistakes≤2 | プクモン(132) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | リヴァイアモン(203) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | サーフィモン(718) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
| コロモン(133) [2] | pastEvo[0]=デジタマ（No.736）(736) AND training>5 | ハックモン(721) [3] |
|  | pastEvo[0]=デジタマ（No.736）(736) AND NOT training>5 | アグモン(77) [3] |
|  | pastEvo[0]=デジタマ（No.24）(24) AND lucemon flag | ルーチェモン(233) [3] |
|  | pastEvo[0]=デジタマ（No.24）(24) AND impmon flag | インプモン(194) [3] |
|  | pastEvo[0]=デジタマ（No.24）(24) AND care mistakes 0-2 | アグモン(77) [3] |
|  | pastEvo[0]=デジタマ（No.24）(24) AND care mistakes 3-5 | ベタモン(134) [3] |
|  | pastEvo[0]=デジタマ（No.24）(24) AND care mistakes 6+ | アルマジモン(309) [3] |
|  | pastEvo[0]=other | — (no evolution) |
| ベタモン(134) [3] | training≥25, mistakes≤3 | シードラモン(117) [4] |
|  | training≥25, mistakes≥4 | エアドラモン(136) [4] |
|  | training≤24, mistakes≤3 | タスクモン(168) [4] |
|  | training≤24, mistakes≥4 | ヌメモン(137) [4] |
| ティラノモン(135) [4] | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≥40, mistakes≤3 | メタルグレイモン(62) [5] |
|  | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≥40, mistakes≥4 | エアロブイドラモン(41) [5] |
|  | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≤39, mistakes≤3 | メタルティラノモン(172) [5] |
|  | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
|  | pastEvo[3]=ギルモン(353) AND advanceEvo AND battles≥40, mistakes≤3 | メガログラウモン(355) [5] |
|  | pastEvo[3]=ギルモン(353) AND advanceEvo AND battles≥40, mistakes≥4 | マスターティラノモン(380) [5] |
|  | pastEvo[3]=ギルモン(353) AND advanceEvo AND battles≤39, mistakes≤3 | タンクドラモン(287) [5] |
|  | pastEvo[3]=ギルモン(353) AND advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| エアドラモン(136) [4] | pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≥40, mistakes≤3 | メガシードラモン(124) [5] |
|  | pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≥40, mistakes≥4 | メガドラモン(67) [5] |
|  | pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≤39, mistakes≤3 | エクスティラノモン(144) [5] |
|  | pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≥40, mistakes≤3 | ウイングドラモン(341) [5] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≥40, mistakes≥4 | グラウンドラモン(344) [5] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≤39, mistakes≤3 | メガドラモン(67) [5] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| ヌメモン(137) [4] | advanceEvo AND pastEvo[3]=アグモン(77) AND advanceEvo AND battles≥40, mistakes≤3 | メタルグレイモン(62) [5] |
|  | advanceEvo AND pastEvo[3]=アグモン(77) AND advanceEvo AND battles≥40, mistakes≥4 | エアロブイドラモン(41) [5] |
|  | advanceEvo AND pastEvo[3]=アグモン(77) AND advanceEvo AND battles≤39, mistakes≤3 | メタルティラノモン(172) [5] |
|  | advanceEvo AND pastEvo[3]=アグモン(77) AND advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
|  | advanceEvo AND pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≥40, mistakes≤3 | メガシードラモン(124) [5] |
|  | advanceEvo AND pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≥40, mistakes≥4 | メガドラモン(67) [5] |
|  | advanceEvo AND pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≤39, mistakes≤3 | エクスティラノモン(144) [5] |
|  | advanceEvo AND pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
|  | advanceEvo AND pastEvo[3]=アルマジモン(309) AND advanceEvo AND battles≥40, mistakes≤3 | ブラキモン(370) [5] |
|  | advanceEvo AND pastEvo[3]=アルマジモン(309) AND advanceEvo AND battles≥40, mistakes≥4 | ギロモン(155) [5] |
|  | advanceEvo AND pastEvo[3]=アルマジモン(309) AND advanceEvo AND battles≤39, mistakes≤3 | スーパースターモン(179) [5] |
|  | advanceEvo AND pastEvo[3]=アルマジモン(309) AND advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
|  | advanceEvo AND pastEvo[3]=テントモン(91) AND advanceEvo AND battles≥40, mistakes≤3 | アトラーカブテリモン（赤）(100) [5] |
|  | advanceEvo AND pastEvo[3]=テントモン(91) AND advanceEvo AND battles≥40, mistakes≥4 | オオクワモン(104) [5] |
|  | advanceEvo AND pastEvo[3]=テントモン(91) AND advanceEvo AND battles≤39, mistakes≤3 | ジャガモン(101) [5] |
|  | advanceEvo AND pastEvo[3]=テントモン(91) AND advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
|  | advanceEvo AND pastEvo[3]=ゴツモン(92) AND advanceEvo AND battles≥40, mistakes≤3 | インセキモン(237) [5] |
|  | advanceEvo AND pastEvo[3]=ゴツモン(92) AND advanceEvo AND battles≥40, mistakes≥4 | ビッグマメモン(66) [5] |
|  | advanceEvo AND pastEvo[3]=ゴツモン(92) AND advanceEvo AND battles≤39, mistakes≤3 | トリケラモン(102) [5] |
|  | advanceEvo AND pastEvo[3]=ゴツモン(92) AND advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
|  | advanceEvo AND pastEvo[3]=コカブテリモン(305) AND advanceEvo AND battles≥40, mistakes≤3 | メタリフェクワガーモン(307) [5] |
|  | advanceEvo AND pastEvo[3]=コカブテリモン(305) AND advanceEvo AND battles≥40, mistakes≥4 | サイバードラモン(64) [5] |
|  | advanceEvo AND pastEvo[3]=コカブテリモン(305) AND advanceEvo AND battles≤39, mistakes≤3 | スコピオモン(676) [5] |
|  | advanceEvo AND pastEvo[3]=コカブテリモン(305) AND advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
|  | advanceEvo AND pastEvo[3]=ガオモン(242) AND advanceEvo AND battles≥40, mistakes≤3 | マッハガオガモン(244) [5] |
|  | advanceEvo AND pastEvo[3]=ガオモン(242) AND advanceEvo AND battles≥40, mistakes≥4 | ワーガルルモン(14) [5] |
|  | advanceEvo AND pastEvo[3]=ガオモン(242) AND advanceEvo AND battles≤39, mistakes≤3 | ミノタルモン(680) [4] |
|  | advanceEvo AND pastEvo[3]=ガオモン(242) AND advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
|  | advanceEvo AND pastEvo[3]=ベアモン(716) AND advanceEvo AND battles≥40, mistakes≤3 | グラップレオモン(201) [5] |
|  | advanceEvo AND pastEvo[3]=ベアモン(716) AND advanceEvo AND battles≥40, mistakes≥4 | ケルベロモン(303) [5] |
|  | advanceEvo AND pastEvo[3]=ベアモン(716) AND advanceEvo AND battles≤39, mistakes≤3 | パンダモン(735) [5] |
|  | advanceEvo AND pastEvo[3]=ベアモン(716) AND advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
|  | advanceEvo AND pastEvo[3]=レオルモン(293) AND advanceEvo AND battles≥40, mistakes≤3 | ローダーレオモン(295) [5] |
|  | advanceEvo AND pastEvo[3]=レオルモン(293) AND advanceEvo AND battles≥40, mistakes≥4 | パンジャモン(369) [5] |
|  | advanceEvo AND pastEvo[3]=レオルモン(293) AND advanceEvo AND battles≤39, mistakes≤3 | ナイトモン(65) [5] |
|  | advanceEvo AND pastEvo[3]=レオルモン(293) AND advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
|  | advanceEvo AND pastEvo[3]=チューモン(729) AND advanceEvo AND battles≥40, mistakes≤3 | エテモン(156) [5] |
|  | advanceEvo AND pastEvo[3]=チューモン(729) AND advanceEvo AND battles≥40, mistakes≥4 | デジタマモン(161) [5] |
|  | advanceEvo AND pastEvo[3]=チューモン(729) AND advanceEvo AND battles≤39, mistakes≤3 | ワルもんざえモン(68) [5] |
|  | advanceEvo AND pastEvo[3]=チューモン(729) AND advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
|  | advanceEvo AND pastEvo[3]=other | — (no evolution) |
| もんざえモン(139) [5] | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≥80, mistakes≤2 | ウォーグレイモン(69) [6] |
|  | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≥80, mistakes≥3 | アルフォースブイドラモン(183) [6] |
|  | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≤79, mistakes≤2 | ラストティラノモン(691) [6] |
|  | pastEvo[3]=アグモン(77) AND advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
|  | pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≥80, mistakes≤2 | メタルシードラモン(130) [6] |
|  | pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≥80, mistakes≥3 | ムゲンドラモン(71) [6] |
|  | pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≤79, mistakes≤2 | バッカスモン(713) [6] |
|  | pastEvo[3]=ベタモン(134) AND advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
|  | pastEvo[3]=アルマジモン(309) AND advanceEvo AND battles≥80, mistakes≤2 | オレーグモン(701) [10] |
|  | pastEvo[3]=アルマジモン(309) AND advanceEvo AND battles≥80, mistakes≥3 | クレニアムモン(692) [6] |
|  | pastEvo[3]=アルマジモン(309) AND advanceEvo AND battles≤79, mistakes≤2 | プリンスマメモン(178) [6] |
|  | pastEvo[3]=アルマジモン(309) AND advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
|  | pastEvo[3]=テントモン(91) AND advanceEvo AND battles≥80, mistakes≤2 | ヘラクルカブテリモン(106) [6] |
|  | pastEvo[3]=テントモン(91) AND advanceEvo AND battles≥80, mistakes≥3 | グランクワガーモン(212) [6] |
|  | pastEvo[3]=テントモン(91) AND advanceEvo AND battles≤79, mistakes≤2 | エルドラディモン(364) [6] |
|  | pastEvo[3]=テントモン(91) AND advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
|  | pastEvo[3]=ゴツモン(92) AND advanceEvo AND battles≥80, mistakes≤2 | ブラストモン(238) [10] |
|  | pastEvo[3]=ゴツモン(92) AND advanceEvo AND battles≥80, mistakes≥3 | バンチョーゴーレモン(714) [6] |
|  | pastEvo[3]=ゴツモン(92) AND advanceEvo AND battles≤79, mistakes≤2 | デッカードラモン(707) [10] |
|  | pastEvo[3]=ゴツモン(92) AND advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
|  | pastEvo[3]=コカブテリモン(305) AND advanceEvo AND battles≥80, mistakes≤2 | タイラントカブテリモン(308) [6] |
|  | pastEvo[3]=コカブテリモン(305) AND advanceEvo AND battles≥80, mistakes≥3 | ガンドラモン(703) [6] |
|  | pastEvo[3]=コカブテリモン(305) AND advanceEvo AND battles≤79, mistakes≤2 | ザミエールモン(699) [10] |
|  | pastEvo[3]=コカブテリモン(305) AND advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
|  | pastEvo[3]=ガオモン(242) AND advanceEvo AND battles≥80, mistakes≤2 | ミラージュガオガモン(245) [6] |
|  | pastEvo[3]=ガオモン(242) AND advanceEvo AND battles≥80, mistakes≥3 | メタルガルルモン(70) [6] |
|  | pastEvo[3]=ガオモン(242) AND advanceEvo AND battles≤79, mistakes≤2 | カリスモン(681) [6] |
|  | pastEvo[3]=ガオモン(242) AND advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
|  | pastEvo[3]=ベアモン(716) AND advanceEvo AND battles≥80, mistakes≤2 | マルスモン(314) [6] |
|  | pastEvo[3]=ベアモン(716) AND advanceEvo AND battles≥80, mistakes≥3 | アヌビモン(304) [6] |
|  | pastEvo[3]=ベアモン(716) AND advanceEvo AND battles≤79, mistakes≤2 | ジジモン(722) [6] |
|  | pastEvo[3]=ベアモン(716) AND advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
|  | pastEvo[3]=レオルモン(293) AND advanceEvo AND battles≥80, mistakes≤2 | バンチョーレオモン(296) [6] |
|  | pastEvo[3]=レオルモン(293) AND advanceEvo AND battles≥80, mistakes≥3 | サーベルレオモン(108) [6] |
|  | pastEvo[3]=レオルモン(293) AND advanceEvo AND battles≤79, mistakes≤2 | ロードナイトモン(190) [6] |
|  | pastEvo[3]=レオルモン(293) AND advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| ユキダルモン(142) [4] | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≥40, mistakes≤3 | ズドモン(122) [5] |
|  | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≥40, mistakes≥4 | ホエーモン(123) [5] |
|  | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≤39, mistakes≤3 | ピッコロモン(103) [5] |
|  | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=ルナモン(256) AND advanceEvo AND battles≥40, mistakes≤3 | クレシェモン(258) [5] |
|  | pastEvo[3]=ルナモン(256) AND advanceEvo AND battles≥40, mistakes≥4 | エンジェウーモン(87) [5] |
|  | pastEvo[3]=ルナモン(256) AND advanceEvo AND battles≤39, mistakes≤3 | ピッコロモン(103) [5] |
|  | pastEvo[3]=ルナモン(256) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| スカルグレイモン(143) [5] | advanceEvo | ブラックウォーグレイモン(184) [6] |
| エクスティラノモン(144) [5] | advanceEvo AND battles≥80, mistakes≤2 | メタルシードラモン(130) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | ムゲンドラモン(71) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | バッカスモン(713) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
| ケンタルモン(150) [4] | pastEvo[3]=レオルモン(293) AND advanceEvo AND battles≥40, mistakes≤3 | ローダーレオモン(295) [5] |
|  | pastEvo[3]=レオルモン(293) AND advanceEvo AND battles≥40, mistakes≥4 | パンジャモン(369) [5] |
|  | pastEvo[3]=レオルモン(293) AND advanceEvo AND battles≤39, mistakes≤3 | ナイトモン(65) [5] |
|  | pastEvo[3]=レオルモン(293) AND advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
|  | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≥40, mistakes≤3 | キュウキモン(733) [5] |
|  | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≥40, mistakes≥4 | ナイトモン(65) [5] |
|  | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≤39, mistakes≤3 | アシュラモン(84) [5] |
|  | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| オーガモン(151) [4] | advanceEvo AND battles≥40, mistakes≤3 | エテモン(156) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | デジタマモン(161) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ワルもんざえモン(68) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
| シェルモン(152) [4] | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≥40, mistakes≤3 | ダゴモン(128) [5] |
|  | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≥40, mistakes≥4 | マリンデビモン(127) [5] |
|  | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≤39, mistakes≤3 | アノマロカリモン(125) [5] |
|  | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≥40, mistakes≤3 | アノマロカリモン(125) [5] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≥40, mistakes≥4 | ハンギョモン(126) [5] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≤39, mistakes≤3 | ホエーモン(123) [5] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| ドリモゲモン(153) [4] | advanceEvo AND battles≥40, mistakes≤3 | ブラキモン(370) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | ギロモン(155) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | スーパースターモン(179) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
| スカモン(154) [4] | advanceEvo AND battles≥40, mistakes≤3 | エテモン(156) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | デジタマモン(161) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ワルもんざえモン(68) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
| ギロモン(155) [5] | advanceEvo AND battles≥80, mistakes≤2 | オレーグモン(701) [10] |
|  | advanceEvo AND battles≥80, mistakes≥3 | クレニアムモン(692) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | プリンスマメモン(178) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
| エテモン(156) [5] | advanceEvo AND battles≥80, mistakes≤2 | メタルエテモン(109) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | タイタモン(689) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | デビタマモン(185) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
| モジャモン(159) [4] | advanceEvo AND battles≥40, mistakes≤3 | グラップレオモン(201) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | ケルベロモン(303) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | パンダモン(735) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
| デジタマモン(161) [5] | advanceEvo AND battles≥80, mistakes≤2 | メタルエテモン(109) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | タイタモン(689) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | デビタマモン(185) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
| ガジモン(163) [3] | training≥25, mistakes≤3 | ダークティラノモン(165) [4] |
|  | training≥25, mistakes≥4 | アイスデビモン(725) [4] |
|  | training≤24, mistakes≤3 | ガオガモン(243) [4] |
|  | training≤24, mistakes≥4 | ドッグモン(410) [4] |
| ギザモン(164) [3] | training≥25, mistakes≤3 | エビドラモン(119) [4] |
|  | training≥25, mistakes≥4 | サイクロモン(166) [4] |
|  | training≤24, mistakes≤3 | デビドラモン(167) [4] |
|  | training≤24, mistakes≥4 | カラツキヌメモン(175) [4] |
| ダークティラノモン(165) [4] | advanceEvo AND battles≥40, mistakes≤3 | メタルティラノモン(172) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | ブルーメラモン(717) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | マッハガオガモン(244) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
| サイクロモン(166) [4] | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≥40, mistakes≤3 | ハンギョモン(126) [5] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≥40, mistakes≥4 | オロチモン(467) [5] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≤39, mistakes≤3 | ギガドラモン(658) [5] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≥40, mistakes≤3 | サイバードラモン(64) [5] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≥40, mistakes≥4 | オロチモン(467) [5] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≤39, mistakes≤3 | ギガドラモン(658) [5] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| デビドラモン(167) [4] | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≥40, mistakes≤3 | サイバードラモン(64) [5] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≥40, mistakes≥4 | オロチモン(467) [5] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≤39, mistakes≤3 | ギガドラモン(658) [5] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≥40, mistakes≤3 | ハンギョモン(126) [5] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≥40, mistakes≥4 | オロチモン(467) [5] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≤39, mistakes≤3 | ギガドラモン(658) [5] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≥40, mistakes≤3 | ヴァンデモン(17) [5] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≥40, mistakes≥4 | ギガドラモン(658) [5] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≤39, mistakes≤3 | アルケニモン(419) [5] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| タスクモン(168) [4] | advanceEvo AND battles≥40, mistakes≤3 | メガシードラモン(124) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | メガドラモン(67) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | エクスティラノモン(144) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
| デルタモン(170) [4] | advanceEvo AND battles≥40, mistakes≤3 | アルカディモン完全体(396) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | キメラモン(197) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | マリンデビモン(127) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
| メタルティラノモン(172) [5] | pastEvo[4]=ティラノモン(135) AND advanceEvo AND battles≥80, mistakes≤2 | ウォーグレイモン(69) [6] |
|  | pastEvo[4]=ティラノモン(135) AND advanceEvo AND battles≥80, mistakes≥3 | アルフォースブイドラモン(183) [6] |
|  | pastEvo[4]=ティラノモン(135) AND advanceEvo AND battles≤79, mistakes≤2 | ラストティラノモン(691) [6] |
|  | pastEvo[4]=ティラノモン(135) AND advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
|  | pastEvo[4]=ダークティラノモン(165) AND advanceEvo AND battles≥80, mistakes≤2 | ムゲンドラモン(71) [6] |
|  | pastEvo[4]=ダークティラノモン(165) AND advanceEvo AND battles≥80, mistakes≥3 | グラビモン(702) [10] |
|  | pastEvo[4]=ダークティラノモン(165) AND advanceEvo AND battles≤79, mistakes≤2 | ミラージュガオガモン(245) [6] |
|  | pastEvo[4]=ダークティラノモン(165) AND advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
|  | pastEvo[4]=other | — (no evolution) |
| ナノモン(173) [5] | advanceEvo AND battles≥80, mistakes≤2 | ネプトゥーンモン(202) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | メタルシードラモン(130) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | イーバモン(186) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
| カラツキヌメモン(175) [4] | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≥40, mistakes≤3 | ズドモン(122) [5] |
|  | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≥40, mistakes≥4 | ホエーモン(123) [5] |
|  | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≤39, mistakes≤3 | ピッコロモン(103) [5] |
|  | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=スイムモン(719) AND advanceEvo AND battles≥40, mistakes≤3 | ホエーモン(123) [5] |
|  | pastEvo[3]=スイムモン(719) AND advanceEvo AND battles≥40, mistakes≥4 | メガシードラモン(124) [5] |
|  | pastEvo[3]=スイムモン(719) AND advanceEvo AND battles≤39, mistakes≤3 | ナノモン(173) [5] |
|  | pastEvo[3]=スイムモン(719) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≥40, mistakes≤3 | ダゴモン(128) [5] |
|  | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≥40, mistakes≥4 | マリンデビモン(127) [5] |
|  | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≤39, mistakes≤3 | アノマロカリモン(125) [5] |
|  | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≥40, mistakes≤3 | シャウジンモン(254) [5] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≥40, mistakes≥4 | ジャガモン(101) [5] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≤39, mistakes≤3 | スーパースターモン(179) [5] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≥40, mistakes≤3 | アノマロカリモン(125) [5] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≥40, mistakes≥4 | ハンギョモン(126) [5] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≤39, mistakes≤3 | ホエーモン(123) [5] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≥40, mistakes≤3 | ハンギョモン(126) [5] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≥40, mistakes≥4 | オロチモン(467) [5] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≤39, mistakes≤3 | ギガドラモン(658) [5] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=ルナモン(256) AND advanceEvo AND battles≥40, mistakes≤3 | クレシェモン(258) [5] |
|  | pastEvo[3]=ルナモン(256) AND advanceEvo AND battles≥40, mistakes≥4 | エンジェウーモン(87) [5] |
|  | pastEvo[3]=ルナモン(256) AND advanceEvo AND battles≤39, mistakes≤3 | ピッコロモン(103) [5] |
|  | pastEvo[3]=ルナモン(256) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≥40, mistakes≤3 | トノサマゲコモン(105) [5] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≥40, mistakes≥4 | オオクワモン(104) [5] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≤39, mistakes≤3 | シャウジンモン(254) [5] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=コエモン(731) AND advanceEvo AND battles≥40, mistakes≤3 | キャプテンフックモン(685) [5] |
|  | pastEvo[3]=コエモン(731) AND advanceEvo AND battles≥40, mistakes≥4 | マンモン(13) [5] |
|  | pastEvo[3]=コエモン(731) AND advanceEvo AND battles≤39, mistakes≤3 | ジャガモン(101) [5] |
|  | pastEvo[3]=コエモン(731) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| ブラックキングヌメモン(176) [5] | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≥80, mistakes≤2 | ヴァイクモン(180) [6] |
|  | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≥80, mistakes≥3 | プレシオモン(131) [6] |
|  | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≤79, mistakes≤2 | マリンエンジェモン(129) [6] |
|  | pastEvo[3]=ゴマモン(112) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=スイムモン(719) AND advanceEvo AND battles≥80, mistakes≤2 | ネプトゥーンモン(202) [6] |
|  | pastEvo[3]=スイムモン(719) AND advanceEvo AND battles≥80, mistakes≥3 | メタルシードラモン(130) [6] |
|  | pastEvo[3]=スイムモン(719) AND advanceEvo AND battles≤79, mistakes≤2 | イーバモン(186) [6] |
|  | pastEvo[3]=スイムモン(719) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≥80, mistakes≤2 | プクモン(132) [6] |
|  | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≥80, mistakes≥3 | リヴァイアモン(203) [6] |
|  | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≤79, mistakes≤2 | サーフィモン(718) [6] |
|  | pastEvo[3]=シャコモン(114) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≥80, mistakes≤2 | ジャンボガメモン(255) [6] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≥80, mistakes≥3 | エルドラディモン(364) [6] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≤79, mistakes≤2 | プリンスマメモン(178) [6] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≥80, mistakes≤2 | サーフィモン(718) [6] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≥80, mistakes≥3 | スプラッシュモン(711) [10] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≤79, mistakes≤2 | プレシオモン(131) [6] |
|  | pastEvo[3]=ガニモン(113) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≥80, mistakes≤2 | スプラッシュモン(711) [10] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≥80, mistakes≥3 | ドルビックモン(468) [10] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≤79, mistakes≤2 | キャノンドラモン(192) [6] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=ルナモン(256) AND advanceEvo AND battles≥80, mistakes≤2 | ディアナモン(259) [6] |
|  | pastEvo[3]=ルナモン(256) AND advanceEvo AND battles≥80, mistakes≥3 | ホーリードラモン（No.107）(107) [6] |
|  | pastEvo[3]=ルナモン(256) AND advanceEvo AND battles≤79, mistakes≤2 | マリンエンジェモン(129) [6] |
|  | pastEvo[3]=ルナモン(256) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≥80, mistakes≤2 | プクモン(132) [6] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≥80, mistakes≥3 | グランクワガーモン(212) [6] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≤79, mistakes≤2 | ジャンボガメモン(255) [6] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=コエモン(731) AND advanceEvo AND battles≥80, mistakes≤2 | オレーグモン(701) [10] |
|  | pastEvo[3]=コエモン(731) AND advanceEvo AND battles≥80, mistakes≥3 | スカルマンモン(20) [6] |
|  | pastEvo[3]=コエモン(731) AND advanceEvo AND battles≤79, mistakes≤2 | エルドラディモン(364) [6] |
|  | pastEvo[3]=コエモン(731) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| スーパースターモン(179) [5] | pastEvo[3]=アルマジモン(309) AND advanceEvo AND battles≥80, mistakes≤2 | オレーグモン(701) [10] |
|  | pastEvo[3]=アルマジモン(309) AND advanceEvo AND battles≥80, mistakes≥3 | クレニアムモン(692) [6] |
|  | pastEvo[3]=アルマジモン(309) AND advanceEvo AND battles≤79, mistakes≤2 | プリンスマメモン(178) [6] |
|  | pastEvo[3]=アルマジモン(309) AND advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≥80, mistakes≤2 | ジャンボガメモン(255) [6] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≥80, mistakes≥3 | エルドラディモン(364) [6] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≤79, mistakes≤2 | プリンスマメモン(178) [6] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| インプモン(194) [3] | advanceEvo | ベルゼブモン(195) [6] |
| ベルゼブモン(195) [6] | ultEvo(battles≥100, mistakes≤1) AND care mistakes<2 | ベルゼブモン：ブラストモード(215) [6] |
|  | ultEvo(battles≥100, mistakes≤1) AND NOT care mistakes<2 | — (no evolution) |
|  | NOT ultEvo(battles≥100, mistakes≤1) | — (no evolution) |
| キメラモン(197) [5] | advanceEvo AND battles≥80, mistakes≤2 | アルカディモン究極体(397) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | デスモン(193) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | リヴァイアモン(203) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
| ミレニアモン(198) [6] | advanceEvo | ムーンミレニアモン(199) [6] |
| ムーンミレニアモン(199) [6] | ultEvo(battles≥100, mistakes≤1) AND care mistakes<2 | ズィードミレニアモン(200) [6] |
|  | ultEvo(battles≥100, mistakes≤1) AND NOT care mistakes<2 | — (no evolution) |
|  | NOT ultEvo(battles≥100, mistakes≤1) | — (no evolution) |
| グラップレオモン(201) [5] | advanceEvo AND battles≥80, mistakes≤2 | マルスモン(314) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | アヌビモン(304) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | ジジモン(722) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
| ブイモン(204) [3] | training≥25, mistakes≤3 | エクスブイモン(205) [4] |
|  | training≥25, mistakes≥4 | ブイドラモン(34) [4] |
|  | training≤24, mistakes≤3 | コアドラモン（青）(340) [4] |
|  | training≤24, mistakes≥4 | オメカモン(371) [4] |
| エクスブイモン(205) [4] | advanceEvo AND battles≥40, mistakes≤3 | エアロブイドラモン(41) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | エアロブイドラモン(41) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ウイングドラモン(341) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
| パイルドラモン(206) [5] | advanceEvo | インペリアルドラモン：ドラゴンモード(207) [6] |
| クラモン(218) [1] | training>5 | ツメモン(219) [2] |
|  | NOT training>5 AND training>2 | アルカディモン幼年期(393) [2] |
|  | NOT training>5 AND NOT training>2 | チョコモン(728) [2] |
| ツメモン(219) [2] | lucemon flag | ルーチェモン(233) [3] |
|  | impmon flag | インプモン(194) [3] |
|  | care mistakes 0-2 | ケラモン(220) [3] |
|  | care mistakes 3-5 | ドラクモン(382) [3] |
|  | care mistakes 6+ | ツカイモン(654) [3] |
| ケラモン(220) [3] | training≥25, mistakes≤3 | クリサリモン(221) [4] |
|  | training≥25, mistakes≥4 | イビルモン(403) [4] |
|  | training≤24, mistakes≤3 | バケモン(11) [4] |
|  | training≤24, mistakes≥4 | ドッグモン(410) [4] |
| クリサリモン(221) [4] | advanceEvo AND battles≥40, mistakes≤3 | インフェルモン(222) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | スカルサタモン(404) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ファントモン(18) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
| インフェルモン(222) [5] | advanceEvo AND battles≥80, mistakes≤2 | ディアボロモン(223) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | バルバモン(405) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | ピエモン(22) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
| デジタマ（No.227）(227) [0] | hatch | ドドモン(321) [1] |
| デジタマ（No.228）(228) [0] | hatch | クラモン(218) [1] |
| ルーチェモン(233) [3] | advanceEvo | ルーチェモン：フォールダウンモード(234) [5] |
|  | advanceEvo failed/unavailable | ダルクモン(414) [4] |
| ルーチェモン：フォールダウンモード(234) [5] | advanceEvo | ルーチェモン：サタンモード(235) [6] |
| アイスモン(236) [4] | advanceEvo AND battles≥40, mistakes≤3 | インセキモン(237) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | ビッグマメモン(66) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | トリケラモン(102) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
| インセキモン(237) [5] | advanceEvo AND battles≥80, mistakes≤2 | ブラストモン(238) [10] |
|  | advanceEvo AND battles≥80, mistakes≥3 | バンチョーゴーレモン(714) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | デッカードラモン(707) [10] |
|  | advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
| ガオモン(242) [3] | training≥25, mistakes≤3 | ガオガモン(243) [4] |
|  | training≥25, mistakes≥4 | ガルルモン(7) [4] |
|  | training≤24, mistakes≤3 | ファングモン(679) [4] |
|  | training≤24, mistakes≥4 | ヌメモン(137) [4] |
| ガオガモン(243) [4] | pastEvo[3]=ガオモン(242) AND advanceEvo AND battles≥40, mistakes≤3 | マッハガオガモン(244) [5] |
|  | pastEvo[3]=ガオモン(242) AND advanceEvo AND battles≥40, mistakes≥4 | ワーガルルモン(14) [5] |
|  | pastEvo[3]=ガオモン(242) AND advanceEvo AND battles≤39, mistakes≤3 | ミノタルモン(680) [4] |
|  | pastEvo[3]=ガオモン(242) AND advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
|  | pastEvo[3]=ガジモン(163) AND advanceEvo AND battles≥40, mistakes≤3 | メタルティラノモン(172) [5] |
|  | pastEvo[3]=ガジモン(163) AND advanceEvo AND battles≥40, mistakes≥4 | ブルーメラモン(717) [5] |
|  | pastEvo[3]=ガジモン(163) AND advanceEvo AND battles≤39, mistakes≤3 | マッハガオガモン(244) [5] |
|  | pastEvo[3]=ガジモン(163) AND advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| マッハガオガモン(244) [5] | pastEvo[3]=ガオモン(242) AND advanceEvo AND battles≥80, mistakes≤2 | ミラージュガオガモン(245) [6] |
|  | pastEvo[3]=ガオモン(242) AND advanceEvo AND battles≥80, mistakes≥3 | メタルガルルモン(70) [6] |
|  | pastEvo[3]=ガオモン(242) AND advanceEvo AND battles≤79, mistakes≤2 | カリスモン(681) [6] |
|  | pastEvo[3]=ガオモン(242) AND advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
|  | pastEvo[3]=ガジモン(163) AND advanceEvo AND battles≥80, mistakes≤2 | ムゲンドラモン(71) [6] |
|  | pastEvo[3]=ガジモン(163) AND advanceEvo AND battles≥80, mistakes≥3 | グラビモン(702) [10] |
|  | pastEvo[3]=ガジモン(163) AND advanceEvo AND battles≤79, mistakes≤2 | ミラージュガオガモン(245) [6] |
|  | pastEvo[3]=ガジモン(163) AND advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| チャップモン(251) [2] | lucemon flag | ルーチェモン(233) [3] |
|  | impmon flag | インプモン(194) [3] |
|  | care mistakes 0-2 | カメモン(252) [3] |
|  | care mistakes 3-5 | ガニモン(113) [3] |
|  | care mistakes 6+ | ギザモン(164) [3] |
| カメモン(252) [3] | training≥25, mistakes≤3 | ガワッパモン(253) [4] |
|  | training≥25, mistakes≥4 | トータモン(95) [4] |
|  | training≤24, mistakes≤3 | スターモン(97) [4] |
|  | training≤24, mistakes≥4 | カラツキヌメモン(175) [4] |
| ガワッパモン(253) [4] | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≥40, mistakes≤3 | シャウジンモン(254) [5] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≥40, mistakes≥4 | ジャガモン(101) [5] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≤39, mistakes≤3 | スーパースターモン(179) [5] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≥40, mistakes≤3 | トノサマゲコモン(105) [5] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≥40, mistakes≥4 | オオクワモン(104) [5] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≤39, mistakes≤3 | シャウジンモン(254) [5] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| シャウジンモン(254) [5] | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≥80, mistakes≤2 | ジャンボガメモン(255) [6] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≥80, mistakes≥3 | エルドラディモン(364) [6] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≤79, mistakes≤2 | プリンスマメモン(178) [6] |
|  | pastEvo[3]=カメモン(252) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≥80, mistakes≤2 | プクモン(132) [6] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≥80, mistakes≥3 | グランクワガーモン(212) [6] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≤79, mistakes≤2 | ジャンボガメモン(255) [6] |
|  | pastEvo[3]=オタマモン(93) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| ルナモン(256) [3] | training≥25, mistakes≤3 | レキスモン(257) [4] |
|  | training≥25, mistakes≥4 | テイルモン(83) [4] |
|  | training≤24, mistakes≤3 | ユキダルモン(142) [4] |
|  | training≤24, mistakes≥4 | カラツキヌメモン(175) [4] |
| レキスモン(257) [4] | advanceEvo AND battles≥40, mistakes≤3 | クレシェモン(258) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | エンジェウーモン(87) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ピッコロモン(103) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
| クレシェモン(258) [5] | advanceEvo AND battles≥80, mistakes≤2 | ディアナモン(259) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | ホーリードラモン（No.107）(107) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | マリンエンジェモン(129) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
| シルフィーモン(267) [5] | advanceEvo | ヴァルキリモン(268) [6] |
| ワスプモン(282) [4] | advanceEvo AND battles≥40, mistakes≤3 | ヒシャリュウモン(337) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | キャノンビーモン(283) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | スカルバルキモン(375) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
| キャノンビーモン(283) [5] | advanceEvo AND battles≥80, mistakes≤2 | オウリュウモン(338) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | タイガーヴェスパモン(284) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | ディノタイガモン(376) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
| シールズドラモン(286) [4] | advanceEvo AND battles≥40, mistakes≤3 | メガログラウモン(355) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | マスターティラノモン(380) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | タンクドラモン(287) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
| タンクドラモン(287) [5] | advanceEvo AND battles≥80, mistakes≤2 | デュークモン(356) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | ホーリードラモン(381) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | ダークドラモン(288) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
| レオルモン(293) [3] | training≥25, mistakes≤3 | ライアモン(294) [4] |
|  | training≥25, mistakes≥4 | レオモン(80) [4] |
|  | training≤24, mistakes≤3 | ケンタルモン(150) [4] |
|  | training≤24, mistakes≥4 | ヌメモン(137) [4] |
| ライアモン(294) [4] | advanceEvo AND battles≥40, mistakes≤3 | ローダーレオモン(295) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | パンジャモン(369) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ナイトモン(65) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
| ローダーレオモン(295) [5] | advanceEvo AND battles≥80, mistakes≤2 | バンチョーレオモン(296) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | サーベルレオモン(108) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | ロードナイトモン(190) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
| ミネルヴァモン(300) [6] | advanceEvo | メルヴァモン(301) [7] |
| ドーベルモン(302) [4] | pastEvo[3]=ベアモン(716) AND advanceEvo AND battles≥40, mistakes≤3 | グラップレオモン(201) [5] |
|  | pastEvo[3]=ベアモン(716) AND advanceEvo AND battles≥40, mistakes≥4 | ケルベロモン(303) [5] |
|  | pastEvo[3]=ベアモン(716) AND advanceEvo AND battles≤39, mistakes≤3 | パンダモン(735) [5] |
|  | pastEvo[3]=ベアモン(716) AND advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
|  | pastEvo[3]=ドラクモン(382) AND advanceEvo AND battles≥40, mistakes≤3 | マタドゥルモン(384) [5] |
|  | pastEvo[3]=ドラクモン(382) AND advanceEvo AND battles≥40, mistakes≥4 | ワイズモン(470) [5] |
|  | pastEvo[3]=ドラクモン(382) AND advanceEvo AND battles≤39, mistakes≤3 | ケルベロモン(303) [5] |
|  | pastEvo[3]=ドラクモン(382) AND advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| ケルベロモン(303) [5] | pastEvo[3]=ベアモン(716) AND advanceEvo AND battles≥80, mistakes≤2 | マルスモン(314) [6] |
|  | pastEvo[3]=ベアモン(716) AND advanceEvo AND battles≥80, mistakes≥3 | アヌビモン(304) [6] |
|  | pastEvo[3]=ベアモン(716) AND advanceEvo AND battles≤79, mistakes≤2 | ジジモン(722) [6] |
|  | pastEvo[3]=ベアモン(716) AND advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
|  | pastEvo[3]=ドラクモン(382) AND advanceEvo AND battles≥80, mistakes≤2 | グランドラクモン(385) [6] |
|  | pastEvo[3]=ドラクモン(382) AND advanceEvo AND battles≥80, mistakes≥3 | ランプモン(471) [6] |
|  | pastEvo[3]=ドラクモン(382) AND advanceEvo AND battles≤79, mistakes≤2 | アヌビモン(304) [6] |
|  | pastEvo[3]=ドラクモン(382) AND advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| コカブテリモン(305) [3] | training≥25, mistakes≤3 | ブレイドクワガーモン(306) [4] |
|  | training≥25, mistakes≥4 | リボルモン(74) [4] |
|  | training≤24, mistakes≤3 | スナイモン(675) [4] |
|  | training≤24, mistakes≥4 | ヌメモン(137) [4] |
| ブレイドクワガーモン(306) [4] | advanceEvo AND battles≥40, mistakes≤3 | メタリフェクワガーモン(307) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | サイバードラモン(64) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | スコピオモン(676) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
| メタリフェクワガーモン(307) [5] | advanceEvo AND battles≥80, mistakes≤2 | タイラントカブテリモン(308) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | ガンドラモン(703) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | ザミエールモン(699) [10] |
|  | advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
| アルマジモン(309) [3] | training≥25, mistakes≤3 | アンキロモン(310) [4] |
|  | training≥25, mistakes≥4 | ドリモゲモン(153) [4] |
|  | training≤24, mistakes≤3 | スターモン(97) [4] |
|  | training≤24, mistakes≥4 | ヌメモン(137) [4] |
| アンキロモン(310) [4] | advanceEvo AND battles≥40, mistakes≤3 | ブラキモン(370) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | ギロモン(155) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | スーパースターモン(179) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
| シャッコウモン(311) [5] | advanceEvo | スラッシュエンジェモン(312) [6] |
| グリズモン(313) [4] | advanceEvo AND battles≥40, mistakes≤3 | グラップレオモン(201) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | ケルベロモン(303) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | パンダモン(735) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
| ドドモン(321) [1] | training>5 | ドリモン(322) [2] |
|  | NOT training>5 AND training>2 | ギギモン(704) [2] |
|  | NOT training>5 AND NOT training>2 | チビモン(347) [2] |
| ドリモン(322) [2] | lucemon flag | ルーチェモン(233) [3] |
|  | impmon flag | インプモン(194) [3] |
|  | care mistakes 0-2 | ドルモン(323) [3] |
|  | care mistakes 3-5 | リュウダモン(335) [3] |
|  | care mistakes 6+ | ドラコモン(339) [3] |
| ドルモン(323) [3] | training≥25, mistakes≤3 | ラプタードラモン(324) [4] |
|  | training≥25, mistakes≥4 | ドルガモン(328) [4] |
|  | training≤24, mistakes≤3 | デクスドルガモン(331) [4] |
|  | training≤24, mistakes≥4 | オメカモン(371) [4] |
| ラプタードラモン(324) [4] | advanceEvo AND battles≥40, mistakes≤3 | グレイドモン(325) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | ドルグレモン(329) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | デクスドルグレモン(332) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
| グレイドモン(325) [5] | advanceEvo AND battles≥80, mistakes≤2 | アルファモン(326) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | ドルゴラモン(330) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | デクスドルゴラモン(333) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
| ドルガモン(328) [4] | advanceEvo AND battles≥40, mistakes≤3 | グレイドモン(325) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | ドルグレモン(329) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | デクスドルグレモン(332) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
| ドルグレモン(329) [5] | advanceEvo AND battles≥80, mistakes≤2 | アルファモン(326) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | ドルゴラモン(330) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | デクスドルゴラモン(333) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
| デクスドルガモン(331) [4] | advanceEvo AND battles≥40, mistakes≤3 | グレイドモン(325) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | ドルグレモン(329) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | デクスドルグレモン(332) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
| デクスドルグレモン(332) [5] | advanceEvo AND battles≥80, mistakes≤2 | アルファモン(326) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | ドルゴラモン(330) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | デクスドルゴラモン(333) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
| リュウダモン(335) [3] | training≥25, mistakes≤3 | ギンリュウモン(336) [4] |
|  | training≥25, mistakes≥4 | ワスプモン(282) [4] |
|  | training≤24, mistakes≤3 | トブキャットモン(374) [4] |
|  | training≤24, mistakes≥4 | オメカモン(371) [4] |
| ギンリュウモン(336) [4] | advanceEvo AND battles≥40, mistakes≤3 | ヒシャリュウモン(337) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | キャノンビーモン(283) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | スカルバルキモン(375) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
| ヒシャリュウモン(337) [5] | advanceEvo AND battles≥80, mistakes≤2 | オウリュウモン(338) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | タイガーヴェスパモン(284) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | ディノタイガモン(376) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
| ドラコモン(339) [3] | training≥25, mistakes≤3 | コアドラモン（青）(340) [4] |
|  | training≥25, mistakes≥4 | コアドラモン（緑）(343) [4] |
|  | training≤24, mistakes≤3 | エアドラモン(136) [4] |
|  | training≤24, mistakes≥4 | オメカモン(371) [4] |
| コアドラモン（青）(340) [4] | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≥40, mistakes≤3 | ウイングドラモン(341) [5] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≥40, mistakes≥4 | グラウンドラモン(344) [5] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≤39, mistakes≤3 | メガドラモン(67) [5] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
|  | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≥40, mistakes≤3 | エアロブイドラモン(41) [5] |
|  | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≥40, mistakes≥4 | エアロブイドラモン(41) [5] |
|  | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≤39, mistakes≤3 | ウイングドラモン(341) [5] |
|  | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| ウイングドラモン(341) [5] | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≥80, mistakes≤2 | スレイヤードラモン(342) [6] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≥80, mistakes≥3 | ブレイクドラモン(345) [6] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≤79, mistakes≤2 | ムゲンドラモン(71) [6] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
|  | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≥80, mistakes≤2 | アルフォースブイドラモン(183) [6] |
|  | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≥80, mistakes≥3 | アルフォースブイドラモン(183) [6] |
|  | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≤79, mistakes≤2 | スレイヤードラモン(342) [6] |
|  | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| コアドラモン（緑）(343) [4] | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≥40, mistakes≤3 | ウイングドラモン(341) [5] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≥40, mistakes≥4 | グラウンドラモン(344) [5] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≤39, mistakes≤3 | メガドラモン(67) [5] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≥40, mistakes≤3 | ライズグレイモン(350) [5] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≥40, mistakes≥4 | メタルグレイモン(62) [5] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≤39, mistakes≤3 | グラウンドラモン(344) [5] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| グラウンドラモン(344) [5] | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≥80, mistakes≤2 | スレイヤードラモン(342) [6] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≥80, mistakes≥3 | ブレイクドラモン(345) [6] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≤79, mistakes≤2 | ムゲンドラモン(71) [6] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≥80, mistakes≤2 | シャイングレイモン(351) [6] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≥80, mistakes≥3 | ウォーグレイモン(69) [6] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≤79, mistakes≤2 | ブレイクドラモン(345) [6] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| チビモン(347) [2] | lucemon flag | ルーチェモン(233) [3] |
|  | impmon flag | インプモン(194) [3] |
|  | care mistakes 0-2 | ブイモン(204) [3] |
|  | care mistakes 3-5 | アグモン（2006アニメ版）(348) [3] |
|  | care mistakes 6+ | コテモン(732) [3] |
| アグモン（2006アニメ版）(348) [3] | training≥25, mistakes≤3 | ジオグレイモン(349) [4] |
|  | training≥25, mistakes≥4 | グレイモン(56) [4] |
|  | training≤24, mistakes≤3 | コアドラモン（緑）(343) [4] |
|  | training≤24, mistakes≥4 | オメカモン(371) [4] |
| ジオグレイモン(349) [4] | advanceEvo AND battles≥40, mistakes≤3 | ライズグレイモン(350) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | メタルグレイモン(62) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | グラウンドラモン(344) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
| ライズグレイモン(350) [5] | advanceEvo AND battles≥80, mistakes≤2 | シャイングレイモン(351) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | ウォーグレイモン(69) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | ブレイクドラモン(345) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
| ギルモン(353) [3] | training≥25, mistakes≤3 | グラウモン(354) [4] |
|  | training≥25, mistakes≥4 | ティラノモン(135) [4] |
|  | training≤24, mistakes≤3 | シールズドラモン(286) [4] |
|  | training≤24, mistakes≥4 | オメカモン(371) [4] |
| グラウモン(354) [4] | advanceEvo AND battles≥40, mistakes≤3 | メガログラウモン(355) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | マスターティラノモン(380) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | タンクドラモン(287) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
| メガログラウモン(355) [5] | advanceEvo AND battles≥80, mistakes≤2 | デュークモン(356) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | ホーリードラモン(381) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | ダークドラモン(288) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
| パンジャモン(369) [5] | advanceEvo AND battles≥80, mistakes≤2 | バンチョーレオモン(296) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | サーベルレオモン(108) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | ロードナイトモン(190) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
| ブラキモン(370) [5] | advanceEvo AND battles≥80, mistakes≤2 | オレーグモン(701) [10] |
|  | advanceEvo AND battles≥80, mistakes≥3 | クレニアムモン(692) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | プリンスマメモン(178) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
| オメカモン(371) [4] | pastEvo[3]=ドルモン(323) AND advanceEvo AND battles≥40, mistakes≤3 | グレイドモン(325) [5] |
|  | pastEvo[3]=ドルモン(323) AND advanceEvo AND battles≥40, mistakes≥4 | ドルグレモン(329) [5] |
|  | pastEvo[3]=ドルモン(323) AND advanceEvo AND battles≤39, mistakes≤3 | デクスドルグレモン(332) [5] |
|  | pastEvo[3]=ドルモン(323) AND advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
|  | pastEvo[3]=リュウダモン(335) AND advanceEvo AND battles≥40, mistakes≤3 | ヒシャリュウモン(337) [5] |
|  | pastEvo[3]=リュウダモン(335) AND advanceEvo AND battles≥40, mistakes≥4 | キャノンビーモン(283) [5] |
|  | pastEvo[3]=リュウダモン(335) AND advanceEvo AND battles≤39, mistakes≤3 | スカルバルキモン(375) [5] |
|  | pastEvo[3]=リュウダモン(335) AND advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≥40, mistakes≤3 | ウイングドラモン(341) [5] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≥40, mistakes≥4 | グラウンドラモン(344) [5] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≤39, mistakes≤3 | メガドラモン(67) [5] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
|  | pastEvo[3]=ギルモン(353) AND advanceEvo AND battles≥40, mistakes≤3 | メガログラウモン(355) [5] |
|  | pastEvo[3]=ギルモン(353) AND advanceEvo AND battles≥40, mistakes≥4 | マスターティラノモン(380) [5] |
|  | pastEvo[3]=ギルモン(353) AND advanceEvo AND battles≤39, mistakes≤3 | タンクドラモン(287) [5] |
|  | pastEvo[3]=ギルモン(353) AND advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≥40, mistakes≤3 | サイバードラモン(64) [5] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≥40, mistakes≥4 | オロチモン(467) [5] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≤39, mistakes≤3 | ギガドラモン(658) [5] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
|  | pastEvo[3]=コロナモン(730) AND advanceEvo AND battles≥40, mistakes≤3 | フレアモン(465) [5] |
|  | pastEvo[3]=コロナモン(730) AND advanceEvo AND battles≥40, mistakes≥4 | デスメラモン(15) [5] |
|  | pastEvo[3]=コロナモン(730) AND advanceEvo AND battles≤39, mistakes≤3 | ヴォルクドラモン(378) [5] |
|  | pastEvo[3]=コロナモン(730) AND advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
|  | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≥40, mistakes≤3 | エアロブイドラモン(41) [5] |
|  | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≥40, mistakes≥4 | エアロブイドラモン(41) [5] |
|  | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≤39, mistakes≤3 | ウイングドラモン(341) [5] |
|  | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≥40, mistakes≤3 | ライズグレイモン(350) [5] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≥40, mistakes≥4 | メタルグレイモン(62) [5] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≤39, mistakes≤3 | グラウンドラモン(344) [5] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
|  | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≥40, mistakes≤3 | キュウキモン(733) [5] |
|  | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≥40, mistakes≥4 | ナイトモン(65) [5] |
|  | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≤39, mistakes≤3 | アシュラモン(84) [5] |
|  | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| メタルファントモン(372) [5] | pastEvo[3]=ドルモン(323) AND advanceEvo AND battles≥80, mistakes≤2 | アルファモン(326) [6] |
|  | pastEvo[3]=ドルモン(323) AND advanceEvo AND battles≥80, mistakes≥3 | ドルゴラモン(330) [6] |
|  | pastEvo[3]=ドルモン(323) AND advanceEvo AND battles≤79, mistakes≤2 | デクスドルゴラモン(333) [6] |
|  | pastEvo[3]=ドルモン(323) AND advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
|  | pastEvo[3]=リュウダモン(335) AND advanceEvo AND battles≥80, mistakes≤2 | オウリュウモン(338) [6] |
|  | pastEvo[3]=リュウダモン(335) AND advanceEvo AND battles≥80, mistakes≥3 | タイガーヴェスパモン(284) [6] |
|  | pastEvo[3]=リュウダモン(335) AND advanceEvo AND battles≤79, mistakes≤2 | ディノタイガモン(376) [6] |
|  | pastEvo[3]=リュウダモン(335) AND advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≥80, mistakes≤2 | スレイヤードラモン(342) [6] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≥80, mistakes≥3 | ブレイクドラモン(345) [6] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≤79, mistakes≤2 | ムゲンドラモン(71) [6] |
|  | pastEvo[3]=ドラコモン(339) AND advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
|  | pastEvo[3]=ギルモン(353) AND advanceEvo AND battles≥80, mistakes≤2 | デュークモン(356) [6] |
|  | pastEvo[3]=ギルモン(353) AND advanceEvo AND battles≥80, mistakes≥3 | ホーリードラモン(381) [6] |
|  | pastEvo[3]=ギルモン(353) AND advanceEvo AND battles≤79, mistakes≤2 | ダークドラモン(288) [6] |
|  | pastEvo[3]=ギルモン(353) AND advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≥80, mistakes≤2 | ジャスティモン(188) [6] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≥80, mistakes≥3 | ドルビックモン(468) [10] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≤79, mistakes≤2 | キャノンドラモン(192) [6] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
|  | pastEvo[3]=コロナモン(730) AND advanceEvo AND battles≥80, mistakes≤2 | アポロモン(466) [6] |
|  | pastEvo[3]=コロナモン(730) AND advanceEvo AND battles≥80, mistakes≥3 | ボルトモン(21) [6] |
|  | pastEvo[3]=コロナモン(730) AND advanceEvo AND battles≤79, mistakes≤2 | スピノモン(379) [6] |
|  | pastEvo[3]=コロナモン(730) AND advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
|  | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≥80, mistakes≤2 | アルフォースブイドラモン(183) [6] |
|  | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≥80, mistakes≥3 | アルフォースブイドラモン(183) [6] |
|  | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≤79, mistakes≤2 | スレイヤードラモン(342) [6] |
|  | pastEvo[3]=ブイモン(204) AND advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≥80, mistakes≤2 | シャイングレイモン(351) [6] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≥80, mistakes≥3 | ウォーグレイモン(69) [6] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≤79, mistakes≤2 | ブレイクドラモン(345) [6] |
|  | pastEvo[3]=アグモン（2006アニメ版）(348) AND advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
|  | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≥80, mistakes≤2 | ゴクモン(406) [6] |
|  | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≥80, mistakes≥3 | ロードナイトモン(190) [6] |
|  | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≤79, mistakes≤2 | ザンバモン(420) [6] |
|  | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| トブキャットモン(374) [4] | advanceEvo AND battles≥40, mistakes≤3 | ヒシャリュウモン(337) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | キャノンビーモン(283) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | スカルバルキモン(375) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
| スカルバルキモン(375) [5] | advanceEvo AND battles≥80, mistakes≤2 | オウリュウモン(338) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | タイガーヴェスパモン(284) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | ディノタイガモン(376) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
| フレアリザモン(377) [4] | advanceEvo AND battles≥40, mistakes≤3 | フレアモン(465) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | デスメラモン(15) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ヴォルクドラモン(378) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
| ヴォルクドラモン(378) [5] | advanceEvo AND battles≥80, mistakes≤2 | アポロモン(466) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | ボルトモン(21) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | スピノモン(379) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
| マスターティラノモン(380) [5] | advanceEvo AND battles≥80, mistakes≤2 | デュークモン(356) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | ホーリードラモン(381) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | ダークドラモン(288) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
| ドラクモン(382) [3] | training≥25, mistakes≤3 | サングルゥモン(383) [4] |
|  | training≥25, mistakes≥4 | ソーサリモン(469) [4] |
|  | training≤24, mistakes≤3 | ドーベルモン(302) [4] |
|  | training≤24, mistakes≥4 | ドッグモン(410) [4] |
| サングルゥモン(383) [4] | advanceEvo AND battles≥40, mistakes≤3 | マタドゥルモン(384) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | ワイズモン(470) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ケルベロモン(303) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
| マタドゥルモン(384) [5] | advanceEvo AND battles≥80, mistakes≤2 | グランドラクモン(385) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | ランプモン(471) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | アヌビモン(304) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
| ロップモン(386) [3] | training≥25, mistakes≤3 | トゥルイエモン(387) [4] |
|  | training≥25, mistakes≥4 | ウェンディモン(390) [4] |
|  | training≤24, mistakes≤3 | ムシャモン(683) [4] |
|  | training≤24, mistakes≥4 | ドッグモン(410) [4] |
| トゥルイエモン(387) [4] | advanceEvo AND battles≥40, mistakes≤3 | アンティラモン(388) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | アンティラモン(391) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | アシュラモン(84) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
| アンティラモン(388) [5] | advanceEvo AND battles≥80, mistakes≤2 | ケルビモン（善）(389) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | ケルビモン（悪）(392) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | ザンバモン(420) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
| ウェンディモン(390) [4] | pastEvo[3]=ファスコモン(399) AND advanceEvo AND battles≥40, mistakes≤3 | アスタモン(401) [5] |
|  | pastEvo[3]=ファスコモン(399) AND advanceEvo AND battles≥40, mistakes≥4 | アンティラモン(391) [5] |
|  | pastEvo[3]=ファスコモン(399) AND advanceEvo AND battles≤39, mistakes≤3 | マミーモン(417) [5] |
|  | pastEvo[3]=ファスコモン(399) AND advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≥40, mistakes≤3 | アンティラモン(388) [5] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≥40, mistakes≥4 | アンティラモン(391) [5] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≤39, mistakes≤3 | アシュラモン(84) [5] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| アンティラモン(391) [5] | pastEvo[3]=ファスコモン(399) AND advanceEvo AND battles≥80, mistakes≤2 | ベルフェモン：レイジモード(402) [6] |
|  | pastEvo[3]=ファスコモン(399) AND advanceEvo AND battles≥80, mistakes≥3 | ケルビモン（悪）(392) [6] |
|  | pastEvo[3]=ファスコモン(399) AND advanceEvo AND battles≤79, mistakes≤2 | ファラオモン(418) [6] |
|  | pastEvo[3]=ファスコモン(399) AND advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≥80, mistakes≤2 | ケルビモン（善）(389) [6] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≥80, mistakes≥3 | ケルビモン（悪）(392) [6] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≤79, mistakes≤2 | ザンバモン(420) [6] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| アルカディモン幼年期(393) [2] | lucemon flag | ルーチェモン(233) [3] |
|  | impmon flag | インプモン(194) [3] |
|  | care mistakes 0-2 | アルカディモン成長期(394) [3] |
|  | care mistakes 3-5 | ファスコモン(399) [3] |
|  | care mistakes 6+ | ピコデビモン(5) [3] |
| アルカディモン成長期(394) [3] | training≥25, mistakes≤3 | アルカディモン成熟期(395) [4] |
|  | training≥25, mistakes≥4 | デルタモン(170) [4] |
|  | training≤24, mistakes≤3 | ゲソモン(120) [4] |
|  | training≤24, mistakes≥4 | ドッグモン(410) [4] |
| アルカディモン成熟期(395) [4] | advanceEvo AND battles≥40, mistakes≤3 | アルカディモン完全体(396) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | キメラモン(197) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | マリンデビモン(127) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
| アルカディモン完全体(396) [5] | advanceEvo AND battles≥80, mistakes≤2 | アルカディモン究極体(397) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | デスモン(193) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | リヴァイアモン(203) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
| ファスコモン(399) [3] | training≥25, mistakes≤3 | ポキュパモン(400) [4] |
|  | training≥25, mistakes≥4 | ウェンディモン(390) [4] |
|  | training≤24, mistakes≤3 | ソウルモン(472) [4] |
|  | training≤24, mistakes≥4 | ドッグモン(410) [4] |
| ポキュパモン(400) [4] | advanceEvo AND battles≥40, mistakes≤3 | アスタモン(401) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | アンティラモン(391) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | マミーモン(417) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
| アスタモン(401) [5] | advanceEvo AND battles≥80, mistakes≤2 | ベルフェモン：レイジモード(402) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | ケルビモン（悪）(392) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | ファラオモン(418) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
| イビルモン(403) [4] | advanceEvo AND battles≥40, mistakes≤3 | インフェルモン(222) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | スカルサタモン(404) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ファントモン(18) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
| スカルサタモン(404) [5] | advanceEvo AND battles≥80, mistakes≤2 | ディアボロモン(223) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | バルバモン(405) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | ピエモン(22) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
| ドッグモン(410) [4] | pastEvo[3]=ケラモン(220) AND advanceEvo AND battles≥40, mistakes≤3 | インフェルモン(222) [5] |
|  | pastEvo[3]=ケラモン(220) AND advanceEvo AND battles≥40, mistakes≥4 | スカルサタモン(404) [5] |
|  | pastEvo[3]=ケラモン(220) AND advanceEvo AND battles≤39, mistakes≤3 | ファントモン(18) [5] |
|  | pastEvo[3]=ケラモン(220) AND advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
|  | pastEvo[3]=ドラクモン(382) AND advanceEvo AND battles≥40, mistakes≤3 | マタドゥルモン(384) [5] |
|  | pastEvo[3]=ドラクモン(382) AND advanceEvo AND battles≥40, mistakes≥4 | ワイズモン(470) [5] |
|  | pastEvo[3]=ドラクモン(382) AND advanceEvo AND battles≤39, mistakes≤3 | ケルベロモン(303) [5] |
|  | pastEvo[3]=ドラクモン(382) AND advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
|  | pastEvo[3]=ツカイモン(654) AND advanceEvo AND battles≥40, mistakes≤3 | ホーリーエンジェモン(86) [5] |
|  | pastEvo[3]=ツカイモン(654) AND advanceEvo AND battles≥40, mistakes≥4 | ホーリーエンジェモン(86) [5] |
|  | pastEvo[3]=ツカイモン(654) AND advanceEvo AND battles≤39, mistakes≤3 | ヴァンデモン(17) [5] |
|  | pastEvo[3]=ツカイモン(654) AND advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
|  | pastEvo[3]=アルカディモン成長期(394) AND advanceEvo AND battles≥40, mistakes≤3 | アルカディモン完全体(396) [5] |
|  | pastEvo[3]=アルカディモン成長期(394) AND advanceEvo AND battles≥40, mistakes≥4 | キメラモン(197) [5] |
|  | pastEvo[3]=アルカディモン成長期(394) AND advanceEvo AND battles≤39, mistakes≤3 | マリンデビモン(127) [5] |
|  | pastEvo[3]=アルカディモン成長期(394) AND advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
|  | pastEvo[3]=ファスコモン(399) AND advanceEvo AND battles≥40, mistakes≤3 | アスタモン(401) [5] |
|  | pastEvo[3]=ファスコモン(399) AND advanceEvo AND battles≥40, mistakes≥4 | アンティラモン(391) [5] |
|  | pastEvo[3]=ファスコモン(399) AND advanceEvo AND battles≤39, mistakes≤3 | マミーモン(417) [5] |
|  | pastEvo[3]=ファスコモン(399) AND advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≥40, mistakes≤3 | ヴァンデモン(17) [5] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≥40, mistakes≥4 | ギガドラモン(658) [5] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≤39, mistakes≤3 | アルケニモン(419) [5] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≥40, mistakes≤3 | アンティラモン(388) [5] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≥40, mistakes≥4 | アンティラモン(391) [5] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≤39, mistakes≤3 | アシュラモン(84) [5] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
|  | pastEvo[3]=ガジモン(163) AND advanceEvo AND battles≥40, mistakes≤3 | メタルティラノモン(172) [5] |
|  | pastEvo[3]=ガジモン(163) AND advanceEvo AND battles≥40, mistakes≥4 | ブルーメラモン(717) [5] |
|  | pastEvo[3]=ガジモン(163) AND advanceEvo AND battles≤39, mistakes≤3 | マッハガオガモン(244) [5] |
|  | pastEvo[3]=ガジモン(163) AND advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
|  | pastEvo[3]=チューモン(729) AND advanceEvo AND battles≥40, mistakes≤3 | エテモン(156) [5] |
|  | pastEvo[3]=チューモン(729) AND advanceEvo AND battles≥40, mistakes≥4 | デジタマモン(161) [5] |
|  | pastEvo[3]=チューモン(729) AND advanceEvo AND battles≤39, mistakes≤3 | ワルもんざえモン(68) [5] |
|  | pastEvo[3]=チューモン(729) AND advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| ベツモン(411) [5] | pastEvo[3]=ケラモン(220) AND advanceEvo AND battles≥80, mistakes≤2 | ディアボロモン(223) [6] |
|  | pastEvo[3]=ケラモン(220) AND advanceEvo AND battles≥80, mistakes≥3 | バルバモン(405) [6] |
|  | pastEvo[3]=ケラモン(220) AND advanceEvo AND battles≤79, mistakes≤2 | ピエモン(22) [6] |
|  | pastEvo[3]=ケラモン(220) AND advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
|  | pastEvo[3]=ドラクモン(382) AND advanceEvo AND battles≥80, mistakes≤2 | グランドラクモン(385) [6] |
|  | pastEvo[3]=ドラクモン(382) AND advanceEvo AND battles≥80, mistakes≥3 | ランプモン(471) [6] |
|  | pastEvo[3]=ドラクモン(382) AND advanceEvo AND battles≤79, mistakes≤2 | アヌビモン(304) [6] |
|  | pastEvo[3]=ドラクモン(382) AND advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
|  | pastEvo[3]=ツカイモン(654) AND advanceEvo AND battles≥80, mistakes≤2 | デーモン(23) [6] |
|  | pastEvo[3]=ツカイモン(654) AND advanceEvo AND battles≥80, mistakes≥3 | セラフィモン(181) [6] |
|  | pastEvo[3]=ツカイモン(654) AND advanceEvo AND battles≤79, mistakes≤2 | ヴェノムヴァンデモン(72) [6] |
|  | pastEvo[3]=ツカイモン(654) AND advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
|  | pastEvo[3]=アルカディモン成長期(394) AND advanceEvo AND battles≥80, mistakes≤2 | アルカディモン究極体(397) [6] |
|  | pastEvo[3]=アルカディモン成長期(394) AND advanceEvo AND battles≥80, mistakes≥3 | デスモン(193) [6] |
|  | pastEvo[3]=アルカディモン成長期(394) AND advanceEvo AND battles≤79, mistakes≤2 | リヴァイアモン(203) [6] |
|  | pastEvo[3]=アルカディモン成長期(394) AND advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
|  | pastEvo[3]=ファスコモン(399) AND advanceEvo AND battles≥80, mistakes≤2 | ベルフェモン：レイジモード(402) [6] |
|  | pastEvo[3]=ファスコモン(399) AND advanceEvo AND battles≥80, mistakes≥3 | ケルビモン（悪）(392) [6] |
|  | pastEvo[3]=ファスコモン(399) AND advanceEvo AND battles≤79, mistakes≤2 | ファラオモン(418) [6] |
|  | pastEvo[3]=ファスコモン(399) AND advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≥80, mistakes≤2 | ヴェノムヴァンデモン(72) [6] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≥80, mistakes≥3 | キャノンドラモン(192) [6] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≤79, mistakes≤2 | パラサイモン(734) [6] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≥80, mistakes≤2 | ケルビモン（善）(389) [6] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≥80, mistakes≥3 | ケルビモン（悪）(392) [6] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≤79, mistakes≤2 | ザンバモン(420) [6] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
|  | pastEvo[3]=ガジモン(163) AND advanceEvo AND battles≥80, mistakes≤2 | ムゲンドラモン(71) [6] |
|  | pastEvo[3]=ガジモン(163) AND advanceEvo AND battles≥80, mistakes≥3 | グラビモン(702) [10] |
|  | pastEvo[3]=ガジモン(163) AND advanceEvo AND battles≤79, mistakes≤2 | ミラージュガオガモン(245) [6] |
|  | pastEvo[3]=ガジモン(163) AND advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
|  | pastEvo[3]=チューモン(729) AND advanceEvo AND battles≥80, mistakes≤2 | メタルエテモン(109) [6] |
|  | pastEvo[3]=チューモン(729) AND advanceEvo AND battles≥80, mistakes≥3 | タイタモン(689) [6] |
|  | pastEvo[3]=チューモン(729) AND advanceEvo AND battles≤79, mistakes≤2 | デビタマモン(185) [6] |
|  | pastEvo[3]=チューモン(729) AND advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| ダルクモン(414) [4] | advanceEvo | ヒポグリフォモン(415) [5] |
| ヒポグリフォモン(415) [5] | advanceEvo | ムルムクスモン(416) [6] |
| マミーモン(417) [5] | advanceEvo AND battles≥80, mistakes≤2 | ベルフェモン：レイジモード(402) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | ケルビモン（悪）(392) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | ファラオモン(418) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
| アルケニモン(419) [5] | advanceEvo AND battles≥80, mistakes≤2 | ヴェノムヴァンデモン(72) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | キャノンドラモン(192) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | パラサイモン(734) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
| ファイラモン(464) [4] | advanceEvo AND battles≥40, mistakes≤3 | フレアモン(465) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | デスメラモン(15) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ヴォルクドラモン(378) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
| フレアモン(465) [5] | advanceEvo AND battles≥80, mistakes≤2 | アポロモン(466) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | ボルトモン(21) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | スピノモン(379) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
| オロチモン(467) [5] | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≥80, mistakes≤2 | スプラッシュモン(711) [10] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≥80, mistakes≥3 | ドルビックモン(468) [10] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≤79, mistakes≤2 | キャノンドラモン(192) [6] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≥80, mistakes≤2 | ジャスティモン(188) [6] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≥80, mistakes≥3 | ドルビックモン(468) [10] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≤79, mistakes≤2 | キャノンドラモン(192) [6] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| ソーサリモン(469) [4] | advanceEvo AND battles≥40, mistakes≤3 | マタドゥルモン(384) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | ワイズモン(470) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ケルベロモン(303) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
| ワイズモン(470) [5] | advanceEvo AND battles≥80, mistakes≤2 | グランドラクモン(385) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | ランプモン(471) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | アヌビモン(304) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
| ソウルモン(472) [4] | advanceEvo AND battles≥40, mistakes≤3 | アスタモン(401) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | アンティラモン(391) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | マミーモン(417) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
| ディノビーモン(476) [5] | advanceEvo | インペリアルドラモン：ドラゴンモード（黒）(661) [6] |
| ツカイモン(654) [3] | training≥25, mistakes≤3 | ピッドモン(655) [4] |
|  | training≥25, mistakes≥4 | エンジェモン(82) [4] |
|  | training≤24, mistakes≤3 | デビモン(10) [4] |
|  | training≤24, mistakes≥4 | ドッグモン(410) [4] |
| ピッドモン(655) [4] | advanceEvo AND battles≥40, mistakes≤3 | ホーリーエンジェモン(86) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | ホーリーエンジェモン(86) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ヴァンデモン(17) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
| ギガドラモン(658) [5] | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≥80, mistakes≤2 | スプラッシュモン(711) [10] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≥80, mistakes≥3 | ドルビックモン(468) [10] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≤79, mistakes≤2 | キャノンドラモン(192) [6] |
|  | pastEvo[3]=ギザモン(164) AND advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≥80, mistakes≤2 | ジャスティモン(188) [6] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≥80, mistakes≥3 | ドルビックモン(468) [10] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≤79, mistakes≤2 | キャノンドラモン(192) [6] |
|  | pastEvo[3]=モノドラモン(709) AND advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≥80, mistakes≤2 | ヴェノムヴァンデモン(72) [6] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≥80, mistakes≥3 | キャノンドラモン(192) [6] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≤79, mistakes≤2 | パラサイモン(734) [6] |
|  | pastEvo[3]=ピコデビモン(5) AND advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| スナイモン(675) [4] | advanceEvo AND battles≥40, mistakes≤3 | メタリフェクワガーモン(307) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | サイバードラモン(64) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | スコピオモン(676) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
| スコピオモン(676) [5] | advanceEvo AND battles≥80, mistakes≤2 | タイラントカブテリモン(308) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | ガンドラモン(703) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | ザミエールモン(699) [10] |
|  | advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
| ファングモン(679) [4] | advanceEvo AND battles≥40, mistakes≤3 | マッハガオガモン(244) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | ワーガルルモン(14) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ミノタルモン(680) [4] |
|  | advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
| ミノタルモン(680) [4] | advanceEvo AND battles≥80, mistakes≤2 | ミラージュガオガモン(245) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | メタルガルルモン(70) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | カリスモン(681) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
| ストライクドラモン(682) [4] | advanceEvo AND battles≥40, mistakes≤3 | サイバードラモン(64) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | オロチモン(467) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ギガドラモン(658) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
| ムシャモン(683) [4] | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≥40, mistakes≤3 | キュウキモン(733) [5] |
|  | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≥40, mistakes≥4 | ナイトモン(65) [5] |
|  | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≤39, mistakes≤3 | アシュラモン(84) [5] |
|  | pastEvo[3]=コテモン(732) AND advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≥40, mistakes≤3 | アンティラモン(388) [5] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≥40, mistakes≥4 | アンティラモン(391) [5] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≤39, mistakes≤3 | アシュラモン(84) [5] |
|  | pastEvo[3]=ロップモン(386) AND advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| フックモン(684) [4] | advanceEvo AND battles≥40, mistakes≤3 | キャプテンフックモン(685) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | マンモン(13) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | ジャガモン(101) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ブラックキングヌメモン(176) [5] |
| キャプテンフックモン(685) [5] | advanceEvo AND battles≥80, mistakes≤2 | オレーグモン(701) [10] |
|  | advanceEvo AND battles≥80, mistakes≥3 | スカルマンモン(20) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | エルドラディモン(364) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | プラチナヌメモン(177) [6] |
| ギギモン(704) [2] | lucemon flag | ルーチェモン(233) [3] |
|  | impmon flag | インプモン(194) [3] |
|  | care mistakes 0-2 | ギルモン(353) [3] |
|  | care mistakes 3-5 | モノドラモン(709) [3] |
|  | care mistakes 6+ | コロナモン(730) [3] |
| ボタモン(705) [1] | training>5 | コロモン(133) [2] |
|  | NOT training>5 AND training>2 | モチモン(90) [2] |
|  | NOT training>5 AND NOT training>2 | ワニャモン(726) [2] |
| ディノヒューモン(706) [4] | advanceEvo AND battles≥40, mistakes≤3 | キュウキモン(733) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | ナイトモン(65) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | アシュラモン(84) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | メタルファントモン(372) [5] |
| ゴーレモン(708) [4] | advanceEvo AND battles≥40, mistakes≤3 | インセキモン(237) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | ビッグマメモン(66) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | トリケラモン(102) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | もんざえモン(139) [5] |
| モノドラモン(709) [3] | training≥25, mistakes≤3 | ストライクドラモン(682) [4] |
|  | training≥25, mistakes≥4 | サイクロモン(166) [4] |
|  | training≤24, mistakes≤3 | デビドラモン(167) [4] |
|  | training≤24, mistakes≥4 | オメカモン(371) [4] |
| ムンモン(710) [2] | lucemon flag | ルーチェモン(233) [3] |
|  | impmon flag | インプモン(194) [3] |
|  | care mistakes 0-2 | ルナモン(256) [3] |
|  | care mistakes 3-5 | オタマモン(93) [3] |
|  | care mistakes 6+ | コエモン(731) [3] |
| バオハックモン(712) [4] | advanceEvo | セイバーハックモン(715) [5] |
| セイバーハックモン(715) [5] | advanceEvo | ジエスモン(727) [6] |
| ベアモン(716) [3] | training≥25, mistakes≤3 | グリズモン(313) [4] |
|  | training≥25, mistakes≥4 | ドーベルモン(302) [4] |
|  | training≤24, mistakes≤3 | モジャモン(159) [4] |
|  | training≤24, mistakes≥4 | ヌメモン(137) [4] |
| ブルーメラモン(717) [5] | advanceEvo AND battles≥80, mistakes≤2 | ムゲンドラモン(71) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | グラビモン(702) [10] |
|  | advanceEvo AND battles≤79, mistakes≤2 | ミラージュガオガモン(245) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | トノサママメモン(412) [6] |
| スイムモン(719) [3] | training≥25, mistakes≤3 | シーラモン(118) [4] |
|  | training≥25, mistakes≥4 | シードラモン(117) [4] |
|  | training≤24, mistakes≤3 | サンダーボールモン(58) [4] |
|  | training≤24, mistakes≥4 | カラツキヌメモン(175) [4] |
| ハックモン(721) [3] | (always) | バオハックモン(712) [4] |
| アイスデビモン(725) [4] | advanceEvo AND battles≥40, mistakes≤3 | メタルティラノモン(172) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | ブルーメラモン(717) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | マッハガオガモン(244) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | ベツモン(411) [5] |
| ワニャモン(726) [2] | lucemon flag | ルーチェモン(233) [3] |
|  | impmon flag | インプモン(194) [3] |
|  | care mistakes 0-2 | ガオモン(242) [3] |
|  | care mistakes 3-5 | ベアモン(716) [3] |
|  | care mistakes 6+ | レオルモン(293) [3] |
| チョコモン(728) [2] | lucemon flag | ルーチェモン(233) [3] |
|  | impmon flag | インプモン(194) [3] |
|  | care mistakes 0-2 | ロップモン(386) [3] |
|  | care mistakes 3-5 | ガジモン(163) [3] |
|  | care mistakes 6+ | チューモン(729) [3] |
| チューモン(729) [3] | training≥25, mistakes≤3 | スカモン(154) [4] |
|  | training≥25, mistakes≥4 | オーガモン(151) [4] |
|  | training≤24, mistakes≤3 | ヌメモン(137) [4] |
|  | training≤24, mistakes≥4 | ドッグモン(410) [4] |
| コロナモン(730) [3] | training≥25, mistakes≤3 | ファイラモン(464) [4] |
|  | training≥25, mistakes≥4 | メラモン(8) [4] |
|  | training≤24, mistakes≤3 | フレアリザモン(377) [4] |
|  | training≤24, mistakes≥4 | オメカモン(371) [4] |
| コエモン(731) [3] | training≥25, mistakes≤3 | フックモン(684) [4] |
|  | training≥25, mistakes≥4 | ハヌモン(6) [4] |
|  | training≤24, mistakes≤3 | トータモン(95) [4] |
|  | training≤24, mistakes≥4 | カラツキヌメモン(175) [4] |
| コテモン(732) [3] | training≥25, mistakes≤3 | ディノヒューモン(706) [4] |
|  | training≥25, mistakes≥4 | ケンタルモン(150) [4] |
|  | training≤24, mistakes≤3 | ムシャモン(683) [4] |
|  | training≤24, mistakes≥4 | オメカモン(371) [4] |
| キュウキモン(733) [5] | advanceEvo AND battles≥80, mistakes≤2 | ゴクモン(406) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | ロードナイトモン(190) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | ザンバモン(420) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | メタルピラニモン(373) [6] |
| パンダモン(735) [5] | advanceEvo AND battles≥80, mistakes≤2 | マルスモン(314) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | アヌビモン(304) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | ジジモン(722) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | キングエテモン(189) [6] |
| デジタマ（No.736）(736) [0] | hatch | ボタモン(705) [1] |

## Rookies that differ from the fan chart structure

The chart (DigiChart_HD.png) draws one row each per Rookie: Champion A-D -> Ultimate A-D -> Mega A-D (meaning every Champion from the same Rookie has the same Ultimate candidates). Below are Rookies where the code does not match this structure (assuming advanceEvo succeeds). Unlisted Rookies match.

- アグモン(77): Champions グレイモン(56), ブイドラモン(34), ティラノモン(135), ヌメモン(137) / Megas ulti(ウォーグレイモン(69), アルフォースブイドラモン(183), ラストティラノモン(691), キングエテモン(189)) — **dead-end paths (no further evolution in original)**: グレイモン(56)→メタルティラノモン(172); ブイドラモン(34)→メタルティラノモン(172); ヌメモン(137)→メタルティラノモン(172)
- ガジモン(163): Champions ダークティラノモン(165), アイスデビモン(725), ガオガモン(243), ドッグモン(410) / Megas ulti(ムゲンドラモン(71), グラビモン(702), ミラージュガオガモン(245), トノサママメモン(412)) — **dead-end paths (no further evolution in original)**: アイスデビモン(725)→メタルティラノモン(172); ガオガモン(243)→メタルティラノモン(172); ドッグモン(410)→メタルティラノモン(172)

## Validation notes (targets whose stage is not +1, etc.)

- アグモン(77) [stage 3] -> アグモン博士(720) [stage 3]
- ガオガモン(243) [stage 4] -> ミノタルモン(680) [stage 4]
- ガルルモン(7) [stage 4] -> ミノタルモン(680) [stage 4]
- ファングモン(679) [stage 4] -> ミノタルモン(680) [stage 4]
- ヌメモン(137) [stage 4] -> ミノタルモン(680) [stage 4]
- メタルティラノモン(172) [stage 5] -> グラビモン(702) [stage 10]
- ブラキモン(370) [stage 5] -> オレーグモン(701) [stage 10]
- ギロモン(155) [stage 5] -> オレーグモン(701) [stage 10]
- スーパースターモン(179) [stage 5] -> オレーグモン(701) [stage 10]
- ジャガモン(101) [stage 5] -> オレーグモン(701) [stage 10]
- インセキモン(237) [stage 5] -> ブラストモン(238) [stage 10]
- インセキモン(237) [stage 5] -> デッカードラモン(707) [stage 10]
- ビッグマメモン(66) [stage 5] -> ブラストモン(238) [stage 10]
- ビッグマメモン(66) [stage 5] -> デッカードラモン(707) [stage 10]
- トリケラモン(102) [stage 5] -> ブラストモン(238) [stage 10]
- トリケラモン(102) [stage 5] -> デッカードラモン(707) [stage 10]
- メタリフェクワガーモン(307) [stage 5] -> ザミエールモン(699) [stage 10]
- サイバードラモン(64) [stage 5] -> ザミエールモン(699) [stage 10]
- サイバードラモン(64) [stage 5] -> ドルビックモン(468) [stage 10]
- スコピオモン(676) [stage 5] -> ザミエールモン(699) [stage 10]
- マッハガオガモン(244) [stage 5] -> グラビモン(702) [stage 10]
- ミノタルモン(680) [stage 4] -> ミラージュガオガモン(245) [stage 6]
- ミノタルモン(680) [stage 4] -> メタルガルルモン(70) [stage 6]
- ミノタルモン(680) [stage 4] -> カリスモン(681) [stage 6]
- ミノタルモン(680) [stage 4] -> キングエテモン(189) [stage 6]
- もんざえモン(139) [stage 5] -> オレーグモン(701) [stage 10]
- もんざえモン(139) [stage 5] -> ブラストモン(238) [stage 10]
- もんざえモン(139) [stage 5] -> デッカードラモン(707) [stage 10]
- もんざえモン(139) [stage 5] -> ザミエールモン(699) [stage 10]
- ホエーモン(123) [stage 5] -> スプラッシュモン(711) [stage 10]
- アノマロカリモン(125) [stage 5] -> スプラッシュモン(711) [stage 10]
- ハンギョモン(126) [stage 5] -> スプラッシュモン(711) [stage 10]
- ハンギョモン(126) [stage 5] -> スプラッシュモン(711) [stage 10]
- ハンギョモン(126) [stage 5] -> ドルビックモン(468) [stage 10]
- オロチモン(467) [stage 5] -> スプラッシュモン(711) [stage 10]
- オロチモン(467) [stage 5] -> ドルビックモン(468) [stage 10]
- オロチモン(467) [stage 5] -> ドルビックモン(468) [stage 10]
- キャプテンフックモン(685) [stage 5] -> オレーグモン(701) [stage 10]
- マンモン(13) [stage 5] -> オレーグモン(701) [stage 10]
- ブラックキングヌメモン(176) [stage 5] -> スプラッシュモン(711) [stage 10]
- ブラックキングヌメモン(176) [stage 5] -> スプラッシュモン(711) [stage 10]
- ブラックキングヌメモン(176) [stage 5] -> ドルビックモン(468) [stage 10]
- ブラックキングヌメモン(176) [stage 5] -> オレーグモン(701) [stage 10]
- ギガドラモン(658) [stage 5] -> スプラッシュモン(711) [stage 10]
- ギガドラモン(658) [stage 5] -> ドルビックモン(468) [stage 10]
- ギガドラモン(658) [stage 5] -> ドルビックモン(468) [stage 10]
- メタルファントモン(372) [stage 5] -> ドルビックモン(468) [stage 10]
- ブルーメラモン(717) [stage 5] -> グラビモン(702) [stage 10]
- ベツモン(411) [stage 5] -> グラビモン(702) [stage 10]
- ミレニアモン(198) [stage 6] -> ムーンミレニアモン(199) [stage 6]
- ムーンミレニアモン(199) [stage 6] -> ズィードミレニアモン(200) [stage 6]
- ルーチェモン(233) [stage 3] -> ルーチェモン：フォールダウンモード(234) [stage 5]
- インプモン(194) [stage 3] -> ベルゼブモン(195) [stage 6]
- ベルゼブモン(195) [stage 6] -> ベルゼブモン：ブラストモード(215) [stage 6]
