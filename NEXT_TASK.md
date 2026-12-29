# 다음 작업 (PHASE 01)

- 마지막 정상 main 성장 빌드: d942cae / run 52430681311.
- 공식 Gradle wrapper CI 성공: bf12e514215f805aba599248217fa37eea34d8be / run 52430908188. main fast-forward 반영.
- 이번 작업: P01-03 6개 기본 스탯, 투자 명령, NBT v1→v2, 속성 및 몬스터 XP 보너스, 회귀 테스트. 별도 브랜치 phase-01-stat-allocation에서 CI 확인 필요.
- 다음 순서:
  1. 스탯 브랜치 PR CI 성공 여부, 성장/스탯 회귀 로그 및 JAR 검사. 실패 시 로그에 근거해 수정. 성공 시 최신 main과 브랜치 확인 후 병합.
  2. 테스트 월드에서 /mine profile, /mine stat, /mine stat invest strength 1, /mine grantxp 100 (OP만), 전후 공격력·최대 체력·이동 및 XP 비교, 사망/재접속/차원 이동 후 포인트와 효과 확인. 실게임 실행 불가능하면 미검증 유지.
  3. P01-04: XP 원천별 서버 설정, 채광/벌목/농사/낚시 XP 및 재설치·반복 채굴 방지. 기존 v2 저장 호환.
  4. 직업, 장비 등급, 데이터 패킷과 GUI를 순차 구현. TRACKER 및 PROGRESS 갱신.
