package com.tuusuario.bossmod.client;

import com.tuusuario.bossmod.BossMod;
import com.tuusuario.bossmod.entity.VehiculoHibridoEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

public class VehiculoHibridoRenderer extends EntityRenderer<VehiculoHibridoEntity, VehiculoHibridoRenderState> {

    public VehiculoHibridoRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public VehiculoHibridoRenderState createRenderState() {
        return new VehiculoHibridoRenderState();
    }

    @Override
    public void updateRenderState(VehiculoHibridoEntity entity, VehiculoHibridoRenderState state, float tickDelta) {
        super.updateRenderState(entity, state, tickDelta);
        state.yaw = entity.getYaw();
        state.modoVuelo = entity.isModoVuelo();
        state.rotacionHelice = entity.rotacionHelice + tickDelta * (state.modoVuelo ? 38.0f : 0.0f);
        state.esSuv = entity.getType() == BossMod.SUV_HELICOPTERO;
    }

    @Override
    public void render(VehiculoHibridoRenderState state, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        super.render(state, matrices, vertexConsumers, light);

        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-state.yaw));

        VertexConsumer lines = vertexConsumers.getBuffer(RenderLayer.getLines());
        float red = state.esSuv ? 0.2f : 1.0f;
        float green = state.esSuv ? 0.85f : 0.25f;
        float blue = state.esSuv ? 1.0f : 0.3f;
        float alto = state.esSuv ? 1.35f : 1.0f;

        // Chasis principal del vehículo
        VertexRendering.drawBox(matrices, lines, -0.9, 0.15, -1.2, 0.9, alto, 1.2, red, green, blue, 1.0f);

        // Rotor superior cuando está en modo vuelo
        if (state.modoVuelo) {
            matrices.push();
            matrices.translate(0.0, alto + 0.15, 0.0);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(state.rotacionHelice));
            VertexRendering.drawBox(matrices, lines, -1.6, 0.0, -0.1, 1.6, 0.08, 0.1, 1.0f, 0.9f, 0.2f, 1.0f);
            matrices.pop();
        }

        matrices.pop();
    }
}
