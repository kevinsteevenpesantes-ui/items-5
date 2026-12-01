package com.tuusuario.bossmod.mixin;

import com.tuusuario.bossmod.BossMod;
import net.minecraft.entity.EntityStatuses;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityTotemMixin {

    @Inject(method = "tryUseTotem", at = @At("HEAD"), cancellable = true)
    private void bossmod$activarTotemSoloAlMorir(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;

        if (source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            cir.setReturnValue(false);
            return;
        }

        ItemStack stackUsado = null;
        Hand manoUsada = null;

        for (Hand hand : Hand.values()) {
            ItemStack stack = self.getStackInHand(hand);
            if (stack.isOf(BossMod.TOTEM)) {
                stackUsado = stack;
                manoUsada = hand;
                break;
            }
        }

        if (stackUsado == null) {
            cir.setReturnValue(false);
            return;
        }

        stackUsado.decrement(1);

        self.setHealth(1.0f);
        self.clearStatusEffects();

        // Fuerza II por 20s (400 ticks), Resistencia IV por 15s (300 ticks),
        // Regeneracion II por 1 min (1200 ticks), Absorcion V por 1 min (1200 ticks)
        self.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 400, 1, false, false, true));
        self.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 300, 3, false, false, true));
        self.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 1200, 1, false, false, true));
        self.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 1200, 4, false, false, true));

        self.getWorld().sendEntityStatus(self, EntityStatuses.USE_TOTEM_OF_UNDYING);
        cir.setReturnValue(true);
    }
}
