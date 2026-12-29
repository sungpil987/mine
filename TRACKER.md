# 개발 추적표

상태: TODO / IN_PROGRESS / PARTIAL / IMPLEMENTED / TESTED / BLOCKED / NEEDS_FIX.
IMPLEMENTED는 코드 작성, TESTED는 빌드와 해당 기능 실제 검증 후 표시.

| ID | PHASE 00 작업 | 구현 | 테스트 | 관련 파일 / 남은 작업 |
|---|---|---|---|---|
| P00-01 | 환경 및 저장소 확인 | IMPLEMENTED | TESTED | main에 초기 README만 확인; 로컬 Java 21, Gradle 없음, Forge Maven DNS 실패 |
| P00-02 | 버전 고정 및 프로젝트 생성 | IMPLEMENTED | 미검증 | build.gradle, settings.gradle, gradle.properties |
| P00-03 | 모드 등록, 진단 명령 | IMPLEMENTED | 미검증 | MineRpg.java, mods.toml, lang, pack.mcmeta |
| P00-04 | 개발 관리 파일 및 요구사항 ID | IMPLEMENTED | 정적 확인 | 프로젝트 문서 및 카탈로그 |
| P00-05 | JAR 빌드 및 실행 | PARTIAL | CI 성공 / 인게임 미실행 | 초기 및 성장 PR CI 성공; 실제 게임 실행 확인 필요 |
| P00-06 | Gradle wrapper | IMPLEMENTED | CI 통과 | bf12e51 / run 52430908188 성공, main 반영; Windows 실기 미검증 |
| P00-07 | 재개 체크포인트 | IMPLEMENTED | 정적 확인 | NEXT_TASK.md |
| P01-01 | 플레이어 성장 데이터/NBT | IMPLEMENTED | CI/회귀 통과 | PlayerGrowth, GrowthCapability, GrowthEvents, GrowthChecks; PR CI/회귀 통과, 사망·재접속 실기 필요 |
| P01-02 | 몬스터 처치 XP, 레벨 및 포인트 | PARTIAL | CI/회귀 통과; 이벤트 실기 미검증 | Enemy 직접 처치, /mine profile; 생활 XP, 설정, 반복 완화, UI 동기화 미구현 |
| P01-03 | 스탯 분배 및 실제 능력 적용 | PARTIAL | CI 성공 / 인게임 미검증 | Stat, StatAttributes, PlayerGrowth v2, /mine stat; 6스탯 기본 효과; 세부 능력과 GUI 미구현 |
| P01-04 | 성장 설정 및 생활 XP | PARTIAL | CI 성공 / 인게임 미검증 | ActivityEvents, GrowthConfig, ActivityBudget, PlacedCapability; 네 생활 XP, per-source 상한, 청크 저장; 설정 레벨 곡선·기타 활동 미구현 |
| P01-05 | 직업 기반 | PARTIAL | CI 성공 / 인게임 미검증 | 전사/궁수/마법사, 기본 패시브·액티브, 선택·저장·쿨다운; 전직/전용 장비/GUI 미구현 |
| P01-06 | 장비 등급 기반 | PARTIAL | 수정 CI 성공 / 인게임 미검증 | GearRarity, GearData, GearLoot, GearEvents; 7등급, 기존 드롭, 고정 속성, 툴팁; 랜덤 옵션·연출 후속 |
| P01-07 | 공통 네트워크·GUI 동기화 | PARTIAL | CI 성공 / 인게임 미검증 | 스냅샷, 서버 검증 C2S, 캐릭터 화면/버튼/단축키/HUD 초기판 |
| P01-08 | 공통 전투 계산·설정 | PARTIAL | CI 성공 / 인게임 미검증 | CombatMath, 마나 v5, 치명타, 재생·소비, HUD 및 서버 설정; 레벨 곡선 설정 후속 |
| P01-09 | 레벨 곡선·포인트 설정 및 데이터 안정성 | IMPLEMENTED | CI 성공 / 인게임 미검증 | GrowthRules, NBT v6, protocol 3, 누적 예산/진행 중 목표 보존, 설정 변경 회귀 검사 |
| P02-01 | 통합 RPG 메뉴 및 캐릭터 상세 화면 | PARTIAL | CI 성공 / 인게임 미검증 | 5개 연결 탭, 실제 플레이어 모델/줌, 착용 장비와 툴팁, 상세 속성 및 직업 확인창, 작은 화면 안내 |
| P02-02 | HUD 사용자 설정 및 프레임 개선 | PARTIAL | CI 성공 / 인게임 미검증 | 위치/크기/불투명도/5개 필드, 설정 저장, 실제 데이터 미리보기 및 경계 테스트 |
| P03-01 | 스마트 인벤토리 | PARTIAL | CI 성공 / 인게임 미검증 | 일반 인벤토리 27칸 정렬 4종, 안전 스택 합치기, 단축키/명령/장비 탭; 잠금 후속 |
| P03-02 | 중요 아이템 잠금 및 보호 기반 | PARTIAL | CI 성공 / 인게임 미검증 | 단일 비스택 아이템 잠금 NBT, 선택 검증, K/명령/장비 탭, 정렬 위치 고정, 안전한 toss 복구, 소비 보호 API |
| P03-03 | 통합 창고 검색 및 읽기 전용 목록 | PARTIAL | CI 성공 / 인게임 미검증 | 싱글 소유자, 16블록, 로드된 단일 상자/통, 잠금/미개봉 제외, 검색/필터/좌표/슬롯 UI |
| P03-04 | 통합 창고 입출고 및 대형 상자 | PARTIAL | CI 성공 / 인게임 미검증 | 양쪽 상자 검사, 일회용 서버 세션, 수량 선택/입출고, 원본 NBT 검사, 잠금 보호 |
| P03-05 | 지정 보관함 및 자동 분류 | PARTIAL | CI 성공 / 인게임 미검증 | 카테고리별 좌표/차원 저장, 시선 지정, N 및 명령으로 27칸 분류 |
| P03-06 | 야생 편의성 묶음 | PARTIAL | CI 성공 / 인게임 미검증 | 광맥/벌목/보충/도구/음식/내구도/횃불, 서버 설정 및 개별 토글 |
| P03-07 | 원격 제작 및 탐험 편의성 | PARTIAL | CI/실기 미검증 | 가방/귀환/사망 좌표; 원격 제작 및 묘비 회수 후속 |
| P04-01 | 첫 신규 콘텐츠 묶음 | PARTIAL | CI 성공 / 인게임 미검증 | 광석2, 재료5, 무기2, 도구1, 몬스터1, 월드 생성/드롭/레시피/텍스처 |
| P04-02 | 첫 지역 전투·탐험 콘텐츠 확대 | PARTIAL | CI 및 전용 서버 부팅 성공 / 플레이 미검증 | 잿불 거미/유적 수호자, 신전 NBT/loot, 방어구 세트, 보스 도끼, 업적 |
| P04-03 | 초기 플레이 편의·보상 확대 | PARTIAL | CI/실기 미검증 | 개인 18칸 휴대 가방, 거점 귀환석, 사망 좌표, 토벌 퀘스트 3종 |
| P04-04 | 추가 탐험·전투 콘텐츠 | TODO | 미실행 | P04-03 CI 선행; 광물/몬스터/장비 및 지역 확대 |

## 기능 요구사항 ID (원문 번호와 대응)

| ID | 기능 | 구현 | 테스트 | 관련 코드/의존성/오류 |
|---|---|---|---|---|
| REQ-001 | 프로젝트 개요 | TODO | 미검증 | ROADMAP §1; 해당 단계에서 기록 |
| REQ-002 | 참고 게임 및 개발 방향 | TODO | 미검증 | ROADMAP §2; 해당 단계에서 기록 |
| REQ-003 | 핵심 개발 원칙 | TODO | 미검증 | ROADMAP §3; 해당 단계에서 기록 |
| REQ-004 | 오버월드 확장 | TODO | 미검증 | ROADMAP §4; 해당 단계에서 기록 |
| REQ-005 | 신규 차원 | TODO | 미검증 | ROADMAP §5; 해당 단계에서 기록 |
| REQ-006 | 신규 몬스터 | PARTIAL | 미검증 | 서리 망령·잿불 거미 2종 및 유적 수호자 보스 1종, 독립 ID/AI/공격/드롭/모델/텍스처; 나머지 후속 |
| REQ-007 | 필드 엘리트 몬스터 | TODO | 미검증 | ROADMAP §7; 해당 단계에서 기록 |
| REQ-008 | 네메시스 시스템 | TODO | 미검증 | ROADMAP §8; 해당 단계에서 기록 |
| REQ-009 | 신규 동물 및 생물 | TODO | 미검증 | ROADMAP §9; 해당 단계에서 기록 |
| REQ-010 | 신규 광물 | PARTIAL | 미검증 | 서리은/잿불석 2광석, 실제 오버월드/네더 생성·드롭·제련·제작 연계 |
| REQ-011 | 채광 진행도 | TODO | 미검증 | ROADMAP §11; 해당 단계에서 기록 |
| REQ-012 | 제작 및 가공 시설 | TODO | 미검증 | ROADMAP §12; 해당 단계에서 기록 |
| REQ-013 | 캐릭터 레벨 | PARTIAL | CI 성공 / 인게임 미검증 | 전투/채광/벌목/농사/낚시 XP, 활동별 설정·상한, 설정 가능한 레벨 곡선/보상 및 데이터 유지; 보스/던전/탐험/퀘스트 등 미구현 |
| REQ-014 | 스탯 시스템 | PARTIAL | CI 성공 / 인게임 미검증 | 6스탯 기본 효과, 서버 투자, v2 저장; 마나/치명타 초기판, 기타 세부 능력 후속 |
| REQ-015 | 직업 시스템 | PARTIAL | CI 성공 / 인게임 미검증 | 3/10 직업 기반, 전용 효과 및 기본 스킬, 직업 선택·저장 |
| REQ-016 | 전직 및 각성 | TODO | 미검증 | ROADMAP §16; 해당 단계에서 기록 |
| REQ-017 | 스킬 트리 | PARTIAL | CI 성공 / 인게임 미검증 | 직업별 기본 액티브/패시브 3+3, 쿨다운 저장; 스킬 트리, 포인트 투자 미구현 |
| REQ-018 | 스킬 룬 | TODO | 미검증 | ROADMAP §18; 해당 단계에서 기록 |
| REQ-019 | 무기 숙련도 | TODO | 미검증 | ROADMAP §19; 해당 단계에서 기록 |
| REQ-020 | 생활 숙련도 | TODO | 미검증 | ROADMAP §20; 해당 단계에서 기록 |
| REQ-021 | 숨겨진 특성 | TODO | 미검증 | ROADMAP §21; 해당 단계에서 기록 |
| REQ-022 | 업적 및 칭호 | PARTIAL | 미검증 | 변경의 모험 advancement 4종 및 전투 경험치 보상; 칭호 후속 |
| REQ-023 | 아이템 등급 | PARTIAL | CI 성공 / 인게임 미검증 | 7등급, 기존 상자/적대 몹 장비 드롭, 등급별 속성 및 NBT; 옵션/강화/가격 등 미구현 |
| REQ-024 | 신규 무기 | PARTIAL | 미검증 | 서리칼날/잿불칼날/수호자의 전투도끼 3무기, 공격 효과/수리/레시피/텍스처, 등급 태그 |
| REQ-025 | 신규 방어구 | PARTIAL | 미검증 | 서리은 방어구 4부위, 제작/수리/착용 텍스처, 풀세트 신속 및 동결 완화 |
| REQ-026 | 랜덤 장비 옵션 | TODO | 미검증 | ROADMAP §26; 해당 단계에서 기록 |
| REQ-027 | 장비 강화 | TODO | 미검증 | ROADMAP §27; 해당 단계에서 기록 |
| REQ-028 | 장비 재련 | TODO | 미검증 | ROADMAP §28; 해당 단계에서 기록 |
| REQ-029 | 장비 분해 | TODO | 미검증 | ROADMAP §29; 해당 단계에서 기록 |
| REQ-030 | 장비 계승 | TODO | 미검증 | ROADMAP §30; 해당 단계에서 기록 |
| REQ-031 | 장비 기억 및 진화 | TODO | 미검증 | ROADMAP §31; 해당 단계에서 기록 |
| REQ-032 | 장신구 시스템 | TODO | 미검증 | ROADMAP §32; 해당 단계에서 기록 |
| REQ-033 | 보석 소켓 | TODO | 미검증 | ROADMAP §33; 해당 단계에서 기록 |
| REQ-034 | 직업 전용 무기 | TODO | 미검증 | ROADMAP §34; 해당 단계에서 기록 |
| REQ-035 | 고대 유물 | TODO | 미검증 | ROADMAP §35; 해당 단계에서 기록 |
| REQ-036 | 전투 개선 | PARTIAL | 미검증 | 공통 직업/치명타 계산, 치명타 파티클, 마나 소비; 콤보/무기 모션 후속 |
| REQ-037 | 회피 시스템 | TODO | 미검증 | ROADMAP §37; 해당 단계에서 기록 |
| REQ-038 | 패링 및 반격 | TODO | 미검증 | ROADMAP §38; 해당 단계에서 기록 |
| REQ-039 | 속성 시스템 | PARTIAL | 미검증 | 얼음 둔화 및 화염 발화 공격 초기판; 전체 속성 체계 후속 |
| REQ-040 | 상태 이상 | PARTIAL | 미검증 | 실제 둔화 상태와 화염 적용, 특수 검 및 몬스터; 신규 상태 이상 후속 |
| REQ-041 | 몬스터 약점 | PARTIAL | 미검증 | 서리 망령 화염 피해 1.5배 약점 초기판 |
| REQ-042 | 훈련용 허수아비 및 전투 통계 | TODO | 미검증 | ROADMAP §42; 해당 단계에서 기록 |
| REQ-043 | 랜덤 던전 | TODO | 미검증 | ROADMAP §43; 해당 단계에서 기록 |
| REQ-044 | 지역별 던전 | TODO | 미검증 | ROADMAP §44; 해당 단계에서 기록 |
| REQ-045 | 던전 변이 | TODO | 미검증 | ROADMAP §45; 해당 단계에서 기록 |
| REQ-046 | 고대 유적 및 신규 구조물 | PARTIAL | 미검증 | 잊혀진 신전 1종, 13×7×11 NBT, jigsaw/structure set/biome 태그, 보물과 제단 |
| REQ-047 | 보물지도 | TODO | 미검증 | ROADMAP §47; 해당 단계에서 기록 |
| REQ-048 | 미믹 시스템 | TODO | 미검증 | ROADMAP §48; 해당 단계에서 기록 |
| REQ-049 | 탐험 도감 | TODO | 미검증 | ROADMAP §49; 해당 단계에서 기록 |
| REQ-050 | 캠핑 시스템 | TODO | 미검증 | ROADMAP §50; 해당 단계에서 기록 |
| REQ-051 | 모험가 길드 | TODO | 미검증 | ROADMAP §51; 해당 단계에서 기록 |
| REQ-052 | 퀘스트 시스템 | PARTIAL | 미검증 | 토벌 퀘스트 3종 실제 처치 카운트, 저장 및 1회 RPG XP 보상 명령; UI/기타 유형 후속 |
| REQ-053 | 현상금 게시판 | TODO | 미검증 | ROADMAP §53; 해당 단계에서 기록 |
| REQ-054 | 지역별 보스 | PARTIAL | 미검증 | 유적 수호자 1종, 인장 소환, HP140, 2단계 광역 충격파, 보스바, 고유 재료/제작 보상 |
| REQ-055 | 세계 진행 단계 | TODO | 미검증 | ROADMAP §55; 해당 단계에서 기록 |
| REQ-056 | 동적 난이도 | TODO | 미검증 | ROADMAP §56; 해당 단계에서 기록 |
| REQ-057 | BOSS 01. 잿불의 군주 이그니스 | TODO | 미검증 | ROADMAP §57; 해당 단계에서 기록 |
| REQ-058 | BOSS 02. 영원의 서리왕 크라이오스 | TODO | 미검증 | ROADMAP §58; 해당 단계에서 기록 |
| REQ-059 | BOSS 03. 심연의 포식자 레비아탄 | TODO | 미검증 | ROADMAP §59; 해당 단계에서 기록 |
| REQ-060 | BOSS 04. 시간을 지배하는 자 크로노스 | TODO | 미검증 | ROADMAP §60; 해당 단계에서 기록 |
| REQ-061 | BOSS 05. 세계의 종말자 아포칼립스 | TODO | 미검증 | ROADMAP §61; 해당 단계에서 기록 |
| REQ-062 | 엔드게임 보스 공통 요구사항 | TODO | 미검증 | ROADMAP §62; 해당 단계에서 기록 |
| REQ-063 | 최종 신화 및 초월 장비 제작 | TODO | 미검증 | ROADMAP §63; 해당 단계에서 기록 |
| REQ-064 | 월드 이벤트 | TODO | 미검증 | ROADMAP §64; 해당 단계에서 기록 |
| REQ-065 | 세계의 비밀 | TODO | 미검증 | ROADMAP §65; 해당 단계에서 기록 |
| REQ-066 | 스마트 인벤토리 | PARTIAL | 미검증 | 종류/ID/등급/수량 정렬, 일반 27칸, 보수적 스택 합치기, 비스택 잠금·고정·빈칸 복구 및 소비 보호 API; 판매/분해 연동 미구현 |
| REQ-067 | 통합 창고 | PARTIAL | 미검증 | 일반/대형 상자 및 통 조회, 이름·ID 검색, 종류/등급 필터, 위치, 입출고 및 수량 검증; 지정 보관함 및 요청형 자동 분류; 타 모드 호환 후속 |
| REQ-068 | 원격 제작 | TODO | 미검증 | ROADMAP §68; 해당 단계에서 기록 |
| REQ-069 | 자동 보충 | PARTIAL | 미검증 | 선택 핫바의 소진된 일반 아이템 보충; 모드/NBT 도구 및 미선택 슬롯 후속 |
| REQ-070 | 광맥 채굴 | PARTIAL | 미검증 | Lv.3, 웅크리고 광석 채굴, Forge ore 태그, 동일 블록 6방향, 최대 64, 실제 destroyBlock; 인챈트 해금 후속 |
| REQ-071 | 스마트 벌목 | PARTIAL | 미검증 | Lv.3, 웅크리고 원목 벌목, 잎 및 설치 기록 검사, 범위 제한, 실제 도구 내구도; 재식재/숙련도 후속 |
| REQ-072 | 자동 도구 선택 | PARTIAL | 미검증 | V 키 조준 블록에 맞는 핫바 도구 선택, 내구도 및 채굴 속도; 완전 자동/인챈트 비교 후속 |
| REQ-073 | 자동 음식 섭취 | PARTIAL | 미검증 | 기본 꺼짐, 허기 기준 설정, 일반 음식 우선순위(영양), 실제 소비; 사용자 음식 목록 후속 |
| REQ-074 | 내구도 보호 | PARTIAL | 미검증 | 주 손 장비 파손 직전 경고/효과음, 채굴/근접 이벤트 취소; 활/갑옷 등 후속 |
| REQ-075 | 사망 묘비 | PARTIAL | 미검증 | 최근 사망 차원/좌표 저장 및 조회; 묘비 아이템 보관/회수는 미구현 |
| REQ-076 | 휴대용 가방 | PARTIAL | 미검증 | 개인 공유 18칸 보관함 실제 메뉴/제작/저장, 중첩/잠금/특수 데이터 제한; 업그레이드 후속 |
| REQ-077 | 스마트 횃불 | PARTIAL | 미검증 | G 키 조준면, 실제 핫바/보조 손 횃불 사용, 밝기·거리·설치 검증; 실기 미검증 |
| REQ-078 | 지도 및 웨이포인트 | PARTIAL | 미검증 | 거점 및 최근 사망 차원/좌표 저장/조회; 지도/일반 웨이포인트 후속 |
| REQ-079 | 귀환석 | PARTIAL | 미검증 | 귀환석 제작, Shift 등록/우클릭 귀환, 동일 차원, 착지/전투/60초 쿨다운 확인 |
| REQ-080 | 장비 프리셋 및 비교 | TODO | 미검증 | ROADMAP §80; 해당 단계에서 기록 |
| REQ-081 | 건축 설계도 | TODO | 미검증 | ROADMAP §81; 해당 단계에서 기록 |
| REQ-082 | 건축 홀로그램 | TODO | 미검증 | ROADMAP §82; 해당 단계에서 기록 |
| REQ-083 | 건축 완드 | TODO | 미검증 | ROADMAP §83; 해당 단계에서 기록 |
| REQ-084 | 건축물 저장 | TODO | 미검증 | ROADMAP §84; 해당 단계에서 기록 |
| REQ-085 | 거점 레벨 | TODO | 미검증 | ROADMAP §85; 해당 단계에서 기록 |
| REQ-086 | NPC 고용 및 성장 | TODO | 미검증 | ROADMAP §86; 해당 단계에서 기록 |
| REQ-087 | 자동 생산 시설 | TODO | 미검증 | ROADMAP §87; 해당 단계에서 기록 |
| REQ-088 | NPC 원정대 | TODO | 미검증 | ROADMAP §88; 해당 단계에서 기록 |
| REQ-089 | 마을 방어전 | TODO | 미검증 | ROADMAP §89; 해당 단계에서 기록 |
| REQ-090 | 거점 연구소 | TODO | 미검증 | ROADMAP §90; 해당 단계에서 기록 |
| REQ-091 | 거점 통합 관리 | TODO | 미검증 | ROADMAP §91; 해당 단계에서 기록 |
| REQ-092 | 농사 확장 | TODO | 미검증 | ROADMAP §92; 해당 단계에서 기록 |
| REQ-093 | 낚시 확장 | TODO | 미검증 | ROADMAP §93; 해당 단계에서 기록 |
| REQ-094 | 요리 시스템 | TODO | 미검증 | ROADMAP §94; 해당 단계에서 기록 |
| REQ-095 | 연금술 | TODO | 미검증 | ROADMAP §95; 해당 단계에서 기록 |
| REQ-096 | 동물 품종 개량 | TODO | 미검증 | ROADMAP §96; 해당 단계에서 기록 |
| REQ-097 | 몬스터 테이밍 | TODO | 미검증 | ROADMAP §97; 해당 단계에서 기록 |
| REQ-098 | 펫 성장 | TODO | 미검증 | ROADMAP §98; 해당 단계에서 기록 |
| REQ-099 | 박물관 및 컬렉션 | TODO | 미검증 | ROADMAP §99; 해당 단계에서 기록 |
| REQ-100 | 이동수단 | TODO | 미검증 | ROADMAP §100; 해당 단계에서 기록 |
| REQ-101 | 전용 화폐 | TODO | 미검증 | ROADMAP §101; 해당 단계에서 기록 |
| REQ-102 | 통합 상점 | TODO | 미검증 | ROADMAP §102; 해당 단계에서 기록 |
| REQ-103 | 개인 판매소 | TODO | 미검증 | ROADMAP §103; 해당 단계에서 기록 |
| REQ-104 | 떠돌이 희귀 상인 | TODO | 미검증 | ROADMAP §104; 해당 단계에서 기록 |
| REQ-105 | 변동 시세 | TODO | 미검증 | ROADMAP §105; 해당 단계에서 기록 |
| REQ-106 | NPC 경매장 | TODO | 미검증 | ROADMAP §106; 해당 단계에서 기록 |
| REQ-107 | 그래픽 품질 목표 | TODO | 미검증 | ROADMAP §107; 해당 단계에서 기록 |
| REQ-108 | 이미지 생성 기능 적극 활용 | TODO | 미검증 | ROADMAP §108; 해당 단계에서 기록 |
| REQ-109 | 3D 모델 및 애니메이션 | TODO | 미검증 | ROADMAP §109; 해당 단계에서 기록 |
| REQ-110 | 외부 리소스 및 오픈소스 활용 | TODO | 미검증 | ROADMAP §110; 해당 단계에서 기록 |
| REQ-111 | UI 디자인 방향 | PARTIAL | 미검증 | 코드 기반 다크 판타지 팔레트·패널·바, 통합 탭 및 등급 슬롯; 고급 텍스처 미구현 |
| REQ-112 | 통합 RPG 메인 메뉴 | PARTIAL | 미검증 | P 키 통합 메뉴, 캐릭터·스탯·직업·스킬·장비 탭 연결; 기타 메뉴 미구현 |
| REQ-113 | 캐릭터 상태창 | PARTIAL | 미검증 | 실제 플레이어 모델/시선/줌, 실제 착용 슬롯 및 툴팁, 성장/스탯/기본 상세 속성; 장신구/유물/세트 등 미구현 |
| REQ-114 | 장비 강화 및 관리창 | TODO | 미검증 | ROADMAP §114; 해당 단계에서 기록 |
| REQ-115 | 스킬 트리 | TODO | 미검증 | ROADMAP §115; 해당 단계에서 기록 |
| REQ-116 | 유물 및 도감 UI | TODO | 미검증 | ROADMAP §116; 해당 단계에서 기록 |
| REQ-117 | 인게임 HUD | PARTIAL | 미검증 | 체력/경험치/마나/레벨·직업/스킬 CD, 위치·크기·불투명도·표시 설정 및 저장; 나머지 HUD 항목 후속 |
| REQ-118 | 아이템 등급별 디자인 | PARTIAL | CI 성공 / 인게임 미검증 | 한/영 등급 컬러 툴팁; 이름/테두리/발광/획득 연출 미구현 |
| REQ-119 | 전체 UI 적용 대상 | TODO | 미검증 | ROADMAP §119; 해당 단계에서 기록 |
| REQ-120 | UI 구현 기술 요구사항 | PARTIAL | 미검증 | GuiGraphics 독립 요소/키 매핑/서버 동기화 초기판 |
| REQ-121 | 사운드 | TODO | 미검증 | ROADMAP §121; 해당 단계에서 기록 |
| REQ-122 | 특수 연출 | TODO | 미검증 | ROADMAP §122; 해당 단계에서 기록 |
| REQ-123 | 게임 밸런스 | TODO | 미검증 | ROADMAP §123; 해당 단계에서 기록 |
| REQ-124 | 통합 설정 | PARTIAL | CI 성공 / 인게임 미검증 | GrowthConfig 활동별 XP 보상/상한, 치명타·마나 재생, 레벨 곡선/보상 설정; 나머지 설정 미구현 |
| REQ-125 | 최적화 | TODO | 미검증 | ROADMAP §125; 해당 단계에서 기록 |
| REQ-126 | 데이터 안정성 | PARTIAL | 미검증 | 플레이어 capability NBT v1; 실제 저장/사망 테스트 필요 |
| REQ-127 | 호환성 | TODO | 미검증 | ROADMAP §127; 해당 단계에서 기록 |
| REQ-128 | 사용량 한도 및 작업 중단 대비 | PARTIAL | 미검증 | ROADMAP §128; 해당 단계에서 기록 |
| REQ-129 | 필수 프로젝트 관리 파일 | PARTIAL | 미검증 | ROADMAP §129; 해당 단계에서 기록 |
| REQ-130 | 작업 재개 규칙 | PARTIAL | 미검증 | ROADMAP §130; 해당 단계에서 기록 |
| REQ-131 | 체크포인트 | PARTIAL | 미검증 | ROADMAP §131; 해당 단계에서 기록 |
| REQ-132 | 기능별 검증 | TODO | 미검증 | ROADMAP §132; 해당 단계에서 기록 |
| REQ-133 | 매 작업 종료 시 보고 | TODO | 미검증 | ROADMAP §133; 해당 단계에서 기록 |
| REQ-134 | 최종 결과물 | TODO | 미검증 | ROADMAP §134; 해당 단계에서 기록 |

## 단계 상태
- PHASE 00: PARTIAL (빌드·실행 확인 필요)
- PHASE 01: PARTIAL (기반 코드 및 성장 설정 CI 성공, 실기 미검증)
- PHASE 02: PARTIAL (통합 메뉴/HUD CI 성공; 실기 미검증)
- PHASE 03: PARTIAL (창고/야생 편의성 묶음 CI 성공, 나머지 후속)
- PHASE 04: PARTIAL (신전 확장 CI/서버 부팅 성공, 탐험 편의·퀘스트 CI 대기)
- PHASE 05: TODO
- PHASE 06: TODO
- PHASE 07: TODO
- PHASE 08: TODO
- PHASE 09: TODO
- PHASE 10: TODO
- PHASE 11: TODO
- PHASE 12: TODO
- PHASE 13: TODO
- PHASE 14: TODO
- PHASE 15: TODO
- PHASE 16: TODO
- PHASE 17: TODO
- PHASE 18: TODO
