# 다음 작업 (PHASE 00 마무리 / PHASE 01 성장 엔진)

- 최초 CI 성공: 1427afb2bdba9227b528e726a90376e693e9ca2e, https://github.com/sungpil987/mine/actions/runs/52429831453
- 성장 엔진 PR CI 성공 및 GrowthChecks 통과: 9a67b894120cdb737f7ad5fca99afc281ec6746d, https://github.com/sungpil987/mine/actions/runs/52430535878
- PR #1 main 병합 완료: d942caeebdd29e828898f63734f228ddcf97b9a3. main CI 상태: completed/success (작성 시점).
- 이번 작업: 공식 Gradle 8.8 wrapper 스크립트/JAR, 배포 ZIP 체크섬, CI wrapper 검증. 별도 PR에서 검사 후 병합.
- 다음 순서:
  1. main 성장 엔진 빌드와 wrapper PR CI 결과 확인; 실패 시 로그 기반 수정, 정상 확인 후 wrapper PR 병합.
  2. 테스트 월드에서 /mine profile, 몬스터 사냥, 레벨업, /mine grantxp (OP만), 사망·재접속·엔드 귀환 전후 XP/포인트 보존 확인. 실제 게임 실행 환경이 없으면 미검증으로 유지.
  3. P01-03 스탯 분배 및 실제 속성 적용. 저장 스키마 1→2 마이그레이션, 포인트 불변식, 서버 검증, 속성 중복 제거, 회귀 테스트.
  4. 설정·생활 XP·반복 작업 밸런스·패킷과 UI 순서로 진행.
