# Evolution table (extracted from original DigimonService.evolution)

Auto-generated: `python -I analysis/tools/extract_evolution.py ...` — do not edit by hand. 241 species.

Helper function rules (original :5757-5830):
- **rookieEvo(a,b,c)** (In-Training II -> Rookie): lucemon flag -> 루체몬(233), impmon flag -> 임프몬(194), otherwise care mistakes 0-2 -> a / 3-5 -> b / 6+ -> c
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
| 피코데블몬(5) [3] | training≥25, mistakes≤3 | 데블몬(10) [4] |
|  | training≥25, mistakes≥4 | 데블드라몬(167) [4] |
|  | training≤24, mistakes≤3 | 스파이더몬(12) [4] |
|  | training≤24, mistakes≥4 | 도그몬(410) [4] |
| 에이프몬(6) [4] | advanceEvo AND battles≥40, mistakes≤3 | 캡틴후크몬(685) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 맘몬(13) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 자가몬(101) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
| 가루몬(7) [4] | advanceEvo AND battles≥40, mistakes≤3 | 마하가오가몬(244) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 워가루몬(14) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 미노타몬(680) [4] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
| 메라몬(8) [4] | advanceEvo AND battles≥40, mistakes≤3 | 플레어몬(465) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 데드메라몬(15) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 볼크드라몬(378) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
| 데블몬(10) [4] | pastEvo[3]=츄카이몬(654) AND advanceEvo AND battles≥40, mistakes≤3 | 홀리엔젤몬(86) [5] |
|  | pastEvo[3]=츄카이몬(654) AND advanceEvo AND battles≥40, mistakes≥4 | 홀리엔젤몬(86) [5] |
|  | pastEvo[3]=츄카이몬(654) AND advanceEvo AND battles≤39, mistakes≤3 | 묘티스몬(17) [5] |
|  | pastEvo[3]=츄카이몬(654) AND advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≥40, mistakes≤3 | 묘티스몬(17) [5] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≥40, mistakes≥4 | 기가드라몬(658) [5] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≤39, mistakes≤3 | 아라크네몬(419) [5] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 고스몬(11) [4] | advanceEvo AND battles≥40, mistakes≤3 | 인펠몬(222) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 스컬사탄몬(404) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 팬텀몬(18) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
| 스파이더몬(12) [4] | advanceEvo AND battles≥40, mistakes≤3 | 묘티스몬(17) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 기가드라몬(658) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 아라크네몬(419) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
| 맘몬(13) [5] | advanceEvo AND battles≥80, mistakes≤2 | 오레그몬(701) [10] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 스컬맘몬(20) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 엘도라디몬(364) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
| 워가루몬(14) [5] | advanceEvo AND battles≥80, mistakes≤2 | 미라주가오가몬(245) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 메탈가루몬(70) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 카리스몬(681) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
| 데드메라몬(15) [5] | advanceEvo AND battles≥80, mistakes≤2 | 아폴로몬(466) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 볼트몬(21) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 스피노몬(379) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
| 묘티스몬(17) [5] | pastEvo[3]=츄카이몬(654) AND advanceEvo AND battles≥80, mistakes≤2 | 마왕몬(23) [6] |
|  | pastEvo[3]=츄카이몬(654) AND advanceEvo AND battles≥80, mistakes≥3 | 세라피몬(181) [6] |
|  | pastEvo[3]=츄카이몬(654) AND advanceEvo AND battles≤79, mistakes≤2 | 베놈묘티스몬(72) [6] |
|  | pastEvo[3]=츄카이몬(654) AND advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≥80, mistakes≤2 | 베놈묘티스몬(72) [6] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≥80, mistakes≥3 | 캐논드라몬(192) [6] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≤79, mistakes≤2 | 파라사이몬(734) [6] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 팬텀몬(18) [5] | advanceEvo AND battles≥80, mistakes≤2 | 디아블로몬(223) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 발바몬(405) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 피에몬(22) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
| Egg24(24) [0] | hatch | 깜몬(705) [1] |
| Egg25(25) [0] | hatch | 피치몬(110) [1] |
| 브이드라몬(34) [4] | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≥40, mistakes≤3 | 에어로브이드라몬(41) [5] |
|  | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≥40, mistakes≥4 | 에어로브이드라몬(41) [5] |
|  | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≤39, mistakes≤3 | 윙드라몬(341) [5] |
|  | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
|  | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≥40, mistakes≤3 | 메탈그레이몬(62) [5] |
|  | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≥40, mistakes≥4 | 에어로브이드라몬(41) [5] |
|  | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≤39, mistakes≤3 | 메탈티라노몬(172) [5] |
|  | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 에어로브이드라몬(41) [5] | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≥80, mistakes≤2 | 워그레이몬(69) [6] |
|  | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≥80, mistakes≥3 | 알포스브이드라몬(183) [6] |
|  | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≤79, mistakes≤2 | 러스트티라노몬(691) [6] |
|  | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
|  | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≥80, mistakes≤2 | 알포스브이드라몬(183) [6] |
|  | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≥80, mistakes≥3 | 알포스브이드라몬(183) [6] |
|  | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≤79, mistakes≤2 | 슬레이어드라몬(342) [6] |
|  | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 그레이몬(56) [4] | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≥40, mistakes≤3 | 메탈그레이몬(62) [5] |
|  | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≥40, mistakes≥4 | 에어로브이드라몬(41) [5] |
|  | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≤39, mistakes≤3 | 메탈티라노몬(172) [5] |
|  | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≥40, mistakes≤3 | 라이즈그레이몬(350) [5] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≥40, mistakes≥4 | 메탈그레이몬(62) [5] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≤39, mistakes≤3 | 그라운드라몬(344) [5] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 번개콩알몬(58) [4] | advanceEvo AND battles≥40, mistakes≤3 | 고래몬(123) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 메가시드라몬(124) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 데이터몬(173) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
| 메탈그레이몬(62) [5] | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≥80, mistakes≤2 | 워그레이몬(69) [6] |
|  | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≥80, mistakes≥3 | 알포스브이드라몬(183) [6] |
|  | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≤79, mistakes≤2 | 러스트티라노몬(691) [6] |
|  | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≥80, mistakes≤2 | 샤인그레이몬(351) [6] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≥80, mistakes≥3 | 워그레이몬(69) [6] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≤79, mistakes≤2 | 브레이크드라몬(345) [6] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 사이버드라몬(64) [5] | pastEvo[3]=코캅테리몬(305) AND advanceEvo AND battles≥80, mistakes≤2 | 타이런트캅테리몬(308) [6] |
|  | pastEvo[3]=코캅테리몬(305) AND advanceEvo AND battles≥80, mistakes≥3 | 건드라몬(703) [6] |
|  | pastEvo[3]=코캅테리몬(305) AND advanceEvo AND battles≤79, mistakes≤2 | 자미엘몬(699) [10] |
|  | pastEvo[3]=코캅테리몬(305) AND advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≥80, mistakes≤2 | 저스티몬(188) [6] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≥80, mistakes≥3 | 도르빅크몬(468) [10] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≤79, mistakes≤2 | 캐논드라몬(192) [6] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 나이트몬(65) [5] | pastEvo[3]=레오르몬(293) AND advanceEvo AND battles≥80, mistakes≤2 | 반쵸레오몬(296) [6] |
|  | pastEvo[3]=레오르몬(293) AND advanceEvo AND battles≥80, mistakes≥3 | 샤벨레오몬(108) [6] |
|  | pastEvo[3]=레오르몬(293) AND advanceEvo AND battles≤79, mistakes≤2 | 로드나이트몬(190) [6] |
|  | pastEvo[3]=레오르몬(293) AND advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
|  | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≥80, mistakes≤2 | 고크몬(406) [6] |
|  | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≥80, mistakes≥3 | 로드나이트몬(190) [6] |
|  | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≤79, mistakes≤2 | 황금무사몬(420) [6] |
|  | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 빅콩알몬(66) [5] | advanceEvo AND battles≥80, mistakes≤2 | 블래스트몬(238) [10] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 반쵸록몬(714) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 데커드라몬(707) [10] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
| 메가드라몬(67) [5] | pastEvo[3]=베타몬(134) AND advanceEvo AND battles≥80, mistakes≤2 | 메탈시드라몬(130) [6] |
|  | pastEvo[3]=베타몬(134) AND advanceEvo AND battles≥80, mistakes≥3 | 파워드라몬(71) [6] |
|  | pastEvo[3]=베타몬(134) AND advanceEvo AND battles≤79, mistakes≤2 | 바커스몬(713) [6] |
|  | pastEvo[3]=베타몬(134) AND advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≥80, mistakes≤2 | 슬레이어드라몬(342) [6] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≥80, mistakes≥3 | 브레이크드라몬(345) [6] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≤79, mistakes≤2 | 파워드라몬(71) [6] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 배드퍼펫몬(68) [5] | advanceEvo AND battles≥80, mistakes≤2 | 메탈에테몬(109) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 타이타몬(689) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 데블타몬(185) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
| 카우보이몬(74) [4] | advanceEvo AND battles≥40, mistakes≤3 | 메타리페쿠와가몬(307) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 사이버드라몬(64) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 전갈몬(676) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
| 아구몬(77) [3] | pastEvo[0]=Egg736(736) | 아구몬 박사(720) [3] |
|  | pastEvo[0]=Egg24(24) AND training≥25, mistakes≤3 | 그레이몬(56) [4] |
|  | pastEvo[0]=Egg24(24) AND training≥25, mistakes≥4 | 브이드라몬(34) [4] |
|  | pastEvo[0]=Egg24(24) AND training≤24, mistakes≤3 | 티라노몬(135) [4] |
|  | pastEvo[0]=Egg24(24) AND training≤24, mistakes≥4 | 워매몬(137) [4] |
|  | pastEvo[0]=other | — (no evolution) |
| 레오몬(80) [4] | advanceEvo AND battles≥40, mistakes≤3 | 로더레오몬(295) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 화이트레오몬(369) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 나이트몬(65) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
| 엔젤몬(82) [4] | advanceEvo AND battles≥40, mistakes≤3 | 홀리엔젤몬(86) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 홀리엔젤몬(86) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 묘티스몬(17) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
| 가트몬(83) [4] | advanceEvo AND battles≥40, mistakes≤3 | 크레세몬(258) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 엔젤우몬(87) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 피콜몬(103) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
| 아수라몬(84) [5] | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≥80, mistakes≤2 | 고크몬(406) [6] |
|  | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≥80, mistakes≥3 | 로드나이트몬(190) [6] |
|  | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≤79, mistakes≤2 | 황금무사몬(420) [6] |
|  | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≥80, mistakes≤2 | 켈비몬 선(389) [6] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≥80, mistakes≥3 | 켈비몬 악(392) [6] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≤79, mistakes≤2 | 황금무사몬(420) [6] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 홀리엔젤몬(86) [5] | advanceEvo AND battles≥80, mistakes≤2 | 마왕몬(23) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 세라피몬(181) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 베놈묘티스몬(72) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
| 엔젤우몬(87) [5] | advanceEvo AND battles≥80, mistakes≤2 | 다이아나몬(259) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 마그나드라몬(107) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 마린엔젤몬(129) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
| 모티몬(90) [2] | lucemon flag | lucemon(233) [3] |
|  | impmon flag | 임프몬(194) [3] |
|  | care mistakes 0-2 | 텐타몬(91) [3] |
|  | care mistakes 3-5 | 울퉁몬(92) [3] |
|  | care mistakes 6+ | 코캅테리몬(305) [3] |
| 텐타몬(91) [3] | training≥25, mistakes≤3 | 캅테리몬(94) [4] |
|  | training≥25, mistakes≥4 | 쿠가몬(98) [4] |
|  | training≤24, mistakes≤3 | 토타몬(95) [4] |
|  | training≤24, mistakes≥4 | 워매몬(137) [4] |
| 울퉁몬(92) [3] | training≥25, mistakes≤3 | 아이스몬(236) [4] |
|  | training≥25, mistakes≥4 | 록몬(708) [4] |
|  | training≤24, mistakes≤3 | 모노크로몬(96) [4] |
|  | training≤24, mistakes≥4 | 워매몬(137) [4] |
| 올챙몬(93) [3] | training≥25, mistakes≤3 | 개굴몬(99) [4] |
|  | training≥25, mistakes≥4 | 쿠가몬(98) [4] |
|  | training≤24, mistakes≤3 | 가와파몬(253) [4] |
|  | training≤24, mistakes≥4 | 달팽이워매몬(175) [4] |
| 캅테리몬(94) [4] | advanceEvo AND battles≥40, mistakes≤3 | 아트라캅테리몬(100) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 오쿠와몬(104) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 자가몬(101) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
| 토타몬(95) [4] | pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≥40, mistakes≤3 | 아트라캅테리몬(100) [5] |
|  | pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≥40, mistakes≥4 | 오쿠와몬(104) [5] |
|  | pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≤39, mistakes≤3 | 자가몬(101) [5] |
|  | pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≥40, mistakes≤3 | 사우자몬(254) [5] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≥40, mistakes≥4 | 자가몬(101) [5] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≤39, mistakes≤3 | 슈퍼스타몬(179) [5] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=코에몬(731) AND advanceEvo AND battles≥40, mistakes≤3 | 캡틴후크몬(685) [5] |
|  | pastEvo[3]=코에몬(731) AND advanceEvo AND battles≥40, mistakes≥4 | 맘몬(13) [5] |
|  | pastEvo[3]=코에몬(731) AND advanceEvo AND battles≤39, mistakes≤3 | 자가몬(101) [5] |
|  | pastEvo[3]=코에몬(731) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 모노크로몬(96) [4] | advanceEvo AND battles≥40, mistakes≤3 | 운석몬(237) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 빅콩알몬(66) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 트리세라몬(102) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
| 스타몬(97) [4] | pastEvo[3]=아르마몬(309) AND advanceEvo AND battles≥40, mistakes≤3 | 브라키몬(370) [5] |
|  | pastEvo[3]=아르마몬(309) AND advanceEvo AND battles≥40, mistakes≥4 | 폭탄몬(155) [5] |
|  | pastEvo[3]=아르마몬(309) AND advanceEvo AND battles≤39, mistakes≤3 | 슈퍼스타몬(179) [5] |
|  | pastEvo[3]=아르마몬(309) AND advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≥40, mistakes≤3 | 사우자몬(254) [5] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≥40, mistakes≥4 | 자가몬(101) [5] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≤39, mistakes≤3 | 슈퍼스타몬(179) [5] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 쿠가몬(98) [4] | pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≥40, mistakes≤3 | 아트라캅테리몬(100) [5] |
|  | pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≥40, mistakes≥4 | 오쿠와몬(104) [5] |
|  | pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≤39, mistakes≤3 | 자가몬(101) [5] |
|  | pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≥40, mistakes≤3 | 왕개굴몬(105) [5] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≥40, mistakes≥4 | 오쿠와몬(104) [5] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≤39, mistakes≤3 | 사우자몬(254) [5] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 개굴몬(99) [4] | advanceEvo AND battles≥40, mistakes≤3 | 왕개굴몬(105) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 오쿠와몬(104) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 사우자몬(254) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
| 아트라캅테리몬(100) [5] | advanceEvo AND battles≥80, mistakes≤2 | 헤라클레스캅테리몬(106) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 그랜쿠가몬(212) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 엘도라디몬(364) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
| 자가몬(101) [5] | pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≥80, mistakes≤2 | 헤라클레스캅테리몬(106) [6] |
|  | pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≥80, mistakes≥3 | 그랜쿠가몬(212) [6] |
|  | pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≤79, mistakes≤2 | 엘도라디몬(364) [6] |
|  | pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≥80, mistakes≤2 | 점보가메몬(255) [6] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≥80, mistakes≥3 | 엘도라디몬(364) [6] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≤79, mistakes≤2 | 프린스콩알몬(178) [6] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=코에몬(731) AND advanceEvo AND battles≥80, mistakes≤2 | 오레그몬(701) [10] |
|  | pastEvo[3]=코에몬(731) AND advanceEvo AND battles≥80, mistakes≥3 | 스컬맘몬(20) [6] |
|  | pastEvo[3]=코에몬(731) AND advanceEvo AND battles≤79, mistakes≤2 | 엘도라디몬(364) [6] |
|  | pastEvo[3]=코에몬(731) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 트리세라몬(102) [5] | advanceEvo AND battles≥80, mistakes≤2 | 블래스트몬(238) [10] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 반쵸록몬(714) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 데커드라몬(707) [10] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
| 피콜몬(103) [5] | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≥80, mistakes≤2 | 바이킹몬(180) [6] |
|  | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≥80, mistakes≥3 | 프레시오몬(131) [6] |
|  | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≤79, mistakes≤2 | 마린엔젤몬(129) [6] |
|  | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=루나몬(256) AND advanceEvo AND battles≥80, mistakes≤2 | 다이아나몬(259) [6] |
|  | pastEvo[3]=루나몬(256) AND advanceEvo AND battles≥80, mistakes≥3 | 마그나드라몬(107) [6] |
|  | pastEvo[3]=루나몬(256) AND advanceEvo AND battles≤79, mistakes≤2 | 마린엔젤몬(129) [6] |
|  | pastEvo[3]=루나몬(256) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 오쿠와몬(104) [5] | pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≥80, mistakes≤2 | 헤라클레스캅테리몬(106) [6] |
|  | pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≥80, mistakes≥3 | 그랜쿠가몬(212) [6] |
|  | pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≤79, mistakes≤2 | 엘도라디몬(364) [6] |
|  | pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≥80, mistakes≤2 | 푸쿠몬(132) [6] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≥80, mistakes≥3 | 그랜쿠가몬(212) [6] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≤79, mistakes≤2 | 점보가메몬(255) [6] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 왕개굴몬(105) [5] | advanceEvo AND battles≥80, mistakes≤2 | 푸쿠몬(132) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 그랜쿠가몬(212) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 점보가메몬(255) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
| 피치몬(110) [1] | training>5 | 둥실몬(111) [2] |
|  | NOT training>5 AND training>2 | chapmon(251) [2] |
|  | NOT training>5 AND NOT training>2 | 문몬(710) [2] |
| 둥실몬(111) [2] | lucemon flag | lucemon(233) [3] |
|  | impmon flag | 임프몬(194) [3] |
|  | care mistakes 0-2 | 쉬라몬(112) [3] |
|  | care mistakes 3-5 | 스윔몬(719) [3] |
|  | care mistakes 6+ | 샤코몬(114) [3] |
| 쉬라몬(112) [3] | training≥25, mistakes≤3 | 원뿔몬(115) [4] |
|  | training≥25, mistakes≥4 | 돌핀몬(116) [4] |
|  | training≤24, mistakes≤3 | 프리지몬(142) [4] |
|  | training≤24, mistakes≥4 | 달팽이워매몬(175) [4] |
| 크랩몬(113) [3] | training≥25, mistakes≤3 | 쉘몬(152) [4] |
|  | training≥25, mistakes≥4 | 에비드라몬(119) [4] |
|  | training≤24, mistakes≤3 | 돌핀몬(116) [4] |
|  | training≤24, mistakes≥4 | 달팽이워매몬(175) [4] |
| 샤코몬(114) [3] | training≥25, mistakes≤3 | 옥토몬(121) [4] |
|  | training≥25, mistakes≥4 | 연체몬(120) [4] |
|  | training≤24, mistakes≤3 | 쉘몬(152) [4] |
|  | training≤24, mistakes≥4 | 달팽이워매몬(175) [4] |
| 원뿔몬(115) [4] | advanceEvo AND battles≥40, mistakes≤3 | 쥬드몬(122) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 고래몬(123) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 피콜몬(103) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
| 돌핀몬(116) [4] | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≥40, mistakes≤3 | 쥬드몬(122) [5] |
|  | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≥40, mistakes≥4 | 고래몬(123) [5] |
|  | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≤39, mistakes≤3 | 피콜몬(103) [5] |
|  | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≥40, mistakes≤3 | 스콜피온몬(125) [5] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≥40, mistakes≥4 | 다이버몬(126) [5] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≤39, mistakes≤3 | 고래몬(123) [5] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 시드라몬(117) [4] | pastEvo[3]=베타몬(134) AND advanceEvo AND battles≥40, mistakes≤3 | 메가시드라몬(124) [5] |
|  | pastEvo[3]=베타몬(134) AND advanceEvo AND battles≥40, mistakes≥4 | 메가드라몬(67) [5] |
|  | pastEvo[3]=베타몬(134) AND advanceEvo AND battles≤39, mistakes≤3 | 엑스티라노몬(144) [5] |
|  | pastEvo[3]=베타몬(134) AND advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
|  | pastEvo[3]=스윔몬(719) AND advanceEvo AND battles≥40, mistakes≤3 | 고래몬(123) [5] |
|  | pastEvo[3]=스윔몬(719) AND advanceEvo AND battles≥40, mistakes≥4 | 메가시드라몬(124) [5] |
|  | pastEvo[3]=스윔몬(719) AND advanceEvo AND battles≤39, mistakes≤3 | 데이터몬(173) [5] |
|  | pastEvo[3]=스윔몬(719) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 씨라몬(118) [4] | advanceEvo AND battles≥40, mistakes≤3 | 고래몬(123) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 메가시드라몬(124) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 데이터몬(173) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
| 에비드라몬(119) [4] | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≥40, mistakes≤3 | 스콜피온몬(125) [5] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≥40, mistakes≥4 | 다이버몬(126) [5] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≤39, mistakes≤3 | 고래몬(123) [5] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≥40, mistakes≤3 | 다이버몬(126) [5] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≥40, mistakes≥4 | 오로치몬(467) [5] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≤39, mistakes≤3 | 기가드라몬(658) [5] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 연체몬(120) [4] | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≥40, mistakes≤3 | 드라고몬(128) [5] |
|  | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≥40, mistakes≥4 | 마린데블몬(127) [5] |
|  | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≤39, mistakes≤3 | 스콜피온몬(125) [5] |
|  | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=아르카디몬 성장기(394) AND advanceEvo AND battles≥40, mistakes≤3 | 아르카디몬 완전체(396) [5] |
|  | pastEvo[3]=아르카디몬 성장기(394) AND advanceEvo AND battles≥40, mistakes≥4 | 키메라몬(197) [5] |
|  | pastEvo[3]=아르카디몬 성장기(394) AND advanceEvo AND battles≤39, mistakes≤3 | 마린데블몬(127) [5] |
|  | pastEvo[3]=아르카디몬 성장기(394) AND advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 옥토몬(121) [4] | advanceEvo AND battles≥40, mistakes≤3 | 드라고몬(128) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 마린데블몬(127) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 스콜피온몬(125) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
| 쥬드몬(122) [5] | advanceEvo AND battles≥80, mistakes≤2 | 바이킹몬(180) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 프레시오몬(131) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 마린엔젤몬(129) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
| 고래몬(123) [5] | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≥80, mistakes≤2 | 바이킹몬(180) [6] |
|  | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≥80, mistakes≥3 | 프레시오몬(131) [6] |
|  | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≤79, mistakes≤2 | 마린엔젤몬(129) [6] |
|  | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=스윔몬(719) AND advanceEvo AND battles≥80, mistakes≤2 | 넵튠몬(202) [6] |
|  | pastEvo[3]=스윔몬(719) AND advanceEvo AND battles≥80, mistakes≥3 | 메탈시드라몬(130) [6] |
|  | pastEvo[3]=스윔몬(719) AND advanceEvo AND battles≤79, mistakes≤2 | 이바몬(186) [6] |
|  | pastEvo[3]=스윔몬(719) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≥80, mistakes≤2 | 서피몬(718) [6] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≥80, mistakes≥3 | 스플래시몬(711) [10] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≤79, mistakes≤2 | 프레시오몬(131) [6] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 메가시드라몬(124) [5] | pastEvo[3]=베타몬(134) AND advanceEvo AND battles≥80, mistakes≤2 | 메탈시드라몬(130) [6] |
|  | pastEvo[3]=베타몬(134) AND advanceEvo AND battles≥80, mistakes≥3 | 파워드라몬(71) [6] |
|  | pastEvo[3]=베타몬(134) AND advanceEvo AND battles≤79, mistakes≤2 | 바커스몬(713) [6] |
|  | pastEvo[3]=베타몬(134) AND advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
|  | pastEvo[3]=스윔몬(719) AND advanceEvo AND battles≥80, mistakes≤2 | 넵튠몬(202) [6] |
|  | pastEvo[3]=스윔몬(719) AND advanceEvo AND battles≥80, mistakes≥3 | 메탈시드라몬(130) [6] |
|  | pastEvo[3]=스윔몬(719) AND advanceEvo AND battles≤79, mistakes≤2 | 이바몬(186) [6] |
|  | pastEvo[3]=스윔몬(719) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 스콜피온몬(125) [5] | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≥80, mistakes≤2 | 푸쿠몬(132) [6] |
|  | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≥80, mistakes≥3 | 리바이어몬(203) [6] |
|  | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≤79, mistakes≤2 | 서피몬(718) [6] |
|  | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≥80, mistakes≤2 | 서피몬(718) [6] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≥80, mistakes≥3 | 스플래시몬(711) [10] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≤79, mistakes≤2 | 프레시오몬(131) [6] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 다이버몬(126) [5] | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≥80, mistakes≤2 | 서피몬(718) [6] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≥80, mistakes≥3 | 스플래시몬(711) [10] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≤79, mistakes≤2 | 프레시오몬(131) [6] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≥80, mistakes≤2 | 스플래시몬(711) [10] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≥80, mistakes≥3 | 도르빅크몬(468) [10] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≤79, mistakes≤2 | 캐논드라몬(192) [6] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 마린데블몬(127) [5] | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≥80, mistakes≤2 | 푸쿠몬(132) [6] |
|  | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≥80, mistakes≥3 | 리바이어몬(203) [6] |
|  | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≤79, mistakes≤2 | 서피몬(718) [6] |
|  | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=아르카디몬 성장기(394) AND advanceEvo AND battles≥80, mistakes≤2 | 아르카디몬 궁극체(397) [6] |
|  | pastEvo[3]=아르카디몬 성장기(394) AND advanceEvo AND battles≥80, mistakes≥3 | 데스몬(193) [6] |
|  | pastEvo[3]=아르카디몬 성장기(394) AND advanceEvo AND battles≤79, mistakes≤2 | 리바이어몬(203) [6] |
|  | pastEvo[3]=아르카디몬 성장기(394) AND advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 드라고몬(128) [5] | advanceEvo AND battles≥80, mistakes≤2 | 푸쿠몬(132) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 리바이어몬(203) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 서피몬(718) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
| 코로몬(133) [2] | pastEvo[0]=Egg736(736) AND training>5 | 헉몬(721) [3] |
|  | pastEvo[0]=Egg736(736) AND NOT training>5 | 아구몬(77) [3] |
|  | pastEvo[0]=Egg24(24) AND lucemon flag | lucemon(233) [3] |
|  | pastEvo[0]=Egg24(24) AND impmon flag | 임프몬(194) [3] |
|  | pastEvo[0]=Egg24(24) AND care mistakes 0-2 | 아구몬(77) [3] |
|  | pastEvo[0]=Egg24(24) AND care mistakes 3-5 | 베타몬(134) [3] |
|  | pastEvo[0]=Egg24(24) AND care mistakes 6+ | 아르마몬(309) [3] |
|  | pastEvo[0]=other | — (no evolution) |
| 베타몬(134) [3] | training≥25, mistakes≤3 | 시드라몬(117) [4] |
|  | training≥25, mistakes≥4 | 에어드라몬(136) [4] |
|  | training≤24, mistakes≤3 | 태스크몬(168) [4] |
|  | training≤24, mistakes≥4 | 워매몬(137) [4] |
| 티라노몬(135) [4] | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≥40, mistakes≤3 | 메탈그레이몬(62) [5] |
|  | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≥40, mistakes≥4 | 에어로브이드라몬(41) [5] |
|  | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≤39, mistakes≤3 | 메탈티라노몬(172) [5] |
|  | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
|  | pastEvo[3]=길몬(353) AND advanceEvo AND battles≥40, mistakes≤3 | 메가로그라우몬(355) [5] |
|  | pastEvo[3]=길몬(353) AND advanceEvo AND battles≥40, mistakes≥4 | 마스터티라노몬(380) [5] |
|  | pastEvo[3]=길몬(353) AND advanceEvo AND battles≤39, mistakes≤3 | 탱크드라몬(287) [5] |
|  | pastEvo[3]=길몬(353) AND advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 에어드라몬(136) [4] | pastEvo[3]=베타몬(134) AND advanceEvo AND battles≥40, mistakes≤3 | 메가시드라몬(124) [5] |
|  | pastEvo[3]=베타몬(134) AND advanceEvo AND battles≥40, mistakes≥4 | 메가드라몬(67) [5] |
|  | pastEvo[3]=베타몬(134) AND advanceEvo AND battles≤39, mistakes≤3 | 엑스티라노몬(144) [5] |
|  | pastEvo[3]=베타몬(134) AND advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≥40, mistakes≤3 | 윙드라몬(341) [5] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≥40, mistakes≥4 | 그라운드라몬(344) [5] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≤39, mistakes≤3 | 메가드라몬(67) [5] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 워매몬(137) [4] | advanceEvo AND pastEvo[3]=아구몬(77) AND advanceEvo AND battles≥40, mistakes≤3 | 메탈그레이몬(62) [5] |
|  | advanceEvo AND pastEvo[3]=아구몬(77) AND advanceEvo AND battles≥40, mistakes≥4 | 에어로브이드라몬(41) [5] |
|  | advanceEvo AND pastEvo[3]=아구몬(77) AND advanceEvo AND battles≤39, mistakes≤3 | 메탈티라노몬(172) [5] |
|  | advanceEvo AND pastEvo[3]=아구몬(77) AND advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
|  | advanceEvo AND pastEvo[3]=베타몬(134) AND advanceEvo AND battles≥40, mistakes≤3 | 메가시드라몬(124) [5] |
|  | advanceEvo AND pastEvo[3]=베타몬(134) AND advanceEvo AND battles≥40, mistakes≥4 | 메가드라몬(67) [5] |
|  | advanceEvo AND pastEvo[3]=베타몬(134) AND advanceEvo AND battles≤39, mistakes≤3 | 엑스티라노몬(144) [5] |
|  | advanceEvo AND pastEvo[3]=베타몬(134) AND advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
|  | advanceEvo AND pastEvo[3]=아르마몬(309) AND advanceEvo AND battles≥40, mistakes≤3 | 브라키몬(370) [5] |
|  | advanceEvo AND pastEvo[3]=아르마몬(309) AND advanceEvo AND battles≥40, mistakes≥4 | 폭탄몬(155) [5] |
|  | advanceEvo AND pastEvo[3]=아르마몬(309) AND advanceEvo AND battles≤39, mistakes≤3 | 슈퍼스타몬(179) [5] |
|  | advanceEvo AND pastEvo[3]=아르마몬(309) AND advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
|  | advanceEvo AND pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≥40, mistakes≤3 | 아트라캅테리몬(100) [5] |
|  | advanceEvo AND pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≥40, mistakes≥4 | 오쿠와몬(104) [5] |
|  | advanceEvo AND pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≤39, mistakes≤3 | 자가몬(101) [5] |
|  | advanceEvo AND pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
|  | advanceEvo AND pastEvo[3]=울퉁몬(92) AND advanceEvo AND battles≥40, mistakes≤3 | 운석몬(237) [5] |
|  | advanceEvo AND pastEvo[3]=울퉁몬(92) AND advanceEvo AND battles≥40, mistakes≥4 | 빅콩알몬(66) [5] |
|  | advanceEvo AND pastEvo[3]=울퉁몬(92) AND advanceEvo AND battles≤39, mistakes≤3 | 트리세라몬(102) [5] |
|  | advanceEvo AND pastEvo[3]=울퉁몬(92) AND advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
|  | advanceEvo AND pastEvo[3]=코캅테리몬(305) AND advanceEvo AND battles≥40, mistakes≤3 | 메타리페쿠와가몬(307) [5] |
|  | advanceEvo AND pastEvo[3]=코캅테리몬(305) AND advanceEvo AND battles≥40, mistakes≥4 | 사이버드라몬(64) [5] |
|  | advanceEvo AND pastEvo[3]=코캅테리몬(305) AND advanceEvo AND battles≤39, mistakes≤3 | 전갈몬(676) [5] |
|  | advanceEvo AND pastEvo[3]=코캅테리몬(305) AND advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
|  | advanceEvo AND pastEvo[3]=가오몬(242) AND advanceEvo AND battles≥40, mistakes≤3 | 마하가오가몬(244) [5] |
|  | advanceEvo AND pastEvo[3]=가오몬(242) AND advanceEvo AND battles≥40, mistakes≥4 | 워가루몬(14) [5] |
|  | advanceEvo AND pastEvo[3]=가오몬(242) AND advanceEvo AND battles≤39, mistakes≤3 | 미노타몬(680) [4] |
|  | advanceEvo AND pastEvo[3]=가오몬(242) AND advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
|  | advanceEvo AND pastEvo[3]=베어몬(716) AND advanceEvo AND battles≥40, mistakes≤3 | 아이언레오몬(201) [5] |
|  | advanceEvo AND pastEvo[3]=베어몬(716) AND advanceEvo AND battles≥40, mistakes≥4 | 케르베로스몬(303) [5] |
|  | advanceEvo AND pastEvo[3]=베어몬(716) AND advanceEvo AND battles≤39, mistakes≤3 | 팬더몬(735) [5] |
|  | advanceEvo AND pastEvo[3]=베어몬(716) AND advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
|  | advanceEvo AND pastEvo[3]=레오르몬(293) AND advanceEvo AND battles≥40, mistakes≤3 | 로더레오몬(295) [5] |
|  | advanceEvo AND pastEvo[3]=레오르몬(293) AND advanceEvo AND battles≥40, mistakes≥4 | 화이트레오몬(369) [5] |
|  | advanceEvo AND pastEvo[3]=레오르몬(293) AND advanceEvo AND battles≤39, mistakes≤3 | 나이트몬(65) [5] |
|  | advanceEvo AND pastEvo[3]=레오르몬(293) AND advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
|  | advanceEvo AND pastEvo[3]=츄몬(729) AND advanceEvo AND battles≥40, mistakes≤3 | 에테몬(156) [5] |
|  | advanceEvo AND pastEvo[3]=츄몬(729) AND advanceEvo AND battles≥40, mistakes≥4 | 디지타마몬(161) [5] |
|  | advanceEvo AND pastEvo[3]=츄몬(729) AND advanceEvo AND battles≤39, mistakes≤3 | 배드퍼펫몬(68) [5] |
|  | advanceEvo AND pastEvo[3]=츄몬(729) AND advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
|  | advanceEvo AND pastEvo[3]=other | — (no evolution) |
| 퍼펫몬(139) [5] | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≥80, mistakes≤2 | 워그레이몬(69) [6] |
|  | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≥80, mistakes≥3 | 알포스브이드라몬(183) [6] |
|  | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≤79, mistakes≤2 | 러스트티라노몬(691) [6] |
|  | pastEvo[3]=아구몬(77) AND advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
|  | pastEvo[3]=베타몬(134) AND advanceEvo AND battles≥80, mistakes≤2 | 메탈시드라몬(130) [6] |
|  | pastEvo[3]=베타몬(134) AND advanceEvo AND battles≥80, mistakes≥3 | 파워드라몬(71) [6] |
|  | pastEvo[3]=베타몬(134) AND advanceEvo AND battles≤79, mistakes≤2 | 바커스몬(713) [6] |
|  | pastEvo[3]=베타몬(134) AND advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
|  | pastEvo[3]=아르마몬(309) AND advanceEvo AND battles≥80, mistakes≤2 | 오레그몬(701) [10] |
|  | pastEvo[3]=아르마몬(309) AND advanceEvo AND battles≥80, mistakes≥3 | 쿠레니암몬(692) [6] |
|  | pastEvo[3]=아르마몬(309) AND advanceEvo AND battles≤79, mistakes≤2 | 프린스콩알몬(178) [6] |
|  | pastEvo[3]=아르마몬(309) AND advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
|  | pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≥80, mistakes≤2 | 헤라클레스캅테리몬(106) [6] |
|  | pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≥80, mistakes≥3 | 그랜쿠가몬(212) [6] |
|  | pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≤79, mistakes≤2 | 엘도라디몬(364) [6] |
|  | pastEvo[3]=텐타몬(91) AND advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
|  | pastEvo[3]=울퉁몬(92) AND advanceEvo AND battles≥80, mistakes≤2 | 블래스트몬(238) [10] |
|  | pastEvo[3]=울퉁몬(92) AND advanceEvo AND battles≥80, mistakes≥3 | 반쵸록몬(714) [6] |
|  | pastEvo[3]=울퉁몬(92) AND advanceEvo AND battles≤79, mistakes≤2 | 데커드라몬(707) [10] |
|  | pastEvo[3]=울퉁몬(92) AND advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
|  | pastEvo[3]=코캅테리몬(305) AND advanceEvo AND battles≥80, mistakes≤2 | 타이런트캅테리몬(308) [6] |
|  | pastEvo[3]=코캅테리몬(305) AND advanceEvo AND battles≥80, mistakes≥3 | 건드라몬(703) [6] |
|  | pastEvo[3]=코캅테리몬(305) AND advanceEvo AND battles≤79, mistakes≤2 | 자미엘몬(699) [10] |
|  | pastEvo[3]=코캅테리몬(305) AND advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
|  | pastEvo[3]=가오몬(242) AND advanceEvo AND battles≥80, mistakes≤2 | 미라주가오가몬(245) [6] |
|  | pastEvo[3]=가오몬(242) AND advanceEvo AND battles≥80, mistakes≥3 | 메탈가루몬(70) [6] |
|  | pastEvo[3]=가오몬(242) AND advanceEvo AND battles≤79, mistakes≤2 | 카리스몬(681) [6] |
|  | pastEvo[3]=가오몬(242) AND advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
|  | pastEvo[3]=베어몬(716) AND advanceEvo AND battles≥80, mistakes≤2 | 마르스몬(314) [6] |
|  | pastEvo[3]=베어몬(716) AND advanceEvo AND battles≥80, mistakes≥3 | 아누비스몬(304) [6] |
|  | pastEvo[3]=베어몬(716) AND advanceEvo AND battles≤79, mistakes≤2 | 할배몬(722) [6] |
|  | pastEvo[3]=베어몬(716) AND advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
|  | pastEvo[3]=레오르몬(293) AND advanceEvo AND battles≥80, mistakes≤2 | 반쵸레오몬(296) [6] |
|  | pastEvo[3]=레오르몬(293) AND advanceEvo AND battles≥80, mistakes≥3 | 샤벨레오몬(108) [6] |
|  | pastEvo[3]=레오르몬(293) AND advanceEvo AND battles≤79, mistakes≤2 | 로드나이트몬(190) [6] |
|  | pastEvo[3]=레오르몬(293) AND advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 프리지몬(142) [4] | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≥40, mistakes≤3 | 쥬드몬(122) [5] |
|  | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≥40, mistakes≥4 | 고래몬(123) [5] |
|  | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≤39, mistakes≤3 | 피콜몬(103) [5] |
|  | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=루나몬(256) AND advanceEvo AND battles≥40, mistakes≤3 | 크레세몬(258) [5] |
|  | pastEvo[3]=루나몬(256) AND advanceEvo AND battles≥40, mistakes≥4 | 엔젤우몬(87) [5] |
|  | pastEvo[3]=루나몬(256) AND advanceEvo AND battles≤39, mistakes≤3 | 피콜몬(103) [5] |
|  | pastEvo[3]=루나몬(256) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 스컬그레이몬(143) [5] | advanceEvo | 블랙워그레이몬(184) [6] |
| 엑스티라노몬(144) [5] | advanceEvo AND battles≥80, mistakes≤2 | 메탈시드라몬(130) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 파워드라몬(71) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 바커스몬(713) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
| 켄터스몬(150) [4] | pastEvo[3]=레오르몬(293) AND advanceEvo AND battles≥40, mistakes≤3 | 로더레오몬(295) [5] |
|  | pastEvo[3]=레오르몬(293) AND advanceEvo AND battles≥40, mistakes≥4 | 화이트레오몬(369) [5] |
|  | pastEvo[3]=레오르몬(293) AND advanceEvo AND battles≤39, mistakes≤3 | 나이트몬(65) [5] |
|  | pastEvo[3]=레오르몬(293) AND advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
|  | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≥40, mistakes≤3 | 큐우키몬(733) [5] |
|  | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≥40, mistakes≥4 | 나이트몬(65) [5] |
|  | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≤39, mistakes≤3 | 아수라몬(84) [5] |
|  | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 우가몬(151) [4] | advanceEvo AND battles≥40, mistakes≤3 | 에테몬(156) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 디지타마몬(161) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 배드퍼펫몬(68) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
| 쉘몬(152) [4] | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≥40, mistakes≤3 | 드라고몬(128) [5] |
|  | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≥40, mistakes≥4 | 마린데블몬(127) [5] |
|  | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≤39, mistakes≤3 | 스콜피온몬(125) [5] |
|  | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≥40, mistakes≤3 | 스콜피온몬(125) [5] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≥40, mistakes≥4 | 다이버몬(126) [5] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≤39, mistakes≤3 | 고래몬(123) [5] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 두리몬(153) [4] | advanceEvo AND battles≥40, mistakes≤3 | 브라키몬(370) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 폭탄몬(155) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 슈퍼스타몬(179) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
| 스카몬(154) [4] | advanceEvo AND battles≥40, mistakes≤3 | 에테몬(156) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 디지타마몬(161) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 배드퍼펫몬(68) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
| 폭탄몬(155) [5] | advanceEvo AND battles≥80, mistakes≤2 | 오레그몬(701) [10] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 쿠레니암몬(692) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 프린스콩알몬(178) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
| 에테몬(156) [5] | advanceEvo AND battles≥80, mistakes≤2 | 메탈에테몬(109) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 타이타몬(689) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 데블타몬(185) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
| 모털몬(159) [4] | advanceEvo AND battles≥40, mistakes≤3 | 아이언레오몬(201) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 케르베로스몬(303) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 팬더몬(735) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
| 디지타마몬(161) [5] | advanceEvo AND battles≥80, mistakes≤2 | 메탈에테몬(109) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 타이타몬(689) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 데블타몬(185) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
| 가지몬(163) [3] | training≥25, mistakes≤3 | 다크티라노몬(165) [4] |
|  | training≥25, mistakes≥4 | 아이스데블몬(725) [4] |
|  | training≤24, mistakes≤3 | 가오가몬(243) [4] |
|  | training≤24, mistakes≥4 | 도그몬(410) [4] |
| 기자몬(164) [3] | training≥25, mistakes≤3 | 에비드라몬(119) [4] |
|  | training≥25, mistakes≥4 | 사이크론몬(166) [4] |
|  | training≤24, mistakes≤3 | 데블드라몬(167) [4] |
|  | training≤24, mistakes≥4 | 달팽이워매몬(175) [4] |
| 다크티라노몬(165) [4] | advanceEvo AND battles≥40, mistakes≤3 | 메탈티라노몬(172) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 블루메라몬(717) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 마하가오가몬(244) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
| 사이크론몬(166) [4] | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≥40, mistakes≤3 | 다이버몬(126) [5] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≥40, mistakes≥4 | 오로치몬(467) [5] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≤39, mistakes≤3 | 기가드라몬(658) [5] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≥40, mistakes≤3 | 사이버드라몬(64) [5] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≥40, mistakes≥4 | 오로치몬(467) [5] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≤39, mistakes≤3 | 기가드라몬(658) [5] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 데블드라몬(167) [4] | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≥40, mistakes≤3 | 사이버드라몬(64) [5] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≥40, mistakes≥4 | 오로치몬(467) [5] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≤39, mistakes≤3 | 기가드라몬(658) [5] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≥40, mistakes≤3 | 다이버몬(126) [5] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≥40, mistakes≥4 | 오로치몬(467) [5] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≤39, mistakes≤3 | 기가드라몬(658) [5] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≥40, mistakes≤3 | 묘티스몬(17) [5] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≥40, mistakes≥4 | 기가드라몬(658) [5] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≤39, mistakes≤3 | 아라크네몬(419) [5] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 태스크몬(168) [4] | advanceEvo AND battles≥40, mistakes≤3 | 메가시드라몬(124) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 메가드라몬(67) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 엑스티라노몬(144) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
| 델타몬(170) [4] | advanceEvo AND battles≥40, mistakes≤3 | 아르카디몬 완전체(396) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 키메라몬(197) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 마린데블몬(127) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
| 메탈티라노몬(172) [5] | pastEvo[4]=티라노몬(135) AND advanceEvo AND battles≥80, mistakes≤2 | 워그레이몬(69) [6] |
|  | pastEvo[4]=티라노몬(135) AND advanceEvo AND battles≥80, mistakes≥3 | 알포스브이드라몬(183) [6] |
|  | pastEvo[4]=티라노몬(135) AND advanceEvo AND battles≤79, mistakes≤2 | 러스트티라노몬(691) [6] |
|  | pastEvo[4]=티라노몬(135) AND advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
|  | pastEvo[4]=다크티라노몬(165) AND advanceEvo AND battles≥80, mistakes≤2 | 파워드라몬(71) [6] |
|  | pastEvo[4]=다크티라노몬(165) AND advanceEvo AND battles≥80, mistakes≥3 | 그라비몬(702) [10] |
|  | pastEvo[4]=다크티라노몬(165) AND advanceEvo AND battles≤79, mistakes≤2 | 미라주가오가몬(245) [6] |
|  | pastEvo[4]=다크티라노몬(165) AND advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
|  | pastEvo[4]=other | — (no evolution) |
| 데이터몬(173) [5] | advanceEvo AND battles≥80, mistakes≤2 | 넵튠몬(202) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 메탈시드라몬(130) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 이바몬(186) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
| 달팽이워매몬(175) [4] | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≥40, mistakes≤3 | 쥬드몬(122) [5] |
|  | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≥40, mistakes≥4 | 고래몬(123) [5] |
|  | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≤39, mistakes≤3 | 피콜몬(103) [5] |
|  | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=스윔몬(719) AND advanceEvo AND battles≥40, mistakes≤3 | 고래몬(123) [5] |
|  | pastEvo[3]=스윔몬(719) AND advanceEvo AND battles≥40, mistakes≥4 | 메가시드라몬(124) [5] |
|  | pastEvo[3]=스윔몬(719) AND advanceEvo AND battles≤39, mistakes≤3 | 데이터몬(173) [5] |
|  | pastEvo[3]=스윔몬(719) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≥40, mistakes≤3 | 드라고몬(128) [5] |
|  | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≥40, mistakes≥4 | 마린데블몬(127) [5] |
|  | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≤39, mistakes≤3 | 스콜피온몬(125) [5] |
|  | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≥40, mistakes≤3 | 사우자몬(254) [5] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≥40, mistakes≥4 | 자가몬(101) [5] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≤39, mistakes≤3 | 슈퍼스타몬(179) [5] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≥40, mistakes≤3 | 스콜피온몬(125) [5] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≥40, mistakes≥4 | 다이버몬(126) [5] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≤39, mistakes≤3 | 고래몬(123) [5] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≥40, mistakes≤3 | 다이버몬(126) [5] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≥40, mistakes≥4 | 오로치몬(467) [5] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≤39, mistakes≤3 | 기가드라몬(658) [5] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=루나몬(256) AND advanceEvo AND battles≥40, mistakes≤3 | 크레세몬(258) [5] |
|  | pastEvo[3]=루나몬(256) AND advanceEvo AND battles≥40, mistakes≥4 | 엔젤우몬(87) [5] |
|  | pastEvo[3]=루나몬(256) AND advanceEvo AND battles≤39, mistakes≤3 | 피콜몬(103) [5] |
|  | pastEvo[3]=루나몬(256) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≥40, mistakes≤3 | 왕개굴몬(105) [5] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≥40, mistakes≥4 | 오쿠와몬(104) [5] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≤39, mistakes≤3 | 사우자몬(254) [5] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=코에몬(731) AND advanceEvo AND battles≥40, mistakes≤3 | 캡틴후크몬(685) [5] |
|  | pastEvo[3]=코에몬(731) AND advanceEvo AND battles≥40, mistakes≥4 | 맘몬(13) [5] |
|  | pastEvo[3]=코에몬(731) AND advanceEvo AND battles≤39, mistakes≤3 | 자가몬(101) [5] |
|  | pastEvo[3]=코에몬(731) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 킹블랙워매몬(176) [5] | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≥80, mistakes≤2 | 바이킹몬(180) [6] |
|  | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≥80, mistakes≥3 | 프레시오몬(131) [6] |
|  | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≤79, mistakes≤2 | 마린엔젤몬(129) [6] |
|  | pastEvo[3]=쉬라몬(112) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=스윔몬(719) AND advanceEvo AND battles≥80, mistakes≤2 | 넵튠몬(202) [6] |
|  | pastEvo[3]=스윔몬(719) AND advanceEvo AND battles≥80, mistakes≥3 | 메탈시드라몬(130) [6] |
|  | pastEvo[3]=스윔몬(719) AND advanceEvo AND battles≤79, mistakes≤2 | 이바몬(186) [6] |
|  | pastEvo[3]=스윔몬(719) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≥80, mistakes≤2 | 푸쿠몬(132) [6] |
|  | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≥80, mistakes≥3 | 리바이어몬(203) [6] |
|  | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≤79, mistakes≤2 | 서피몬(718) [6] |
|  | pastEvo[3]=샤코몬(114) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≥80, mistakes≤2 | 점보가메몬(255) [6] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≥80, mistakes≥3 | 엘도라디몬(364) [6] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≤79, mistakes≤2 | 프린스콩알몬(178) [6] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≥80, mistakes≤2 | 서피몬(718) [6] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≥80, mistakes≥3 | 스플래시몬(711) [10] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≤79, mistakes≤2 | 프레시오몬(131) [6] |
|  | pastEvo[3]=크랩몬(113) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≥80, mistakes≤2 | 스플래시몬(711) [10] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≥80, mistakes≥3 | 도르빅크몬(468) [10] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≤79, mistakes≤2 | 캐논드라몬(192) [6] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=루나몬(256) AND advanceEvo AND battles≥80, mistakes≤2 | 다이아나몬(259) [6] |
|  | pastEvo[3]=루나몬(256) AND advanceEvo AND battles≥80, mistakes≥3 | 마그나드라몬(107) [6] |
|  | pastEvo[3]=루나몬(256) AND advanceEvo AND battles≤79, mistakes≤2 | 마린엔젤몬(129) [6] |
|  | pastEvo[3]=루나몬(256) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≥80, mistakes≤2 | 푸쿠몬(132) [6] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≥80, mistakes≥3 | 그랜쿠가몬(212) [6] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≤79, mistakes≤2 | 점보가메몬(255) [6] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=코에몬(731) AND advanceEvo AND battles≥80, mistakes≤2 | 오레그몬(701) [10] |
|  | pastEvo[3]=코에몬(731) AND advanceEvo AND battles≥80, mistakes≥3 | 스컬맘몬(20) [6] |
|  | pastEvo[3]=코에몬(731) AND advanceEvo AND battles≤79, mistakes≤2 | 엘도라디몬(364) [6] |
|  | pastEvo[3]=코에몬(731) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 슈퍼스타몬(179) [5] | pastEvo[3]=아르마몬(309) AND advanceEvo AND battles≥80, mistakes≤2 | 오레그몬(701) [10] |
|  | pastEvo[3]=아르마몬(309) AND advanceEvo AND battles≥80, mistakes≥3 | 쿠레니암몬(692) [6] |
|  | pastEvo[3]=아르마몬(309) AND advanceEvo AND battles≤79, mistakes≤2 | 프린스콩알몬(178) [6] |
|  | pastEvo[3]=아르마몬(309) AND advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≥80, mistakes≤2 | 점보가메몬(255) [6] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≥80, mistakes≥3 | 엘도라디몬(364) [6] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≤79, mistakes≤2 | 프린스콩알몬(178) [6] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 임프몬(194) [3] | advanceEvo | 베르제브몬(195) [6] |
| 베르제브몬(195) [6] | ultEvo(battles≥100, mistakes≤1) AND care mistakes<2 | 베르제브몬 브러스터 모드(215) [6] |
|  | ultEvo(battles≥100, mistakes≤1) AND NOT care mistakes<2 | — (no evolution) |
|  | NOT ultEvo(battles≥100, mistakes≤1) | — (no evolution) |
| 키메라몬(197) [5] | advanceEvo AND battles≥80, mistakes≤2 | 아르카디몬 궁극체(397) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 데스몬(193) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 리바이어몬(203) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
| 밀레니엄몬(198) [6] | advanceEvo | 문밀레니엄몬(199) [6] |
| 문밀레니엄몬(199) [6] | ultEvo(battles≥100, mistakes≤1) AND care mistakes<2 | 지드밀레니엄몬(200) [6] |
|  | ultEvo(battles≥100, mistakes≤1) AND NOT care mistakes<2 | — (no evolution) |
|  | NOT ultEvo(battles≥100, mistakes≤1) | — (no evolution) |
| 아이언레오몬(201) [5] | advanceEvo AND battles≥80, mistakes≤2 | 마르스몬(314) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 아누비스몬(304) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 할배몬(722) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
| 브이몬(204) [3] | training≥25, mistakes≤3 | 엑스브이몬(205) [4] |
|  | training≥25, mistakes≥4 | 브이드라몬(34) [4] |
|  | training≤24, mistakes≤3 | 코어드라몬(청)(340) [4] |
|  | training≤24, mistakes≥4 | 오메카몬(371) [4] |
| 엑스브이몬(205) [4] | advanceEvo AND battles≥40, mistakes≤3 | 에어로브이드라몬(41) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 에어로브이드라몬(41) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 윙드라몬(341) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
| 파일드라몬(206) [5] | advanceEvo | 황제드라몬 드래곤모드(207) [6] |
| 쿠라몬(218) [1] | training>5 | 츠메몬(219) [2] |
|  | NOT training>5 AND training>2 | 아르카디몬 유년기(393) [2] |
|  | NOT training>5 AND NOT training>2 | 초코몬(728) [2] |
| 츠메몬(219) [2] | lucemon flag | lucemon(233) [3] |
|  | impmon flag | 임프몬(194) [3] |
|  | care mistakes 0-2 | 케라몬(220) [3] |
|  | care mistakes 3-5 | 드라큐몬(382) [3] |
|  | care mistakes 6+ | 츄카이몬(654) [3] |
| 케라몬(220) [3] | training≥25, mistakes≤3 | 크리사리몬(221) [4] |
|  | training≥25, mistakes≥4 | 이블몬(403) [4] |
|  | training≤24, mistakes≤3 | 고스몬(11) [4] |
|  | training≤24, mistakes≥4 | 도그몬(410) [4] |
| 크리사리몬(221) [4] | advanceEvo AND battles≥40, mistakes≤3 | 인펠몬(222) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 스컬사탄몬(404) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 팬텀몬(18) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
| 인펠몬(222) [5] | advanceEvo AND battles≥80, mistakes≤2 | 디아블로몬(223) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 발바몬(405) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 피에몬(22) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
| Egg227(227) [0] | hatch | 도도몬(321) [1] |
| Egg228(228) [0] | hatch | 쿠라몬(218) [1] |
| lucemon(233) [3] | advanceEvo | lucemonfalldownmode(234) [5] |
|  | advanceEvo failed/unavailable | 다르크몬(414) [4] |
| lucemonfalldownmode(234) [5] | advanceEvo | lucemonsatanmode(235) [6] |
| 아이스몬(236) [4] | advanceEvo AND battles≥40, mistakes≤3 | 운석몬(237) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 빅콩알몬(66) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 트리세라몬(102) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
| 운석몬(237) [5] | advanceEvo AND battles≥80, mistakes≤2 | 블래스트몬(238) [10] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 반쵸록몬(714) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 데커드라몬(707) [10] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
| 가오몬(242) [3] | training≥25, mistakes≤3 | 가오가몬(243) [4] |
|  | training≥25, mistakes≥4 | 가루몬(7) [4] |
|  | training≤24, mistakes≤3 | 팡그몬(679) [4] |
|  | training≤24, mistakes≥4 | 워매몬(137) [4] |
| 가오가몬(243) [4] | pastEvo[3]=가오몬(242) AND advanceEvo AND battles≥40, mistakes≤3 | 마하가오가몬(244) [5] |
|  | pastEvo[3]=가오몬(242) AND advanceEvo AND battles≥40, mistakes≥4 | 워가루몬(14) [5] |
|  | pastEvo[3]=가오몬(242) AND advanceEvo AND battles≤39, mistakes≤3 | 미노타몬(680) [4] |
|  | pastEvo[3]=가오몬(242) AND advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
|  | pastEvo[3]=가지몬(163) AND advanceEvo AND battles≥40, mistakes≤3 | 메탈티라노몬(172) [5] |
|  | pastEvo[3]=가지몬(163) AND advanceEvo AND battles≥40, mistakes≥4 | 블루메라몬(717) [5] |
|  | pastEvo[3]=가지몬(163) AND advanceEvo AND battles≤39, mistakes≤3 | 마하가오가몬(244) [5] |
|  | pastEvo[3]=가지몬(163) AND advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 마하가오가몬(244) [5] | pastEvo[3]=가오몬(242) AND advanceEvo AND battles≥80, mistakes≤2 | 미라주가오가몬(245) [6] |
|  | pastEvo[3]=가오몬(242) AND advanceEvo AND battles≥80, mistakes≥3 | 메탈가루몬(70) [6] |
|  | pastEvo[3]=가오몬(242) AND advanceEvo AND battles≤79, mistakes≤2 | 카리스몬(681) [6] |
|  | pastEvo[3]=가오몬(242) AND advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
|  | pastEvo[3]=가지몬(163) AND advanceEvo AND battles≥80, mistakes≤2 | 파워드라몬(71) [6] |
|  | pastEvo[3]=가지몬(163) AND advanceEvo AND battles≥80, mistakes≥3 | 그라비몬(702) [10] |
|  | pastEvo[3]=가지몬(163) AND advanceEvo AND battles≤79, mistakes≤2 | 미라주가오가몬(245) [6] |
|  | pastEvo[3]=가지몬(163) AND advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| chapmon(251) [2] | lucemon flag | lucemon(233) [3] |
|  | impmon flag | 임프몬(194) [3] |
|  | care mistakes 0-2 | kamemon(252) [3] |
|  | care mistakes 3-5 | 크랩몬(113) [3] |
|  | care mistakes 6+ | 기자몬(164) [3] |
| kamemon(252) [3] | training≥25, mistakes≤3 | 가와파몬(253) [4] |
|  | training≥25, mistakes≥4 | 토타몬(95) [4] |
|  | training≤24, mistakes≤3 | 스타몬(97) [4] |
|  | training≤24, mistakes≥4 | 달팽이워매몬(175) [4] |
| 가와파몬(253) [4] | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≥40, mistakes≤3 | 사우자몬(254) [5] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≥40, mistakes≥4 | 자가몬(101) [5] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≤39, mistakes≤3 | 슈퍼스타몬(179) [5] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≥40, mistakes≤3 | 왕개굴몬(105) [5] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≥40, mistakes≥4 | 오쿠와몬(104) [5] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≤39, mistakes≤3 | 사우자몬(254) [5] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 사우자몬(254) [5] | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≥80, mistakes≤2 | 점보가메몬(255) [6] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≥80, mistakes≥3 | 엘도라디몬(364) [6] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≤79, mistakes≤2 | 프린스콩알몬(178) [6] |
|  | pastEvo[3]=kamemon(252) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≥80, mistakes≤2 | 푸쿠몬(132) [6] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≥80, mistakes≥3 | 그랜쿠가몬(212) [6] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≤79, mistakes≤2 | 점보가메몬(255) [6] |
|  | pastEvo[3]=올챙몬(93) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 루나몬(256) [3] | training≥25, mistakes≤3 | 레키스몬(257) [4] |
|  | training≥25, mistakes≥4 | 가트몬(83) [4] |
|  | training≤24, mistakes≤3 | 프리지몬(142) [4] |
|  | training≤24, mistakes≥4 | 달팽이워매몬(175) [4] |
| 레키스몬(257) [4] | advanceEvo AND battles≥40, mistakes≤3 | 크레세몬(258) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 엔젤우몬(87) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 피콜몬(103) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
| 크레세몬(258) [5] | advanceEvo AND battles≥80, mistakes≤2 | 다이아나몬(259) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 마그나드라몬(107) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 마린엔젤몬(129) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
| silphymon(267) [5] | advanceEvo | valkyrimon(268) [6] |
| 말벌몬(282) [4] | advanceEvo AND battles≥40, mistakes≤3 | 히사류우몬(337) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | cannonbeemon(283) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 스컬벌키몬(375) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
| cannonbeemon(283) [5] | advanceEvo AND battles≥80, mistakes≤2 | 오류우몬(338) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | tigervespamon(284) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 다이노타이거몬(376) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
| 실즈드라몬(286) [4] | advanceEvo AND battles≥40, mistakes≤3 | 메가로그라우몬(355) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 마스터티라노몬(380) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 탱크드라몬(287) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
| 탱크드라몬(287) [5] | advanceEvo AND battles≥80, mistakes≤2 | 듀크몬(356) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 홀리드라몬(381) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 다크드라몬(288) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
| 레오르몬(293) [3] | training≥25, mistakes≤3 | 라이아몬(294) [4] |
|  | training≥25, mistakes≥4 | 레오몬(80) [4] |
|  | training≤24, mistakes≤3 | 켄터스몬(150) [4] |
|  | training≤24, mistakes≥4 | 워매몬(137) [4] |
| 라이아몬(294) [4] | advanceEvo AND battles≥40, mistakes≤3 | 로더레오몬(295) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 화이트레오몬(369) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 나이트몬(65) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
| 로더레오몬(295) [5] | advanceEvo AND battles≥80, mistakes≤2 | 반쵸레오몬(296) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 샤벨레오몬(108) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 로드나이트몬(190) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
| 미네르바몬(300) [6] | advanceEvo | 메르바몬(301) [7] |
| 도베르몬(302) [4] | pastEvo[3]=베어몬(716) AND advanceEvo AND battles≥40, mistakes≤3 | 아이언레오몬(201) [5] |
|  | pastEvo[3]=베어몬(716) AND advanceEvo AND battles≥40, mistakes≥4 | 케르베로스몬(303) [5] |
|  | pastEvo[3]=베어몬(716) AND advanceEvo AND battles≤39, mistakes≤3 | 팬더몬(735) [5] |
|  | pastEvo[3]=베어몬(716) AND advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
|  | pastEvo[3]=드라큐몬(382) AND advanceEvo AND battles≥40, mistakes≤3 | 마타돌몬(384) [5] |
|  | pastEvo[3]=드라큐몬(382) AND advanceEvo AND battles≥40, mistakes≥4 | 와이즈몬(470) [5] |
|  | pastEvo[3]=드라큐몬(382) AND advanceEvo AND battles≤39, mistakes≤3 | 케르베로스몬(303) [5] |
|  | pastEvo[3]=드라큐몬(382) AND advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 케르베로스몬(303) [5] | pastEvo[3]=베어몬(716) AND advanceEvo AND battles≥80, mistakes≤2 | 마르스몬(314) [6] |
|  | pastEvo[3]=베어몬(716) AND advanceEvo AND battles≥80, mistakes≥3 | 아누비스몬(304) [6] |
|  | pastEvo[3]=베어몬(716) AND advanceEvo AND battles≤79, mistakes≤2 | 할배몬(722) [6] |
|  | pastEvo[3]=베어몬(716) AND advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
|  | pastEvo[3]=드라큐몬(382) AND advanceEvo AND battles≥80, mistakes≤2 | 그란드라큐몬(385) [6] |
|  | pastEvo[3]=드라큐몬(382) AND advanceEvo AND battles≥80, mistakes≥3 | 램프몬(471) [6] |
|  | pastEvo[3]=드라큐몬(382) AND advanceEvo AND battles≤79, mistakes≤2 | 아누비스몬(304) [6] |
|  | pastEvo[3]=드라큐몬(382) AND advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 코캅테리몬(305) [3] | training≥25, mistakes≤3 | 블레이드쿠가몬(306) [4] |
|  | training≥25, mistakes≥4 | 카우보이몬(74) [4] |
|  | training≤24, mistakes≤3 | 스나이몬(675) [4] |
|  | training≤24, mistakes≥4 | 워매몬(137) [4] |
| 블레이드쿠가몬(306) [4] | advanceEvo AND battles≥40, mistakes≤3 | 메타리페쿠와가몬(307) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 사이버드라몬(64) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 전갈몬(676) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
| 메타리페쿠와가몬(307) [5] | advanceEvo AND battles≥80, mistakes≤2 | 타이런트캅테리몬(308) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 건드라몬(703) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 자미엘몬(699) [10] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
| 아르마몬(309) [3] | training≥25, mistakes≤3 | 황금아르마몬(310) [4] |
|  | training≥25, mistakes≥4 | 두리몬(153) [4] |
|  | training≤24, mistakes≤3 | 스타몬(97) [4] |
|  | training≤24, mistakes≥4 | 워매몬(137) [4] |
| 황금아르마몬(310) [4] | advanceEvo AND battles≥40, mistakes≤3 | 브라키몬(370) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 폭탄몬(155) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 슈퍼스타몬(179) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
| 토우몬(311) [5] | advanceEvo | 슬래시엔젤몬(312) [6] |
| 그리즈몬(313) [4] | advanceEvo AND battles≥40, mistakes≤3 | 아이언레오몬(201) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 케르베로스몬(303) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 팬더몬(735) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
| 도도몬(321) [1] | training>5 | 도리몬(322) [2] |
|  | NOT training>5 AND training>2 | 기기몬(704) [2] |
|  | NOT training>5 AND NOT training>2 | 꼬마몬(347) [2] |
| 도리몬(322) [2] | lucemon flag | lucemon(233) [3] |
|  | impmon flag | 임프몬(194) [3] |
|  | care mistakes 0-2 | 돌몬(323) [3] |
|  | care mistakes 3-5 | 류우다몬(335) [3] |
|  | care mistakes 6+ | 드라코몬(339) [3] |
| 돌몬(323) [3] | training≥25, mistakes≤3 | 라프타드라몬(324) [4] |
|  | training≥25, mistakes≥4 | 돌가몬(328) [4] |
|  | training≤24, mistakes≤3 | 데크스돌가몬(331) [4] |
|  | training≤24, mistakes≥4 | 오메카몬(371) [4] |
| 라프타드라몬(324) [4] | advanceEvo AND battles≥40, mistakes≤3 | 그레이드몬(325) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 돌그레몬(329) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 데크스돌그레몬(332) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
| 그레이드몬(325) [5] | advanceEvo AND battles≥80, mistakes≤2 | 알파몬(326) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 돌고라몬(330) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 데크스돌고라몬(333) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
| 돌가몬(328) [4] | advanceEvo AND battles≥40, mistakes≤3 | 그레이드몬(325) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 돌그레몬(329) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 데크스돌그레몬(332) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
| 돌그레몬(329) [5] | advanceEvo AND battles≥80, mistakes≤2 | 알파몬(326) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 돌고라몬(330) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 데크스돌고라몬(333) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
| 데크스돌가몬(331) [4] | advanceEvo AND battles≥40, mistakes≤3 | 그레이드몬(325) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 돌그레몬(329) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 데크스돌그레몬(332) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
| 데크스돌그레몬(332) [5] | advanceEvo AND battles≥80, mistakes≤2 | 알파몬(326) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 돌고라몬(330) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 데크스돌고라몬(333) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
| 류우다몬(335) [3] | training≥25, mistakes≤3 | 깅류우몬(336) [4] |
|  | training≥25, mistakes≥4 | 말벌몬(282) [4] |
|  | training≤24, mistakes≤3 | 토브캐트몬(374) [4] |
|  | training≤24, mistakes≥4 | 오메카몬(371) [4] |
| 깅류우몬(336) [4] | advanceEvo AND battles≥40, mistakes≤3 | 히사류우몬(337) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | cannonbeemon(283) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 스컬벌키몬(375) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
| 히사류우몬(337) [5] | advanceEvo AND battles≥80, mistakes≤2 | 오류우몬(338) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | tigervespamon(284) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 다이노타이거몬(376) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
| 드라코몬(339) [3] | training≥25, mistakes≤3 | 코어드라몬(청)(340) [4] |
|  | training≥25, mistakes≥4 | 코어드라몬(녹)(343) [4] |
|  | training≤24, mistakes≤3 | 에어드라몬(136) [4] |
|  | training≤24, mistakes≥4 | 오메카몬(371) [4] |
| 코어드라몬(청)(340) [4] | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≥40, mistakes≤3 | 윙드라몬(341) [5] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≥40, mistakes≥4 | 그라운드라몬(344) [5] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≤39, mistakes≤3 | 메가드라몬(67) [5] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
|  | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≥40, mistakes≤3 | 에어로브이드라몬(41) [5] |
|  | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≥40, mistakes≥4 | 에어로브이드라몬(41) [5] |
|  | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≤39, mistakes≤3 | 윙드라몬(341) [5] |
|  | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 윙드라몬(341) [5] | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≥80, mistakes≤2 | 슬레이어드라몬(342) [6] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≥80, mistakes≥3 | 브레이크드라몬(345) [6] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≤79, mistakes≤2 | 파워드라몬(71) [6] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
|  | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≥80, mistakes≤2 | 알포스브이드라몬(183) [6] |
|  | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≥80, mistakes≥3 | 알포스브이드라몬(183) [6] |
|  | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≤79, mistakes≤2 | 슬레이어드라몬(342) [6] |
|  | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 코어드라몬(녹)(343) [4] | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≥40, mistakes≤3 | 윙드라몬(341) [5] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≥40, mistakes≥4 | 그라운드라몬(344) [5] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≤39, mistakes≤3 | 메가드라몬(67) [5] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≥40, mistakes≤3 | 라이즈그레이몬(350) [5] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≥40, mistakes≥4 | 메탈그레이몬(62) [5] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≤39, mistakes≤3 | 그라운드라몬(344) [5] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 그라운드라몬(344) [5] | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≥80, mistakes≤2 | 슬레이어드라몬(342) [6] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≥80, mistakes≥3 | 브레이크드라몬(345) [6] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≤79, mistakes≤2 | 파워드라몬(71) [6] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≥80, mistakes≤2 | 샤인그레이몬(351) [6] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≥80, mistakes≥3 | 워그레이몬(69) [6] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≤79, mistakes≤2 | 브레이크드라몬(345) [6] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 꼬마몬(347) [2] | lucemon flag | lucemon(233) [3] |
|  | impmon flag | 임프몬(194) [3] |
|  | care mistakes 0-2 | 브이몬(204) [3] |
|  | care mistakes 3-5 | 아구몬(S)(348) [3] |
|  | care mistakes 6+ | 코테몬(732) [3] |
| 아구몬(S)(348) [3] | training≥25, mistakes≤3 | 지오그레이몬(349) [4] |
|  | training≥25, mistakes≥4 | 그레이몬(56) [4] |
|  | training≤24, mistakes≤3 | 코어드라몬(녹)(343) [4] |
|  | training≤24, mistakes≥4 | 오메카몬(371) [4] |
| 지오그레이몬(349) [4] | advanceEvo AND battles≥40, mistakes≤3 | 라이즈그레이몬(350) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 메탈그레이몬(62) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 그라운드라몬(344) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
| 라이즈그레이몬(350) [5] | advanceEvo AND battles≥80, mistakes≤2 | 샤인그레이몬(351) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 워그레이몬(69) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 브레이크드라몬(345) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
| 길몬(353) [3] | training≥25, mistakes≤3 | 그라우몬(354) [4] |
|  | training≥25, mistakes≥4 | 티라노몬(135) [4] |
|  | training≤24, mistakes≤3 | 실즈드라몬(286) [4] |
|  | training≤24, mistakes≥4 | 오메카몬(371) [4] |
| 그라우몬(354) [4] | advanceEvo AND battles≥40, mistakes≤3 | 메가로그라우몬(355) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 마스터티라노몬(380) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 탱크드라몬(287) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
| 메가로그라우몬(355) [5] | advanceEvo AND battles≥80, mistakes≤2 | 듀크몬(356) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 홀리드라몬(381) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 다크드라몬(288) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
| 화이트레오몬(369) [5] | advanceEvo AND battles≥80, mistakes≤2 | 반쵸레오몬(296) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 샤벨레오몬(108) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 로드나이트몬(190) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
| 브라키몬(370) [5] | advanceEvo AND battles≥80, mistakes≤2 | 오레그몬(701) [10] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 쿠레니암몬(692) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 프린스콩알몬(178) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
| 오메카몬(371) [4] | pastEvo[3]=돌몬(323) AND advanceEvo AND battles≥40, mistakes≤3 | 그레이드몬(325) [5] |
|  | pastEvo[3]=돌몬(323) AND advanceEvo AND battles≥40, mistakes≥4 | 돌그레몬(329) [5] |
|  | pastEvo[3]=돌몬(323) AND advanceEvo AND battles≤39, mistakes≤3 | 데크스돌그레몬(332) [5] |
|  | pastEvo[3]=돌몬(323) AND advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
|  | pastEvo[3]=류우다몬(335) AND advanceEvo AND battles≥40, mistakes≤3 | 히사류우몬(337) [5] |
|  | pastEvo[3]=류우다몬(335) AND advanceEvo AND battles≥40, mistakes≥4 | cannonbeemon(283) [5] |
|  | pastEvo[3]=류우다몬(335) AND advanceEvo AND battles≤39, mistakes≤3 | 스컬벌키몬(375) [5] |
|  | pastEvo[3]=류우다몬(335) AND advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≥40, mistakes≤3 | 윙드라몬(341) [5] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≥40, mistakes≥4 | 그라운드라몬(344) [5] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≤39, mistakes≤3 | 메가드라몬(67) [5] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
|  | pastEvo[3]=길몬(353) AND advanceEvo AND battles≥40, mistakes≤3 | 메가로그라우몬(355) [5] |
|  | pastEvo[3]=길몬(353) AND advanceEvo AND battles≥40, mistakes≥4 | 마스터티라노몬(380) [5] |
|  | pastEvo[3]=길몬(353) AND advanceEvo AND battles≤39, mistakes≤3 | 탱크드라몬(287) [5] |
|  | pastEvo[3]=길몬(353) AND advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≥40, mistakes≤3 | 사이버드라몬(64) [5] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≥40, mistakes≥4 | 오로치몬(467) [5] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≤39, mistakes≤3 | 기가드라몬(658) [5] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
|  | pastEvo[3]=코로나몬(730) AND advanceEvo AND battles≥40, mistakes≤3 | 플레어몬(465) [5] |
|  | pastEvo[3]=코로나몬(730) AND advanceEvo AND battles≥40, mistakes≥4 | 데드메라몬(15) [5] |
|  | pastEvo[3]=코로나몬(730) AND advanceEvo AND battles≤39, mistakes≤3 | 볼크드라몬(378) [5] |
|  | pastEvo[3]=코로나몬(730) AND advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
|  | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≥40, mistakes≤3 | 에어로브이드라몬(41) [5] |
|  | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≥40, mistakes≥4 | 에어로브이드라몬(41) [5] |
|  | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≤39, mistakes≤3 | 윙드라몬(341) [5] |
|  | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≥40, mistakes≤3 | 라이즈그레이몬(350) [5] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≥40, mistakes≥4 | 메탈그레이몬(62) [5] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≤39, mistakes≤3 | 그라운드라몬(344) [5] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
|  | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≥40, mistakes≤3 | 큐우키몬(733) [5] |
|  | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≥40, mistakes≥4 | 나이트몬(65) [5] |
|  | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≤39, mistakes≤3 | 아수라몬(84) [5] |
|  | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 메탈팬텀몬(372) [5] | pastEvo[3]=돌몬(323) AND advanceEvo AND battles≥80, mistakes≤2 | 알파몬(326) [6] |
|  | pastEvo[3]=돌몬(323) AND advanceEvo AND battles≥80, mistakes≥3 | 돌고라몬(330) [6] |
|  | pastEvo[3]=돌몬(323) AND advanceEvo AND battles≤79, mistakes≤2 | 데크스돌고라몬(333) [6] |
|  | pastEvo[3]=돌몬(323) AND advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
|  | pastEvo[3]=류우다몬(335) AND advanceEvo AND battles≥80, mistakes≤2 | 오류우몬(338) [6] |
|  | pastEvo[3]=류우다몬(335) AND advanceEvo AND battles≥80, mistakes≥3 | tigervespamon(284) [6] |
|  | pastEvo[3]=류우다몬(335) AND advanceEvo AND battles≤79, mistakes≤2 | 다이노타이거몬(376) [6] |
|  | pastEvo[3]=류우다몬(335) AND advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≥80, mistakes≤2 | 슬레이어드라몬(342) [6] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≥80, mistakes≥3 | 브레이크드라몬(345) [6] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≤79, mistakes≤2 | 파워드라몬(71) [6] |
|  | pastEvo[3]=드라코몬(339) AND advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
|  | pastEvo[3]=길몬(353) AND advanceEvo AND battles≥80, mistakes≤2 | 듀크몬(356) [6] |
|  | pastEvo[3]=길몬(353) AND advanceEvo AND battles≥80, mistakes≥3 | 홀리드라몬(381) [6] |
|  | pastEvo[3]=길몬(353) AND advanceEvo AND battles≤79, mistakes≤2 | 다크드라몬(288) [6] |
|  | pastEvo[3]=길몬(353) AND advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≥80, mistakes≤2 | 저스티몬(188) [6] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≥80, mistakes≥3 | 도르빅크몬(468) [10] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≤79, mistakes≤2 | 캐논드라몬(192) [6] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
|  | pastEvo[3]=코로나몬(730) AND advanceEvo AND battles≥80, mistakes≤2 | 아폴로몬(466) [6] |
|  | pastEvo[3]=코로나몬(730) AND advanceEvo AND battles≥80, mistakes≥3 | 볼트몬(21) [6] |
|  | pastEvo[3]=코로나몬(730) AND advanceEvo AND battles≤79, mistakes≤2 | 스피노몬(379) [6] |
|  | pastEvo[3]=코로나몬(730) AND advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
|  | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≥80, mistakes≤2 | 알포스브이드라몬(183) [6] |
|  | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≥80, mistakes≥3 | 알포스브이드라몬(183) [6] |
|  | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≤79, mistakes≤2 | 슬레이어드라몬(342) [6] |
|  | pastEvo[3]=브이몬(204) AND advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≥80, mistakes≤2 | 샤인그레이몬(351) [6] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≥80, mistakes≥3 | 워그레이몬(69) [6] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≤79, mistakes≤2 | 브레이크드라몬(345) [6] |
|  | pastEvo[3]=아구몬(S)(348) AND advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
|  | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≥80, mistakes≤2 | 고크몬(406) [6] |
|  | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≥80, mistakes≥3 | 로드나이트몬(190) [6] |
|  | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≤79, mistakes≤2 | 황금무사몬(420) [6] |
|  | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 토브캐트몬(374) [4] | advanceEvo AND battles≥40, mistakes≤3 | 히사류우몬(337) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | cannonbeemon(283) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 스컬벌키몬(375) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
| 스컬벌키몬(375) [5] | advanceEvo AND battles≥80, mistakes≤2 | 오류우몬(338) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | tigervespamon(284) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 다이노타이거몬(376) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
| 화염리자몬(377) [4] | advanceEvo AND battles≥40, mistakes≤3 | 플레어몬(465) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 데드메라몬(15) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 볼크드라몬(378) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
| 볼크드라몬(378) [5] | advanceEvo AND battles≥80, mistakes≤2 | 아폴로몬(466) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 볼트몬(21) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 스피노몬(379) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
| 마스터티라노몬(380) [5] | advanceEvo AND battles≥80, mistakes≤2 | 듀크몬(356) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 홀리드라몬(381) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 다크드라몬(288) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
| 드라큐몬(382) [3] | training≥25, mistakes≤3 | 상류몬(383) [4] |
|  | training≥25, mistakes≥4 | 소서리몬(469) [4] |
|  | training≤24, mistakes≤3 | 도베르몬(302) [4] |
|  | training≤24, mistakes≥4 | 도그몬(410) [4] |
| 상류몬(383) [4] | advanceEvo AND battles≥40, mistakes≤3 | 마타돌몬(384) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 와이즈몬(470) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 케르베로스몬(303) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
| 마타돌몬(384) [5] | advanceEvo AND battles≥80, mistakes≤2 | 그란드라큐몬(385) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 램프몬(471) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 아누비스몬(304) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
| 로프몬(386) [3] | training≥25, mistakes≤3 | 토리에몬(387) [4] |
|  | training≥25, mistakes≥4 | 웬디몬(390) [4] |
|  | training≤24, mistakes≤3 | 무사몬(683) [4] |
|  | training≤24, mistakes≥4 | 도그몬(410) [4] |
| 토리에몬(387) [4] | advanceEvo AND battles≥40, mistakes≤3 | 안티라몬 데이터(388) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 안티라몬 바이러스(391) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 아수라몬(84) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
| 안티라몬 데이터(388) [5] | advanceEvo AND battles≥80, mistakes≤2 | 켈비몬 선(389) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 켈비몬 악(392) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 황금무사몬(420) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
| 웬디몬(390) [4] | pastEvo[3]=파스코몬(399) AND advanceEvo AND battles≥40, mistakes≤3 | 아스타몬(401) [5] |
|  | pastEvo[3]=파스코몬(399) AND advanceEvo AND battles≥40, mistakes≥4 | 안티라몬 바이러스(391) [5] |
|  | pastEvo[3]=파스코몬(399) AND advanceEvo AND battles≤39, mistakes≤3 | 미이라몬(417) [5] |
|  | pastEvo[3]=파스코몬(399) AND advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≥40, mistakes≤3 | 안티라몬 데이터(388) [5] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≥40, mistakes≥4 | 안티라몬 바이러스(391) [5] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≤39, mistakes≤3 | 아수라몬(84) [5] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 안티라몬 바이러스(391) [5] | pastEvo[3]=파스코몬(399) AND advanceEvo AND battles≥80, mistakes≤2 | 벨페몬(402) [6] |
|  | pastEvo[3]=파스코몬(399) AND advanceEvo AND battles≥80, mistakes≥3 | 켈비몬 악(392) [6] |
|  | pastEvo[3]=파스코몬(399) AND advanceEvo AND battles≤79, mistakes≤2 | 파라오몬(418) [6] |
|  | pastEvo[3]=파스코몬(399) AND advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≥80, mistakes≤2 | 켈비몬 선(389) [6] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≥80, mistakes≥3 | 켈비몬 악(392) [6] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≤79, mistakes≤2 | 황금무사몬(420) [6] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 아르카디몬 유년기(393) [2] | lucemon flag | lucemon(233) [3] |
|  | impmon flag | 임프몬(194) [3] |
|  | care mistakes 0-2 | 아르카디몬 성장기(394) [3] |
|  | care mistakes 3-5 | 파스코몬(399) [3] |
|  | care mistakes 6+ | 피코데블몬(5) [3] |
| 아르카디몬 성장기(394) [3] | training≥25, mistakes≤3 | 아르카디몬 성숙기(395) [4] |
|  | training≥25, mistakes≥4 | 델타몬(170) [4] |
|  | training≤24, mistakes≤3 | 연체몬(120) [4] |
|  | training≤24, mistakes≥4 | 도그몬(410) [4] |
| 아르카디몬 성숙기(395) [4] | advanceEvo AND battles≥40, mistakes≤3 | 아르카디몬 완전체(396) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 키메라몬(197) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 마린데블몬(127) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
| 아르카디몬 완전체(396) [5] | advanceEvo AND battles≥80, mistakes≤2 | 아르카디몬 궁극체(397) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 데스몬(193) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 리바이어몬(203) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
| 파스코몬(399) [3] | training≥25, mistakes≤3 | 포큐파몬(400) [4] |
|  | training≥25, mistakes≥4 | 웬디몬(390) [4] |
|  | training≤24, mistakes≤3 | 소울몬(472) [4] |
|  | training≤24, mistakes≥4 | 도그몬(410) [4] |
| 포큐파몬(400) [4] | advanceEvo AND battles≥40, mistakes≤3 | 아스타몬(401) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 안티라몬 바이러스(391) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 미이라몬(417) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
| 아스타몬(401) [5] | advanceEvo AND battles≥80, mistakes≤2 | 벨페몬(402) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 켈비몬 악(392) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 파라오몬(418) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
| 이블몬(403) [4] | advanceEvo AND battles≥40, mistakes≤3 | 인펠몬(222) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 스컬사탄몬(404) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 팬텀몬(18) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
| 스컬사탄몬(404) [5] | advanceEvo AND battles≥80, mistakes≤2 | 디아블로몬(223) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 발바몬(405) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 피에몬(22) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
| 도그몬(410) [4] | pastEvo[3]=케라몬(220) AND advanceEvo AND battles≥40, mistakes≤3 | 인펠몬(222) [5] |
|  | pastEvo[3]=케라몬(220) AND advanceEvo AND battles≥40, mistakes≥4 | 스컬사탄몬(404) [5] |
|  | pastEvo[3]=케라몬(220) AND advanceEvo AND battles≤39, mistakes≤3 | 팬텀몬(18) [5] |
|  | pastEvo[3]=케라몬(220) AND advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
|  | pastEvo[3]=드라큐몬(382) AND advanceEvo AND battles≥40, mistakes≤3 | 마타돌몬(384) [5] |
|  | pastEvo[3]=드라큐몬(382) AND advanceEvo AND battles≥40, mistakes≥4 | 와이즈몬(470) [5] |
|  | pastEvo[3]=드라큐몬(382) AND advanceEvo AND battles≤39, mistakes≤3 | 케르베로스몬(303) [5] |
|  | pastEvo[3]=드라큐몬(382) AND advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
|  | pastEvo[3]=츄카이몬(654) AND advanceEvo AND battles≥40, mistakes≤3 | 홀리엔젤몬(86) [5] |
|  | pastEvo[3]=츄카이몬(654) AND advanceEvo AND battles≥40, mistakes≥4 | 홀리엔젤몬(86) [5] |
|  | pastEvo[3]=츄카이몬(654) AND advanceEvo AND battles≤39, mistakes≤3 | 묘티스몬(17) [5] |
|  | pastEvo[3]=츄카이몬(654) AND advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
|  | pastEvo[3]=아르카디몬 성장기(394) AND advanceEvo AND battles≥40, mistakes≤3 | 아르카디몬 완전체(396) [5] |
|  | pastEvo[3]=아르카디몬 성장기(394) AND advanceEvo AND battles≥40, mistakes≥4 | 키메라몬(197) [5] |
|  | pastEvo[3]=아르카디몬 성장기(394) AND advanceEvo AND battles≤39, mistakes≤3 | 마린데블몬(127) [5] |
|  | pastEvo[3]=아르카디몬 성장기(394) AND advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
|  | pastEvo[3]=파스코몬(399) AND advanceEvo AND battles≥40, mistakes≤3 | 아스타몬(401) [5] |
|  | pastEvo[3]=파스코몬(399) AND advanceEvo AND battles≥40, mistakes≥4 | 안티라몬 바이러스(391) [5] |
|  | pastEvo[3]=파스코몬(399) AND advanceEvo AND battles≤39, mistakes≤3 | 미이라몬(417) [5] |
|  | pastEvo[3]=파스코몬(399) AND advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≥40, mistakes≤3 | 묘티스몬(17) [5] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≥40, mistakes≥4 | 기가드라몬(658) [5] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≤39, mistakes≤3 | 아라크네몬(419) [5] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≥40, mistakes≤3 | 안티라몬 데이터(388) [5] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≥40, mistakes≥4 | 안티라몬 바이러스(391) [5] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≤39, mistakes≤3 | 아수라몬(84) [5] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
|  | pastEvo[3]=가지몬(163) AND advanceEvo AND battles≥40, mistakes≤3 | 메탈티라노몬(172) [5] |
|  | pastEvo[3]=가지몬(163) AND advanceEvo AND battles≥40, mistakes≥4 | 블루메라몬(717) [5] |
|  | pastEvo[3]=가지몬(163) AND advanceEvo AND battles≤39, mistakes≤3 | 마하가오가몬(244) [5] |
|  | pastEvo[3]=가지몬(163) AND advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
|  | pastEvo[3]=츄몬(729) AND advanceEvo AND battles≥40, mistakes≤3 | 에테몬(156) [5] |
|  | pastEvo[3]=츄몬(729) AND advanceEvo AND battles≥40, mistakes≥4 | 디지타마몬(161) [5] |
|  | pastEvo[3]=츄몬(729) AND advanceEvo AND battles≤39, mistakes≤3 | 배드퍼펫몬(68) [5] |
|  | pastEvo[3]=츄몬(729) AND advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 베츠몬(411) [5] | pastEvo[3]=케라몬(220) AND advanceEvo AND battles≥80, mistakes≤2 | 디아블로몬(223) [6] |
|  | pastEvo[3]=케라몬(220) AND advanceEvo AND battles≥80, mistakes≥3 | 발바몬(405) [6] |
|  | pastEvo[3]=케라몬(220) AND advanceEvo AND battles≤79, mistakes≤2 | 피에몬(22) [6] |
|  | pastEvo[3]=케라몬(220) AND advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
|  | pastEvo[3]=드라큐몬(382) AND advanceEvo AND battles≥80, mistakes≤2 | 그란드라큐몬(385) [6] |
|  | pastEvo[3]=드라큐몬(382) AND advanceEvo AND battles≥80, mistakes≥3 | 램프몬(471) [6] |
|  | pastEvo[3]=드라큐몬(382) AND advanceEvo AND battles≤79, mistakes≤2 | 아누비스몬(304) [6] |
|  | pastEvo[3]=드라큐몬(382) AND advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
|  | pastEvo[3]=츄카이몬(654) AND advanceEvo AND battles≥80, mistakes≤2 | 마왕몬(23) [6] |
|  | pastEvo[3]=츄카이몬(654) AND advanceEvo AND battles≥80, mistakes≥3 | 세라피몬(181) [6] |
|  | pastEvo[3]=츄카이몬(654) AND advanceEvo AND battles≤79, mistakes≤2 | 베놈묘티스몬(72) [6] |
|  | pastEvo[3]=츄카이몬(654) AND advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
|  | pastEvo[3]=아르카디몬 성장기(394) AND advanceEvo AND battles≥80, mistakes≤2 | 아르카디몬 궁극체(397) [6] |
|  | pastEvo[3]=아르카디몬 성장기(394) AND advanceEvo AND battles≥80, mistakes≥3 | 데스몬(193) [6] |
|  | pastEvo[3]=아르카디몬 성장기(394) AND advanceEvo AND battles≤79, mistakes≤2 | 리바이어몬(203) [6] |
|  | pastEvo[3]=아르카디몬 성장기(394) AND advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
|  | pastEvo[3]=파스코몬(399) AND advanceEvo AND battles≥80, mistakes≤2 | 벨페몬(402) [6] |
|  | pastEvo[3]=파스코몬(399) AND advanceEvo AND battles≥80, mistakes≥3 | 켈비몬 악(392) [6] |
|  | pastEvo[3]=파스코몬(399) AND advanceEvo AND battles≤79, mistakes≤2 | 파라오몬(418) [6] |
|  | pastEvo[3]=파스코몬(399) AND advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≥80, mistakes≤2 | 베놈묘티스몬(72) [6] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≥80, mistakes≥3 | 캐논드라몬(192) [6] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≤79, mistakes≤2 | 파라사이몬(734) [6] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≥80, mistakes≤2 | 켈비몬 선(389) [6] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≥80, mistakes≥3 | 켈비몬 악(392) [6] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≤79, mistakes≤2 | 황금무사몬(420) [6] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
|  | pastEvo[3]=가지몬(163) AND advanceEvo AND battles≥80, mistakes≤2 | 파워드라몬(71) [6] |
|  | pastEvo[3]=가지몬(163) AND advanceEvo AND battles≥80, mistakes≥3 | 그라비몬(702) [10] |
|  | pastEvo[3]=가지몬(163) AND advanceEvo AND battles≤79, mistakes≤2 | 미라주가오가몬(245) [6] |
|  | pastEvo[3]=가지몬(163) AND advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
|  | pastEvo[3]=츄몬(729) AND advanceEvo AND battles≥80, mistakes≤2 | 메탈에테몬(109) [6] |
|  | pastEvo[3]=츄몬(729) AND advanceEvo AND battles≥80, mistakes≥3 | 타이타몬(689) [6] |
|  | pastEvo[3]=츄몬(729) AND advanceEvo AND battles≤79, mistakes≤2 | 데블타몬(185) [6] |
|  | pastEvo[3]=츄몬(729) AND advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 다르크몬(414) [4] | advanceEvo | 히포크리몬(415) [5] |
| 히포크리몬(415) [5] | advanceEvo | 무르무크스몬(416) [6] |
| 미이라몬(417) [5] | advanceEvo AND battles≥80, mistakes≤2 | 벨페몬(402) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 켈비몬 악(392) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 파라오몬(418) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
| 아라크네몬(419) [5] | advanceEvo AND battles≥80, mistakes≤2 | 베놈묘티스몬(72) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 캐논드라몬(192) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 파라사이몬(734) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
| 파이라몬(464) [4] | advanceEvo AND battles≥40, mistakes≤3 | 플레어몬(465) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 데드메라몬(15) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 볼크드라몬(378) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
| 플레어몬(465) [5] | advanceEvo AND battles≥80, mistakes≤2 | 아폴로몬(466) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 볼트몬(21) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 스피노몬(379) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
| 오로치몬(467) [5] | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≥80, mistakes≤2 | 스플래시몬(711) [10] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≥80, mistakes≥3 | 도르빅크몬(468) [10] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≤79, mistakes≤2 | 캐논드라몬(192) [6] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≥80, mistakes≤2 | 저스티몬(188) [6] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≥80, mistakes≥3 | 도르빅크몬(468) [10] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≤79, mistakes≤2 | 캐논드라몬(192) [6] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 소서리몬(469) [4] | advanceEvo AND battles≥40, mistakes≤3 | 마타돌몬(384) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 와이즈몬(470) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 케르베로스몬(303) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
| 와이즈몬(470) [5] | advanceEvo AND battles≥80, mistakes≤2 | 그란드라큐몬(385) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 램프몬(471) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 아누비스몬(304) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
| 소울몬(472) [4] | advanceEvo AND battles≥40, mistakes≤3 | 아스타몬(401) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 안티라몬 바이러스(391) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 미이라몬(417) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
| 다이노몬(476) [5] | advanceEvo | 블랙황제드라몬(661) [6] |
| 츄카이몬(654) [3] | training≥25, mistakes≤3 | 피드몬(655) [4] |
|  | training≥25, mistakes≥4 | 엔젤몬(82) [4] |
|  | training≤24, mistakes≤3 | 데블몬(10) [4] |
|  | training≤24, mistakes≥4 | 도그몬(410) [4] |
| 피드몬(655) [4] | advanceEvo AND battles≥40, mistakes≤3 | 홀리엔젤몬(86) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 홀리엔젤몬(86) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 묘티스몬(17) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
| 기가드라몬(658) [5] | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≥80, mistakes≤2 | 스플래시몬(711) [10] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≥80, mistakes≥3 | 도르빅크몬(468) [10] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≤79, mistakes≤2 | 캐논드라몬(192) [6] |
|  | pastEvo[3]=기자몬(164) AND advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≥80, mistakes≤2 | 저스티몬(188) [6] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≥80, mistakes≥3 | 도르빅크몬(468) [10] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≤79, mistakes≤2 | 캐논드라몬(192) [6] |
|  | pastEvo[3]=모노드라몬(709) AND advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≥80, mistakes≤2 | 베놈묘티스몬(72) [6] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≥80, mistakes≥3 | 캐논드라몬(192) [6] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≤79, mistakes≤2 | 파라사이몬(734) [6] |
|  | pastEvo[3]=피코데블몬(5) AND advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
|  | pastEvo[3]=other | — (no evolution) |
| 스나이몬(675) [4] | advanceEvo AND battles≥40, mistakes≤3 | 메타리페쿠와가몬(307) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 사이버드라몬(64) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 전갈몬(676) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
| 전갈몬(676) [5] | advanceEvo AND battles≥80, mistakes≤2 | 타이런트캅테리몬(308) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 건드라몬(703) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 자미엘몬(699) [10] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
| 팡그몬(679) [4] | advanceEvo AND battles≥40, mistakes≤3 | 마하가오가몬(244) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 워가루몬(14) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 미노타몬(680) [4] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
| 미노타몬(680) [4] | advanceEvo AND battles≥80, mistakes≤2 | 미라주가오가몬(245) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 메탈가루몬(70) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 카리스몬(681) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
| 스트라이크드라몬(682) [4] | advanceEvo AND battles≥40, mistakes≤3 | 사이버드라몬(64) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 오로치몬(467) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 기가드라몬(658) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
| 무사몬(683) [4] | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≥40, mistakes≤3 | 큐우키몬(733) [5] |
|  | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≥40, mistakes≥4 | 나이트몬(65) [5] |
|  | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≤39, mistakes≤3 | 아수라몬(84) [5] |
|  | pastEvo[3]=코테몬(732) AND advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≥40, mistakes≤3 | 안티라몬 데이터(388) [5] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≥40, mistakes≥4 | 안티라몬 바이러스(391) [5] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≤39, mistakes≤3 | 아수라몬(84) [5] |
|  | pastEvo[3]=로프몬(386) AND advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
|  | pastEvo[3]=other | — (no evolution) |
| 후크몬(684) [4] | advanceEvo AND battles≥40, mistakes≤3 | 캡틴후크몬(685) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 맘몬(13) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 자가몬(101) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 킹블랙워매몬(176) [5] |
| 캡틴후크몬(685) [5] | advanceEvo AND battles≥80, mistakes≤2 | 오레그몬(701) [10] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 스컬맘몬(20) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 엘도라디몬(364) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 프라치나워매몬(177) [6] |
| 기기몬(704) [2] | lucemon flag | lucemon(233) [3] |
|  | impmon flag | 임프몬(194) [3] |
|  | care mistakes 0-2 | 길몬(353) [3] |
|  | care mistakes 3-5 | 모노드라몬(709) [3] |
|  | care mistakes 6+ | 코로나몬(730) [3] |
| 깜몬(705) [1] | training>5 | 코로몬(133) [2] |
|  | NOT training>5 AND training>2 | 모티몬(90) [2] |
|  | NOT training>5 AND NOT training>2 | 와냐몬(726) [2] |
| 다이노휴몬(706) [4] | advanceEvo AND battles≥40, mistakes≤3 | 큐우키몬(733) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 나이트몬(65) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 아수라몬(84) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 메탈팬텀몬(372) [5] |
| 록몬(708) [4] | advanceEvo AND battles≥40, mistakes≤3 | 운석몬(237) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 빅콩알몬(66) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 트리세라몬(102) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 퍼펫몬(139) [5] |
| 모노드라몬(709) [3] | training≥25, mistakes≤3 | 스트라이크드라몬(682) [4] |
|  | training≥25, mistakes≥4 | 사이크론몬(166) [4] |
|  | training≤24, mistakes≤3 | 데블드라몬(167) [4] |
|  | training≤24, mistakes≥4 | 오메카몬(371) [4] |
| 문몬(710) [2] | lucemon flag | lucemon(233) [3] |
|  | impmon flag | 임프몬(194) [3] |
|  | care mistakes 0-2 | 루나몬(256) [3] |
|  | care mistakes 3-5 | 올챙몬(93) [3] |
|  | care mistakes 6+ | 코에몬(731) [3] |
| 바오헉몬(712) [4] | advanceEvo | 세이버헉몬(715) [5] |
| 세이버헉몬(715) [5] | advanceEvo | 지에스몬(727) [6] |
| 베어몬(716) [3] | training≥25, mistakes≤3 | 그리즈몬(313) [4] |
|  | training≥25, mistakes≥4 | 도베르몬(302) [4] |
|  | training≤24, mistakes≤3 | 모털몬(159) [4] |
|  | training≤24, mistakes≥4 | 워매몬(137) [4] |
| 블루메라몬(717) [5] | advanceEvo AND battles≥80, mistakes≤2 | 파워드라몬(71) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 그라비몬(702) [10] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 미라주가오가몬(245) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 토노사마마메몬(412) [6] |
| 스윔몬(719) [3] | training≥25, mistakes≤3 | 씨라몬(118) [4] |
|  | training≥25, mistakes≥4 | 시드라몬(117) [4] |
|  | training≤24, mistakes≤3 | 번개콩알몬(58) [4] |
|  | training≤24, mistakes≥4 | 달팽이워매몬(175) [4] |
| 헉몬(721) [3] | (always) | 바오헉몬(712) [4] |
| 아이스데블몬(725) [4] | advanceEvo AND battles≥40, mistakes≤3 | 메탈티라노몬(172) [5] |
|  | advanceEvo AND battles≥40, mistakes≥4 | 블루메라몬(717) [5] |
|  | advanceEvo AND battles≤39, mistakes≤3 | 마하가오가몬(244) [5] |
|  | advanceEvo AND battles≤39, mistakes≥4 | 베츠몬(411) [5] |
| 와냐몬(726) [2] | lucemon flag | lucemon(233) [3] |
|  | impmon flag | 임프몬(194) [3] |
|  | care mistakes 0-2 | 가오몬(242) [3] |
|  | care mistakes 3-5 | 베어몬(716) [3] |
|  | care mistakes 6+ | 레오르몬(293) [3] |
| 초코몬(728) [2] | lucemon flag | lucemon(233) [3] |
|  | impmon flag | 임프몬(194) [3] |
|  | care mistakes 0-2 | 로프몬(386) [3] |
|  | care mistakes 3-5 | 가지몬(163) [3] |
|  | care mistakes 6+ | 츄몬(729) [3] |
| 츄몬(729) [3] | training≥25, mistakes≤3 | 스카몬(154) [4] |
|  | training≥25, mistakes≥4 | 우가몬(151) [4] |
|  | training≤24, mistakes≤3 | 워매몬(137) [4] |
|  | training≤24, mistakes≥4 | 도그몬(410) [4] |
| 코로나몬(730) [3] | training≥25, mistakes≤3 | 파이라몬(464) [4] |
|  | training≥25, mistakes≥4 | 메라몬(8) [4] |
|  | training≤24, mistakes≤3 | 화염리자몬(377) [4] |
|  | training≤24, mistakes≥4 | 오메카몬(371) [4] |
| 코에몬(731) [3] | training≥25, mistakes≤3 | 후크몬(684) [4] |
|  | training≥25, mistakes≥4 | 에이프몬(6) [4] |
|  | training≤24, mistakes≤3 | 토타몬(95) [4] |
|  | training≤24, mistakes≥4 | 달팽이워매몬(175) [4] |
| 코테몬(732) [3] | training≥25, mistakes≤3 | 다이노휴몬(706) [4] |
|  | training≥25, mistakes≥4 | 켄터스몬(150) [4] |
|  | training≤24, mistakes≤3 | 무사몬(683) [4] |
|  | training≤24, mistakes≥4 | 오메카몬(371) [4] |
| 큐우키몬(733) [5] | advanceEvo AND battles≥80, mistakes≤2 | 고크몬(406) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 로드나이트몬(190) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 황금무사몬(420) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 메탈피라니몬(373) [6] |
| 팬더몬(735) [5] | advanceEvo AND battles≥80, mistakes≤2 | 마르스몬(314) [6] |
|  | advanceEvo AND battles≥80, mistakes≥3 | 아누비스몬(304) [6] |
|  | advanceEvo AND battles≤79, mistakes≤2 | 할배몬(722) [6] |
|  | advanceEvo AND battles≤79, mistakes≥3 | 킹에테몬(189) [6] |
| Egg736(736) [0] | hatch | 깜몬(705) [1] |

## Rookies that differ from the fan chart structure

The chart (DigiChart_HD.png) draws one row each per Rookie: Champion A-D -> Ultimate A-D -> Mega A-D (meaning every Champion from the same Rookie has the same Ultimate candidates). Below are Rookies where the code does not match this structure (assuming advanceEvo succeeds). Unlisted Rookies match.

- 아구몬(77): Champions 그레이몬(56), 브이드라몬(34), 티라노몬(135), 워매몬(137) / Megas ulti(워그레이몬(69), 알포스브이드라몬(183), 러스트티라노몬(691), 킹에테몬(189)) — **dead-end paths (no further evolution in original)**: 그레이몬(56)→메탈티라노몬(172); 브이드라몬(34)→메탈티라노몬(172); 워매몬(137)→메탈티라노몬(172)
- 가지몬(163): Champions 다크티라노몬(165), 아이스데블몬(725), 가오가몬(243), 도그몬(410) / Megas ulti(파워드라몬(71), 그라비몬(702), 미라주가오가몬(245), 토노사마마메몬(412)) — **dead-end paths (no further evolution in original)**: 아이스데블몬(725)→메탈티라노몬(172); 가오가몬(243)→메탈티라노몬(172); 도그몬(410)→메탈티라노몬(172)

## Validation notes (targets whose stage is not +1, etc.)

- 아구몬(77) [stage 3] -> 아구몬 박사(720) [stage 3]
- 가오가몬(243) [stage 4] -> 미노타몬(680) [stage 4]
- 가루몬(7) [stage 4] -> 미노타몬(680) [stage 4]
- 팡그몬(679) [stage 4] -> 미노타몬(680) [stage 4]
- 워매몬(137) [stage 4] -> 미노타몬(680) [stage 4]
- 메탈티라노몬(172) [stage 5] -> 그라비몬(702) [stage 10]
- 브라키몬(370) [stage 5] -> 오레그몬(701) [stage 10]
- 폭탄몬(155) [stage 5] -> 오레그몬(701) [stage 10]
- 슈퍼스타몬(179) [stage 5] -> 오레그몬(701) [stage 10]
- 자가몬(101) [stage 5] -> 오레그몬(701) [stage 10]
- 운석몬(237) [stage 5] -> 블래스트몬(238) [stage 10]
- 운석몬(237) [stage 5] -> 데커드라몬(707) [stage 10]
- 빅콩알몬(66) [stage 5] -> 블래스트몬(238) [stage 10]
- 빅콩알몬(66) [stage 5] -> 데커드라몬(707) [stage 10]
- 트리세라몬(102) [stage 5] -> 블래스트몬(238) [stage 10]
- 트리세라몬(102) [stage 5] -> 데커드라몬(707) [stage 10]
- 메타리페쿠와가몬(307) [stage 5] -> 자미엘몬(699) [stage 10]
- 사이버드라몬(64) [stage 5] -> 자미엘몬(699) [stage 10]
- 사이버드라몬(64) [stage 5] -> 도르빅크몬(468) [stage 10]
- 전갈몬(676) [stage 5] -> 자미엘몬(699) [stage 10]
- 마하가오가몬(244) [stage 5] -> 그라비몬(702) [stage 10]
- 미노타몬(680) [stage 4] -> 미라주가오가몬(245) [stage 6]
- 미노타몬(680) [stage 4] -> 메탈가루몬(70) [stage 6]
- 미노타몬(680) [stage 4] -> 카리스몬(681) [stage 6]
- 미노타몬(680) [stage 4] -> 킹에테몬(189) [stage 6]
- 퍼펫몬(139) [stage 5] -> 오레그몬(701) [stage 10]
- 퍼펫몬(139) [stage 5] -> 블래스트몬(238) [stage 10]
- 퍼펫몬(139) [stage 5] -> 데커드라몬(707) [stage 10]
- 퍼펫몬(139) [stage 5] -> 자미엘몬(699) [stage 10]
- 고래몬(123) [stage 5] -> 스플래시몬(711) [stage 10]
- 스콜피온몬(125) [stage 5] -> 스플래시몬(711) [stage 10]
- 다이버몬(126) [stage 5] -> 스플래시몬(711) [stage 10]
- 다이버몬(126) [stage 5] -> 스플래시몬(711) [stage 10]
- 다이버몬(126) [stage 5] -> 도르빅크몬(468) [stage 10]
- 오로치몬(467) [stage 5] -> 스플래시몬(711) [stage 10]
- 오로치몬(467) [stage 5] -> 도르빅크몬(468) [stage 10]
- 오로치몬(467) [stage 5] -> 도르빅크몬(468) [stage 10]
- 캡틴후크몬(685) [stage 5] -> 오레그몬(701) [stage 10]
- 맘몬(13) [stage 5] -> 오레그몬(701) [stage 10]
- 킹블랙워매몬(176) [stage 5] -> 스플래시몬(711) [stage 10]
- 킹블랙워매몬(176) [stage 5] -> 스플래시몬(711) [stage 10]
- 킹블랙워매몬(176) [stage 5] -> 도르빅크몬(468) [stage 10]
- 킹블랙워매몬(176) [stage 5] -> 오레그몬(701) [stage 10]
- 기가드라몬(658) [stage 5] -> 스플래시몬(711) [stage 10]
- 기가드라몬(658) [stage 5] -> 도르빅크몬(468) [stage 10]
- 기가드라몬(658) [stage 5] -> 도르빅크몬(468) [stage 10]
- 메탈팬텀몬(372) [stage 5] -> 도르빅크몬(468) [stage 10]
- 블루메라몬(717) [stage 5] -> 그라비몬(702) [stage 10]
- 베츠몬(411) [stage 5] -> 그라비몬(702) [stage 10]
- 밀레니엄몬(198) [stage 6] -> 문밀레니엄몬(199) [stage 6]
- 문밀레니엄몬(199) [stage 6] -> 지드밀레니엄몬(200) [stage 6]
- lucemon(233) [stage 3] -> lucemonfalldownmode(234) [stage 5]
- 임프몬(194) [stage 3] -> 베르제브몬(195) [stage 6]
- 베르제브몬(195) [stage 6] -> 베르제브몬 브러스터 모드(215) [stage 6]
