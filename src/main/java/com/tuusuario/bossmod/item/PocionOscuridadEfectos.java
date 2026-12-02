package com.tuusuario.bossmod.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public final class PocionOscuridadEfectos {
    // Formato ARGB (0xFF = opaco, 8A2BE2 = morado intenso)
    public static final int COLOR_PARTICULAS_OSCURIDAD = 0xFF8A2BE2;

    private PocionOscuridadEfectos() {}

    public static void aplicar(LivingEntity target) {
        if (target == null || target.getWorld().isClient) {
            return;
        }
        // Fuerza IV por 20s (400 ticks), Resistencia IV por 20s (400 ticks), Velocidad III por 30s (600 ticks)
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 400, 3, false, true, true));
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 400, 3, false, true, true));
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 600, 2, false, true, true));
    }
}
