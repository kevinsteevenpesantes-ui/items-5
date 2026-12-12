package com.tuusuario.bossmod.mixin;

import com.tuusuario.bossmod.BossMod;
import com.tuusuario.bossmod.network.TotemAnimacionPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityTotemMixin {

    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true, require = 0)
    private void bossmod$activarTotemSoloAlMorir(ServerLevel world, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;

        if (self.level().isClientSide() || amount <= 0.0f) {
            return;
        }

        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }

        if (self.getHealth() - amount > 0.0f) {
            return;
        }

        ItemStack stackUsado = null;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = self.getItemInHand(hand);
            if (stack.is(BossMod.TOTEM)) {
                stackUsado = stack;
                break;
            }
        }

        if (stackUsado == null) {
            return;
        }

        ItemStack stackAnimacion = stackUsado.copy();
        stackAnimacion.setCount(1);

        if (self instanceof ServerPlayer player) {
            ServerPlayNetworking.send(player, new TotemAnimacionPayload(stackAnimacion));
        }

        SoundEvent totemSound = BuiltInRegistries.SOUND_EVENT
                .getOptional(Identifier.fromNamespaceAndPath("minecraft", "item.totem.use"))
                .orElse(SoundEvents.NOTE_BLOCK_PLING.value());

        world.playSound(
                null,
                self.getX(),
                self.getY() + self.getBbHeight() * 0.5,
                self.getZ(),
                totemSound,
                SoundSource.PLAYERS,
                1.0f,
                1.0f
        );

        world.sendParticles(
                ParticleTypes.TOTEM_OF_UNDYING,
                self.getX(),
                self.getY() + self.getBbHeight() * 0.6,
                self.getZ(),
                36,
                0.45,
                0.55,
                0.45,
                0.18
        );

        stackUsado.shrink(1);

        self.setHealth(1.0f);
        self.removeAllEffects();

        // Fuerza II por 20s (400 ticks), Resistencia IV por 15s (300 ticks),
        // Regeneracion II por 1 min (1200 ticks), Absorcion V por 1 min (1200 ticks)
        self.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 400, 1, false, false, true));
        self.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 300, 3, false, false, true));
        self.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 1200, 1, false, false, true));
        self.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 1200, 4, false, false, true));

        cir.setReturnValue(false);
    }
}
