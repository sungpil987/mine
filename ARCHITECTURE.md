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

- 활동 XP: PlayerGrowth schema 3, 기존 v1/v2 호환, ActivityBudget을 원천별로 저장. overworld gameTime 기준 1200틱. PlacedCapability 청크 영속 마킹, setUnsaved(true), 16384 위치 상한 초과 시 해당 청크의 광물/원목 XP 차단. 원본 블록 자체는 변경하지 않음. Forge ORES 및 LOGS 태그 사용, 바닐라 CropBlock/NetherWartBlock 성숙 검사, ItemFishedEvent 사용. Forge 1.20.1 capability 문서 https://docs.minecraftforge.net/en/1.20.1/datastorage/capabilities/ 참고.

- 직업: PlayerGrowth schema 4, v1~v3 유지, Job 안정 ID, 최초 선택 레벨 검증. JobEvents LivingHurtEvent 기반 패시브, JobSkills 서버 시야/거리/대상 검사 및 액티브. overworld gameTime 기반 저장 쿨다운. /mine job 및 /mine skill. GUI/패킷, 직업 변경, 마나 및 스킬 트리 후속.

- 장비: equipment.GearData에 독립 NBT mine_rpg_gear schema 1 및 안정 rarity ID. 이미 표시된/미래/손상 태그 재추첨 방지. GearLoot Forge GLM chests/ 경로, GearEvents LivingDropsEvent 및 ItemAttributeModifierEvent, 아이템 태그 mine_rpg:gear/melee,ranged,armor. 고정 UUID는 속성·슬롯별 분리, 원본 속성 제거 없음. Forge 문서 https://docs.minecraftforge.net/en/1.20.x/resources/server/glm/ 참고.

- 네트워크: SimpleChannel growth protocol 1, 고정 방향/ID, GrowthSnapshot immutable display projection, GrowthRequest 2바이트 action/index, 서버 송신자 검증·4틱 제한, 자체 capability 기반 변이, 클라이언트 캐시만 갱신. 기존 명령 유지. Dist.CLIENT 구독자로 키/GUI/HUD 분리. 저장 스키마 4 유지.

- 전투 자원: CombatMath 순수 공식, PlayerGrowth schema 5 마나 보존 및 v1~v4 초기 최대 마나 부여. JobSkills 검증 후 startJobSkill에서 비용/쿨다운 원자 처리. GrowthEvents PlayerTickEvent에서 활성 플레이어 재생. JobEvents 한 곳에서 직업·RPG 치명타 계산. GrowthSnapshot protocol 2 마나 추가, 동일 버전 클라이언트/서버 필요. 기존 성장 schema 및 태그 유지.

- 성장 설정: GrowthRules 순수 불변 record, PlayerGrowth schema 6에서 총 XP, 명시적 레벨, 현재 레벨 XP/목표, 누적 스탯/스킬 보상 예산 분리. 기존 스키마는 기존 곡선으로 이전하고 새 설정은 미래 성장에만 적용. protocol 3 GrowthSnapshot 명시적 레벨/현재 목표, 클라이언트 로컬 설정 의존 제거. 순차 레벨업 상한 99회, 정수 범위 보호.

- PHASE 02 ProfileScreen: Page enum 5개 탭, MenuLayout 순수 좌표 계산, vanilla InventoryScreen 모델 렌더러, 클라이언트 실제 장착 스택/동기화된 attribute 읽기. 직업 확인/스탯/스킬 동작은 기존 GrowthRequest를 사용, 스키마 6·protocol 3 변경 없음. 비클라이언트 코드에서 GUI 참조하지 않음.

- HUD: 클라이언트 전용 HudOptions 순수 옵션/기하, HudPreferences 로컬 config/mine_rpg-hud.properties 버전 1 및 원자적 교체(지원 시), HudRenderer 실데이터 표시, HudSettingsScreen draft 저장/취소 및 HudPreviewScreen. 미래 설정 버전은 덮어쓰지 않음. 서버 성장 NBT v6/protocol 3 유지.

- 인벤토리: InventoryPlan 순수 bounded planner, SmartInventory 서버 스레드 9..35 슬롯만 처리, 스택 계획 완성 후 반영. vanilla 무태그·직렬화 ForgeCaps 없는 stackable 아이템만 동일 registry ID로 합치기. 나머지 원본 스택 유지. 컨테이너/커서/생존 검사, 10틱 제한, broadcastChanges. GrowthRequest SORT 액션 4 / protocol 4. 기존 NBT v6 유지.

- 잠금: ItemLockData 독립 mine_rpg_lock NBT schema 1, marker 존재 시 보호(미래/손상은 fail closed), ItemLocks 서버의 현재 선택 핫바 인덱스·단일 비스택·컨테이너·10틱 검사. GrowthRequest LOCK/UNLOCK 5/6 및 protocol 5. InventoryPlan.planSlots pinned 제외, LockEvents ItemTossEvent 복구 후 취소 및 ItemTooltipEvent. mayConsume은 후속 RPG 판매/분해/자동 소비의 공유 guard. 기존 성장 스키마 불변.

- 창고 조회: WarehouseScan 서버 메인스레드, integrated owner, 반경 16의 getChunkNow 및 기존 block entity 목록, 바닐라 단일 상자/통만, pending LootTable/Lock 및 장애물 제외. 최대 32보관함/512행, 20틱 제한. WarehouseSnapshot에는 ID/제한된 이름/수량/카테고리/등급/잠금/좌표/슬롯만 전달, 클라이언트 검색/필터/페이지. GrowthRequest 7, S2C ID 2, protocol 6. 조회에서 아이템 변경 및 강제 청크 로드 없음. 실제 실행 검증 필요.

- 창고 이동: protocol 7, TransferRequest C2S ID 3, 서버 발급 600틱 일회용 token과 조회 인덱스만 받음. WarehouseTransfers weak session에 차원/위치/원본 스택 참조·직렬화 NBT 저장, 실제 위치/거리/양쪽 상자 및 스택 재검증, 최대 64개 한 슬롯, 사전 계획·원본 보존·setter rollback. 잠금 guard, vanilla plain만 분할/합치기. 주 손에서 입고, 일반 27칸으로 출고. 대형 상자 물리적 절반별 조회. 이동 후 새 스냅샷 및 인벤토리 동기화. 저장 스키마 6 유지. 실기 검증 전.

- 야생 편의성: UtilityOptions per-player Forge persisted NBT flags, GrowthConfig [utility], HarvestEvents bounded BFS 및 root 후 실제 게임모드 파괴, SurvivalEvents 서버 tick·Forge 이벤트·실제 음식/횃불·선택 슬롯 패킷. WarehouseRoutes per-player category→dimension/pos 저장, 시선 지정 및 기존 move guard. GrowthRequest TOOL/TORCH/ROUTE_SORT 8/9/10, protocol 8. 저장 성장 스키마 6 유지. 실제 이벤트 검증 필요.

- 첫 콘텐츠: FrontierContent DeferredRegister blocks/items/entity/creative tab; AttributeCreation/SpawnPlacementRegister mod bus, client-only FrontierRenderers 및 layer, ElementSword/FrostRevenant 서버 특수 효과. Forge biome modifier 및 vanilla placed/configured features, block/entity loot tables, recipes and tags. 기존 성장/편의성 이벤트에 연동. protocol 8과 성장 NBT schema 6 유지. Forge spawn placement 및 biome modifier API 참고: https://mcstreetguy.github.io/ForgeJavaDocs/1.20.1-latest/net/minecraftforge/event/entity/SpawnPlacementRegisterEvent.html ; https://mcstreetguy.github.io/ForgeJavaDocs/1.20.1-latest/net/minecraftforge/common/world/ForgeBiomeModifiers.AddFeaturesBiomeModifier.html .

- FrontierContent 방어구/신규 엔티티/아이템, GuardianSigil 서버 소환, RuinGuardian ServerBossEvent 및 예고 광역 공격, FrontierEvents 세트 효과. Vanilla jigsaw structure/set/pool/biome tag 및 직접 작성 gzipped NBT. 독립 CI smoke는 disposable flat world 부팅만 검증. protocol 8/schema 6 유지.

- Adventure: BagMenu registered Forge MenuType + client-only BagScreen, server SimpleContainer 18 slots saved on change in player persisted mine_rpg_bag schema1; held bag access token, no nested inventories, ordinary vanilla input only. TravelData point version1/TravelEvents death and combat hooks, return via server teleport after home chunk and landing checks. QuestEvents persistent version1 kill counters/claimed flags, server grant XP; QuestMath pure guard. Growth schema6/protocol8 unchanged. Actual player storage and teleport tests pending.

- EliteEvents natural FinalizeSpawn, persistent mask8bit/최대2, permanent attribute UUID, LivingTick/Hurt/Drops 및 기존 ActivityEvents combat XP cap 연계. FrontierContent 신규 ore/entity/items; RelicBlade server effects, vanilla data packs, 원본 watchtower NBT. QuestSnapshot S2C ID4, GrowthRequest 11/12, protocol9; 6개 ID 기존 순서 유지, persisted quest schema1 유지. P 캐릭터 탭 버튼으로 화면, 서버 claim 검증. 실기 미검증.

- PlayerGrowth schema7: 기존 Job ID 유지 및 KNIGHT/ASSASSIN/PRIEST append, Promotion stable string ID, active/passive ranks bounded by earned skill budget. v6→7 default NONE/0, future schema preserved. GrowthSnapshot promotion/ranks, protocol10, GrowthRequest TRAIN/PROMOTE 13/14. CareerScreen server-authoritative confirm and train, JobSkills bounded nearby targets and JobEvents combat/defense modifiers. 기존 mana/CD 보존.

- UpgradeData schema1 nested mine_rpg_upgrade independent from GearData, bounded rank/failures; UpgradeService logical server validates selected slot/eligibility/lock/inventory material count, rolls and writes/consumes on server thread, GearEvents additive attributes and tooltip. GrowthRequest UPGRADE15, protocol11. UpgradeScreen held item projection. CareerWeapon actual job-gated on-hit/use effects, PlayerGrowth.spendMana no schema change. CryptSentinel and ore registries, natural jigsaw NBT crypt with spawner/chest block entities. Fixed template, not procedural assembly.

- Job/Promotion append only (10/20, stable IDs); schema7 unchanged, CareerScreen 2×5. SummonEvents temporary player-created vanilla golem owner UUID/absolute expiry and target/damage restrictions; no summon drops/XP. RangerBow customArrow marks server-authorized projectile, JobEvents hit bonus. CharmMenu real Forge MenuType/SimpleContainer 7 slots, dedicated kinds, persisted charm schema1 with malformed/future rejection, discovery bitmask server DataSlot, CharmEvents transient stable UUID attributes, pearl/phoenix/star logic. GrowthRequest CHARMS16, protocol12. Real player interactions pending.

- Wallet schema1 persistent player ledger [0,30000], EconomyEvents server kill award cap, quest claim reward. MarketMenu real Forge menu (no escrow), DataSlots gold/level/pending, fixed offers, clickMenuButton validation/rate limit, salvage full NBT snapshot + expiry, selected-slot-only. AffixData schema1 separate tag, category-matched gear attributes and tooltip. GrowthRequest MARKET17/SECONDARY18, protocol13; SecondarySkills owner persistent absolute CD, independent from R, server target checks and spendMana. Existing growth schema7 preserved. Real player interaction pending.

- Crystal Labyrinth jigsaw rigid template pools depth3, 6 authored NBT modules with named horizontal connectors, stage1/2 choose one of two. CrystalAltar logical server single-use block (no item), spawns persistent CrystalColossus and replaces itself on success; boss tracks marked position and two phases, loot and EconomyEvents special kill rewards. Mooncrystal gear and ore registries, set buff, CharmKind appended relic index9, discovery mask1023. Growth schema7/protocol13 unchanged. No actual worldgen test yet.

- Spirit Forest dimension datapack: custom dimension_type and multi_noise 2-biome source, vanilla overworld noise settings, custom placed/configured tree/flower/ore features, biome-local spawn lists and shrine jigsaw. SpiritTravel server eligibility/advancement check, bounded loaded chunk safe landing search, persisted TravelData.Point and overworld fallback, no block changes; SpiritKey and /mine spirit_return. ForestWarden/SpiritAltar and dedicated loot/XP/gold. Growth schema7/protocol13 unchanged.

- SpiritTravel shared allowlisted FOREST/KINGDOM entry and return, independent persisted return/anchor keys, Lv15/25 and advancement gates. Forgotten Kingdom two biome multi_noise dimension, ore/deadwood and two jigsaw structures, single-use RoyalAltar, directional FallenKing attack, royal chronicle manual impossible-advancement first-read reward. Both dimensions verified by new RCON smoke when CI succeeds. No client play verification.

- SpiritTravel allowlisted third ABYSS dimension, independent return/anchor keys, Lv35/fallen_king advancement. Cave landing scans Y36..108 within a single chunk, no block edits, reject roof/unsafe locations. crystal_abyss uses vanilla minecraft:caves noise preset, matching height192/minY-64, two custom biomes and ore features. PrismStaff server LOS/aim/enemy/mana/durability/CD and immediate GrowthNetwork sync. Single-use altar and alternating marked disc/ring boss attacks. Growth schema7/protocol13 unchanged.

- Firelands P12-04: `immortal_firelands` uses vanilla `minecraft:nether` noise settings with custom dimension type (ultrawarm, ceiling, Y0..255) and two multi-noise biomes. Infernal ore is a placed feature targeting `minecraft:base_stone_nether`. `SpiritTravel.FIRELANDS` requires Lv45 plus the Prism Titan advancement; return and retry anchors use independent player persistent keys. Entry landing scans one loaded chunk within Y32..96 and excludes bedrock roof/lava. Fire key is a server-authoritative toggle item.
- Firelands boss/gear P12-05: craft/place `FireAltar` only invokes on the logical server inside FIRELANDS, requires survival/eligible player, avoids duplicate FireLord within 48 blocks, consumes itself only after spawn. `FireLord` is fire-immune, persistent, with synced ServerBossEvent, telegraphed marked fire rings and a safe center on alternating pattern, phase threshold 45%; tagged boss death grants capped wallet reward/XP. `InfernalArmorItem` pieces use a unique armor material and refresh Fire Resistance every 20 ticks only while the complete set is worn in FIRELANDS. The custom blade applies 4s fire on server hits. Client layer and own textures are registered.
- Firelands P12-06: `infernal_sanctum` is a rigid single-pool jigsaw structure restricted to both custom Nether biomes, fixed start height 48, random spread 32/12. Original 15×9×15 NBT room has a clear two-block entrance, central FireAltar and two vanilla chest block entities using `mine_rpg:chests/infernal_sanctum`. Resource checker validates palette/index/positions/loot markers. Actual placement distribution and reachability are unverified.
- Firelands P12-07: `FrontierEvents` applies a 2s fire exposure every 600 player ticks in FIRELANDS to non-creative/non-spectator players without Fire Resistance; the full infernal set refreshes resistance in a separate branch. Server event is authoritative and shows a translated action-bar hint. Periodic effect uses player ticks, not a saved exposure meter.
- Firelands P12-08/09: first arrival is tracked in player persistent data and grants 250 RPG XP plus up to 100 wallet gold once; `firelands_discovery` advancement independently records the destination transition and displays a localized toast. Death/clone persistence and live advancement firing still need in-game verification.
