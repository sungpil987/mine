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
