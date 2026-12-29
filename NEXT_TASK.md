# 다음 작업 (PHASE 12 / P12-09)

- 현재 브랜치: `phase-12-firelands`, base main `3e8a9df`.
- 구현: 네더 기반 `immortal_firelands`, `ember_wastes`/`molten_reach` 2바이옴, 마그마 큐브·블레이즈·잿빛 크롤러, 불멸 결정 광맥/파편/열쇠, Lv45+프리즘 타이탄 업적, 독립 귀환 키, `/mine firelands_return`, 지붕/용암을 피하는 1청크 착지 탐색.
- 구현: FireAltar 서버 단일 소환, 이그니스 620HP·2페이즈 예고 화염 고리·보스바/업적/보상, 보장 심장 드롭과 화염인도자. 불멸 주괴/4부위 방어구와 완전 세트 화염 저항.
- 구현: 새 청크 자연 생성 `infernal_sanctum` (15×9×15), 내부 공기 굴착, 입구, 중앙 제단, 전리품 상자 2개. 정적 NBT 검사에서 경계·중복 위치·입구·제단·loot table 확인.
- 구현: 화염 저항 효과/완전 갑옷 세트가 없는 생존 플레이어는 600틱마다 2초 발화하고 한영 액션바 경고를 받음.
- 구현: 화염 지대에 처음 도착할 때 계정별 1회 탐험 보상 XP 250/골드 100을 지급하며 플레이어 영구 데이터에 중복 방지 기록.
- 정적 `python3 scripts/check_frontier_resources.py` 검사 통과(전체 JSON/PNG/NBT 및 신규 recipe/리소스). 기반 차원 `5cec1d2`: Forge build 52459895443 및 4차원 RCON smoke 52459895479 성공. 이그니스 `19360f9`: Forge build 52460895254 및 4차원 RCON smoke 52460895261 성공. 갑옷 `da51256`: Forge build 52461582326 및 4차원 RCON smoke 52461582324 성공.
- 성소 변경 커밋 `0534585`: Forge build 52462590730 및 RCON smoke 52462590748 성공. 열기 변경 `0b31410`: Forge build 52462961385 및 RCON smoke 52462961404 성공.
- P12-08 첫 도착 일회성 탐험 보상 구현 완료: XP 250/골드 100, 플레이어 persistent data로 중복 방지. Forge build 52463271999 및 RCON smoke 52463272059 성공.
- P12-09 첫 입장 업적 toast 추가: `firelands_discovery` advancement가 `changed_dimension`의 Firelands 도착 조건에 연결되며 한/영 문자열 포함. 정적 checker 통과; Forge/RCON CI는 push 후 확인.
- 다음 작업 후보: 성소 loot progression과 자연 생성 분포, 실제 구조 접근성 확인을 분리해 진행.
- 실기 검증 남음: 바이옴/안전 착지/귀환/사망 저장, 광맥/스폰, 제단 소모·보스 패턴 회피/보상, 갑옷 세트·주기적 발화 밸런스, 성소 분포/접근성/상자.
- P12-03 수정의 심연 PR #28은 main에 병합됨 (`823e1d37d5d877871daa0b4ff6c8dae9fe28fee1`); Forge build 52456683430 및 세 차원 RCON smoke 성공. 실기 플레이 미검증.
