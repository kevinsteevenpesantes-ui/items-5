package com.tuusuario.bossmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tuusuario.bossmod.BossMod;
import com.tuusuario.bossmod.entity.VehiculoHibridoEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.CameraRenderState;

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
    public void submit(VehiculoHibridoRenderState state, PoseStack matrices, SubmitNodeCollector collector, CameraRenderState cameraRenderState) {
        super.submit(state, matrices, collector, cameraRenderState);

        matrices.pushPose();
        matrices.mulPose(Axis.YP.rotationDegrees(-state.yaw));
        matrices.popPose();
    }
}
