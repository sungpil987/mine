# 다음 작업 (PHASE 00 → 01)

- 이번 작업: Forge 1.20.1 기본 프로젝트, 진단 명령, 전체 요구사항 및 관리 문서.
- 수정 파일: 루트 Gradle 설정, src/main, 개발 문서, CI.
- 현재 진행: P00-05 빌드 확인 대기. P00-06 wrapper 미생성.
- 마지막 빌드: 로컬 실행 불가 (Gradle 미설치, Java 21만 확인, Forge Maven DNS 실패). GitHub Actions 결과는 커밋 후 별도 확인.
- 마지막 정상 빌드 커밋: 없음. 현재 초기 기반 커밋은 git log 참조.
- 다음 순서:
  1. GitHub Actions 최신 실행 로그 확인. 실패 시 해당 오류만 수정.
  2. 성공 JAR의 META-INF/mods.toml, pack.mcmeta, MineRpg.class 검사 및 테스트 월드의 /mine 동작 확인. 실제 실행 불가하면 미검증 명시.
  3. 공식 Gradle 8.8 wrapper 생성/검증, PHASE 00 체크포인트 갱신.
  4. PHASE 01 P01-01: 서버 권위 플레이어 capability, schema_version=1, RPG XP/level/points 필드. NBT 직렬화, attach, clone(사망/엔드 귀환), 로그인 동기화 범위 명시, 수치 경계 테스트. 직업·전투·GUI는 다음 작업.
  5. TRACKER/CHANGELOG/TEST_REPORT/NEXT_TASK 갱신 및 작은 커밋.
