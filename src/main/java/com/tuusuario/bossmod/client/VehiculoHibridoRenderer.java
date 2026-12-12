package com.tuusuario.bossmod.client;

import com.tuusuario.bossmod.BossMod;
import com.tuusuario.bossmod.entity.VehiculoHibridoEntity;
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
}
