package com.tuusuario.bossmod.mixin;

import com.tuusuario.bossmod.BossMod;
import com.tuusuario.bossmod.network.TotemAnimacionPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EntityStatuses;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityTotemMixin {

    @Inject(method = "damage", at = @At("HEAD"), cancellable = true, require = 0)
    private void bossmod$activarTotemSoloAlMorir(ServerWorld world, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;

        if (self.getWorld().isClient || amount <= 0.0f) {
            return;
        }

        if (source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }

        if (self.getHealth() - amount > 0.0f) {
            return;
        }

        ItemStack stackUsado = null;
        for (Hand hand : Hand.values()) {
            ItemStack stack = self.getStackInHand(hand);
            if (stack.isOf(BossMod.TOTEM)) {
                stackUsado = stack;
                break;
            }
        }

        if (stackUsado == null) {
            return;
        }

        ItemStack stackAnimacion = stackUsado.copy();
        stackAnimacion.setCount(1);

        world.sendEntityStatus(self, EntityStatuses.USE_TOTEM_OF_UNDYING);
        if (self instanceof ServerPlayerEntity player) {
            ServerPlayNetworking.send(player, new TotemAnimacionPayload(stackAnimacion));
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

        cir.setReturnValue(false);
    }
}
