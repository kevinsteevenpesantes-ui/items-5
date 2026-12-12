package com.tuusuario.bossmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tuusuario.bossmod.BossMod;
import com.tuusuario.bossmod.entity.VehiculoHibridoEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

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
    public void submit(VehiculoHibridoRenderState state, PoseStack matrices, SubmitNodeCollector collector) {
        super.submit(state, matrices, collector);

        matrices.pushPose();
        matrices.mulPose(new Matrix4f().rotateY(-state.yaw * Mth.DEG_TO_RAD));
        matrices.popPose();
    }
}
