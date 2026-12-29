# 변경 기록

## 0.0.2-alpha 빌드 환경 보완
- 공식 Gradle 8.8 wrapper 추가 및 SHA-256 검사. wrapper CI 결과 확인 필요.
- 최초 빌드와 성장 PR 회귀 테스트 성공, PR #1 main 병합.

## 0.0.2-alpha (PHASE 01 초안)
- 캐릭터 성장 capability, 버전 있는 NBT, 사망 복사, 경계값 및 미래 스키마 보호.
- 적대 몬스터 직접 처치 시 RPG XP, 레벨업 및 스탯/스킬 포인트 지급, 한/영 메시지.
- /mine profile, OP 전용 /mine grantxp, Gradle growthChecks 회귀 테스트.
- 클라이언트 GUI, 스탯 투자, 생활 XP와 설정 미구현. PR CI 및 GrowthChecks 통과; 인게임 미검증.

## 0.0.1-alpha (PHASE 00)
- Forge 1.20.1 프로젝트 기본 설정, mod metadata, 진단 명령 /mine, 한국어/영어 번역.
- 전체 요구사항과 134개 요구사항 ID, 콘텐츠 분류 및 개발 기록 파일.
- 빌드/인게임 테스트는 아직 확인되지 않음. 몬스터·장비·성장·차원 등 실제 RPG 기능 추가 없음.
