package com.tuusuario.bossmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tuusuario.bossmod.entity.ShurikenEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;

public class ShurikenRenderer extends EntityRenderer<ShurikenEntity, ShurikenRenderer.ShurikenRenderState> {

    public static class ShurikenRenderState extends EntityRenderState {
        public float spinAngle;
        public final ItemStackRenderState itemState = new ItemStackRenderState();
    }

    public ShurikenRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ShurikenRenderState createRenderState() {
        return new ShurikenRenderState();
    }

    @Override
    public void extractRenderState(ShurikenEntity entity, ShurikenRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.spinAngle = (entity.tickCount + partialTick) * 36.0f;
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(
                state.itemState,
                entity.getItemStack(),
                ItemDisplayContext.GROUND,
                entity.level(),
                null,
                entity.getId()
        );
    }

    @Override
    public void submit(ShurikenRenderState state, PoseStack poseStack, SubmitNodeCollector collector, net.minecraft.client.renderer.state.CameraRenderState cameraState) {
        poseStack.pushPose();
        poseStack.scale(0.65f, 0.65f, 0.65f);
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0f));
        poseStack.mulPose(Axis.ZP.rotationDegrees(state.spinAngle));
        state.itemState.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
        super.submit(state, poseStack, collector, cameraState);
    }
}
