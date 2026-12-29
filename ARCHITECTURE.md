# 기술 설계

- Minecraft 1.20.1, Forge 47.4.32, official mappings 1.20.1, Java 17, Gradle 8.8, ForgeGradle 6.0.36.
- mod ID: mine_rpg; package: io.github.sungpil987.minerpg. 모드 이름 Mine RPG는 가칭.
- PHASE 01 초안: 진입점, 명령, 서버 플레이어 성장 capability, 적대 몬스터 처치 XP 이벤트, 언어 리소스. 외부 필수 의존성 없음.
- 계획 패키지: player(성장/NBT), combat(전투), equipment(옵션/강화), content(DeferredRegister), world(데이터팩/구조물), guild, economy, settlement, network, client(화면/HUD), config.
- 저장: 플레이어 capability/NBT 및 월드 SavedData, 스키마 버전 1의 플레이어 성장 NBT 구현 초안. 월드 SavedData, 아이템 고유 NBT, 추가 마이그레이션 미구현.
- 계산: 서버에서 피해·성장·보상 결정, 클라이언트는 동기화된 상태 표시. 월드 생성은 레지스트리·데이터팩·Forge biome modifiers, 기존 청크 강제 변경 금지.
- UI: Screen/GuiGraphics, 키 매핑, 공통 패널·9-slice. 클라이언트 전용 분리.
- 외부 모드: MineColonies 연동 및 GeckoLib/Curios 등은 필요 단계에서 버전·라이선스·호환성 검증 후 선택. 현재 미연동.
- 빌드: JDK17 + 공식 Gradle 8.8 wrapper에서 ./gradlew clean build; ./gradlew runClient; ./gradlew runServer. Windows는 gradlew.bat 사용. CI에서 wrapper SHA-256 및 JAR 구조 검사.
- 참고: https://docs.minecraftforge.net/en/1.20.1/gettingstarted/ ; https://docs.minecraftforge.net/en/fg-6.x/ ; https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html

- 스탯: PlayerGrowth schema 2, v1 포인트 유지, 투자 예산/상한 검증. StatAttributes는 고정 UUID와 transient modifiers로 로그인/부활/차원 이동/투자 시 재적용. 서버 명령으로 접근, 클라이언트 전용 GUI는 추후.
