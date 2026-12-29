# mine / Mine RPG (가칭)

Minecraft 1.20.1 Forge 싱글플레이 오픈월드 RPG 프로젝트. 현재 PHASE 03~04 편의성/첫 신규 콘텐츠 알파 개발 중이며 RPG 완성판이 아닙니다. 실제 인게임 실행 검증 전이므로 새 테스트 월드 사용을 권장합니다.

- Forge 47.4.32 / Java 17 / Gradle 8.8 / ForgeGradle 6.0.36
- 설치용 JAR: GitHub Actions → Forge build → 성공한 실행 → Artifacts → mine-rpg-1.20.1 (ZIP 안의 JAR만 mods 폴더로 이동).
- 로컬: JDK 17 설치 후 Windows에서 `gradlew.bat clean build`, `gradlew.bat runClient`; Linux/macOS에서 `./gradlew clean build`, `./gradlew runClient`. 첫 실행은 Gradle 8.8 다운로드 필요.
- 테스트 월드: `/mine`, `/mine profile`, 적대 몬스터 직접 처치로 RPG XP 획득. OP 테스트용 `/mine grantxp 100`. `/mine stat`, `/mine stat invest strength 1` (strength, dexterity, vitality, intelligence, spirit, luck). 현재 GUI, 마나, 초기 직업은 후속 버전에서 구현했습니다. 실제 인게임 검증 필요.
- 회귀 검사: `./gradlew growthChecks` (Windows: `gradlew.bat growthChecks`) (build의 check에도 연결).
- 개발 재개: AGENTS.md → NEXT_TASK.md → TRACKER.md → ROADMAP.md. 진행률은 PROGRESS.md 참조.
- 기존 월드는 백업한 뒤 테스트하세요.

- 생활 RPG XP: 광석, 원목, 다 자란 작물 채집과 낚시 성공. 직접 설치한 광물/원목 위치는 XP 제외(추적 이후). 활동별 보상과 1200틱 상한은 월드의 serverconfig/mine_rpg-server.toml에서 조정. 실게임 검증 전 초기값입니다.

- 초기 직업: RPG Lv.3부터 `/mine job`으로 확인, `/mine job choose warrior` (또는 ranger/mage) 최초 1회 선택. `/mine skill`로 기본 기술 사용. 마법사는 적대 몹을 조준. 직업 변경은 아직 불가하므로 테스트 월드에서 선택하세요. 전직은 미구현. GUI·마나는 후속 버전에서 구현.

- 장비 등급: 기존 적대 몬스터 장비 드롭 및 아직 생성되지 않은 보물 상자 장비에 7등급 중 하나를 부여. 제작·기존 인벤토리에는 자동 부여하지 않습니다. 장착 시 등급별 공격력/방어/원거리 무기 주손 이동 보너스와 컬러 툴팁. 신규 장비 종류, 랜덤 옵션, 강화는 아직 미구현. 인게임 검증 필요.

- 초기 RPG 화면: P 캐릭터 상태창(스탯 + 버튼/직업 선택), R 직업 기술, H HUD 표시 전환. Minecraft 설정에서 키 변경 가능. 직업은 최초 1회 선택. 기존 명령도 지원. UI 초기판이며 게임 실행/해상도 검증 전입니다.

- 전투 자원: 마나 40부터 시작(지능/정신력 증가), 기술별 마나 비용 및 자동 회복, RPG 치명타. HUD에 마나 표시. 서버 설정에서 치명타·재생 조정. 기존 월드 백업 권장, protocol 2로 클라이언트/서버 동일 버전 필요. 인게임 검증 전.

- 성장 설정: 월드 serverconfig의 mine_rpg-server.toml [progression]에서 base_xp, xp_step, stat_points_per_level, skill_points_per_level 조절(서버 재시작 권장). 기존 레벨·포인트 및 진행 중 레벨 목표 유지. protocol 3 동일 버전 클라이언트/서버 필요. 기존 월드 백업 후 업그레이드.

- P 통합 RPG 메뉴: 캐릭터(실제 모델/줌), 스탯(+ 투자), 직업(최초 1회 선택 확인), 스킬(마나/쿨다운/발동), 장비(실제 착용 현황과 툴팁). 장비 강화/장착 변경 및 스킬 트리는 아직 미구현. 작은 화면에서 GUI scale을 낮추세요. 인게임 검증 전.

- P → 캐릭터 → HUD 설정에서 위치·크기·불투명도·레벨/직업·체력·XP·마나·스킬 표시 조정, 미리보기 및 완료로 저장. ESC/취소는 저장하지 않음. H 전체 표시 토글도 저장. config/mine_rpg-hud.properties에 클라이언트별 보관. vanilla HUD는 유지하며 실제 인게임 검증 필요.

- 스마트 인벤토리: J 또는 P → 장비 → 가방 정렬. /mine sort category, name, rarity, count 지원. 일반 27칸만 정렬, 핫바/착용 장비/보조 손 유지. 이름은 등록 ID 기준. 태그·모드 아이템은 합치지 않음. 열린 상자와 커서 아이템이 있으면 정렬 거부. 중요 아이템 잠금은 후속 버전에서 구현. 인게임 검증 전.

- 중요 아이템: 주 손에 든 단일 비스택 아이템을 K 또는 P→장비→주 손 잠금/해제로 보호. /mine lock, /mine unlock. 잠긴 아이템은 일반 인벤토리 정렬에서 제자리에 유지. 버리기는 빈 슬롯에 원본 복구할 수 있을 때 취소하며, 빈칸 없으면 경고 후 드롭 유지. 사망/파손/제작/다른 모드까지 보호하지 않음. 판매/분해는 미구현. 동일 버전 클라이언트/서버(protocol 5) 필요, 인게임 검증 전.

- 통합 창고: B 또는 P→장비→통합 창고. 싱글 월드 소유자의 반경 16블록 내 로드된 일반 단일 상자/통 조회(최대 32개/512스택). 미개봉 전리품·잠긴/막힌 상자 및 대형/덫/모드 상자 제외. 검색·종류/등급 필터·좌표·슬롯 표시, 새로고침. 읽기 전용, 입출고/자동 분류 미구현. protocol 6, 실기 미검증.

- 창고 입출고: B → 아이템 행 클릭(출고) 또는 주 손 입고 → 수량 지정. 입고 대상 좌표 버튼으로 보관함 선택. 대형 상자 양쪽 확인 후 각 절반 표시. 출고는 일반 27칸, 한 번에 한 슬롯 및 최대 64개, 잠긴 아이템 제외, 특수 스택 통째 이동. 조회는 30초 안에 사용; 이동 후 갱신. 자동 분류 및 원격 제작 미구현. protocol 7 동일 버전 필요. 실제 게임에서 검증 전이므로 기존 월드 백업 권장.

## 0.0.16-alpha 야생 편의성
- RPG Lv.3 이상, Shift+곡괭이/도끼로 연결 광석/원목 채굴. 기본 최대 32블록, 설치 기록/잎 검사. 나무 재식재는 아직 없음.
- V: 조준 블록에 맞는 핫바 도구 선택. G: 어두운 조준 위치에 핫바/보조 손 횃불 실제 설치. 선택 핫바 일반 아이템 소진 보충 및 파손 직전 채굴/근접 공격 경고·중단.
- 자동 음식 기본 OFF. /mine utility food on 으로 활성화. /mine utility <vein|tree|refill|tool|food|durability|torch> <on|off> 및 서버 config [utility].
- 상자를 바라보고 /mine storage mark <weapons|armor|tools|food|blocks|other>로 지정, N 또는 /mine storage sort로 인벤토리 분류. /mine storage clear <종류>로 해제. 단일/대형 상자/통, 반경16, 통합 서버 소유자 제한. 잠긴 스택 제외.
- protocol 8. 실제 인게임 테스트 미실행. 원격 제작/가방/묘비/귀환석/신규 월드 콘텐츠는 아직 미구현.

## 0.0.17-alpha 첫 콘텐츠
- 새 청크에서 오버월드 Y -56~-8 서리은, 네더 Y15~90 잿불석 광석 발견. 철급 이상 곡괭이, 원석 제련. 서리은 주괴3+막대2로 서리은 곡괭이.
- 눈 지역의 서리 망령(HP28, 둔화 공격, 불 약점)을 처치해 서리의 핵 획득. 서리은 주괴2+핵으로 서리칼날, 잿불석 주괴2+블레이즈 막대로 잿불칼날. 제작 검 기본 등급은 자동 부여되지 않음.
- 크리에이티브 Mine RPG 탭, 테스트 생성알, /summon mine_rpg:frost_revenant (치트 필요). 신규 광물은 기존 생성 청크에는 소급 생성하지 않음.
- 실제 인게임 미검증. 새 테스트 월드 사용 권장. 이전 성공한 v0.0.16-alpha artifact: https://github.com/sungpil987/mine/actions/runs/52439956174 .

## 0.0.18-alpha 잊혀진 신전
- 새 청크의 평원/숲/타이가 등에서 신전 탐험. 치트 테스트 /locate structure mine_rpg:forgotten_shrine.
- 신전 상자 인장 또는 잿불 송곳니+서리의 핵+잿불석 주괴 제작. 조각된 석재 벽돌 제단에 우클릭해 보스 소환, 충격파 예고 주의. 심장+서리은 주괴2+막대2로 전투도끼.
- 네더 잿불 거미, 서리은 갑옷 풀세트 신속 I/동결 완화, 변경의 모험 업적4개.
- 0.0.17 자동 빌드 성공: https://github.com/sungpil987/mine/actions/runs/52440856732 . 신규 버전 CI/실기 확인 필요. 기존 청크에 구조물/광물 소급 생성 안 함.

## 0.0.19-alpha 모험가의 준비
- 가죽6+실1+상자1로 모험가의 가방 제작, 주 손 우클릭으로 개인 18칸 보관함. 모든 가방은 같은 개인 보관함을 공유. 잠긴/특수/중첩 아이템 입고 제한.
- 서리은 주괴+엔더 진주+서리의 핵으로 귀환석 제작. Shift+우클릭으로 안전한 거점 등록, 일반 우클릭으로 같은 차원 귀환. 60초 대기, 전투 및 주변 적 제한. /mine travel home, /mine travel death로 좌표 확인. 사망 아이템 회수 기능은 아직 없음.
- /mine quest : 토벌 의뢰 확인. /mine quest claim revenant|crawler|guardian : 완료 의뢰 1회 보상. 클라이언트 플레이 검증 전. 0.0.18 빌드 및 서버 시작 성공: https://github.com/sungpil987/mine/actions/runs/52442313351 .

## 0.0.20-alpha 엘리트의 시대
- 자연 스폰 엘리트(6%)는 8개 특성 중 최대2개, 금색 이름/파티클, 파편·보너스 경험치·희귀 검 기회.
- 사막/악지 사막 추적자, 동굴 바이옴 동굴 망령, 산악 Y32~112 폭풍 수정, 지하 Y-60~-20 그림자석. 원석 제련 및 신규 무기 제작.
- 폭풍 수정2+사막 비늘 또는 엘리트 파편으로 폭풍검, 그림자석 주괴+망령의 정수로 그림자 단검. 신규 청크 사막 감시탑 탐험, /locate structure mine_rpg:desert_watchtower (치트 필요).
- P→캐릭터→토벌 의뢰에서 6개 퀘스트 진행/보상. 기존 명령 유지. protocol9, 이전 버전 클라이언트와 혼용 불가. 인게임 미검증. 이전 성공 버전: https://github.com/sungpil987/mine/actions/runs/52443225890 .

## 0.0.21-alpha 직업의 길
- P → 직업 → 직업 성장: Lv3부터 전사/궁수/마법사/기사/암살자/사제 중 하나 선택. R 스킬. 레벨업 스킬 포인트를 액티브/패시브 강화에 투자(최대5, 패시브는 액티브1 선행).
- Lv15 및 액티브2 이상이면 각 직업의 2개 전직 중 하나 선택. 직업과 전직은 되돌릴 수 없음. 전직은 기존 R 기술의 추가 효과/패시브이며 각성 및 독립 스킬 슬롯은 후속.
- /mine job train active|passive, /mine job promote <경로 ID>. protocol10, schema7. 기존 저장 백업 권장. 이전 성공 v0.0.20: https://github.com/sungpil987/mine/actions/runs/52444420899 .

## 0.0.22-alpha 고대 묘실과 공방
- 새 청크 평원/숲/타이가 등의 고대 묘실, 계단·3방·스포너·보물. 치트 테스트 /locate structure mine_rpg:ancient_crypt. 지형 및 실제 입구는 실기 확인 필요.
- 묘철 Y-44~-5, 철급 채굴 및 제련. 묘실 파수병과 강화석, 보물의 직업 무기 5종. 보스 심장+재료2+막대2로 제작 가능. 해당 직업 Lv10부터 특수 효과; 마법사/사제 무기 우클릭 마나8 및 8초 대기.
- 강화석: 엘리트 파편+폭풍 수정→2개 또는 묘철+망령 정수→1개. 주 손에 장비를 들고 P → 장비 → 장비 강화 또는 /mine upgrade. +5까지, 실패 시 재료 소비/장비 유지 및 다음 성공률 증가. 잠긴 장비 제외.
- protocol11, 신규 CI/실기 미확인. 기존 월드 백업 권장. 이전 성공 버전: https://github.com/sungpil987/mine/actions/runs/52445272902 .

## 0.0.23-alpha 열 가지 길과 유물
- P→직업→직업 성장: 기본 직업10 및 전직20, 신규 소환사/정령술사/연금술사/마검사. 소환사는 임시 수호 골렘, 나머지 신규 R 효과. 기존 직업 ID/성장 schema7 유지.
- P→장비→장신구·유물 또는 /mine charms: 전용 7슬롯에 반지/목걸이/팔찌/귀걸이/부적/허리띠/유물 장착, 9개 발견 기록. 장신구는 제작, 불사조 심장/별의 파편은 새 묘실 상자, 심해 진주는 새 신전 상자. 유물은 하나만.
- 질풍궁: 폭풍 수정2+수호자 심장+실3 또는 묘실 상자, 궁수 Lv10 전용 추가 화살 피해/둔화. 신규 protocol12. 실기 미검증. 이전 성공 버전 https://github.com/sungpil987/mine/actions/runs/52446585888 .

## 0.0.24-alpha 모험가 상점과 두 번째 기술
- P→캐릭터→상점·공방 또는 /mine market. 골드는 몬스터·보스·엘리트·퀘스트·판매로 획득. 구매/판매 상품 순환, 구매 빈칸 필요. 장비 재련/분해는 주 손 장비, 분해는 10초 내 다시 확인. 잠금/인챈트/이름/특수 NBT 장비 분해 제외. 골드는 게임 내 장부.
- U: Lv8/액티브 강화1부터 직업별 보조 기술. 마나10, 별도 12초 CD. /mine secondary 또는 P 스킬 버튼. 기존 R 유지. 자유 배치 스킬바는 후속.
- protocol13, 실제 플레이 미검증. 이전 성공 버전 https://github.com/sungpil987/mine/actions/runs/52448398042 .
