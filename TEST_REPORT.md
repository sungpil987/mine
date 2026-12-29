# 테스트 보고서

## PHASE 00
- 저장소: main 초기 README 하나, 쓰기 권한 확인.
- 환경: OpenJDK 21.0.12.1, Gradle 없음, git 2.47.3. Forge Maven DNS 실패.
- 정적 검사: ROADMAP 3235줄 범위 읽기, 134개 요구사항 제목 확인, 문서 및 소스 생성.
- 컴파일/JAR/실행: 미검증. CI 결과와 실제 /mine 명령 확인 필요.
- 인게임, FPS, 메모리, 월드 저장/복제 검증: 미실행.
- 알려진 제한: wrapper 미포함, 신규 콘텐츠 0. 외부 모드 호환성 미검증.

## PHASE 01 초안
- 기존 첫 빌드 작성 시점 실행 중. 별도 브랜치에 성장 코드 작성, main 미반영.
- GrowthChecks: 레벨별 경계, 음수/과다 XP, 다단계 보상, NBT 왕복, 복사 중복 방지, 잘못된 포인트, 미래 스키마 보존. CI에서 실행 예정; 작성 시점 미실행.
- 실제 Forge 이벤트와 사망/엔드 귀환/저장 복원/몬스터 경험치 테스트 미실행. 클라이언트 데이터 동기화는 서버 채팅 메시지만 구현; UI 패킷 미구현.
- 첫 버전의 상수는 조정 가능한 설정으로 전환 필요. 몹팜 반복 XP 감소 미구현.

## CI 검증 및 wrapper 작업
- 초기 빌드 성공: 1427afb / run 52429831453, JAR artifact 18106476558.
- 성장 PR 빌드 성공: 9a67b89 / run 52430535878, JAR artifact 18105234116. 로그에 Mine RPG growth regression checks passed 확인.
- PR #1 main 병합: d942caeebdd29e828898f63734f228ddcf97b9a3; main CI completed/success (작성 시점).
- 공식 Gradle v8.8.0 태그에서 wrapper 스크립트와 JAR 확보, upstream Git blob SHA 동일 확인. Gradle 공식 공개 SHA-256으로 CI에서 wrapper JAR 검증 후 실행하고 다운로드 ZIP에도 SHA-256 고정. wrapper CI 및 Windows 실행은 아직 미검증.
- 인게임 실행, 실제 사망/재접속/엔드 복귀는 미검증.

## 스탯 시스템 0.0.3-alpha
- Wrapper 브랜치 CI success (52430908188), fast-forward main 반영 확인.
- 성장/스탯 회귀 테스트에 v1 migration, v2 NBT 왕복, 투자 거부/상한, 손상 데이터 총예산, 효과 수치 검사 추가. 작성 시점 CI 미실행.
- 서버 실기: 몹 사냥, 공격력/체력/속도/방어, XP 보너스, 로그인/부활/차원 재적용과 타 모드 modifier 중복 여부 미검증.
- 마나, 마법 피해, 치명타, GUI, 재분배 기능은 미구현.

## 생활 XP 0.0.4-alpha
- 스탯 CI success (52431549916), PR #3 main 병합 e62e816. wrapper main CI success (52431250059).
- ActivityBudget 고정 윈도우 경계/독립 원천/저장/비활성, PlayerGrowth v2 migration/clone, PlacedBlocks 저장 및 overflow 검사 작성. CI 미확인.
- 실제 블록 채굴/낚시 이벤트와 청크 저장, 사망, 재접속은 미검증. BreakEvent는 파괴 전 이벤트로 다른 모드가 최종 파괴를 막는 예외 가능. 설치 추적 이전의 블록·피스톤 이동·커스텀 mod 수확은 완전 방지/연동 미보장. 고정 1200틱 윈도우 경계에서 순간 보상 집중 가능. 상한 초과분 미지급. 생활 숙련도 자체는 미구현.

## 직업 0.0.5-alpha
- 생활 활동 PR #4 CI success (52432597005), main 병합 04865cf.
- 회귀 검사: v3→v4, 레벨 조건, 1회 선택, 복사 및 쿨다운 경계, 보너스 및 스킬 피해 계산. CI 미확인.
- 인게임: 실제 피해 이벤트, 광선 조준/벽/거리, 파티클·사운드, 저항 및 신속, 사망/재접속/차원 이동 미검증. 기존 월드 backup 권장.
- 스킬은 명령 기반, 마나 및 키바인드 없음. 직업 변경·전직·나머지 직업은 미구현. 활/마법 보너스는 지정된 바닐라 피해 유형에 한정; 다른 모드 마법 호환 미검증.

## 장비 등급 0.0.6-alpha
- 직업 PR #5 CI success (52433108755), main 병합 1a7299b.
- 회귀 검사: 10000개 정수 추첨 전수 분포, 경계, 범위 거부, NBT 보존/재추첨 거부/미래 스키마, 속성 수치. CI 미확인.
- 실제 상자 생성/몬스터 드롭, 태그 로딩, 장착/해제, 수리/숫돌/대장간, 기존 mod NBT 및 tooltip 적용은 인게임 미검증. chest loot table 경로 chests/만 대상, 다른 모드가 이 규약을 따르지 않으면 제외. 몹은 플레이어가 죽인 적대 몹 기존 장비만 대상으로 추가 드롭 보장하지 않음. 제작 장비·이미 열었던 상자·기존 아이템에는 자동 등급 부여하지 않음. 원거리 무기 등급은 현재 이동 보너스이며 화살 피해 보너스 아님.

- 최초 장비 CI 52433611463 실패: compileJava/compileTestJava 성공, growthChecks에서 GearData 정적 태그 초기화가 vanilla bootstrap 이전 호출되어 ExceptionInInitializerError. GearTags로 레지스트리 의존성 분리. 회귀 검사 삭제/우회하지 않음. 재검증 필요.

## UI 0.0.7-alpha
- 장비 수정 CI success (52433815335), PR #6 main 병합 da3891f.
- 스냅샷 수치·예산 검증, 잘못된 요청 인덱스/액션 거부, 쿨다운 스냅샷 회귀 검사 작성. CI 미확인. 실제 패킷 왕복, Forge 전용 서버 로딩 및 화면 렌더링 미검증.
- 초기 HUD 고정 좌상단, H 토글 세션 단위; 기존 HUD 및 다른 모드와 겹침, 작은 GUI scale, 한글/영문 긴 문자열, 키 충돌은 실기 테스트 필요. 스킬 CD는 클라이언트 틱 근사이며 실제 재사용은 서버 검증. 3D 모델/장비 슬롯/전체 RPG 메뉴/마나 등 미구현.

## 전투 자원 0.0.8-alpha
- UI PR #7 CI success (52434381428), main 병합 4a706a6.
- 회귀 검사: 최대 마나/재생, 비용·쿨다운 원자성, 부족 시 미소비, v4→v5, 복사, 치명타 경계·합성 피해, 마나 snapshot. CI 미확인.
- 인게임 피해 이벤트·파티클·마나 재생/저장·HUD, 전용 서버 및 mod 호환 미검증. RPG 치명타는 바닐라 치명타와 별도 곱연산 가능하며 마법/화살/직접 근접에 한정. 기본 마나 수치 및 비용 고정, 재생/치명타만 설정. 기존 레벨 곡선 설정은 후속.

## 성장 설정 0.0.9-alpha
- 전투 PR #8 CI success (52435103923), main 병합 89ce76f.
- 회귀 검사 추가: 설정별 레벨 요구량/포인트, 진행 중 설정 변경, 누적 포인트와 스탯 보존, v5 이전, snapshot 명시적 레벨, 최대 설정과 정수 경계. 이전 회귀 검사 유지. 새 CI 미확인.
- 실제 저장 월드 이전/설정 파일 로딩/재시작/접속/부활/GUI/서버 실행 미검증. 다운그레이드 시 schema 6 읽기 불가, 월드 백업 필요. 최대 레벨 100 고정. XP 요구 곡선은 선형 증가식이며 레벨별 개별 표 및 스킬 포인트 소비 시스템은 후속.

## 통합 메뉴 0.0.10-alpha
- 성장 설정 PR #9 CI success (52435611956), main 병합 6b05bf0.
- MenuLayout 경계, 탭 폭, 본문/하단 영역, 작은 화면 fallback 회귀 검사 작성. 신규 CI 미확인.
- 실제 플레이어 모델 렌더링/회전/줌, 장비 아이콘/툴팁/등급, 속성 동기화, 직업 확인창, 버튼·키보드·GUI scale 및 마법 조준 실기 미검증. 로컬 게임 실행 환경 없음. 좁은 화면에서 일부 문자열 잘림 가능(아이템 및 직업 툴팁 제공), 최소 논리 화면 260×202 미만은 GUI 크기 조절 안내. 장비 탭은 착용 현황 조회만 가능; 강화/장착 교체/스킬 트리 미구현.

## HUD 설정 0.0.11-alpha
- 통합 메뉴 PR #10 CI success (52436151248), main 병합 47c8ece.
- HudOptions 직렬화/역직렬화, 필드 토글/높이, 화면 경계, 범위 제한, 잘못된 수치 기본값 회귀 검사 작성. 새 CI 미확인.
- 실제 렌더/슬라이더/미리보기/파일 저장/재시작·GUI scale/F1/F3·H 키 미검증. vanilla 체력 HUD는 제거하지 않으므로 원치 않으면 RPG 체력 항목을 끌 수 있음. 사용자 배치는 다른 HUD/핫바와 겹칠 수 있음. 최소 설정 화면 242×208, 작은 화면은 GUI 축소 안내. 아직 스태미나·퀘스트·보스·화폐 등 미구현.

## 스마트 인벤토리 0.0.12-alpha
- HUD PR #11 CI success (52436731050), main 병합 696efc5.
- 순수 InventoryPlan 회귀 검사: 합치기 상한, 수량 보존, 원본 미변경, 비합치기 스택 유지, 등급/수량 정렬, 패킷 인덱스. 신규 CI 미확인.
- 실제 인벤토리/서버/다른 모드 capability/컨테이너/키/동기화 테스트 미실행. 이름 정렬은 언어 독립 등록 ID 기준이며 현지화 표시명 기준 아님. 태그가 있거나 모드 아이템이면 합치지 않고 원본 참조를 옮김. 잠금/자동 판매·분해는 미구현. 저장 스키마 6 유지, 네트워크 protocol 4. 월드 백업 권장.

## 중요 아이템 잠금 0.0.13-alpha
- 스마트 인벤토리 PR #12 CI success (52437226924), main 병합 1e0fef6.
- ItemLockData 잠금·해제·원본 NBT·미래 스키마, pinned 정렬 슬롯/합계, 패킷 범위 회귀 검사 작성. 신규 CI 미확인.
- Forge ItemTossEvent는 인벤토리에서 아이템이 이미 제거된 뒤 발생하므로 취소만 하면 소실 위험(https://lexxie.dev/forge/1.20.1/net/minecraftforge/event/entity/item/ItemTossEvent.html). 빈 슬롯에 원본 참조를 복구한 뒤 취소, 없으면 드롭 유지 및 경고. Q/Ctrl-Q/GUI toss, 빈칸 없음, 다른 이벤트 리스너와의 상호작용, 복제/소실, 키/툴팁/저장 실제 미검증.
- 잠금은 최대 스택 1인 단일 아이템만 신규 설정 가능. 잠긴 아이템 사용/수동 이동은 허용. 사망 드롭, 내구도 파손, 제작·거래, 다른 모드 처리까지 보장하지 않음. 판매/분해 자체 미구현, mayConsume은 후속 거래에서 반드시 연결할 guard. schema 6 및 protocol 5.

## 통합 창고 조회 0.0.14-alpha
- 잠금 PR #13 CI success (52437840425), main 병합 ac9c75d.
- 회귀 검사: 요청 인덱스, snapshot 상한, 검색/표시명/종류/등급 필터. 신규 CI 미확인.
- 실제 상자 내용물 및 loot 초기화 방지, locked NBT 검사, 막힘/고양이, 로드 청크 제한, 권한 및 UI/패킷/저장 비변경 미검증. 최대 32개 보관함, 512행, 1초 요청 제한. 단일 일반 상자·통만, 대형/덫 상자/모드 보관함 제외. 서버 통합 월드 소유자만 지원. 조회 결과는 수동 갱신하는 시점 스냅샷, 아이템 NBT 전송 없음, 표시용 아이콘은 기본 아이템. 입출고/자동 분류/원격 제작 미구현. 스키마 6, protocol 6.

## 통합 창고 입출고 0.0.15-alpha
- 조회 PR #14 CI success (52438545203), main 병합 486e613.
- TransferMath 수용량/분할/합치기/전체 이동 및 TransferRequest 범위 회귀 검사 추가. 신규 CI 미확인.
- 실제 입출고, 대형 상자 양쪽 검사, NBT/ForgeCaps 보존, 복제/소실 및 rollback, 세션 만료·재사용·차원·거리·상자 교체, UI 실기 미검증. 16블록, 최대 32개 물리적 보관함(대형 상자는 두 절반) 및 512행 유지. 싱글 소유자 전용. 1회 최대 64개 및 하나의 대상 슬롯만 이용, 공간 부족 시 중단. 태그·모드·capability 스택 분할/합치기 금지, 통째 이동만. 잠금 이동 거부. 자동 분류/원격 제작/모드 보관함 미구현. 실제 게임에서 테스트 전 중요 월드 백업 권장.

## 야생 편의성 0.0.16-alpha
- 창고 입출고 PR #15 CI success (52439137722), main 병합 8e7b5dd.
- UtilityMath 내구도·허기·채굴 상한 경계, Utility 패킷 범위 검사 추가. 새 CI 미확인. 이벤트/실제 게임 실행/재접속/죽음/블록 변경·보호·음식 소비·토치 설치·창고 분류는 미검증.
- 광맥/벌목은 같은 블록 ID, 6방향, 반경 8, 기본 최대 32(1~64), Lv.3+웅크림, 설치 추적 이후 기록과 잎 검사. 기존 월드의 추적 전 건축·피스톤 이동은 판별 보장 못함. 나무 자동 재식재 및 벌목 숙련도 미구현. 채굴은 root 후 다음 서버 플레이어 tick에 실제 destroyBlock 사용. 자동 보충은 선택 핫바에서 참조가 소진된 무태그 vanilla 아이템만. 도구 선택은 V 키, 핫바 및 기본 채굴 속도 기준. 음식은 기본 OFF, 일반 안전식품 목록, 40틱 간격, 허기 기본 14 및 영양 높은 음식 우선. 내구도 보호는 주 손 채굴/근접 및 경고이며 모든 내구도 사용을 막지 못함. G 횃불은 핫바/보조 손, 블록 빛 7 이하, 실제 사용. 지정 창고 분류는 N/명령 요청 시 한 슬롯씩, 6종, 좌표가 같은 새 상자로 교체될 수 있음. 잠금/거리 검증. 실제 게임 테스트 전 중요 월드 백업 권장.

## 첫 콘텐츠 0.0.17-alpha
- 편의성 PR #16 CI success (52439956174), main 병합 921c234. artifact 18111241631 확인.
- 신규 Python resource 검사: JSON syntax, PNG CRC/zlib/size, 필수 model/worldgen/loot/recipe/translation 경로 및 recipe ID. CI 미확인.
- 실제 Forge 시작, 데이터팩 registry codec, 광석 신규 청크 생성, 드롭/행운/섬세한 손길, 제련/레시피, 아이템 수리/공격 효과, 망령 자연 스폰/AI/화염 약점/드롭/XP, 모델 UV/애니메이션 및 게임 실행 모두 미검증. 제작 장비에는 현재 등급 자동 부여 없음(등급 태그 등록, 드롭 시 적용). 다이아급 곡괭이의 초기 밸런스 검증 필요. 월드 백업 권장.

## 잊혀진 신전 0.0.18-alpha
- PR #17 CI success (52440856732), main 5c9096b; artifact 18111142422.
- 신규 리소스 검사: JSON, PNG CRC/dimensions, gzip NBT root/size/palette/좌표/loot chest/altar. 별도 Forge development server smoke workflow 작성. 결과 미확인.
- 신전 자연 생성/회전/loot, advancement codec, 보스 소환/중복/보스바/충격파/드롭, 갑옷 UV/풀세트, 거미 스폰/독/동결 약점, 공격 효과 및 레시피 실제 미검증. 인장은 모든 조각된 석재 벽돌에 사용 가능. 보스는 체력 절반 아래 충전 간격만 빨라짐. 신전은 새 청크 생성. 풀세트 해제 후 효과 최대 45틱. 기본 애니메이션/사운드 참조, 신규 독자 모션 후속. 새 테스트 월드 권장.

## 모험가의 준비 0.0.19-alpha
- PR #18 build success (52442313351), server smoke success (52442313393), main 2e6dc30; artifact 18112057034. 실제 클라이언트/자연 생성/보스 전투는 여전히 미검증.
- 신규 회귀 검사: TravelData NBT roundtrip/미래 스키마/쿨다운, QuestMath 진행 범위/수령 guard, PNG/레시피. 새 CI 미확인.
- BagMenu 실제 저장/인벤토리 조작/클릭/shift/drag/number swap/죽음/복제·손실/재접속 및 화면 검증 미실행. 플레이어 소유 공유 보관함, 가방 아이템이 여러 개여도 18칸 하나, vanilla 일반 아이템만 입고, shulker/bundle/잠금/ForgeCaps/컨테이너 NBT 제외. 가방 내용은 사망 후 보존 설계. 기존 손상/미래 schema는 메뉴 열기 거부. 귀환은 같은 차원, 기록된 청크 로드, 안전한 착지 확인, 전투 10초/근처 적 검사, 쿨다운60초; 차원간 귀환 및 지형 안전 보장 실기 미검증. 사망 위치는 좌표 기록만, 바닐라 드롭 동작 유지. 퀘스트는 자동 카운트 3종, 명령으로 1회 XP 수령, UI/NPC 미구현. 월드 백업 권장.

## 엘리트의 시대 0.0.20-alpha
- PR #19 build success (52443225890), server smoke success (52443225875), main 0ee5eaa; artifact 18111228091.
- 새 회귀 검사: 엘리트 mask/조합 범위, 퀘스트 패킷 인덱스/snapshot 행 제한, JSON/PNG/NBT 감시탑 좌표·사다리·보물. 신규 CI 미확인.
- 실제 엘리트 spawn 확률/특성/장비/XP 및 재접속, customName과 despawn, 모델/UV, 몬스터 자연 스폰, 광석/감시탑 생성, 무기 공격 효과, 퀘스트 UI·보상 수령/재접속/사망 보존 미검증. 엘리트 자연 스폰 6% 고정, 그 중 15% 두 특성, 기존 보스 제외. 전용 보스바/설정/네메시스 없음. 흡혈은 실제 최종 피해량이 아니라 LivingHurtEvent 피해 기준. 폭풍검의 주변 공격은 playerAttack 기반이며 진짜 번개 엔티티를 소환하지 않음. 단검은 40틱 회복 제한. 서버 smoke는 플레이 검증이 아님. 새 월드 권장.

## 직업의 길 0.0.21-alpha
- PR #20 build success (52444420899), smoke success (52444420750), main c93210d; artifact 18111359508.
- 회귀 검사 추가: 직업/전직 조건, 선행 랭크/포인트 예산/상한, 전직 영구 선택, schema6 migration, snapshot 및 패킷 범위, 두 경로/직업. 신규 CI 미확인.
- 실제 플레이의 직업/전직별 효과, 피해 계산·피격/시야·광역 대상, UI, 마나 및 CD, 저장/사망/재접속 미검증. 전직 효과는 기존 스킬에 연결되며 독립 스킬 슬롯은 아님. 전직 시험/각성/재분배/스킬 아이콘/룬/추가 직업4/던전 미구현. 직업/전직은 영구 선택, 스킬 강화는 1포인트씩 사용. 기존 스킬 쿨다운과 마나 비용 유지. 바닐라 버프/모션 활용. 초기값 밸런스 미검증.

## 고대 묘실과 공방 0.0.22-alpha
- PR #21 build success (52445272902), smoke success (52445272880), main 185a62e; artifact 18112953165.
- 신규 회귀 검사: 강화 성공률/비용/실패 보정/리셋/NBT 보존/미래 schema 거부, 패킷 슬롯 제한, 마나 원자 소비, PNG/JSON/NBT/계단·중앙 통로·스포너/loot ID. 신규 CI 대기.
- 플레이 미검증: 강화 실제 재료/수량/속성 갱신·UI/재접속/죽음, 무기 효과/마나/장비 내구도/재접속, 신규 월드 묘실 생성·입구 지형·회전·스포너·보상/광물/모델. 던전 고정 배치이며 랜덤 방 조립 및 클리어 잠금/보스 미구현. 다른 직업도 전용 무기의 일반 근접 공격 가능, 특수 효과만 Lv10/직업 제한. 우클릭 기술은 무기별 바닐라 cooldown, 지속 저장 보장 없음. 강화는 일반/등급 있는 검·도끼·방어구, 주 손 선택, 잠금 제외; 활/재련/화폐/보호 아이템/고급 연출 후속. 실패 시 재료만 소모. 초기 밸런스 및 렌더 미검증.

## 열 가지 길과 유물 0.0.23-alpha
- PR #22 build success (52446585888), smoke success (52446585887), main 22c63c9; artifact 18112797809.
- 신규 회귀 검사: 직업/전직 ID 안정성 및 10/20 범위, 새 경로 저장, charm 종류/슬롯/발견 비트/미래 schema, 패킷, PNG 및 loot/recipe. CI 결과 미확인.
- 신규 실제 플레이 미검증: 직업 UI/전직 효과/소환 위치/AI·만료·사망/언로드/공격 제한, 질풍궁 발사/당김/화살 피해, 장신구 menu drag/shift/swap/손실·복제/죽음/재접속 및 속성, 유물 사망 취소/산소/피해와 쿨다운, 발견 기록. 소환은 기존 철 골렘 모델·AI, 소환체 처치 자체의 전리품·XP 제거, 소환체가 처치한 적의 RPG XP는 현재 소유자에게 직접 귀속하지 않음. 소환 시 안전 위치 없으면 마나 미소모, 다른 모드가 spawn 취소하면 소모될 수 있음. 장신구는 소유자 사망 후 보존 설계, 유물 1개 제한, 불사조는 5분 persistent CD/무적 우회 피해 제외. 도감은 장신구/유물 9개만. 궁수 무기 특수 효과 Lv10 제한, 일반 타 직업 사용 가능. 강화 활 미지원. 각성·전직시험/독립 스킬바/랜덤 던전/재련 아직 없음. 새 월드 테스트/백업 권장.

## 0.0.24-alpha 모험가 상점과 두 번째 기술
- PR #23 build success (52448398042), smoke success (52448397994), main ec72bf4; artifact 18113852553.
- 신규 회귀 검사: wallet debit/credit/cap/future schema, affix type/rank/roundtrip/비용/분해, secondary cooldown 및 request bounds. 신규 CI 미확인.
- 실제 플레이 미검증: 골드 장부/저장/죽음, 처치 보상/퀘스트/상점 입력·빈칸·재료·수량·잠금/분해 재확인 및 보호, 재련 속성 동기화, UI 스케일/언어, 보조 스킬 10종 조준/마나/CD/재접속. 구매는 빈 인벤토리 칸 필요, 판매는 지정 1개씩, 골드 최대30000/처치 고정 분당120, 퀘스트 신규 수령 골드(이전 보상 소급 없음), 화폐는 실물 아이템 아님. 재련은 한 개 옵션, 랜덤/비용, 옵션 잠금 미구현. 분해는 rarity marker 유효, 인챈트/이름/특수 NBT/ForgeCaps/잠금 제외, 서버 10초 동일 스택 확인. 자동/다중 분해 미구현. U 스킬은 직업별 고정이며 자유 배치/다중 슬롯/전용 HUD 미구현. 던전 확장은 다음 단계.

## 수정 미궁 0.0.25-alpha
- PR #24 build success (52449518602), smoke success (52449518546), main b845145; artifact 18114063427.
- 신규 검사: NBT6 위치/크기/연결 방향·대상/풀·통로/제단/입구, PNG/JSON, 유물 ID/10-bit 발견 호환. 신규 CI 미확인.
- 실제 월드 생성/조합·지형/사다리·입구/회전/스포너 광량·출현/보스바/표식 공격·피해/제단 소환·소모/보상·속성·렌더 미검증. 구조물은 2단계 각각 2후보, 최대 4 선형 경로 조합이며 실제 생성 성공률/접근성 보장 아님. 제단은 아이템 없이 1회 상호작용, 소환 성공 후 깎인 심층암으로 대체. 보스 처치시 loot과 추가 XP/골드, 상한 및 플레이어 처치 조건; 방 몬스터 전부 처치 강제하지 않음. 별도 인스턴스·재생성·탈출·갈림길/퍼즐·전체 던전 변이 미구현. 신규 광석/구조물은 새 청크. 월드 백업 권장.

## 정령의 숲 0.0.26-alpha
- PR #25 build success (52451164669), smoke success (52451164688), main feeaf5d; artifact 18116260563.
- 신규 정적 검사: dimension/biome IDs, spawn/feature links, PNG/신전 NBT/통로/제단/보물, 귀환 좌표 직렬화. smoke에 차원 forceload 명령을 추가. 신규 CI 미확인.
- 실제 플레이 미검증: 입장/귀환·사망/재접속/인벤토리/성장 데이터, 안전 위치 검색·다른 모드, 거목/발광꽃/신전·생물/교배, 보스/보상/렌더. vanilla overworld noise 기반 custom biome 2, 독립 noise router/셰이더/전용 환경음 없음. 열쇠 우클릭 이동이며 물리 포탈 미구현. 입장 한 번에 1청크 후보, 귀환 저장 지점 또는 월드 스폰 근처, 부적합 시 거부. 전투 10초 제한. 정령 토끼 기존 AI/모델 기반. 차원2~8/길들이기/던전 후속. 백업 권장.

- 52452861757/52452861765 실패: Rabbit spawn predicate generic mismatch. Vanilla rabbit predicate explicit lambda로 수정 후 재검사.

- 52453234427 build success; 52453234400 reached Done but command via Gradle stdin was not received, so smoke failed. Previous recipe upgrade_stone_crystal output nonexistent ID also logged. Corrected recipe, flat settings, and local authenticated RCON smoke with loaded-chunk check; pending.

## 잊혀진 왕국 0.0.27-alpha
- PR #26 최종 build 52454013728 success / smoke 52454013771 success (RCON actual Spirit Forest chunk loaded), main e91fd24, artifact 18115114817. 이전 recipe ID 오류 및 Rabbit generic mismatch 해결.
- 신규 CI: 양 차원 RCON forceload 및 if loaded 확인, NBT 구조물2/통로/보물/제단, PNG/biome/recipe, 귀환 별도 NBT 키. 결과 미확인.
- 실제 플레이 미검증: 신규 지형/성채·폐허 생성/회전·스폰/보스 제단 및 전투, 열쇠/좌표/사망/전투 제한/다른 모드, 연대기 최초 보상과 저장. 왕국은 vanilla overworld noise 기반, 2개 독립 바이옴, 고정 구조물 2개(실제 거대 도시는 아님), 독자 지형 노이즈/물리 포탈/전용 환경음 미구현. 몬스터 기본 humanoid 모델 기반. 사망 후 귀환 실패 가능(안전 지점 없음). 이전 월드 백업 권장.

## 수정의 심연 0.0.28-alpha
- PR #27 build 52455293584 success / smoke 52455293570 success (두 차원 실제 청크 로딩), main 8bc41bb, artifact 18115659113.
- 신규 CI: 세 차원 RCON forceload/if loaded, NBT2 크기/위치/통로/보물/제단, PNG/biome/recipe, 3개 귀환 별도 키. 결과 미확인.
- 실제 플레이 미검증: 지하 착지 가능률/청크 부하/귀환/사망/저장, 지형 및 광맥 노출/스폰/구조물 접근성/보스 패턴/마나 지팡이 공격·쿨다운·내구도/다른 모드. 기존 caves preset, 광맥형 결정(독립 거대 수정 지형 모델 아님), 고정 지하 구조물 2개이며 입구가 암석에 막힐 수 있음. 지팡이는 별도 마법 아이템이라 등급/강화/재련 태그 연결 안 됨. 보스 패턴 상태는 재로드 시 초기화. 원본 월드 백업 권장. 진행률 기존 REQ 부분 확장이므로 22.4% 유지.

## 불멸의 화염 지대 기반 0.0.29-alpha (P12-04)
- `python3 scripts/check_frontier_resources.py`: 성공. 전체 JSON parse, 기존 리소스 검사와 신규 PNG dimension/CRC, 차원·바이옴·광맥·recipe·번역 검사 통과.
- 기반 차원 커밋 `5cec1d2`: GitHub Forge build 52459895443 성공(compile/package/JAR 검사), disposable server RCON smoke 52459895479 성공(정령의 숲/왕국/수정의 심연/화염 지대 청크 로드).
- 이그니스/제단/화염인도자 커밋 `19360f9`: GitHub Forge build 52460895254 및 4차원 RCON smoke 52460895261 성공.
- 화염 갑옷 커밋 `da51256`: GitHub Forge build 52461582326 및 4차원 RCON smoke 52461582324 성공.
- 최신 infernal_sanctum NBT/structure/loot 변경: 정적 검사 성공(15×9×15, 1736 위치, 입구 공기 공간, altar, 상자 loot table 2개). 통합 Forge build/RCON CI는 push 후 확인.
- 최신 열기 기믹: 정적 코드/번역 검사 후 CI 대기. 서버 플레이 중 화염 피해 빈도, 풀세트 보호 및 포션 상호작용 밸런스는 실기 확인이 필요.
- 로컬 `./gradlew --no-daemon clean build`: Gradle 8.8 distribution `services.gradle.org` 연결 거부로 실행 전 실패. JDK21만 발견; 프로젝트 toolchain은 17.
- 인게임 검증 미완료. 네더 착지와 바이옴 분포, 화염 제단 소모·보스 공격 회피·처치 보상 및 화염 환경 보호 확인 필요.

## 불멸의 화염 지대 후속 (P12-06~08)
- 성소 커밋 `0534585`: Forge build 52462590730 성공, disposable Forge server RCON smoke 52462590748 성공.
- 열기 커밋 `0b31410`: Forge build 52462961385 성공, disposable Forge server RCON smoke 52462961404 성공.
- P12-08 첫 도착 보상: Firelands 차원 진입 때 계정별 1회 XP 250/골드 100을 지급하고 Player persistent data로 중복을 막음. Forge build 52463271999, disposable server RCON smoke 52463272059 성공.
- P12-09 첫 입장 advancement 추가: 차원 변경 `to=mine_rpg:immortal_firelands` criterion, 한영 제목/설명. 최신 실행에서 정적 검사/Forge/RCON 결과 확인 필요. 실기 toast·죽음·재접속은 미검증.
- P12-09 로컬 `./gradlew --no-daemon build`: 기본 Gradle 사용자 경로는 권한 거부, `/workspace/.gradle` 사용 시 Gradle 8.8 배포판 다운로드가 연결 거부. 승인된 네트워크 재시도도 동일; GitHub CI로 검증 예정.
