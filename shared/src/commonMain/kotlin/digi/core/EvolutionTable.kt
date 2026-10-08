// Auto-generated file — do not edit by hand.
// Generate: python -I analysis/tools/extract_evolution.py <DigimonService.java> assets/species.json <this file> analysis/evolution_table.md
// Source: DigimonService.evolution(short number) (jadx, :3239-5756). Interpreter is Evolution.kt.
package digi.core

import digi.core.EvoCond.*
import digi.core.EvoNode.*

/** Current species number -> evolution decision tree (241 species) */
internal val EVOLUTION_TABLE: Map<Int, EvoNode> = buildMap {
    evolutionPart0()
    evolutionPart1()
    evolutionPart2()
    evolutionPart3()
    evolutionPart4()
    evolutionPart5()
    evolutionPart6()
}

private fun MutableMap<Int, EvoNode>.evolutionPart0() {
    // デジタマ（No.24） (original DigimonService:3251)
    put(24, Hatch(705))
    // デジタマ（No.25） (original DigimonService:3269)
    put(25, Hatch(110))
    // デジタマ（No.227） (original DigimonService:3287)
    put(227, Hatch(321))
    // デジタマ（No.228） (original DigimonService:3305)
    put(228, Hatch(218))
    // デジタマ（No.736） (original DigimonService:3323)
    put(736, Hatch(705))
    // ボタモン (original DigimonService:3341)
    put(705, If(
        TrainGt(5),
        Go(133),
        If(
            TrainGt(2),
            Go(90),
            Go(726),
        ),
    ))
    // ピチモン (original DigimonService:3353)
    put(110, If(
        TrainGt(5),
        Go(111),
        If(
            TrainGt(2),
            Go(251),
            Go(710),
        ),
    ))
    // ドドモン (original DigimonService:3365)
    put(321, If(
        TrainGt(5),
        Go(322),
        If(
            TrainGt(2),
            Go(704),
            Go(347),
        ),
    ))
    // クラモン (original DigimonService:3377)
    put(218, If(
        TrainGt(5),
        Go(219),
        If(
            TrainGt(2),
            Go(393),
            Go(728),
        ),
    ))
    // コロモン (original DigimonService:3389)
    put(133, If(
        Past(0, 736),
        If(
            TrainGt(5),
            Go(721),
            Go(77),
        ),
        If(
            Past(0, 24),
            Rookie(77, 134, 309),
            Stay,
        ),
    ))
    // モチモン (original DigimonService:3405)
    put(90, Rookie(91, 92, 305))
    // ワニャモン (original DigimonService:3409)
    put(726, Rookie(242, 716, 293))
    // プカモン (original DigimonService:3413)
    put(111, Rookie(112, 719, 114))
    // チャップモン (original DigimonService:3417)
    put(251, Rookie(252, 113, 164))
    // ムンモン (original DigimonService:3421)
    put(710, Rookie(256, 93, 731))
    // ドリモン (original DigimonService:3425)
    put(322, Rookie(323, 335, 339))
    // ギギモン (original DigimonService:3429)
    put(704, Rookie(353, 709, 730))
    // チビモン (original DigimonService:3433)
    put(347, Rookie(204, 348, 732))
    // ツメモン (original DigimonService:3437)
    put(219, Rookie(220, 382, 654))
    // アルカディモン幼年期 (original DigimonService:3441)
    put(393, Rookie(394, 399, 5))
    // チョコモン (original DigimonService:3445)
    put(728, Rookie(386, 163, 729))
    // アグモン (original DigimonService:3449)
    put(77, If(
        Past(0, 736),
        Go(720),
        If(
            Past(0, 24),
            Champ(56, 34, 135, 137),
            Stay,
        ),
    ))
    // ベタモン (original DigimonService:3461)
    put(134, Champ(117, 136, 168, 137))
    // アルマジモン (original DigimonService:3465)
    put(309, Champ(310, 153, 97, 137))
    // テントモン (original DigimonService:3469)
    put(91, Champ(94, 98, 95, 137))
    // ゴツモン (original DigimonService:3473)
    put(92, Champ(236, 708, 96, 137))
    // コカブテリモン (original DigimonService:3477)
    put(305, Champ(306, 74, 675, 137))
    // ガオモン (original DigimonService:3481)
    put(242, Champ(243, 7, 679, 137))
    // ベアモン (original DigimonService:3485)
    put(716, Champ(313, 302, 159, 137))
    // レオルモン (original DigimonService:3489)
    put(293, Champ(294, 80, 150, 137))
    // ゴマモン (original DigimonService:3493)
    put(112, Champ(115, 116, 142, 175))
    // スイムモン (original DigimonService:3497)
    put(719, Champ(118, 117, 58, 175))
    // シャコモン (original DigimonService:3501)
    put(114, Champ(121, 120, 152, 175))
    // カメモン (original DigimonService:3505)
    put(252, Champ(253, 95, 97, 175))
    // ガニモン (original DigimonService:3509)
    put(113, Champ(152, 119, 116, 175))
    // ギザモン (original DigimonService:3513)
    put(164, Champ(119, 166, 167, 175))
    // ルナモン (original DigimonService:3517)
    put(256, Champ(257, 83, 142, 175))
    // オタマモン (original DigimonService:3521)
    put(93, Champ(99, 98, 253, 175))
    // コエモン (original DigimonService:3525)
    put(731, Champ(684, 6, 95, 175))
    // ドルモン (original DigimonService:3529)
    put(323, Champ(324, 328, 331, 371))
}

private fun MutableMap<Int, EvoNode>.evolutionPart1() {
    // リュウダモン (original DigimonService:3533)
    put(335, Champ(336, 282, 374, 371))
    // ドラコモン (original DigimonService:3537)
    put(339, Champ(340, 343, 136, 371))
    // ギルモン (original DigimonService:3541)
    put(353, Champ(354, 135, 286, 371))
    // モノドラモン (original DigimonService:3545)
    put(709, Champ(682, 166, 167, 371))
    // コロナモン (original DigimonService:3549)
    put(730, Champ(464, 8, 377, 371))
    // ブイモン (original DigimonService:3553)
    put(204, Champ(205, 34, 340, 371))
    // アグモン（2006アニメ版） (original DigimonService:3557)
    put(348, Champ(349, 56, 343, 371))
    // コテモン (original DigimonService:3561)
    put(732, Champ(706, 150, 683, 371))
    // ケラモン (original DigimonService:3565)
    put(220, Champ(221, 403, 11, 410))
    // ドラクモン (original DigimonService:3569)
    put(382, Champ(383, 469, 302, 410))
    // ツカイモン (original DigimonService:3573)
    put(654, Champ(655, 82, 10, 410))
    // アルカディモン成長期 (original DigimonService:3577)
    put(394, Champ(395, 170, 120, 410))
    // ファスコモン (original DigimonService:3581)
    put(399, Champ(400, 390, 472, 410))
    // ピコデビモン (original DigimonService:3585)
    put(5, Champ(10, 167, 12, 410))
    // ロップモン (original DigimonService:3589)
    put(386, Champ(387, 390, 683, 410))
    // ガジモン (original DigimonService:3593)
    put(163, Champ(165, 725, 243, 410))
    // チューモン (original DigimonService:3597)
    put(729, Champ(154, 151, 137, 410))
    // グレイモン (original DigimonService:3601)
    put(56, If(
        Past(3, 77),
        If(
            Advance,
            Perfect(62, 41, 172, 139),
            Stay,
        ),
        If(
            And(Past(3, 348), Advance),
            Perfect(350, 62, 344, 372),
            Stay,
        ),
    ))
    // ブイドラモン (original DigimonService:3616)
    put(34, If(
        Past(3, 204),
        If(
            Advance,
            Perfect(41, 41, 341, 372),
            Stay,
        ),
        If(
            And(Past(3, 77), Advance),
            Perfect(62, 41, 172, 139),
            Stay,
        ),
    ))
    // ティラノモン (original DigimonService:3631)
    put(135, If(
        Past(3, 77),
        If(
            Advance,
            Perfect(62, 41, 172, 139),
            Stay,
        ),
        If(
            And(Past(3, 353), Advance),
            Perfect(355, 380, 287, 372),
            Stay,
        ),
    ))
    // シードラモン (original DigimonService:3646)
    put(117, If(
        Past(3, 134),
        If(
            Advance,
            Perfect(124, 67, 144, 139),
            Stay,
        ),
        If(
            And(Past(3, 719), Advance),
            Perfect(123, 124, 173, 176),
            Stay,
        ),
    ))
    // エアドラモン (original DigimonService:3661)
    put(136, If(
        Past(3, 134),
        If(
            Advance,
            Perfect(124, 67, 144, 139),
            Stay,
        ),
        If(
            And(Past(3, 339), Advance),
            Perfect(341, 344, 67, 372),
            Stay,
        ),
    ))
    // タスクモン (original DigimonService:3676)
    put(168, If(
        Advance,
        Perfect(124, 67, 144, 139),
        Stay,
    ))
    // アンキロモン (original DigimonService:3683)
    put(310, If(
        Advance,
        Perfect(370, 155, 179, 139),
        Stay,
    ))
    // ドリモゲモン (original DigimonService:3690)
    put(153, If(
        Advance,
        Perfect(370, 155, 179, 139),
        Stay,
    ))
    // スターモン (original DigimonService:3697)
    put(97, If(
        Past(3, 309),
        If(
            Advance,
            Perfect(370, 155, 179, 139),
            Stay,
        ),
        If(
            And(Past(3, 252), Advance),
            Perfect(254, 101, 179, 176),
            Stay,
        ),
    ))
    // カブテリモン (original DigimonService:3712)
    put(94, If(
        Advance,
        Perfect(100, 104, 101, 139),
        Stay,
    ))
    // クワガーモン (original DigimonService:3719)
    put(98, If(
        Past(3, 91),
        If(
            Advance,
            Perfect(100, 104, 101, 139),
            Stay,
        ),
        If(
            And(Past(3, 93), Advance),
            Perfect(105, 104, 254, 176),
            Stay,
        ),
    ))
    // トータモン (original DigimonService:3734)
    put(95, If(
        Past(3, 91),
        If(
            Advance,
            Perfect(100, 104, 101, 139),
            Stay,
        ),
        If(
            Past(3, 252),
            If(
                Advance,
                Perfect(254, 101, 179, 176),
                Stay,
            ),
            If(
                And(Past(3, 731), Advance),
                Perfect(685, 13, 101, 176),
                Stay,
            ),
        ),
    ))
    // アイスモン (original DigimonService:3755)
    put(236, If(
        Advance,
        Perfect(237, 66, 102, 139),
        Stay,
    ))
    // ゴーレモン (original DigimonService:3762)
    put(708, If(
        Advance,
        Perfect(237, 66, 102, 139),
        Stay,
    ))
    // モノクロモン (original DigimonService:3769)
    put(96, If(
        Advance,
        Perfect(237, 66, 102, 139),
        Stay,
    ))
    // ブレイドクワガーモン (original DigimonService:3776)
    put(306, If(
        Advance,
        Perfect(307, 64, 676, 139),
        Stay,
    ))
    // リボルモン (original DigimonService:3783)
    put(74, If(
        Advance,
        Perfect(307, 64, 676, 139),
        Stay,
    ))
    // スナイモン (original DigimonService:3790)
    put(675, If(
        Advance,
        Perfect(307, 64, 676, 139),
        Stay,
    ))
    // ガオガモン (original DigimonService:3797)
    put(243, If(
        Past(3, 242),
        If(
            Advance,
            Perfect(244, 14, 680, 139),
            Stay,
        ),
        If(
            And(Past(3, 163), Advance),
            Perfect(172, 717, 244, 411),
            Stay,
        ),
    ))
    // ガルルモン (original DigimonService:3812)
    put(7, If(
        Advance,
        Perfect(244, 14, 680, 139),
        Stay,
    ))
    // ファングモン (original DigimonService:3819)
    put(679, If(
        Advance,
        Perfect(244, 14, 680, 139),
        Stay,
    ))
    // グリズモン (original DigimonService:3826)
    put(313, If(
        Advance,
        Perfect(201, 303, 735, 139),
        Stay,
    ))
    // ドーベルモン (original DigimonService:3833)
    put(302, If(
        Past(3, 716),
        If(
            Advance,
            Perfect(201, 303, 735, 139),
            Stay,
        ),
        If(
            And(Past(3, 382), Advance),
            Perfect(384, 470, 303, 411),
            Stay,
        ),
    ))
}

private fun MutableMap<Int, EvoNode>.evolutionPart2() {
    // モジャモン (original DigimonService:3848)
    put(159, If(
        Advance,
        Perfect(201, 303, 735, 139),
        Stay,
    ))
    // ライアモン (original DigimonService:3855)
    put(294, If(
        Advance,
        Perfect(295, 369, 65, 139),
        Stay,
    ))
    // レオモン (original DigimonService:3862)
    put(80, If(
        Advance,
        Perfect(295, 369, 65, 139),
        Stay,
    ))
    // ケンタルモン (original DigimonService:3869)
    put(150, If(
        Past(3, 293),
        If(
            Advance,
            Perfect(295, 369, 65, 139),
            Stay,
        ),
        If(
            And(Past(3, 732), Advance),
            Perfect(733, 65, 84, 372),
            Stay,
        ),
    ))
    // ヌメモン (original DigimonService:3884)
    put(137, If(
        Advance,
        If(
            Past(3, 77),
            If(
                Advance,
                Perfect(62, 41, 172, 139),
                Stay,
            ),
            If(
                Past(3, 134),
                If(
                    Advance,
                    Perfect(124, 67, 144, 139),
                    Stay,
                ),
                If(
                    Past(3, 309),
                    If(
                        Advance,
                        Perfect(370, 155, 179, 139),
                        Stay,
                    ),
                    If(
                        Past(3, 91),
                        If(
                            Advance,
                            Perfect(100, 104, 101, 139),
                            Stay,
                        ),
                        If(
                            Past(3, 92),
                            If(
                                Advance,
                                Perfect(237, 66, 102, 139),
                                Stay,
                            ),
                            If(
                                Past(3, 305),
                                If(
                                    Advance,
                                    Perfect(307, 64, 676, 139),
                                    Stay,
                                ),
                                If(
                                    Past(3, 242),
                                    If(
                                        Advance,
                                        Perfect(244, 14, 680, 139),
                                        Stay,
                                    ),
                                    If(
                                        Past(3, 716),
                                        If(
                                            Advance,
                                            Perfect(201, 303, 735, 139),
                                            Stay,
                                        ),
                                        If(
                                            Past(3, 293),
                                            If(
                                                Advance,
                                                Perfect(295, 369, 65, 139),
                                                Stay,
                                            ),
                                            If(
                                                And(Past(3, 729), Advance),
                                                Perfect(156, 161, 68, 411),
                                                Stay,
                                            ),
                                        ),
                                    ),
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        ),
        Stay,
    ))
    // イッカクモン (original DigimonService:3956)
    put(115, If(
        Advance,
        Perfect(122, 123, 103, 176),
        Stay,
    ))
    // ルカモン (original DigimonService:3963)
    put(116, If(
        Past(3, 112),
        If(
            Advance,
            Perfect(122, 123, 103, 176),
            Stay,
        ),
        If(
            And(Past(3, 113), Advance),
            Perfect(125, 126, 123, 176),
            Stay,
        ),
    ))
    // ユキダルモン (original DigimonService:3978)
    put(142, If(
        Past(3, 112),
        If(
            Advance,
            Perfect(122, 123, 103, 176),
            Stay,
        ),
        If(
            And(Past(3, 256), Advance),
            Perfect(258, 87, 103, 176),
            Stay,
        ),
    ))
    // シーラモン (original DigimonService:3993)
    put(118, If(
        Advance,
        Perfect(123, 124, 173, 176),
        Stay,
    ))
    // サンダーボールモン (original DigimonService:4000)
    put(58, If(
        Advance,
        Perfect(123, 124, 173, 176),
        Stay,
    ))
    // オクタモン (original DigimonService:4007)
    put(121, If(
        Advance,
        Perfect(128, 127, 125, 176),
        Stay,
    ))
    // ゲソモン (original DigimonService:4014)
    put(120, If(
        Past(3, 114),
        If(
            Advance,
            Perfect(128, 127, 125, 176),
            Stay,
        ),
        If(
            And(Past(3, 394), Advance),
            Perfect(396, 197, 127, 411),
            Stay,
        ),
    ))
    // シェルモン (original DigimonService:4029)
    put(152, If(
        Past(3, 114),
        If(
            Advance,
            Perfect(128, 127, 125, 176),
            Stay,
        ),
        If(
            And(Past(3, 113), Advance),
            Perfect(125, 126, 123, 176),
            Stay,
        ),
    ))
    // ガワッパモン (original DigimonService:4044)
    put(253, If(
        Past(3, 252),
        If(
            Advance,
            Perfect(254, 101, 179, 176),
            Stay,
        ),
        If(
            And(Past(3, 93), Advance),
            Perfect(105, 104, 254, 176),
            Stay,
        ),
    ))
    // エビドラモン (original DigimonService:4059)
    put(119, If(
        Past(3, 113),
        If(
            Advance,
            Perfect(125, 126, 123, 176),
            Stay,
        ),
        If(
            And(Past(3, 164), Advance),
            Perfect(126, 467, 658, 176),
            Stay,
        ),
    ))
    // サイクロモン (original DigimonService:4074)
    put(166, If(
        Past(3, 164),
        If(
            Advance,
            Perfect(126, 467, 658, 176),
            Stay,
        ),
        If(
            And(Past(3, 709), Advance),
            Perfect(64, 467, 658, 372),
            Stay,
        ),
    ))
    // デビドラモン (original DigimonService:4089)
    put(167, If(
        Past(3, 709),
        If(
            Advance,
            Perfect(64, 467, 658, 372),
            Stay,
        ),
        If(
            Past(3, 164),
            If(
                Advance,
                Perfect(126, 467, 658, 176),
                Stay,
            ),
            If(
                And(Past(3, 5), Advance),
                Perfect(17, 658, 419, 411),
                Stay,
            ),
        ),
    ))
    // レキスモン (original DigimonService:4110)
    put(257, If(
        Advance,
        Perfect(258, 87, 103, 176),
        Stay,
    ))
    // テイルモン (original DigimonService:4117)
    put(83, If(
        Advance,
        Perfect(258, 87, 103, 176),
        Stay,
    ))
    // ゲコモン (original DigimonService:4124)
    put(99, If(
        Advance,
        Perfect(105, 104, 254, 176),
        Stay,
    ))
    // フックモン (original DigimonService:4131)
    put(684, If(
        Advance,
        Perfect(685, 13, 101, 176),
        Stay,
    ))
    // ハヌモン (original DigimonService:4138)
    put(6, If(
        Advance,
        Perfect(685, 13, 101, 176),
        Stay,
    ))
    // カラツキヌメモン (original DigimonService:4145)
    put(175, If(
        Past(3, 112),
        If(
            Advance,
            Perfect(122, 123, 103, 176),
            Stay,
        ),
        If(
            Past(3, 719),
            If(
                Advance,
                Perfect(123, 124, 173, 176),
                Stay,
            ),
            If(
                Past(3, 114),
                If(
                    Advance,
                    Perfect(128, 127, 125, 176),
                    Stay,
                ),
                If(
                    Past(3, 252),
                    If(
                        Advance,
                        Perfect(254, 101, 179, 176),
                        Stay,
                    ),
                    If(
                        Past(3, 113),
                        If(
                            Advance,
                            Perfect(125, 126, 123, 176),
                            Stay,
                        ),
                        If(
                            Past(3, 164),
                            If(
                                Advance,
                                Perfect(126, 467, 658, 176),
                                Stay,
                            ),
                            If(
                                Past(3, 256),
                                If(
                                    Advance,
                                    Perfect(258, 87, 103, 176),
                                    Stay,
                                ),
                                If(
                                    Past(3, 93),
                                    If(
                                        Advance,
                                        Perfect(105, 104, 254, 176),
                                        Stay,
                                    ),
                                    If(
                                        And(Past(3, 731), Advance),
                                        Perfect(685, 13, 101, 176),
                                        Stay,
                                    ),
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        ),
    ))
    // ラプタードラモン (original DigimonService:4207)
    put(324, If(
        Advance,
        Perfect(325, 329, 332, 372),
        Stay,
    ))
    // ドルガモン (original DigimonService:4214)
    put(328, If(
        Advance,
        Perfect(325, 329, 332, 372),
        Stay,
    ))
    // デクスドルガモン (original DigimonService:4221)
    put(331, If(
        Advance,
        Perfect(325, 329, 332, 372),
        Stay,
    ))
    // ギンリュウモン (original DigimonService:4228)
    put(336, If(
        Advance,
        Perfect(337, 283, 375, 372),
        Stay,
    ))
    // ワスプモン (original DigimonService:4235)
    put(282, If(
        Advance,
        Perfect(337, 283, 375, 372),
        Stay,
    ))
    // トブキャットモン (original DigimonService:4242)
    put(374, If(
        Advance,
        Perfect(337, 283, 375, 372),
        Stay,
    ))
    // コアドラモン（青） (original DigimonService:4249)
    put(340, If(
        Past(3, 339),
        If(
            Advance,
            Perfect(341, 344, 67, 372),
            Stay,
        ),
        If(
            And(Past(3, 204), Advance),
            Perfect(41, 41, 341, 372),
            Stay,
        ),
    ))
    // コアドラモン（緑） (original DigimonService:4264)
    put(343, If(
        Past(3, 339),
        If(
            Advance,
            Perfect(341, 344, 67, 372),
            Stay,
        ),
        If(
            And(Past(3, 348), Advance),
            Perfect(350, 62, 344, 372),
            Stay,
        ),
    ))
    // グラウモン (original DigimonService:4279)
    put(354, If(
        Advance,
        Perfect(355, 380, 287, 372),
        Stay,
    ))
    // シールズドラモン (original DigimonService:4286)
    put(286, If(
        Advance,
        Perfect(355, 380, 287, 372),
        Stay,
    ))
    // ストライクドラモン (original DigimonService:4293)
    put(682, If(
        Advance,
        Perfect(64, 467, 658, 372),
        Stay,
    ))
    // ファイラモン (original DigimonService:4300)
    put(464, If(
        Advance,
        Perfect(465, 15, 378, 372),
        Stay,
    ))
    // メラモン (original DigimonService:4307)
    put(8, If(
        Advance,
        Perfect(465, 15, 378, 372),
        Stay,
    ))
    // フレアリザモン (original DigimonService:4314)
    put(377, If(
        Advance,
        Perfect(465, 15, 378, 372),
        Stay,
    ))
    // エクスブイモン (original DigimonService:4321)
    put(205, If(
        Advance,
        Perfect(41, 41, 341, 372),
        Stay,
    ))
    // ジオグレイモン (original DigimonService:4328)
    put(349, If(
        Advance,
        Perfect(350, 62, 344, 372),
        Stay,
    ))
    // ディノヒューモン (original DigimonService:4335)
    put(706, If(
        Advance,
        Perfect(733, 65, 84, 372),
        Stay,
    ))
}

private fun MutableMap<Int, EvoNode>.evolutionPart3() {
    // ムシャモン (original DigimonService:4342)
    put(683, If(
        Past(3, 732),
        If(
            Advance,
            Perfect(733, 65, 84, 372),
            Stay,
        ),
        If(
            And(Past(3, 386), Advance),
            Perfect(388, 391, 84, 411),
            Stay,
        ),
    ))
    // オメカモン (original DigimonService:4357)
    put(371, If(
        Past(3, 323),
        If(
            Advance,
            Perfect(325, 329, 332, 372),
            Stay,
        ),
        If(
            Past(3, 335),
            If(
                Advance,
                Perfect(337, 283, 375, 372),
                Stay,
            ),
            If(
                Past(3, 339),
                If(
                    Advance,
                    Perfect(341, 344, 67, 372),
                    Stay,
                ),
                If(
                    Past(3, 353),
                    If(
                        Advance,
                        Perfect(355, 380, 287, 372),
                        Stay,
                    ),
                    If(
                        Past(3, 709),
                        If(
                            Advance,
                            Perfect(64, 467, 658, 372),
                            Stay,
                        ),
                        If(
                            Past(3, 730),
                            If(
                                Advance,
                                Perfect(465, 15, 378, 372),
                                Stay,
                            ),
                            If(
                                Past(3, 204),
                                If(
                                    Advance,
                                    Perfect(41, 41, 341, 372),
                                    Stay,
                                ),
                                If(
                                    Past(3, 348),
                                    If(
                                        Advance,
                                        Perfect(350, 62, 344, 372),
                                        Stay,
                                    ),
                                    If(
                                        And(Past(3, 732), Advance),
                                        Perfect(733, 65, 84, 372),
                                        Stay,
                                    ),
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        ),
    ))
    // クリサリモン (original DigimonService:4419)
    put(221, If(
        Advance,
        Perfect(222, 404, 18, 411),
        Stay,
    ))
    // イビルモン (original DigimonService:4426)
    put(403, If(
        Advance,
        Perfect(222, 404, 18, 411),
        Stay,
    ))
    // バケモン (original DigimonService:4433)
    put(11, If(
        Advance,
        Perfect(222, 404, 18, 411),
        Stay,
    ))
    // サングルゥモン (original DigimonService:4440)
    put(383, If(
        Advance,
        Perfect(384, 470, 303, 411),
        Stay,
    ))
    // ソーサリモン (original DigimonService:4447)
    put(469, If(
        Advance,
        Perfect(384, 470, 303, 411),
        Stay,
    ))
    // ピッドモン (original DigimonService:4454)
    put(655, If(
        Advance,
        Perfect(86, 86, 17, 411),
        Stay,
    ))
    // エンジェモン (original DigimonService:4461)
    put(82, If(
        Advance,
        Perfect(86, 86, 17, 411),
        Stay,
    ))
    // デビモン (original DigimonService:4468)
    put(10, If(
        Past(3, 654),
        If(
            Advance,
            Perfect(86, 86, 17, 411),
            Stay,
        ),
        If(
            And(Past(3, 5), Advance),
            Perfect(17, 658, 419, 411),
            Stay,
        ),
    ))
    // アルカディモン成熟期 (original DigimonService:4483)
    put(395, If(
        Advance,
        Perfect(396, 197, 127, 411),
        Stay,
    ))
    // デルタモン (original DigimonService:4490)
    put(170, If(
        Advance,
        Perfect(396, 197, 127, 411),
        Stay,
    ))
    // ポキュパモン (original DigimonService:4497)
    put(400, If(
        Advance,
        Perfect(401, 391, 417, 411),
        Stay,
    ))
    // ウェンディモン (original DigimonService:4504)
    put(390, If(
        Past(3, 399),
        If(
            Advance,
            Perfect(401, 391, 417, 411),
            Stay,
        ),
        If(
            And(Past(3, 386), Advance),
            Perfect(388, 391, 84, 411),
            Stay,
        ),
    ))
    // ソウルモン (original DigimonService:4519)
    put(472, If(
        Advance,
        Perfect(401, 391, 417, 411),
        Stay,
    ))
    // ドクグモン (original DigimonService:4526)
    put(12, If(
        Advance,
        Perfect(17, 658, 419, 411),
        Stay,
    ))
    // トゥルイエモン (original DigimonService:4533)
    put(387, If(
        Advance,
        Perfect(388, 391, 84, 411),
        Stay,
    ))
    // ダークティラノモン (original DigimonService:4540)
    put(165, If(
        Advance,
        Perfect(172, 717, 244, 411),
        Stay,
    ))
    // アイスデビモン (original DigimonService:4547)
    put(725, If(
        Advance,
        Perfect(172, 717, 244, 411),
        Stay,
    ))
    // スカモン (original DigimonService:4554)
    put(154, If(
        Advance,
        Perfect(156, 161, 68, 411),
        Stay,
    ))
    // オーガモン (original DigimonService:4561)
    put(151, If(
        Advance,
        Perfect(156, 161, 68, 411),
        Stay,
    ))
    // ドッグモン (original DigimonService:4568)
    put(410, If(
        Past(3, 220),
        If(
            Advance,
            Perfect(222, 404, 18, 411),
            Stay,
        ),
        If(
            Past(3, 382),
            If(
                Advance,
                Perfect(384, 470, 303, 411),
                Stay,
            ),
            If(
                Past(3, 654),
                If(
                    Advance,
                    Perfect(86, 86, 17, 411),
                    Stay,
                ),
                If(
                    Past(3, 394),
                    If(
                        Advance,
                        Perfect(396, 197, 127, 411),
                        Stay,
                    ),
                    If(
                        Past(3, 399),
                        If(
                            Advance,
                            Perfect(401, 391, 417, 411),
                            Stay,
                        ),
                        If(
                            Past(3, 5),
                            If(
                                Advance,
                                Perfect(17, 658, 419, 411),
                                Stay,
                            ),
                            If(
                                Past(3, 386),
                                If(
                                    Advance,
                                    Perfect(388, 391, 84, 411),
                                    Stay,
                                ),
                                If(
                                    Past(3, 163),
                                    If(
                                        Advance,
                                        Perfect(172, 717, 244, 411),
                                        Stay,
                                    ),
                                    If(
                                        And(Past(3, 729), Advance),
                                        Perfect(156, 161, 68, 411),
                                        Stay,
                                    ),
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        ),
    ))
    // メタルグレイモン (original DigimonService:4630)
    put(62, If(
        Past(3, 77),
        If(
            Advance,
            Ulti(69, 183, 691, 189),
            Stay,
        ),
        If(
            And(Past(3, 348), Advance),
            Ulti(351, 69, 345, 373),
            Stay,
        ),
    ))
    // エアロブイドラモン (original DigimonService:4645)
    put(41, If(
        Past(3, 77),
        If(
            Advance,
            Ulti(69, 183, 691, 189),
            Stay,
        ),
        If(
            And(Past(3, 204), Advance),
            Ulti(183, 183, 342, 373),
            Stay,
        ),
    ))
    // メタルティラノモン (original DigimonService:4660)
    put(172, If(
        Past(4, 135),
        If(
            Advance,
            Ulti(69, 183, 691, 189),
            Stay,
        ),
        If(
            And(Past(4, 165), Advance),
            Ulti(71, 702, 245, 412),
            Stay,
        ),
    ))
    // メガシードラモン (original DigimonService:4675)
    put(124, If(
        Past(3, 134),
        If(
            Advance,
            Ulti(130, 71, 713, 189),
            Stay,
        ),
        If(
            And(Past(3, 719), Advance),
            Ulti(202, 130, 186, 177),
            Stay,
        ),
    ))
    // メガドラモン (original DigimonService:4690)
    put(67, If(
        Past(3, 134),
        If(
            Advance,
            Ulti(130, 71, 713, 189),
            Stay,
        ),
        If(
            And(Past(3, 339), Advance),
            Ulti(342, 345, 71, 373),
            Stay,
        ),
    ))
    // エクスティラノモン (original DigimonService:4705)
    put(144, If(
        Advance,
        Ulti(130, 71, 713, 189),
        Stay,
    ))
    // ブラキモン (original DigimonService:4712)
    put(370, If(
        Advance,
        Ulti(701, 692, 178, 189),
        Stay,
    ))
    // ギロモン (original DigimonService:4719)
    put(155, If(
        Advance,
        Ulti(701, 692, 178, 189),
        Stay,
    ))
    // スーパースターモン (original DigimonService:4726)
    put(179, If(
        Past(3, 309),
        If(
            Advance,
            Ulti(701, 692, 178, 189),
            Stay,
        ),
        If(
            And(Past(3, 252), Advance),
            Ulti(255, 364, 178, 177),
            Stay,
        ),
    ))
    // アトラーカブテリモン（赤） (original DigimonService:4741)
    put(100, If(
        Advance,
        Ulti(106, 212, 364, 189),
        Stay,
    ))
    // オオクワモン (original DigimonService:4748)
    put(104, If(
        Past(3, 91),
        If(
            Advance,
            Ulti(106, 212, 364, 189),
            Stay,
        ),
        If(
            And(Past(3, 93), Advance),
            Ulti(132, 212, 255, 177),
            Stay,
        ),
    ))
    // ジャガモン (original DigimonService:4763)
    put(101, If(
        Past(3, 91),
        If(
            Advance,
            Ulti(106, 212, 364, 189),
            Stay,
        ),
        If(
            Past(3, 252),
            If(
                Advance,
                Ulti(255, 364, 178, 177),
                Stay,
            ),
            If(
                And(Past(3, 731), Advance),
                Ulti(701, 20, 364, 177),
                Stay,
            ),
        ),
    ))
    // インセキモン (original DigimonService:4784)
    put(237, If(
        Advance,
        Ulti(238, 714, 707, 189),
        Stay,
    ))
    // ビッグマメモン (original DigimonService:4791)
    put(66, If(
        Advance,
        Ulti(238, 714, 707, 189),
        Stay,
    ))
    // トリケラモン (original DigimonService:4798)
    put(102, If(
        Advance,
        Ulti(238, 714, 707, 189),
        Stay,
    ))
    // メタリフェクワガーモン (original DigimonService:4805)
    put(307, If(
        Advance,
        Ulti(308, 703, 699, 189),
        Stay,
    ))
    // サイバードラモン (original DigimonService:4812)
    put(64, If(
        Past(3, 305),
        If(
            Advance,
            Ulti(308, 703, 699, 189),
            Stay,
        ),
        If(
            And(Past(3, 709), Advance),
            Ulti(188, 468, 192, 373),
            Stay,
        ),
    ))
    // スコピオモン (original DigimonService:4827)
    put(676, If(
        Advance,
        Ulti(308, 703, 699, 189),
        Stay,
    ))
}

private fun MutableMap<Int, EvoNode>.evolutionPart4() {
    // マッハガオガモン (original DigimonService:4834)
    put(244, If(
        Past(3, 242),
        If(
            Advance,
            Ulti(245, 70, 681, 189),
            Stay,
        ),
        If(
            And(Past(3, 163), Advance),
            Ulti(71, 702, 245, 412),
            Stay,
        ),
    ))
    // ワーガルルモン (original DigimonService:4849)
    put(14, If(
        Advance,
        Ulti(245, 70, 681, 189),
        Stay,
    ))
    // ミノタルモン (original DigimonService:4856)
    put(680, If(
        Advance,
        Ulti(245, 70, 681, 189),
        Stay,
    ))
    // グラップレオモン (original DigimonService:4863)
    put(201, If(
        Advance,
        Ulti(314, 304, 722, 189),
        Stay,
    ))
    // ケルベロモン (original DigimonService:4870)
    put(303, If(
        Past(3, 716),
        If(
            Advance,
            Ulti(314, 304, 722, 189),
            Stay,
        ),
        If(
            And(Past(3, 382), Advance),
            Ulti(385, 471, 304, 412),
            Stay,
        ),
    ))
    // パンダモン (original DigimonService:4885)
    put(735, If(
        Advance,
        Ulti(314, 304, 722, 189),
        Stay,
    ))
    // ローダーレオモン (original DigimonService:4892)
    put(295, If(
        Advance,
        Ulti(296, 108, 190, 189),
        Stay,
    ))
    // パンジャモン (original DigimonService:4899)
    put(369, If(
        Advance,
        Ulti(296, 108, 190, 189),
        Stay,
    ))
    // ナイトモン (original DigimonService:4906)
    put(65, If(
        Past(3, 293),
        If(
            Advance,
            Ulti(296, 108, 190, 189),
            Stay,
        ),
        If(
            And(Past(3, 732), Advance),
            Ulti(406, 190, 420, 373),
            Stay,
        ),
    ))
    // もんざえモン (original DigimonService:4921)
    put(139, If(
        Past(3, 77),
        If(
            Advance,
            Ulti(69, 183, 691, 189),
            Stay,
        ),
        If(
            Past(3, 134),
            If(
                Advance,
                Ulti(130, 71, 713, 189),
                Stay,
            ),
            If(
                Past(3, 309),
                If(
                    Advance,
                    Ulti(701, 692, 178, 189),
                    Stay,
                ),
                If(
                    Past(3, 91),
                    If(
                        Advance,
                        Ulti(106, 212, 364, 189),
                        Stay,
                    ),
                    If(
                        Past(3, 92),
                        If(
                            Advance,
                            Ulti(238, 714, 707, 189),
                            Stay,
                        ),
                        If(
                            Past(3, 305),
                            If(
                                Advance,
                                Ulti(308, 703, 699, 189),
                                Stay,
                            ),
                            If(
                                Past(3, 242),
                                If(
                                    Advance,
                                    Ulti(245, 70, 681, 189),
                                    Stay,
                                ),
                                If(
                                    Past(3, 716),
                                    If(
                                        Advance,
                                        Ulti(314, 304, 722, 189),
                                        Stay,
                                    ),
                                    If(
                                        And(Past(3, 293), Advance),
                                        Ulti(296, 108, 190, 189),
                                        Stay,
                                    ),
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        ),
    ))
    // ズドモン (original DigimonService:4983)
    put(122, If(
        Advance,
        Ulti(180, 131, 129, 177),
        Stay,
    ))
    // ホエーモン (original DigimonService:4990)
    put(123, If(
        Past(3, 112),
        If(
            Advance,
            Ulti(180, 131, 129, 177),
            Stay,
        ),
        If(
            Past(3, 719),
            If(
                Advance,
                Ulti(202, 130, 186, 177),
                Stay,
            ),
            If(
                And(Past(3, 113), Advance),
                Ulti(718, 711, 131, 177),
                Stay,
            ),
        ),
    ))
    // ピッコロモン (original DigimonService:5011)
    put(103, If(
        Past(3, 112),
        If(
            Advance,
            Ulti(180, 131, 129, 177),
            Stay,
        ),
        If(
            And(Past(3, 256), Advance),
            Ulti(259, 107, 129, 177),
            Stay,
        ),
    ))
    // ナノモン (original DigimonService:5026)
    put(173, If(
        Advance,
        Ulti(202, 130, 186, 177),
        Stay,
    ))
    // ダゴモン (original DigimonService:5033)
    put(128, If(
        Advance,
        Ulti(132, 203, 718, 177),
        Stay,
    ))
    // マリンデビモン (original DigimonService:5040)
    put(127, If(
        Past(3, 114),
        If(
            Advance,
            Ulti(132, 203, 718, 177),
            Stay,
        ),
        If(
            And(Past(3, 394), Advance),
            Ulti(397, 193, 203, 412),
            Stay,
        ),
    ))
    // アノマロカリモン (original DigimonService:5055)
    put(125, If(
        Past(3, 114),
        If(
            Advance,
            Ulti(132, 203, 718, 177),
            Stay,
        ),
        If(
            And(Past(3, 113), Advance),
            Ulti(718, 711, 131, 177),
            Stay,
        ),
    ))
    // シャウジンモン (original DigimonService:5070)
    put(254, If(
        Past(3, 252),
        If(
            Advance,
            Ulti(255, 364, 178, 177),
            Stay,
        ),
        If(
            And(Past(3, 93), Advance),
            Ulti(132, 212, 255, 177),
            Stay,
        ),
    ))
    // ハンギョモン (original DigimonService:5085)
    put(126, If(
        Past(3, 113),
        If(
            Advance,
            Ulti(718, 711, 131, 177),
            Stay,
        ),
        If(
            And(Past(3, 164), Advance),
            Ulti(711, 468, 192, 177),
            Stay,
        ),
    ))
    // オロチモン (original DigimonService:5100)
    put(467, If(
        Past(3, 164),
        If(
            Advance,
            Ulti(711, 468, 192, 177),
            Stay,
        ),
        If(
            And(Past(3, 709), Advance),
            Ulti(188, 468, 192, 373),
            Stay,
        ),
    ))
    // クレシェモン (original DigimonService:5115)
    put(258, If(
        Advance,
        Ulti(259, 107, 129, 177),
        Stay,
    ))
    // エンジェウーモン (original DigimonService:5122)
    put(87, If(
        Advance,
        Ulti(259, 107, 129, 177),
        Stay,
    ))
    // トノサマゲコモン (original DigimonService:5129)
    put(105, If(
        Advance,
        Ulti(132, 212, 255, 177),
        Stay,
    ))
    // キャプテンフックモン (original DigimonService:5136)
    put(685, If(
        Advance,
        Ulti(701, 20, 364, 177),
        Stay,
    ))
    // マンモン (original DigimonService:5143)
    put(13, If(
        Advance,
        Ulti(701, 20, 364, 177),
        Stay,
    ))
    // ブラックキングヌメモン (original DigimonService:5150)
    put(176, If(
        Past(3, 112),
        If(
            Advance,
            Ulti(180, 131, 129, 177),
            Stay,
        ),
        If(
            Past(3, 719),
            If(
                Advance,
                Ulti(202, 130, 186, 177),
                Stay,
            ),
            If(
                Past(3, 114),
                If(
                    Advance,
                    Ulti(132, 203, 718, 177),
                    Stay,
                ),
                If(
                    Past(3, 252),
                    If(
                        Advance,
                        Ulti(255, 364, 178, 177),
                        Stay,
                    ),
                    If(
                        Past(3, 113),
                        If(
                            Advance,
                            Ulti(718, 711, 131, 177),
                            Stay,
                        ),
                        If(
                            Past(3, 164),
                            If(
                                Advance,
                                Ulti(711, 468, 192, 177),
                                Stay,
                            ),
                            If(
                                Past(3, 256),
                                If(
                                    Advance,
                                    Ulti(259, 107, 129, 177),
                                    Stay,
                                ),
                                If(
                                    Past(3, 93),
                                    If(
                                        Advance,
                                        Ulti(132, 212, 255, 177),
                                        Stay,
                                    ),
                                    If(
                                        And(Past(3, 731), Advance),
                                        Ulti(701, 20, 364, 177),
                                        Stay,
                                    ),
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        ),
    ))
    // グレイドモン (original DigimonService:5212)
    put(325, If(
        Advance,
        Ulti(326, 330, 333, 373),
        Stay,
    ))
    // ドルグレモン (original DigimonService:5219)
    put(329, If(
        Advance,
        Ulti(326, 330, 333, 373),
        Stay,
    ))
    // デクスドルグレモン (original DigimonService:5226)
    put(332, If(
        Advance,
        Ulti(326, 330, 333, 373),
        Stay,
    ))
    // ヒシャリュウモン (original DigimonService:5233)
    put(337, If(
        Advance,
        Ulti(338, 284, 376, 373),
        Stay,
    ))
    // キャノンビーモン (original DigimonService:5240)
    put(283, If(
        Advance,
        Ulti(338, 284, 376, 373),
        Stay,
    ))
    // スカルバルキモン (original DigimonService:5247)
    put(375, If(
        Advance,
        Ulti(338, 284, 376, 373),
        Stay,
    ))
    // ウイングドラモン (original DigimonService:5254)
    put(341, If(
        Past(3, 339),
        If(
            Advance,
            Ulti(342, 345, 71, 373),
            Stay,
        ),
        If(
            And(Past(3, 204), Advance),
            Ulti(183, 183, 342, 373),
            Stay,
        ),
    ))
    // グラウンドラモン (original DigimonService:5269)
    put(344, If(
        Past(3, 339),
        If(
            Advance,
            Ulti(342, 345, 71, 373),
            Stay,
        ),
        If(
            And(Past(3, 348), Advance),
            Ulti(351, 69, 345, 373),
            Stay,
        ),
    ))
    // メガログラウモン (original DigimonService:5284)
    put(355, If(
        Advance,
        Ulti(356, 381, 288, 373),
        Stay,
    ))
    // マスターティラノモン (original DigimonService:5291)
    put(380, If(
        Advance,
        Ulti(356, 381, 288, 373),
        Stay,
    ))
    // タンクドラモン (original DigimonService:5298)
    put(287, If(
        Advance,
        Ulti(356, 381, 288, 373),
        Stay,
    ))
    // ギガドラモン (original DigimonService:5305)
    put(658, If(
        Past(3, 164),
        If(
            Advance,
            Ulti(711, 468, 192, 177),
            Stay,
        ),
        If(
            Past(3, 709),
            If(
                Advance,
                Ulti(188, 468, 192, 373),
                Stay,
            ),
            If(
                And(Past(3, 5), Advance),
                Ulti(72, 192, 734, 412),
                Stay,
            ),
        ),
    ))
    // フレアモン (original DigimonService:5326)
    put(465, If(
        Advance,
        Ulti(466, 21, 379, 373),
        Stay,
    ))
    // デスメラモン (original DigimonService:5333)
    put(15, If(
        Advance,
        Ulti(466, 21, 379, 373),
        Stay,
    ))
}

private fun MutableMap<Int, EvoNode>.evolutionPart5() {
    // ヴォルクドラモン (original DigimonService:5340)
    put(378, If(
        Advance,
        Ulti(466, 21, 379, 373),
        Stay,
    ))
    // ライズグレイモン (original DigimonService:5347)
    put(350, If(
        Advance,
        Ulti(351, 69, 345, 373),
        Stay,
    ))
    // キュウキモン (original DigimonService:5354)
    put(733, If(
        Advance,
        Ulti(406, 190, 420, 373),
        Stay,
    ))
    // アシュラモン (original DigimonService:5361)
    put(84, If(
        Past(3, 732),
        If(
            Advance,
            Ulti(406, 190, 420, 373),
            Stay,
        ),
        If(
            And(Past(3, 386), Advance),
            Ulti(389, 392, 420, 412),
            Stay,
        ),
    ))
    // メタルファントモン (original DigimonService:5376)
    put(372, If(
        Past(3, 323),
        If(
            Advance,
            Ulti(326, 330, 333, 373),
            Stay,
        ),
        If(
            Past(3, 335),
            If(
                Advance,
                Ulti(338, 284, 376, 373),
                Stay,
            ),
            If(
                Past(3, 339),
                If(
                    Advance,
                    Ulti(342, 345, 71, 373),
                    Stay,
                ),
                If(
                    Past(3, 353),
                    If(
                        Advance,
                        Ulti(356, 381, 288, 373),
                        Stay,
                    ),
                    If(
                        Past(3, 709),
                        If(
                            Advance,
                            Ulti(188, 468, 192, 373),
                            Stay,
                        ),
                        If(
                            Past(3, 730),
                            If(
                                Advance,
                                Ulti(466, 21, 379, 373),
                                Stay,
                            ),
                            If(
                                Past(3, 204),
                                If(
                                    Advance,
                                    Ulti(183, 183, 342, 373),
                                    Stay,
                                ),
                                If(
                                    Past(3, 348),
                                    If(
                                        Advance,
                                        Ulti(351, 69, 345, 373),
                                        Stay,
                                    ),
                                    If(
                                        And(Past(3, 732), Advance),
                                        Ulti(406, 190, 420, 373),
                                        Stay,
                                    ),
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        ),
    ))
    // インフェルモン (original DigimonService:5438)
    put(222, If(
        Advance,
        Ulti(223, 405, 22, 412),
        Stay,
    ))
    // スカルサタモン (original DigimonService:5445)
    put(404, If(
        Advance,
        Ulti(223, 405, 22, 412),
        Stay,
    ))
    // ファントモン (original DigimonService:5452)
    put(18, If(
        Advance,
        Ulti(223, 405, 22, 412),
        Stay,
    ))
    // マタドゥルモン (original DigimonService:5459)
    put(384, If(
        Advance,
        Ulti(385, 471, 304, 412),
        Stay,
    ))
    // ワイズモン (original DigimonService:5466)
    put(470, If(
        Advance,
        Ulti(385, 471, 304, 412),
        Stay,
    ))
    // ホーリーエンジェモン (original DigimonService:5473)
    put(86, If(
        Advance,
        Ulti(23, 181, 72, 412),
        Stay,
    ))
    // ヴァンデモン (original DigimonService:5480)
    put(17, If(
        Past(3, 654),
        If(
            Advance,
            Ulti(23, 181, 72, 412),
            Stay,
        ),
        If(
            And(Past(3, 5), Advance),
            Ulti(72, 192, 734, 412),
            Stay,
        ),
    ))
    // アルカディモン完全体 (original DigimonService:5495)
    put(396, If(
        Advance,
        Ulti(397, 193, 203, 412),
        Stay,
    ))
    // キメラモン (original DigimonService:5502)
    put(197, If(
        Advance,
        Ulti(397, 193, 203, 412),
        Stay,
    ))
    // アスタモン (original DigimonService:5509)
    put(401, If(
        Advance,
        Ulti(402, 392, 418, 412),
        Stay,
    ))
    // アンティラモン (original DigimonService:5516)
    put(391, If(
        Past(3, 399),
        If(
            Advance,
            Ulti(402, 392, 418, 412),
            Stay,
        ),
        If(
            And(Past(3, 386), Advance),
            Ulti(389, 392, 420, 412),
            Stay,
        ),
    ))
    // マミーモン (original DigimonService:5531)
    put(417, If(
        Advance,
        Ulti(402, 392, 418, 412),
        Stay,
    ))
    // アルケニモン (original DigimonService:5538)
    put(419, If(
        Advance,
        Ulti(72, 192, 734, 412),
        Stay,
    ))
    // アンティラモン (original DigimonService:5545)
    put(388, If(
        Advance,
        Ulti(389, 392, 420, 412),
        Stay,
    ))
    // ブルーメラモン (original DigimonService:5552)
    put(717, If(
        Advance,
        Ulti(71, 702, 245, 412),
        Stay,
    ))
    // エテモン (original DigimonService:5559)
    put(156, If(
        Advance,
        Ulti(109, 689, 185, 412),
        Stay,
    ))
    // デジタマモン (original DigimonService:5566)
    put(161, If(
        Advance,
        Ulti(109, 689, 185, 412),
        Stay,
    ))
    // ワルもんざえモン (original DigimonService:5573)
    put(68, If(
        Advance,
        Ulti(109, 689, 185, 412),
        Stay,
    ))
    // ベツモン (original DigimonService:5580)
    put(411, If(
        Past(3, 220),
        If(
            Advance,
            Ulti(223, 405, 22, 412),
            Stay,
        ),
        If(
            Past(3, 382),
            If(
                Advance,
                Ulti(385, 471, 304, 412),
                Stay,
            ),
            If(
                Past(3, 654),
                If(
                    Advance,
                    Ulti(23, 181, 72, 412),
                    Stay,
                ),
                If(
                    Past(3, 394),
                    If(
                        Advance,
                        Ulti(397, 193, 203, 412),
                        Stay,
                    ),
                    If(
                        Past(3, 399),
                        If(
                            Advance,
                            Ulti(402, 392, 418, 412),
                            Stay,
                        ),
                        If(
                            Past(3, 5),
                            If(
                                Advance,
                                Ulti(72, 192, 734, 412),
                                Stay,
                            ),
                            If(
                                Past(3, 386),
                                If(
                                    Advance,
                                    Ulti(389, 392, 420, 412),
                                    Stay,
                                ),
                                If(
                                    Past(3, 163),
                                    If(
                                        Advance,
                                        Ulti(71, 702, 245, 412),
                                        Stay,
                                    ),
                                    If(
                                        And(Past(3, 729), Advance),
                                        Ulti(109, 689, 185, 412),
                                        Stay,
                                    ),
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        ),
    ))
    // パイルドラモン (original DigimonService:5642)
    put(206, If(
        Advance,
        Go(207),
        Stay,
    ))
    // ディノビーモン (original DigimonService:5649)
    put(476, If(
        Advance,
        Go(661),
        Stay,
    ))
    // シャッコウモン (original DigimonService:5656)
    put(311, If(
        Advance,
        Go(312),
        Stay,
    ))
    // シルフィーモン (original DigimonService:5663)
    put(267, If(
        Advance,
        Go(268),
        Stay,
    ))
    // ミレニアモン (original DigimonService:5670)
    put(198, If(
        Advance,
        Go(199),
        Stay,
    ))
    // ムーンミレニアモン (original DigimonService:5677)
    put(199, If(
        And(UltEvo, PenaltyLt(2)),
        Go(200),
        Stay,
    ))
    // ルーチェモン (original DigimonService:5684)
    put(233, If(
        Advance,
        Go(234),
        Go(414),
    ))
    // ルーチェモン：フォールダウンモード (original DigimonService:5693)
    put(234, If(
        Advance,
        Go(235),
        Stay,
    ))
    // ダルクモン (original DigimonService:5700)
    put(414, If(
        Advance,
        Go(415),
        Stay,
    ))
    // ヒポグリフォモン (original DigimonService:5707)
    put(415, If(
        Advance,
        Go(416),
        Stay,
    ))
    // インプモン (original DigimonService:5714)
    put(194, If(
        Advance,
        Go(195),
        Stay,
    ))
    // ミネルヴァモン (original DigimonService:5721)
    put(300, If(
        Advance,
        Go(301),
        Stay,
    ))
    // ベルゼブモン (original DigimonService:5728)
    put(195, If(
        And(UltEvo, PenaltyLt(2)),
        Go(215),
        Stay,
    ))
    // スカルグレイモン (original DigimonService:5735)
    put(143, If(
        Advance,
        Go(184),
        Stay,
    ))
    // ハックモン (original DigimonService:5740)
    put(721, Go(712))
    // バオハックモン (original DigimonService:5744)
    put(712, If(
        Advance,
        Go(715),
        Stay,
    ))
}

private fun MutableMap<Int, EvoNode>.evolutionPart6() {
    // セイバーハックモン (original DigimonService:5749)
    put(715, If(
        Advance,
        Go(727),
        Stay,
    ))
}
