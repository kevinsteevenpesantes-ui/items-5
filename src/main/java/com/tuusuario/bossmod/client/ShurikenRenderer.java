package com.tuusuario.bossmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tuusuario.bossmod.entity.ShurikenEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class ShurikenRenderer extends EntityRenderer<ShurikenEntity, EntityRenderState> {

    public ShurikenRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }

    @Override
    public void extractRenderState(ShurikenEntity entity, EntityRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
    }
}
