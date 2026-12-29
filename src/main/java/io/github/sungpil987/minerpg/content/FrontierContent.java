package io.github.sungpil987.minerpg.content;

import io.github.sungpil987.minerpg.MineRpg;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

public final class FrontierContent {
    private static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(ForgeRegistries.BLOCKS,MineRpg.MOD_ID);
    private static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,MineRpg.MOD_ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES=DeferredRegister.create(ForgeRegistries.ENTITY_TYPES,MineRpg.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> TABS=DeferredRegister.create(Registries.CREATIVE_MODE_TAB,MineRpg.MOD_ID);
    public static final RegistryObject<Block> FROST_ORE=BLOCKS.register("frostsilver_ore",()->new Block(BlockBehaviour.Properties.of().strength(4.5f,6f).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE)));
    public static final RegistryObject<Block> EMBER_ORE=BLOCKS.register("emberstone_ore",()->new Block(BlockBehaviour.Properties.of().strength(3.2f,3f).requiresCorrectToolForDrops().lightLevel(s->5).sound(SoundType.NETHERRACK)));
    public static final RegistryObject<Item> FROST_BLOCK=ITEMS.register("frostsilver_ore",()->new BlockItem(FROST_ORE.get(),new Item.Properties()));
    public static final RegistryObject<Item> EMBER_BLOCK=ITEMS.register("emberstone_ore",()->new BlockItem(EMBER_ORE.get(),new Item.Properties()));
    public static final RegistryObject<Item> FROST_RAW=ITEMS.register("raw_frostsilver",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> EMBER_RAW=ITEMS.register("raw_emberstone",()->new Item(new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> FROST_INGOT=ITEMS.register("frostsilver_ingot",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> EMBER_INGOT=ITEMS.register("emberstone_ingot",()->new Item(new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> RIME_CORE=ITEMS.register("rime_core",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> FROSTBLADE=ITEMS.register("frostblade",()->new ElementSword(Tiers.IRON,4,-2.3f,false));
    public static final RegistryObject<Item> EMBERBLADE=ITEMS.register("emberblade",()->new ElementSword(Tiers.DIAMOND,4,-2.6f,true));
    public static final RegistryObject<Item> FROST_PICK=ITEMS.register("frostsilver_pickaxe",()->new PickaxeItem(Tiers.DIAMOND,1,-2.8f,new Item.Properties()){
        @Override public boolean isValidRepairItem(ItemStack stack,ItemStack ingredient){return ingredient.is(FROST_INGOT.get());}
    });
    public static final RegistryObject<EntityType<FrostRevenant>> REVENANT=ENTITIES.register("frost_revenant",()->EntityType.Builder.of(FrostRevenant::new,MobCategory.MONSTER)
        .sized(.68f,2.05f).clientTrackingRange(8).build("mine_rpg:frost_revenant"));
    public static final RegistryObject<Item> REVENANT_EGG=ITEMS.register("frost_revenant_spawn_egg",()->new ForgeSpawnEggItem(REVENANT,0x253344,0x91e8f7,new Item.Properties()));
    public static final RegistryObject<Item> ASH_FANG=ITEMS.register("ash_fang",()->new Item(new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> GUARDIAN_HEART=ITEMS.register("guardian_heart",()->new Item(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> RUIN_SIGIL=ITEMS.register("ruin_sigil",()->new GuardianSigil());
    public static final RegistryObject<Item> GUARDIAN_AXE=ITEMS.register("guardian_axe",()->new GuardianAxe());
    public static final RegistryObject<Item> FROST_HELMET=ITEMS.register("frostsilver_helmet",()->new ArmorItem(FrontierArmor.FROSTSILVER,ArmorItem.Type.HELMET,new Item.Properties()));
    public static final RegistryObject<Item> FROST_CHEST=ITEMS.register("frostsilver_chestplate",()->new ArmorItem(FrontierArmor.FROSTSILVER,ArmorItem.Type.CHESTPLATE,new Item.Properties()));
    public static final RegistryObject<Item> FROST_LEGS=ITEMS.register("frostsilver_leggings",()->new ArmorItem(FrontierArmor.FROSTSILVER,ArmorItem.Type.LEGGINGS,new Item.Properties()));
    public static final RegistryObject<Item> FROST_BOOTS=ITEMS.register("frostsilver_boots",()->new ArmorItem(FrontierArmor.FROSTSILVER,ArmorItem.Type.BOOTS,new Item.Properties()));
    public static final RegistryObject<EntityType<AshCrawler>> CRAWLER=ENTITIES.register("ash_crawler",()->EntityType.Builder.of(AshCrawler::new,MobCategory.MONSTER)
        .sized(1.45f,.72f).fireImmune().clientTrackingRange(8).build("mine_rpg:ash_crawler"));
    public static final RegistryObject<EntityType<RuinGuardian>> GUARDIAN=ENTITIES.register("ruin_guardian",()->EntityType.Builder.of(RuinGuardian::new,MobCategory.MONSTER)
        .sized(1.35f,2.9f).clientTrackingRange(10).build("mine_rpg:ruin_guardian"));
    public static final RegistryObject<Item> CRAWLER_EGG=ITEMS.register("ash_crawler_spawn_egg",()->new ForgeSpawnEggItem(CRAWLER,0x3a2429,0xffa047,new Item.Properties()));
    public static final RegistryObject<Item> GUARDIAN_EGG=ITEMS.register("ruin_guardian_spawn_egg",()->new ForgeSpawnEggItem(GUARDIAN,0x4c514d,0xd9b76b,new Item.Properties()));
    public static final RegistryObject<Item> BAG=ITEMS.register("adventurer_bag",io.github.sungpil987.minerpg.adventure.BagItem::new);
    public static final RegistryObject<Item> RETURN_STONE=ITEMS.register("return_stone",io.github.sungpil987.minerpg.adventure.ReturnStone::new);
    private static final DeferredRegister<net.minecraft.world.inventory.MenuType<?>> MENUS=DeferredRegister.create(ForgeRegistries.MENU_TYPES,MineRpg.MOD_ID);
    public static final RegistryObject<net.minecraft.world.inventory.MenuType<io.github.sungpil987.minerpg.adventure.BagMenu>> BAG_MENU=MENUS.register("adventurer_bag",
        ()->net.minecraftforge.common.extensions.IForgeMenuType.create(io.github.sungpil987.minerpg.adventure.BagMenu::new));
    public static final RegistryObject<Block> STORM_ORE=BLOCKS.register("stormcrystal_ore",()->new Block(BlockBehaviour.Properties.of().strength(4f,5f).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> SHADOW_ORE=BLOCKS.register("shadowstone_ore",()->new Block(BlockBehaviour.Properties.of().strength(5f,6f).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE)));
    public static final RegistryObject<Item> STORM_BLOCK=ITEMS.register("stormcrystal_ore",()->new BlockItem(STORM_ORE.get(),new Item.Properties()));
    public static final RegistryObject<Item> SHADOW_BLOCK=ITEMS.register("shadowstone_ore",()->new BlockItem(SHADOW_ORE.get(),new Item.Properties()));
    public static final RegistryObject<Item> STORM_RAW=ITEMS.register("raw_stormcrystal",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> SHADOW_RAW=ITEMS.register("raw_shadowstone",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> STORM_CRYSTAL=ITEMS.register("stormcrystal",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> SHADOW_INGOT=ITEMS.register("shadowstone_ingot",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> ELITE_SHARD=ITEMS.register("elite_shard",()->new Item(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> DUNE_SCALE=ITEMS.register("dune_scale",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> WRAITH_ESSENCE=ITEMS.register("wraith_essence",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> STORM_SWORD=ITEMS.register("storm_sword",()->new RelicBlade(false));
    public static final RegistryObject<Item> SHADOW_DAGGER=ITEMS.register("shadow_dagger",()->new RelicBlade(true));
    public static final RegistryObject<EntityType<DuneHunter>> DUNE_HUNTER=ENTITIES.register("dune_hunter",()->EntityType.Builder.of(DuneHunter::new,MobCategory.MONSTER)
        .sized(.7f,1.95f).clientTrackingRange(8).build("mine_rpg:dune_hunter"));
    public static final RegistryObject<EntityType<CaveWraith>> CAVE_WRAITH=ENTITIES.register("cave_wraith",()->EntityType.Builder.of(CaveWraith::new,MobCategory.MONSTER)
        .sized(.6f,1.8f).clientTrackingRange(8).build("mine_rpg:cave_wraith"));
    public static final RegistryObject<Item> DUNE_EGG=ITEMS.register("dune_hunter_spawn_egg",()->new ForgeSpawnEggItem(DUNE_HUNTER,0x9d7540,0x465e42,new Item.Properties()));
    public static final RegistryObject<Item> WRAITH_EGG=ITEMS.register("cave_wraith_spawn_egg",()->new ForgeSpawnEggItem(CAVE_WRAITH,0x28213b,0xa467ce,new Item.Properties()));
    public static final RegistryObject<Item> UPGRADE_STONE=ITEMS.register("upgrade_stone",()->new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> WARRIOR_CLEAVER=ITEMS.register("warrior_cleaver",()->new CareerWeapon(io.github.sungpil987.minerpg.player.Job.WARRIOR,5,-2.7f));
    public static final RegistryObject<Item> KNIGHT_HAMMER=ITEMS.register("knight_hammer",()->new CareerWeapon(io.github.sungpil987.minerpg.player.Job.KNIGHT,5,-3.1f));
    public static final RegistryObject<Item> VENOM_KNIFE=ITEMS.register("venom_knife",()->new CareerWeapon(io.github.sungpil987.minerpg.player.Job.ASSASSIN,2,-1.6f));
    public static final RegistryObject<Item> ARCANE_STAFF=ITEMS.register("arcane_staff",()->new CareerWeapon(io.github.sungpil987.minerpg.player.Job.MAGE,2,-2.7f));
    public static final RegistryObject<Item> HOLY_SCEPTER=ITEMS.register("holy_scepter",()->new CareerWeapon(io.github.sungpil987.minerpg.player.Job.PRIEST,2,-2.6f));
    public static final RegistryObject<Block> CRYPT_ORE=BLOCKS.register("cryptsteel_ore",()->new Block(BlockBehaviour.Properties.of().strength(5f,6f).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE)));
    public static final RegistryObject<Item> CRYPT_BLOCK=ITEMS.register("cryptsteel_ore",()->new BlockItem(CRYPT_ORE.get(),new Item.Properties()));
    public static final RegistryObject<Item> CRYPT_RAW=ITEMS.register("raw_cryptsteel",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> CRYPT_INGOT=ITEMS.register("cryptsteel_ingot",()->new Item(new Item.Properties()));
    public static final RegistryObject<EntityType<CryptSentinel>> SENTINEL=ENTITIES.register("crypt_sentinel",()->EntityType.Builder.of(CryptSentinel::new,MobCategory.MONSTER).sized(.8f,2.2f).clientTrackingRange(8).build("mine_rpg:crypt_sentinel"));
    public static final RegistryObject<Item> SENTINEL_EGG=ITEMS.register("crypt_sentinel_spawn_egg",()->new ForgeSpawnEggItem(SENTINEL,0x37343e,0xc3a256,new Item.Properties()));
    public static final RegistryObject<Item> IRON_RING=ITEMS.register("iron_ring",()->new io.github.sungpil987.minerpg.equipment.CharmItem(io.github.sungpil987.minerpg.equipment.CharmKind.IRON_RING));
    public static final RegistryObject<Item> RIME_NECKLACE=ITEMS.register("rime_necklace",()->new io.github.sungpil987.minerpg.equipment.CharmItem(io.github.sungpil987.minerpg.equipment.CharmKind.RIME_NECKLACE));
    public static final RegistryObject<Item> STORM_BRACELET=ITEMS.register("storm_bracelet",()->new io.github.sungpil987.minerpg.equipment.CharmItem(io.github.sungpil987.minerpg.equipment.CharmKind.STORM_BRACELET));
    public static final RegistryObject<Item> WIND_EARRING=ITEMS.register("wind_earring",()->new io.github.sungpil987.minerpg.equipment.CharmItem(io.github.sungpil987.minerpg.equipment.CharmKind.WIND_EARRING));
    public static final RegistryObject<Item> CRYPT_TALISMAN=ITEMS.register("crypt_talisman",()->new io.github.sungpil987.minerpg.equipment.CharmItem(io.github.sungpil987.minerpg.equipment.CharmKind.CRYPT_TALISMAN));
    public static final RegistryObject<Item> GUARDIAN_BELT=ITEMS.register("guardian_belt",()->new io.github.sungpil987.minerpg.equipment.CharmItem(io.github.sungpil987.minerpg.equipment.CharmKind.GUARDIAN_BELT));
    public static final RegistryObject<Item> PHOENIX_HEART=ITEMS.register("phoenix_heart",()->new io.github.sungpil987.minerpg.equipment.CharmItem(io.github.sungpil987.minerpg.equipment.CharmKind.PHOENIX_HEART));
    public static final RegistryObject<Item> ABYSS_PEARL=ITEMS.register("abyss_pearl",()->new io.github.sungpil987.minerpg.equipment.CharmItem(io.github.sungpil987.minerpg.equipment.CharmKind.ABYSS_PEARL));
    public static final RegistryObject<Item> STAR_FRAGMENT=ITEMS.register("star_fragment",()->new io.github.sungpil987.minerpg.equipment.CharmItem(io.github.sungpil987.minerpg.equipment.CharmKind.STAR_FRAGMENT));
    public static final RegistryObject<net.minecraft.world.inventory.MenuType<io.github.sungpil987.minerpg.equipment.CharmMenu>> CHARM_MENU=MENUS.register("charms",()->net.minecraftforge.common.extensions.IForgeMenuType.create(io.github.sungpil987.minerpg.equipment.CharmMenu::new));
    public static final RegistryObject<Item> WIND_BOW=ITEMS.register("wind_bow",RangerBow::new);
    public static final RegistryObject<net.minecraft.world.inventory.MenuType<io.github.sungpil987.minerpg.economy.MarketMenu>> MARKET_MENU=MENUS.register("market",()->net.minecraftforge.common.extensions.IForgeMenuType.create(io.github.sungpil987.minerpg.economy.MarketMenu::new));
    public static final RegistryObject<Block> CRYSTAL_ORE=BLOCKS.register("mooncrystal_ore",()->new Block(BlockBehaviour.Properties.of().strength(4.5f,6f).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE).lightLevel(s->3)));
    public static final RegistryObject<Item> CRYSTAL_BLOCK=ITEMS.register("mooncrystal_ore",()->new BlockItem(CRYSTAL_ORE.get(),new Item.Properties()));
    public static final RegistryObject<Block> CRYSTAL_ALTAR=BLOCKS.register("crystal_altar",()->new CrystalAltar(BlockBehaviour.Properties.of().strength(-1,3600000).lightLevel(s->7).noLootTable()));
    public static final RegistryObject<Item> CRYSTAL_RAW=ITEMS.register("raw_mooncrystal",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> CRYSTAL_INGOT=ITEMS.register("mooncrystal_ingot",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> CRYSTAL_SHARD=ITEMS.register("stalker_shard",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> COLOSSUS_CORE=ITEMS.register("colossus_core",()->new Item(new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> CRYSTAL_BLADE=ITEMS.register("mooncrystal_blade",CrystalBlade::new);
    public static final RegistryObject<EntityType<CrystalStalker>> STALKER=ENTITIES.register("crystal_stalker",()->EntityType.Builder.of(CrystalStalker::new,MobCategory.MONSTER).sized(.7f,2f).clientTrackingRange(8).build("mine_rpg:crystal_stalker"));
    public static final RegistryObject<EntityType<CrystalColossus>> COLOSSUS=ENTITIES.register("crystal_colossus",()->EntityType.Builder.of(CrystalColossus::new,MobCategory.MONSTER).sized(1.1f,3f).clientTrackingRange(12).build("mine_rpg:crystal_colossus"));
    public static final RegistryObject<Item> STALKER_EGG=ITEMS.register("crystal_stalker_spawn_egg",()->new ForgeSpawnEggItem(STALKER,0x292a4c,0x9e76ef,new Item.Properties()));
    public static final RegistryObject<Item> MOON_HELMET=ITEMS.register("mooncrystal_helmet",()->new ArmorItem(FrontierArmor.MOONCRYSTAL,ArmorItem.Type.HELMET,new Item.Properties()));
    public static final RegistryObject<Item> MOON_CHESTPLATE=ITEMS.register("mooncrystal_chestplate",()->new ArmorItem(FrontierArmor.MOONCRYSTAL,ArmorItem.Type.CHESTPLATE,new Item.Properties()));
    public static final RegistryObject<Item> MOON_LEGGINGS=ITEMS.register("mooncrystal_leggings",()->new ArmorItem(FrontierArmor.MOONCRYSTAL,ArmorItem.Type.LEGGINGS,new Item.Properties()));
    public static final RegistryObject<Item> MOON_BOOTS=ITEMS.register("mooncrystal_boots",()->new ArmorItem(FrontierArmor.MOONCRYSTAL,ArmorItem.Type.BOOTS,new Item.Properties()));
    public static final RegistryObject<Item> CRYSTAL_AEGIS=ITEMS.register("crystal_aegis",()->new io.github.sungpil987.minerpg.equipment.CharmItem(io.github.sungpil987.minerpg.equipment.CharmKind.CRYSTAL_AEGIS));
    public static final RegistryObject<Block> SPIRIT_ORE=BLOCKS.register("spirit_crystal_ore",()->new Block(BlockBehaviour.Properties.of().strength(4.5f,6f).requiresCorrectToolForDrops().sound(SoundType.STONE).lightLevel(s->5)));
    public static final RegistryObject<Block> SPIRIT_BLOOM=BLOCKS.register("spirit_bloom",()->new FlowerBlock(net.minecraft.world.effect.MobEffects.REGENERATION,5,BlockBehaviour.Properties.of().noCollission().instabreak().sound(SoundType.GRASS).lightLevel(s->9)));
    public static final RegistryObject<Block> SPIRIT_ALTAR=BLOCKS.register("spirit_altar",()->new SpiritAltar(BlockBehaviour.Properties.of().strength(-1,3600000).lightLevel(s->8).noLootTable()));
    public static final RegistryObject<Item> SPIRIT_ORE_ITEM=ITEMS.register("spirit_crystal_ore",()->new BlockItem(SPIRIT_ORE.get(),new Item.Properties()));
    public static final RegistryObject<Item> SPIRIT_BLOOM_ITEM=ITEMS.register("spirit_bloom",()->new BlockItem(SPIRIT_BLOOM.get(),new Item.Properties()));
    public static final RegistryObject<Item> SPIRIT_CRYSTAL=ITEMS.register("spirit_crystal",()->new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> SPIRIT_KEY=ITEMS.register("spirit_key",SpiritKey::new);
    public static final RegistryObject<Item> SPIRIT_ESSENCE=ITEMS.register("spirit_essence",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> WARDEN_HEART=ITEMS.register("warden_heart",()->new Item(new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> SPIRIT_BLADE=ITEMS.register("spirit_blade",SpiritBlade::new);
    public static final RegistryObject<Item> SPIRIT_TEA=ITEMS.register("spirit_tea",()->new Item(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(3).saturationMod(.5f).alwaysEat().effect(()->new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION,100,0),1f).build())));
    public static final RegistryObject<EntityType<ThornSpirit>> THORN_SPIRIT=ENTITIES.register("thorn_spirit",()->EntityType.Builder.of(ThornSpirit::new,MobCategory.MONSTER).sized(.7f,2.1f).clientTrackingRange(8).build("mine_rpg:thorn_spirit"));
    public static final RegistryObject<EntityType<SpiritHare>> SPIRIT_HARE=ENTITIES.register("spirit_hare",()->EntityType.Builder.of(SpiritHare::new,MobCategory.CREATURE).sized(.55f,.55f).clientTrackingRange(8).build("mine_rpg:spirit_hare"));
    public static final RegistryObject<EntityType<ForestWarden>> WARDEN=ENTITIES.register("forest_warden",()->EntityType.Builder.of(ForestWarden::new,MobCategory.MONSTER).sized(1.2f,3f).clientTrackingRange(12).build("mine_rpg:forest_warden"));
    public static final RegistryObject<Item> THORN_EGG=ITEMS.register("thorn_spirit_spawn_egg",()->new ForgeSpawnEggItem(THORN_SPIRIT,0x253f29,0x9fe8ad,new Item.Properties()));
    public static final RegistryObject<Item> HARE_EGG=ITEMS.register("spirit_hare_spawn_egg",()->new ForgeSpawnEggItem(SPIRIT_HARE,0x9fdec4,0x266c55,new Item.Properties()));
    public static final RegistryObject<Block> ANCIENT_ORE=BLOCKS.register("ancient_metal_ore",()->new Block(BlockBehaviour.Properties.of().strength(5,7).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> ROYAL_ALTAR=BLOCKS.register("royal_altar",()->new RoyalAltar(BlockBehaviour.Properties.of().strength(-1,3600000).lightLevel(s->6).noLootTable()));
    public static final RegistryObject<Item> ANCIENT_ORE_ITEM=ITEMS.register("ancient_metal_ore",()->new BlockItem(ANCIENT_ORE.get(),new Item.Properties()));
    public static final RegistryObject<Item> RAW_ANCIENT=ITEMS.register("raw_ancient_metal",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> ANCIENT_INGOT=ITEMS.register("ancient_ingot",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> ROYAL_SEAL=ITEMS.register("royal_seal",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> KING_CROWN=ITEMS.register("king_crown",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> KINGDOM_KEY=ITEMS.register("kingdom_key",KingdomKey::new);
    public static final RegistryObject<Item> CURSED_BLADE=ITEMS.register("cursed_blade",CursedBlade::new);
    public static final RegistryObject<Item> ROYAL_CHRONICLE=ITEMS.register("royal_chronicle",RoyalChronicle::new);
    public static final RegistryObject<EntityType<FallenKnight>> FALLEN_KNIGHT=ENTITIES.register("fallen_knight",()->EntityType.Builder.of(FallenKnight::new,MobCategory.MONSTER).sized(.8f,2.2f).clientTrackingRange(12).build("mine_rpg:fallen_knight"));
    public static final RegistryObject<EntityType<RoyalSentinel>> ROYAL_SENTINEL=ENTITIES.register("royal_sentinel",()->EntityType.Builder.of(RoyalSentinel::new,MobCategory.MONSTER).sized(.9f,2.4f).clientTrackingRange(12).build("mine_rpg:royal_sentinel"));
    public static final RegistryObject<EntityType<FallenKing>> KING=ENTITIES.register("fallen_king",()->EntityType.Builder.of(FallenKing::new,MobCategory.MONSTER).sized(1.25f,3f).clientTrackingRange(12).build("mine_rpg:fallen_king"));
    public static final RegistryObject<Item> KNIGHT_EGG=ITEMS.register("fallen_knight_spawn_egg",()->new ForgeSpawnEggItem(FALLEN_KNIGHT,0x3d4148,0xb88b47,new Item.Properties()));
    public static final RegistryObject<Item> ROYAL_EGG=ITEMS.register("royal_sentinel_spawn_egg",()->new ForgeSpawnEggItem(ROYAL_SENTINEL,0x333d49,0x8ba1ae,new Item.Properties()));
    public static final RegistryObject<Block> MANA_ORE=BLOCKS.register("mana_crystal_ore",()->new Block(BlockBehaviour.Properties.of().strength(5,7).requiresCorrectToolForDrops().sound(SoundType.AMETHYST).lightLevel(s->6)));
    public static final RegistryObject<Block> PRISM_BLOCK=BLOCKS.register("luminous_prism",()->new Block(BlockBehaviour.Properties.of().strength(3,5).sound(SoundType.AMETHYST).lightLevel(s->12)));
    public static final RegistryObject<Block> PRISM_ALTAR=BLOCKS.register("prism_altar",()->new PrismAltar(BlockBehaviour.Properties.of().strength(-1,3600000).lightLevel(s->8).noLootTable()));
    public static final RegistryObject<Item> MANA_ORE_ITEM=ITEMS.register("mana_crystal_ore",()->new BlockItem(MANA_ORE.get(),new Item.Properties()));
    public static final RegistryObject<Item> PRISM_BLOCK_ITEM=ITEMS.register("luminous_prism",()->new BlockItem(PRISM_BLOCK.get(),new Item.Properties()));
    public static final RegistryObject<Item> MANA_CRYSTAL=ITEMS.register("mana_crystal",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> PRISM_GEM=ITEMS.register("prism_gem",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> TITAN_CORE=ITEMS.register("titan_core",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> ABYSS_KEY=ITEMS.register("abyss_key",AbyssKey::new);
    public static final RegistryObject<Item> PRISM_STAFF=ITEMS.register("prism_staff",PrismStaff::new);
    public static final RegistryObject<Block> INFERNAL_ORE=BLOCKS.register("infernal_crystal_ore",()->new Block(BlockBehaviour.Properties.of().strength(6,8).requiresCorrectToolForDrops().sound(SoundType.NETHERRACK).lightLevel(s->5)));
    public static final RegistryObject<Item> INFERNAL_ORE_ITEM=ITEMS.register("infernal_crystal_ore",()->new BlockItem(INFERNAL_ORE.get(),new Item.Properties()));
    public static final RegistryObject<Item> INFERNAL_SHARD=ITEMS.register("infernal_shard",()->new Item(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> INFERNAL_INGOT=ITEMS.register("infernal_ingot",()->new Item(new Item.Properties().rarity(Rarity.RARE).fireResistant()));
    public static final RegistryObject<Item> FIRELANDS_KEY=ITEMS.register("firelands_key",FirelandsKey::new);
    public static final RegistryObject<Block> FIRE_ALTAR=BLOCKS.register("fire_altar",()->new FireAltar(BlockBehaviour.Properties.of().strength(6,1200).requiresCorrectToolForDrops().sound(SoundType.NETHER_BRICKS).lightLevel(s->8)));
    public static final RegistryObject<Item> FIRE_ALTAR_ITEM=ITEMS.register("fire_altar",()->new BlockItem(FIRE_ALTAR.get(),new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> FIREBRAND_CORE=ITEMS.register("firebrand_core",()->new Item(new Item.Properties().rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> FIREBRAND_BLADE=ITEMS.register("firebrand_blade",FirebrandBlade::new);
    public static final RegistryObject<Item> INFERNAL_HELMET=ITEMS.register("infernal_helmet",()->new InfernalArmorItem(ArmorItem.Type.HELMET));
    public static final RegistryObject<Item> INFERNAL_CHEST=ITEMS.register("infernal_chestplate",()->new InfernalArmorItem(ArmorItem.Type.CHESTPLATE));
    public static final RegistryObject<Item> INFERNAL_LEGS=ITEMS.register("infernal_leggings",()->new InfernalArmorItem(ArmorItem.Type.LEGGINGS));
    public static final RegistryObject<Item> INFERNAL_BOOTS=ITEMS.register("infernal_boots",()->new InfernalArmorItem(ArmorItem.Type.BOOTS));
    public static final RegistryObject<EntityType<FireLord>> FIRE_LORD=ENTITIES.register("fire_lord",()->EntityType.Builder.of(FireLord::new,MobCategory.MONSTER).sized(1.35f,3.1f).fireImmune().clientTrackingRange(12).build("mine_rpg:fire_lord"));
    public static final RegistryObject<EntityType<AbyssGolem>> ABYSS_GOLEM=ENTITIES.register("abyss_golem",()->EntityType.Builder.of(AbyssGolem::new,MobCategory.MONSTER).sized(1.0f,2.5f).clientTrackingRange(12).build("mine_rpg:abyss_golem"));
    public static final RegistryObject<EntityType<PrismWraith>> PRISM_WRAITH=ENTITIES.register("prism_wraith",()->EntityType.Builder.of(PrismWraith::new,MobCategory.MONSTER).sized(.7f,1.9f).clientTrackingRange(12).build("mine_rpg:prism_wraith"));
    public static final RegistryObject<EntityType<PrismTitan>> PRISM_TITAN=ENTITIES.register("prism_titan",()->EntityType.Builder.of(PrismTitan::new,MobCategory.MONSTER).sized(1.4f,3.2f).clientTrackingRange(12).build("mine_rpg:prism_titan"));
    public static final RegistryObject<Item> GOLEM_EGG=ITEMS.register("abyss_golem_spawn_egg",()->new ForgeSpawnEggItem(ABYSS_GOLEM,0x423f66,0xa6ebff,new Item.Properties()));
    public static final RegistryObject<Item> PRISM_EGG=ITEMS.register("prism_wraith_spawn_egg",()->new ForgeSpawnEggItem(PRISM_WRAITH,0x60417d,0x89f7e2,new Item.Properties()));
    public static final RegistryObject<CreativeModeTab> TAB=TABS.register("frontier",()->CreativeModeTab.builder()
        .title(Component.translatable("itemGroup.mine_rpg.frontier")).icon(()->new ItemStack(FROSTBLADE.get()))
        .displayItems((params,out)->{for(var item:ITEMS.getEntries())out.accept(item.get());}).build());
    private FrontierContent(){}
    public static void register(IEventBus bus){
        BLOCKS.register(bus);ITEMS.register(bus);ENTITIES.register(bus);TABS.register(bus);MENUS.register(bus);
        bus.addListener(FrontierContent::attributes);bus.addListener(FrontierContent::placements);
    }
    private static void attributes(EntityAttributeCreationEvent e){e.put(REVENANT.get(),FrostRevenant.attributes().build());e.put(CRAWLER.get(),AshCrawler.attributes().build());e.put(GUARDIAN.get(),RuinGuardian.attributes().build());e.put(DUNE_HUNTER.get(),DuneHunter.attributes().build());e.put(CAVE_WRAITH.get(),CaveWraith.attributes().build());e.put(SENTINEL.get(),CryptSentinel.attributes().build());e.put(STALKER.get(),CrystalStalker.attributes().build());e.put(COLOSSUS.get(),CrystalColossus.attributes().build());e.put(THORN_SPIRIT.get(),ThornSpirit.attributes().build());e.put(SPIRIT_HARE.get(),net.minecraft.world.entity.animal.Rabbit.createAttributes().build());e.put(WARDEN.get(),ForestWarden.attributes().build());e.put(FALLEN_KNIGHT.get(),FallenKnight.attributes().build());e.put(ROYAL_SENTINEL.get(),RoyalSentinel.attributes().build());e.put(KING.get(),FallenKing.attributes().build());e.put(ABYSS_GOLEM.get(),AbyssGolem.attributes().build());e.put(PRISM_WRAITH.get(),PrismWraith.attributes().build());e.put(PRISM_TITAN.get(),PrismTitan.attributes().build());e.put(FIRE_LORD.get(),FireLord.attributes().build());}
    private static void placements(SpawnPlacementRegisterEvent e){e.register(REVENANT.get(),SpawnPlacements.Type.ON_GROUND,
        Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,Monster::checkMonsterSpawnRules,SpawnPlacementRegisterEvent.Operation.REPLACE);
        e.register(CRAWLER.get(),SpawnPlacements.Type.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,Monster::checkMonsterSpawnRules,SpawnPlacementRegisterEvent.Operation.REPLACE);
        e.register(DUNE_HUNTER.get(),SpawnPlacements.Type.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,Monster::checkMonsterSpawnRules,SpawnPlacementRegisterEvent.Operation.REPLACE);
        e.register(FALLEN_KNIGHT.get(),SpawnPlacements.Type.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,Monster::checkMonsterSpawnRules,SpawnPlacementRegisterEvent.Operation.REPLACE);
        e.register(ROYAL_SENTINEL.get(),SpawnPlacements.Type.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,Monster::checkMonsterSpawnRules,SpawnPlacementRegisterEvent.Operation.REPLACE);
        e.register(ABYSS_GOLEM.get(),SpawnPlacements.Type.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,Monster::checkMonsterSpawnRules,SpawnPlacementRegisterEvent.Operation.REPLACE);
        e.register(PRISM_WRAITH.get(),SpawnPlacements.Type.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,Monster::checkMonsterSpawnRules,SpawnPlacementRegisterEvent.Operation.REPLACE);
        e.register(THORN_SPIRIT.get(),SpawnPlacements.Type.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,Monster::checkMonsterSpawnRules,SpawnPlacementRegisterEvent.Operation.REPLACE);
        e.register(SPIRIT_HARE.get(),SpawnPlacements.Type.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(type,level,reason,pos,random)->net.minecraft.world.entity.animal.Rabbit.checkRabbitSpawnRules(EntityType.RABBIT,level,reason,pos,random),SpawnPlacementRegisterEvent.Operation.REPLACE);
        e.register(CAVE_WRAITH.get(),SpawnPlacements.Type.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,Monster::checkMonsterSpawnRules,SpawnPlacementRegisterEvent.Operation.REPLACE);}
}
