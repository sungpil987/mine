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
    public static final RegistryObject<CreativeModeTab> TAB=TABS.register("frontier",()->CreativeModeTab.builder()
        .title(Component.translatable("itemGroup.mine_rpg.frontier")).icon(()->new ItemStack(FROSTBLADE.get()))
        .displayItems((params,out)->{for(var item:ITEMS.getEntries())out.accept(item.get());}).build());
    private FrontierContent(){}
    public static void register(IEventBus bus){
        BLOCKS.register(bus);ITEMS.register(bus);ENTITIES.register(bus);TABS.register(bus);
        bus.addListener(FrontierContent::attributes);bus.addListener(FrontierContent::placements);
    }
    private static void attributes(EntityAttributeCreationEvent e){e.put(REVENANT.get(),FrostRevenant.attributes().build());}
    private static void placements(SpawnPlacementRegisterEvent e){e.register(REVENANT.get(),SpawnPlacements.Type.ON_GROUND,
        Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,Monster::checkMonsterSpawnRules,SpawnPlacementRegisterEvent.Operation.REPLACE);}
}
