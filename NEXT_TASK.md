# 다음 작업 (PHASE 00 검증 / PHASE 01 성장 엔진)

- PHASE 00 첫 빌드: https://github.com/sungpil987/mine/actions/runs/52429831453 (작성 당시 실행 중).
- PHASE 01 성장 데이터·몬스터 XP 초안을 별도 브랜치 phase-01-player-growth에 작성. main 병합 전 기존 빌드 및 PR CI 성공 확인 필요.
- 변경: player/Progression.java, PlayerGrowth.java, GrowthCapability.java, GrowthEvents.java, MineRpg.java, GrowthChecks.java, 언어 JSON, Gradle/CI, 기록 문서.
- 마지막 정상 빌드 커밋: 아직 확인되지 않음. CI 결과가 확인되면 정확한 SHA 기록.
- 다음 순서:
  1. 기존/PR GitHub Actions 결과 및 GrowthChecks 확인. 실패 로그 기반 수정. 이전 빌드가 아직 진행 중이면 중복 변경 금지.
  2. PR CI 성공 후 현재 main HEAD와 PR head 확인, 충돌 없이 병합. main 빌드 확인.
  3. 테스트 월드에서 /mine profile, 적대 몬스터 사냥, 레벨업, /mine grantxp (OP만), 사망·재접속·엔드 귀환 전후 XP/포인트 보존 확인. 직접 실행할 수 없다면 미검증 명시.
  4. 공식 Gradle 8.8 wrapper 설치/검증 및 기록. PHASE 00 체크포인트 갱신.
  5. P01-03 스탯 분배 및 실제 속성 적용, 서버 검증. 이후 설정·생활 XP·반복 작업 밸런스·패킷과 UI 순서로 진행.
