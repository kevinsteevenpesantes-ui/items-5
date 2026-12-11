package com.tuusuario.bossmod.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public final class PocionOscuridadEfectos {
    // Formato ARGB (0xFF = opaco, 8A2BE2 = morado intenso)
    public static final int COLOR_PARTICULAS_OSCURIDAD = 0xFF8A2BE2;

    private PocionOscuridadEfectos() {}

    public static void aplicar(LivingEntity target) {
        if (target == null || target.level().isClientSide()) {
            return;
        }
        // Fuerza IV por 20s (400 ticks), Resistencia IV por 20s (400 ticks), Velocidad III por 30s (600 ticks)
        target.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 400, 3, false, true, true));
        target.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 400, 3, false, true, true));
        target.addEffect(new MobEffectInstance(MobEffects.SPEED, 600, 2, false, true, true));
    }
}
