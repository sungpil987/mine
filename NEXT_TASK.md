# 다음 작업 (PHASE 12 / P12-04)

- 현재 브랜치: `phase-12-firelands`, 기준 main `3e8a9df`.
- 구현: `immortal_firelands` 네더 기반 차원과 `ember_wastes`/`molten_reach` 바이옴, 마그마 큐브·블레이즈·잿빛 크롤러 스폰, 불멸 결정 광맥, 파편/열쇠. Lv45+프리즘 타이탄 업적 조건, 차원별 귀환 키, `/mine firelands_return`, 지붕을 배제한 제한 1청크 착지 탐색.
- 구현: FireAltar craft/place/use 서버 검증과 단일 소환, 이그니스 620HP/2페이즈 예고 화염 고리 공격/보스바, 처치 보상/업적, 이그니스의 심장과 적중 발화 화염인도자, 한영 원본 PNG·모델 레이어.
- 통과: `python3 scripts/check_frontier_resources.py` 전체 JSON, PNG, NBT, recipe와 보스 리소스 검사. 기반 차원 커밋 `5cec1d2`의 GitHub Forge build 52459895443 및 4개 차원 RCON smoke 52459895479 성공.
- 미검증: 현재 보스 추가 커밋의 Forge 컴파일/RCON은 새 CI 필요. 이 환경에서 로컬 Gradle 8.8 다운로드가 연결 거부됐고 JDK21만 설치(프로젝트 기준 JDK17).
- 다음 정확한 순서: 보스 변경을 push하고 CI build/RCON 결과 확인 → 오류 수정 → tracker/report 갱신. 이후 P12-06 화산 던전/구조물 및 화염 방어구·환경 피해 기믹을 구현.
- 실기 검증도 남음: 화염 지형/안전 착지/귀환/사망 및 데이터 보존, 광맥/스폰, 제단 소비와 보스 공격 회피/보상, 밸런스. 화염 전용 던전 및 환경 피해/보호 장비는 미구현.
- 앞선 P12-03 수정의 심연은 PR #28로 main에 병합됨 (`823e1d37d5d877871daa0b4ff6c8dae9fe28fee1`); GitHub Forge build 52456683430 및 세 차원 RCON smoke 성공. 실기 플레이 미검증.
