package io.github.sungpil987.minerpg.client;
import io.github.sungpil987.minerpg.MineRpg;
import io.github.sungpil987.minerpg.content.*;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=MineRpg.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class FrontierRenderers {
    private static final ModelLayerLocation LAYER=new ModelLayerLocation(new ResourceLocation(MineRpg.MOD_ID,"frost_revenant"),"main");
    private static final ResourceLocation TEXTURE=new ResourceLocation(MineRpg.MOD_ID,"textures/entity/frost_revenant.png");
    private static final ModelLayerLocation GUARDIAN_LAYER=new ModelLayerLocation(new ResourceLocation(MineRpg.MOD_ID,"ruin_guardian"),"main");
    private static final ResourceLocation GUARDIAN_TEXTURE=new ResourceLocation(MineRpg.MOD_ID,"textures/entity/ruin_guardian.png");
    private static final ModelLayerLocation DUNE_LAYER=new ModelLayerLocation(new ResourceLocation(MineRpg.MOD_ID,"dune_hunter"),"main");
    private static final ModelLayerLocation WRAITH_LAYER=new ModelLayerLocation(new ResourceLocation(MineRpg.MOD_ID,"cave_wraith"),"main");
    private static final ModelLayerLocation SENTINEL_LAYER=new ModelLayerLocation(new ResourceLocation(MineRpg.MOD_ID,"crypt_sentinel"),"main");
    private static final ModelLayerLocation STALKER_LAYER=new ModelLayerLocation(new ResourceLocation(MineRpg.MOD_ID,"crystal_stalker"),"main");
    private static final ModelLayerLocation COLOSSUS_LAYER=new ModelLayerLocation(new ResourceLocation(MineRpg.MOD_ID,"crystal_colossus"),"main");
    private static final ModelLayerLocation THORN_LAYER=new ModelLayerLocation(new ResourceLocation(MineRpg.MOD_ID,"thorn_spirit"),"main");
    private static final ModelLayerLocation WARDEN_LAYER=new ModelLayerLocation(new ResourceLocation(MineRpg.MOD_ID,"forest_warden"),"main");
    private static final ModelLayerLocation FALLEN_KNIGHT_LAYER=new ModelLayerLocation(new ResourceLocation(MineRpg.MOD_ID,"fallen_knight"),"main");
    private static final ModelLayerLocation ROYAL_SENTINEL_LAYER=new ModelLayerLocation(new ResourceLocation(MineRpg.MOD_ID,"royal_sentinel"),"main");
    private static final ModelLayerLocation KING_LAYER=new ModelLayerLocation(new ResourceLocation(MineRpg.MOD_ID,"fallen_king"),"main");
    private static final ModelLayerLocation ABYSS_GOLEM_LAYER=new ModelLayerLocation(new ResourceLocation(MineRpg.MOD_ID,"abyss_golem"),"main");
    private static final ModelLayerLocation PRISM_WRAITH_LAYER=new ModelLayerLocation(new ResourceLocation(MineRpg.MOD_ID,"prism_wraith"),"main");
    private static final ModelLayerLocation PRISM_TITAN_LAYER=new ModelLayerLocation(new ResourceLocation(MineRpg.MOD_ID,"prism_titan"),"main");
    private static final ModelLayerLocation FIRE_LORD_LAYER=new ModelLayerLocation(new ResourceLocation(MineRpg.MOD_ID,"fire_lord"),"main");
    @SubscribeEvent public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e){
        e.registerLayerDefinition(FALLEN_KNIGHT_LAYER,()->{var mesh=HumanoidModel.createMesh(new CubeDeformation(0.25f),0);mesh.getRoot().getChild("left_arm").addOrReplaceChild("shield",CubeListBuilder.create().texOffs(0,48).addBox(3,0,-5,2,11,10),PartPose.ZERO);return LayerDefinition.create(mesh,64,64);});
        e.registerLayerDefinition(ROYAL_SENTINEL_LAYER,()->{var mesh=HumanoidModel.createMesh(new CubeDeformation(0.5f),0);mesh.getRoot().getChild("body").addOrReplaceChild("plating",CubeListBuilder.create().texOffs(0,48).addBox(-4,0,-4,8,10,2),PartPose.ZERO);return LayerDefinition.create(mesh,64,64);});
        e.registerLayerDefinition(KING_LAYER,()->{var mesh=HumanoidModel.createMesh(new CubeDeformation(0.6f),0);mesh.getRoot().getChild("head").addOrReplaceChild("crown",CubeListBuilder.create().texOffs(0,48).addBox(-5,-11,-5,10,3,10),PartPose.ZERO);return LayerDefinition.create(mesh,64,64);});
        e.registerLayerDefinition(ABYSS_GOLEM_LAYER,()->{var mesh=HumanoidModel.createMesh(new CubeDeformation(0.5f),0);mesh.getRoot().getChild("body").addOrReplaceChild("prism",CubeListBuilder.create().texOffs(0,48).addBox(-3,0,-6,6,10,4),PartPose.ZERO);return LayerDefinition.create(mesh,64,64);});
        e.registerLayerDefinition(PRISM_WRAITH_LAYER,()->{var mesh=HumanoidModel.createMesh(new CubeDeformation(0f),0);mesh.getRoot().getChild("head").addOrReplaceChild("crest",CubeListBuilder.create().texOffs(0,48).addBox(-2,-15,-1,4,7,2),PartPose.ZERO);return LayerDefinition.create(mesh,64,64);});
        e.registerLayerDefinition(PRISM_TITAN_LAYER,()->{var mesh=HumanoidModel.createMesh(new CubeDeformation(0.75f),0);mesh.getRoot().getChild("body").addOrReplaceChild("core",CubeListBuilder.create().texOffs(0,48).addBox(-3,1,-6,6,8,4),PartPose.ZERO);mesh.getRoot().getChild("head").addOrReplaceChild("crown",CubeListBuilder.create().texOffs(24,48).addBox(-5,-14,-2,3,6,3).texOffs(40,48).addBox(2,-14,-2,3,6,3),PartPose.ZERO);return LayerDefinition.create(mesh,64,64);});
        e.registerLayerDefinition(FIRE_LORD_LAYER,()->{var mesh=HumanoidModel.createMesh(new CubeDeformation(0.75f),0);mesh.getRoot().getChild("body").addOrReplaceChild("ember_core",CubeListBuilder.create().texOffs(0,48).addBox(-4,0,-6,8,10,4),PartPose.ZERO);mesh.getRoot().getChild("head").addOrReplaceChild("horns",CubeListBuilder.create().texOffs(24,48).addBox(-5,-13,-2,3,6,3).texOffs(40,48).addBox(2,-13,-2,3,6,3),PartPose.ZERO);return LayerDefinition.create(mesh,64,64);});
        e.registerLayerDefinition(THORN_LAYER,()->{
            var mesh=HumanoidModel.createMesh(CubeDeformation.NONE,0);
            mesh.getRoot().getChild("head").addOrReplaceChild("branches",CubeListBuilder.create().texOffs(0,48).addBox(-6,-12,0,2,7,2).texOffs(12,48).addBox(4,-12,0,2,7,2),PartPose.ZERO);
            return LayerDefinition.create(mesh,64,64);
        });
        e.registerLayerDefinition(WARDEN_LAYER,()->{
            var mesh=HumanoidModel.createMesh(new CubeDeformation(.7f),0);var root=mesh.getRoot();
            root.getChild("body").addOrReplaceChild("heart",CubeListBuilder.create().texOffs(0,48).addBox(-3,1,-5,6,8,3),PartPose.ZERO);
            root.getChild("head").addOrReplaceChild("antlers",CubeListBuilder.create().texOffs(24,48).addBox(-7,-14,0,3,8,3).texOffs(40,48).addBox(4,-14,0,3,8,3),PartPose.ZERO);
            return LayerDefinition.create(mesh,64,64);
        });
        e.registerLayerDefinition(STALKER_LAYER,()->{
            var mesh=HumanoidModel.createMesh(CubeDeformation.NONE,0);
            mesh.getRoot().getChild("head").addOrReplaceChild("shard",CubeListBuilder.create().texOffs(0,48).addBox(-2,-13,-1,4,5,3),PartPose.ZERO);
            return LayerDefinition.create(mesh,64,64);
        });
        e.registerLayerDefinition(COLOSSUS_LAYER,()->{
            var mesh=HumanoidModel.createMesh(new CubeDeformation(.6f),0);var root=mesh.getRoot();
            root.getChild("body").addOrReplaceChild("crystal",CubeListBuilder.create().texOffs(0,48).addBox(-3,1,-5,6,8,3),PartPose.ZERO);
            root.getChild("head").addOrReplaceChild("horns",CubeListBuilder.create().texOffs(24,48).addBox(-5,-14,0,3,6,3).texOffs(40,48).addBox(2,-14,0,3,6,3),PartPose.ZERO);
            return LayerDefinition.create(mesh,64,64);
        });
        e.registerLayerDefinition(SENTINEL_LAYER,()->{
            var mesh=HumanoidModel.createMesh(new CubeDeformation(.25f),0);
            var root=mesh.getRoot();
            root.getChild("left_arm").addOrReplaceChild("guard",CubeListBuilder.create().texOffs(0,48).addBox(1,0,-4,2,10,8),PartPose.ZERO);
            root.getChild("head").addOrReplaceChild("helmet",CubeListBuilder.create().texOffs(32,48).addBox(-4,-10,-4,8,2,8),PartPose.ZERO);
            return LayerDefinition.create(mesh,64,64);
        });
        e.registerLayerDefinition(DUNE_LAYER,()->{
            var mesh=HumanoidModel.createMesh(CubeDeformation.NONE,0);
            mesh.getRoot().getChild("head").addOrReplaceChild("hood",CubeListBuilder.create().texOffs(0,32).addBox(-4.5f,-8.5f,-4.5f,9,4,9),PartPose.ZERO);
            return LayerDefinition.create(mesh,64,64);
        });
        e.registerLayerDefinition(WRAITH_LAYER,()->{
            var mesh=HumanoidModel.createMesh(new CubeDeformation(-.4f),0);
            mesh.getRoot().getChild("body").addOrReplaceChild("mantle",CubeListBuilder.create().texOffs(0,48).addBox(-5,0,2,10,12,1),PartPose.ZERO);
            return LayerDefinition.create(mesh,64,64);
        });
        e.registerLayerDefinition(GUARDIAN_LAYER,()->{
            MeshDefinition mesh=HumanoidModel.createMesh(new CubeDeformation(.5f),0);
            var root=mesh.getRoot();
            root.getChild("body").addOrReplaceChild("core",CubeListBuilder.create().texOffs(0,48).addBox(-3,2,-4,6,7,2),PartPose.ZERO);
            root.getChild("head").addOrReplaceChild("crest",CubeListBuilder.create().texOffs(24,48).addBox(-2,-13,-1,4,5,3),PartPose.ZERO);
            return LayerDefinition.create(mesh,64,64);
        });
        e.registerLayerDefinition(LAYER,()->{
            MeshDefinition mesh=HumanoidModel.createMesh(CubeDeformation.NONE,0);
            mesh.getRoot().getChild("head").addOrReplaceChild("ice_crown",CubeListBuilder.create()
                .texOffs(0,48).addBox(-4,-13,-1,2,5,2).texOffs(8,48).addBox(2,-13,-1,2,5,2)
                .texOffs(16,48).addBox(-1,-15,0,2,7,2),PartPose.ZERO);
            return LayerDefinition.create(mesh,64,64);
        });
    }
    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(FrontierContent.REVENANT.get(),Renderer::new);e.registerEntityRenderer(FrontierContent.CRAWLER.get(),CrawlerRenderer::new);e.registerEntityRenderer(FrontierContent.GUARDIAN.get(),GuardianRenderer::new);e.registerEntityRenderer(FrontierContent.DUNE_HUNTER.get(),DuneRenderer::new);e.registerEntityRenderer(FrontierContent.CAVE_WRAITH.get(),WraithRenderer::new);e.registerEntityRenderer(FrontierContent.SENTINEL.get(),SentinelRenderer::new);e.registerEntityRenderer(FrontierContent.STALKER.get(),StalkerRenderer::new);e.registerEntityRenderer(FrontierContent.COLOSSUS.get(),ColossusRenderer::new);e.registerEntityRenderer(FrontierContent.THORN_SPIRIT.get(),ThornRenderer::new);e.registerEntityRenderer(FrontierContent.WARDEN.get(),ForestRenderer::new);e.registerEntityRenderer(FrontierContent.SPIRIT_HARE.get(),HareRenderer::new);e.registerEntityRenderer(FrontierContent.FALLEN_KNIGHT.get(),FallenKnightRenderer::new);e.registerEntityRenderer(FrontierContent.ROYAL_SENTINEL.get(),RoyalSentinelRenderer::new);e.registerEntityRenderer(FrontierContent.KING.get(),FallenKingRenderer::new);e.registerEntityRenderer(FrontierContent.ABYSS_GOLEM.get(),AbyssGolemRenderer::new);e.registerEntityRenderer(FrontierContent.PRISM_WRAITH.get(),PrismWraithRenderer::new);e.registerEntityRenderer(FrontierContent.PRISM_TITAN.get(),PrismTitanRenderer::new);e.registerEntityRenderer(FrontierContent.FIRE_LORD.get(),FireLordRenderer::new);}
    private static final class FallenKnightRenderer extends MobRenderer<FallenKnight,HumanoidModel<FallenKnight>>{
        FallenKnightRenderer(EntityRendererProvider.Context c){super(c,new HumanoidModel<>(c.bakeLayer(FALLEN_KNIGHT_LAYER)),.6f);}
        @Override public ResourceLocation getTextureLocation(FallenKnight e){return new ResourceLocation(MineRpg.MOD_ID,"textures/entity/fallen_knight.png");}
        
    }
    private static final class RoyalSentinelRenderer extends MobRenderer<RoyalSentinel,HumanoidModel<RoyalSentinel>>{
        RoyalSentinelRenderer(EntityRendererProvider.Context c){super(c,new HumanoidModel<>(c.bakeLayer(ROYAL_SENTINEL_LAYER)),.6f);}
        @Override public ResourceLocation getTextureLocation(RoyalSentinel e){return new ResourceLocation(MineRpg.MOD_ID,"textures/entity/royal_sentinel.png");}
        
    }
    private static final class FallenKingRenderer extends MobRenderer<FallenKing,HumanoidModel<FallenKing>>{
        FallenKingRenderer(EntityRendererProvider.Context c){super(c,new HumanoidModel<>(c.bakeLayer(KING_LAYER)),.6f);}
        @Override public ResourceLocation getTextureLocation(FallenKing e){return new ResourceLocation(MineRpg.MOD_ID,"textures/entity/fallen_king.png");}
        @Override protected void scale(FallenKing e,com.mojang.blaze3d.vertex.PoseStack pose,float t){pose.scale(1.45f,1.45f,1.45f);}
    }
    private static final class AbyssGolemRenderer extends MobRenderer<AbyssGolem,HumanoidModel<AbyssGolem>>{
        AbyssGolemRenderer(EntityRendererProvider.Context c){super(c,new HumanoidModel<>(c.bakeLayer(ABYSS_GOLEM_LAYER)),.6f);}
        @Override public ResourceLocation getTextureLocation(AbyssGolem e){return new ResourceLocation(MineRpg.MOD_ID,"textures/entity/abyss_golem.png");}
        
    }
    private static final class PrismWraithRenderer extends MobRenderer<PrismWraith,HumanoidModel<PrismWraith>>{
        PrismWraithRenderer(EntityRendererProvider.Context c){super(c,new HumanoidModel<>(c.bakeLayer(PRISM_WRAITH_LAYER)),.6f);}
        @Override public ResourceLocation getTextureLocation(PrismWraith e){return new ResourceLocation(MineRpg.MOD_ID,"textures/entity/prism_wraith.png");}
        
    }
    private static final class PrismTitanRenderer extends MobRenderer<PrismTitan,HumanoidModel<PrismTitan>>{
        PrismTitanRenderer(EntityRendererProvider.Context c){super(c,new HumanoidModel<>(c.bakeLayer(PRISM_TITAN_LAYER)),.6f);}
        @Override public ResourceLocation getTextureLocation(PrismTitan e){return new ResourceLocation(MineRpg.MOD_ID,"textures/entity/prism_titan.png");}
        @Override protected void scale(PrismTitan e,com.mojang.blaze3d.vertex.PoseStack pose,float t){pose.scale(1.5f,1.5f,1.5f);}
    }
    private static final class FireLordRenderer extends MobRenderer<FireLord,HumanoidModel<FireLord>>{
        FireLordRenderer(EntityRendererProvider.Context c){super(c,new HumanoidModel<>(c.bakeLayer(FIRE_LORD_LAYER)),.65f);}
        @Override protected void scale(FireLord e,com.mojang.blaze3d.vertex.PoseStack pose,float t){pose.scale(1.5f,1.5f,1.5f);}
        @Override public ResourceLocation getTextureLocation(FireLord e){return new ResourceLocation(MineRpg.MOD_ID,"textures/entity/fire_lord.png");}
    }
    private static final class ThornRenderer extends MobRenderer<ThornSpirit,HumanoidModel<ThornSpirit>>{
        ThornRenderer(EntityRendererProvider.Context c){super(c,new HumanoidModel<>(c.bakeLayer(THORN_LAYER)),.5f);}
        @Override public ResourceLocation getTextureLocation(ThornSpirit e){return new ResourceLocation(MineRpg.MOD_ID,"textures/entity/thorn_spirit.png");}
    }
    private static final class ForestRenderer extends MobRenderer<ForestWarden,HumanoidModel<ForestWarden>>{
        ForestRenderer(EntityRendererProvider.Context c){super(c,new HumanoidModel<>(c.bakeLayer(WARDEN_LAYER)),.9f);}
        @Override protected void scale(ForestWarden e,com.mojang.blaze3d.vertex.PoseStack pose,float t){pose.scale(1.45f,1.45f,1.45f);}
        @Override public ResourceLocation getTextureLocation(ForestWarden e){return new ResourceLocation(MineRpg.MOD_ID,"textures/entity/forest_warden.png");}
    }
    private static final class HareRenderer extends MobRenderer<SpiritHare,net.minecraft.client.model.RabbitModel<SpiritHare>>{
        HareRenderer(EntityRendererProvider.Context c){super(c,new net.minecraft.client.model.RabbitModel<>(c.bakeLayer(net.minecraft.client.model.geom.ModelLayers.RABBIT)),.3f);}
        @Override public ResourceLocation getTextureLocation(SpiritHare e){return new ResourceLocation(MineRpg.MOD_ID,"textures/entity/spirit_hare.png");}
    }
    private static final class StalkerRenderer extends MobRenderer<CrystalStalker,HumanoidModel<CrystalStalker>>{
        StalkerRenderer(EntityRendererProvider.Context c){super(c,new HumanoidModel<>(c.bakeLayer(STALKER_LAYER)),.45f);}
        @Override public ResourceLocation getTextureLocation(CrystalStalker e){return new ResourceLocation(MineRpg.MOD_ID,"textures/entity/crystal_stalker.png");}
    }
    private static final class ColossusRenderer extends MobRenderer<CrystalColossus,HumanoidModel<CrystalColossus>>{
        ColossusRenderer(EntityRendererProvider.Context c){super(c,new HumanoidModel<>(c.bakeLayer(COLOSSUS_LAYER)),.8f);}
        @Override protected void scale(CrystalColossus e,com.mojang.blaze3d.vertex.PoseStack pose,float tick){pose.scale(1.45f,1.45f,1.45f);}
        @Override public ResourceLocation getTextureLocation(CrystalColossus e){return new ResourceLocation(MineRpg.MOD_ID,"textures/entity/crystal_colossus.png");}
    }
    private static final class SentinelRenderer extends MobRenderer<CryptSentinel,HumanoidModel<CryptSentinel>>{
        SentinelRenderer(EntityRendererProvider.Context c){super(c,new HumanoidModel<>(c.bakeLayer(SENTINEL_LAYER)),.55f);}
        @Override public ResourceLocation getTextureLocation(CryptSentinel e){return new ResourceLocation(MineRpg.MOD_ID,"textures/entity/crypt_sentinel.png");}
    }
    private static final class DuneRenderer extends MobRenderer<DuneHunter,HumanoidModel<DuneHunter>>{
        DuneRenderer(EntityRendererProvider.Context c){super(c,new HumanoidModel<>(c.bakeLayer(DUNE_LAYER)),.45f);}
        @Override public ResourceLocation getTextureLocation(DuneHunter e){return new ResourceLocation(MineRpg.MOD_ID,"textures/entity/dune_hunter.png");}
    }
    private static final class WraithRenderer extends MobRenderer<CaveWraith,HumanoidModel<CaveWraith>>{
        WraithRenderer(EntityRendererProvider.Context c){super(c,new HumanoidModel<>(c.bakeLayer(WRAITH_LAYER)),.3f);}
        @Override public ResourceLocation getTextureLocation(CaveWraith e){return new ResourceLocation(MineRpg.MOD_ID,"textures/entity/cave_wraith.png");}
    }
    private static final class CrawlerRenderer extends MobRenderer<AshCrawler,net.minecraft.client.model.SpiderModel<AshCrawler>>{
        private static final ResourceLocation TEX=new ResourceLocation(MineRpg.MOD_ID,"textures/entity/ash_crawler.png");
        CrawlerRenderer(EntityRendererProvider.Context ctx){super(ctx,new net.minecraft.client.model.SpiderModel<>(ctx.bakeLayer(net.minecraft.client.model.geom.ModelLayers.SPIDER)),.8f);}
        @Override public ResourceLocation getTextureLocation(AshCrawler entity){return TEX;}
    }
    private static final class GuardianRenderer extends MobRenderer<RuinGuardian,HumanoidModel<RuinGuardian>>{
        GuardianRenderer(EntityRendererProvider.Context ctx){super(ctx,new HumanoidModel<>(ctx.bakeLayer(GUARDIAN_LAYER)),.9f);}
        @Override protected void scale(RuinGuardian entity,com.mojang.blaze3d.vertex.PoseStack pose,float tick){pose.scale(1.45f,1.45f,1.45f);}
        @Override public ResourceLocation getTextureLocation(RuinGuardian entity){return GUARDIAN_TEXTURE;}
    }
    private static final class Renderer extends MobRenderer<FrostRevenant,HumanoidModel<FrostRevenant>>{
        Renderer(EntityRendererProvider.Context ctx){super(ctx,new HumanoidModel<>(ctx.bakeLayer(LAYER)),.45f);}
        @Override public ResourceLocation getTextureLocation(FrostRevenant entity){return TEXTURE;}
    }
}
