package com.corruptai;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class InfectedRenderer extends HumanoidMobRenderer<InfectedEntity, HumanoidModel<InfectedEntity>> {
    private static final ResourceLocation TEX = new ResourceLocation(CorruptAI.MODID, "textures/entity/infected.png");

    public InfectedRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(InfectedEntity e) { return TEX; }
}
