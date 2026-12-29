# 다음 작업 (PHASE 12 / P12-04)

- 현재 브랜치: `phase-12-firelands`, 기준 main `3e8a9df`.
- 구현: `immortal_firelands` 네더 기반 차원과 `ember_wastes`/`molten_reach` 바이옴, 마그마 큐브·블레이즈·잿빛 크롤러 스폰, 불멸 결정 광맥, 파편/열쇠, 한영 리소스. Lv45+프리즘 타이탄 업적 조건, 차원별 귀환 키, `/mine firelands_return`, 지붕을 배제한 제한 1청크 착지 탐색.
- 통과: `python3 scripts/check_frontier_resources.py` 전체 JSON, PNG, NBT, recipe 검사.
- 차단: `./gradlew --no-daemon clean build`는 Gradle 8.8 다운로드 연결 거부로 실행 전 실패. JDK21만 설치되어 있고 프로젝트 기준은 JDK17. Forge 빌드 및 서버/RCON smoke 미검증.
- 다음 정확한 순서: 네트워크/JDK17 준비 후 clean build → 4개 차원 RCON smoke 및 JAR 검증 → 오류 수정 → TRACKER/TEST_REPORT 갱신. 그 다음 P12-05 화염 생물·지역 보스·화염 장비를 별도 수직 슬라이스로 진행.
- 실기 검증도 남음: 화염 지형/안전 착지/귀환/사망 및 데이터 보존, 광맥, 몬스터 스폰과 밸런스. 환경 피해/보호 장비, 화염 보스/던전은 아직 구현하지 않음.
- 앞선 P12-03 수정의 심연은 PR #28로 main에 병합됨 (`823e1d37d5d877871daa0b4ff6c8dae9fe28fee1`); GitHub Forge build 52456683430 및 세 차원 RCON smoke 성공. 실기 플레이 미검증.
