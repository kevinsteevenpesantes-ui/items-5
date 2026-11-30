package com.tuusuario.bossmod.mixin;

import com.tuusuario.bossmod.BossMod;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.Hand;
import net.minecraft.world.event.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityTotemMixin {

    @Inject(method = "tryUseTotem", at = @At("HEAD"), cancellable = true, require = 0)
    private void bossmod$tryUseCustomTotem(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (source == null || cir == null) {
            return;
        }
        if (source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }

        LivingEntity self = (LivingEntity) (Object) this;
        ItemStack totemStack = ItemStack.EMPTY;

        for (Hand hand : Hand.values()) {
            ItemStack candidate = self.getStackInHand(hand);
            if (candidate.isOf(BossMod.TOTEM)) {
                totemStack = candidate;
                break;
            }
        }

        if (totemStack.isEmpty()) {
            return;
        }

        ItemStack copyForStats = totemStack.copy();
        totemStack.decrement(1);

        if (self instanceof ServerPlayerEntity serverPlayer) {
            serverPlayer.incrementStat(Stats.USED.getOrCreateStat(BossMod.TOTEM));
            Criteria.USED_TOTEM.trigger(serverPlayer, copyForStats);
        }

        self.setHealth(1.0f);
        self.clearStatusEffects();
        self.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 200, 1));
        self.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 200, 3));
        self.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 1200, 4));
        self.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 600, 1));

        self.getWorld().sendEntityStatus(self, (byte) 35);
        self.getWorld().playSound(null, self.getX(), self.getY(), self.getZ(),
                SoundEvents.ITEM_TOTEM_USE, SoundCategory.PLAYERS, 1.0f, 1.0f);
        self.emitGameEvent(GameEvent.ENTITY_ACTION);

        cir.setReturnValue(true);
    }
}
