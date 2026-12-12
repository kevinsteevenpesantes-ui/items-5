package com.tuusuario.bossmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.tuusuario.bossmod.BossMod;
import com.tuusuario.bossmod.entity.VehiculoHibridoEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class VehiculoHibridoRenderer extends EntityRenderer<VehiculoHibridoEntity, VehiculoHibridoRenderState> {

    public VehiculoHibridoRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public VehiculoHibridoRenderState createRenderState() {
        return new VehiculoHibridoRenderState();
    }

    @Override
    public void extractRenderState(VehiculoHibridoEntity entity, VehiculoHibridoRenderState state, float tickDelta) {
        super.extractRenderState(entity, state, tickDelta);
        state.yaw = entity.getYRot();
        state.modoVuelo = entity.isModoVuelo();
        state.rotacionHelice = entity.rotacionHelice + tickDelta * (state.modoVuelo ? 38.0f : 0.0f);
        state.esSuv = entity.getType() == BossMod.SUV_HELICOPTERO;
    }

    @Override
    public void render(VehiculoHibridoRenderState state, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
        super.render(state, matrices, vertexConsumers, light);

        matrices.pushPose();
        matrices.mulPose(Axis.YP.rotationDegrees(-state.yaw));

        VertexConsumer lines = vertexConsumers.getBuffer(RenderType.lines());
        float red = state.esSuv ? 0.2f : 1.0f;
        float green = state.esSuv ? 0.85f : 0.25f;
        float blue = state.esSuv ? 1.0f : 0.3f;
        float alto = state.esSuv ? 1.35f : 1.0f;

        // Chasis principal del vehículo
        ShapeRenderer.renderLineBox(matrices, lines, -0.9, 0.15, -1.2, 0.9, alto, 1.2, red, green, blue, 1.0f);

        // Rotor superior cuando está en modo vuelo
        if (state.modoVuelo) {
            matrices.pushPose();
            matrices.translate(0.0, alto + 0.15, 0.0);
            matrices.mulPose(Axis.YP.rotationDegrees(state.rotacionHelice));
            ShapeRenderer.renderLineBox(matrices, lines, -1.6, 0.0, -0.1, 1.6, 0.08, 0.1, 1.0f, 0.9f, 0.2f, 1.0f);
            matrices.popPose();
        }

        matrices.popPose();
    }
}
