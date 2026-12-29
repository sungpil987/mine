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
