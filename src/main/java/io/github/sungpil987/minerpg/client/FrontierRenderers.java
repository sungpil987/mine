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
    @SubscribeEvent public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e){
        e.registerLayerDefinition(LAYER,()->{
            MeshDefinition mesh=HumanoidModel.createMesh(CubeDeformation.NONE,0);
            mesh.getRoot().getChild("head").addOrReplaceChild("ice_crown",CubeListBuilder.create()
                .texOffs(0,48).addBox(-4,-13,-1,2,5,2).texOffs(8,48).addBox(2,-13,-1,2,5,2)
                .texOffs(16,48).addBox(-1,-15,0,2,7,2),PartPose.ZERO);
            return LayerDefinition.create(mesh,64,64);
        });
    }
    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(FrontierContent.REVENANT.get(),Renderer::new);}
    private static final class Renderer extends MobRenderer<FrostRevenant,HumanoidModel<FrostRevenant>>{
        Renderer(EntityRendererProvider.Context ctx){super(ctx,new HumanoidModel<>(ctx.bakeLayer(LAYER)),.45f);}
        @Override public ResourceLocation getTextureLocation(FrostRevenant entity){return TEXTURE;}
    }
}
