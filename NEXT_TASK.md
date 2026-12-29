# 다음 작업 (PHASE 12 / P12-04~06)

- 현재 브랜치: `phase-12-firelands`, base main `3e8a9df`.
- 구현: 네더 기반 `immortal_firelands`, `ember_wastes`/`molten_reach` 2바이옴, 마그마 큐브·블레이즈·잿빛 크롤러, 불멸 결정 광맥/파편/열쇠, Lv45+프리즘 타이탄 업적, 독립 귀환 키, `/mine firelands_return`, 지붕/용암을 피하는 1청크 착지 탐색.
- 구현: FireAltar 서버 단일 소환, 이그니스 620HP·2페이즈 예고 화염 고리·보스바/업적/보상, 보장 심장 드롭과 화염인도자. 불멸 주괴/4부위 방어구와 완전 세트의 화염 지대 화염 저항 유지.
- 구현: 새 청크 자연 생성 `infernal_sanctum` (15×9×15), 중앙 제단과 전리품 상자 2개. 정적 NBT 검사에서 경계·중복 위치·입구·제단·loot table을 확인.
- 정적 `python3 scripts/check_frontier_resources.py` 검사 통과(전체 JSON/PNG/NBT 및 신규 recipe/리소스). 기반 차원 `5cec1d2`: Forge build 52459895443 및 4차원 RCON smoke 52459895479 성공. 이그니스 `19360f9`: Forge build 52460895254 및 4차원 RCON smoke 52460895261 성공. 갑옷 `da51256`: Forge build 52461582326 및 4차원 RCON smoke 52461582324 성공.
- 최신 성소 변경의 Forge/RCON CI는 아직 대기. 로컬 Gradle 8.8 다운로드는 연결 거부, JDK21만 설치(프로젝트 기준 JDK17).
- 다음 정확한 순서: 성소 변경 push → 최신 Forge build/RCON smoke 확인 → 오류 수정 및 문서 갱신. 그 다음 P12-07 열/용암 환경 기믹과 네더 탐험 보상을 구현.
- 실기 검증 남음: 바이옴/안전 착지/귀환/사망 저장, 광맥/스폰, 제단 소비·보스 패턴 회피/보상, 갑옷 풀세트 효과/밸런스, 성소 분포/접근성/상자. 실제 플레이와 환경 피해 기믹은 미검증/미구현.
- 앞선 P12-03 수정의 심연 PR #28은 main에 병합됨 (`823e1d37d5d877871daa0b4ff6c8dae9fe28fee1`); Forge build 52456683430 및 세 차원 RCON smoke 성공. 실기 플레이 미검증.
