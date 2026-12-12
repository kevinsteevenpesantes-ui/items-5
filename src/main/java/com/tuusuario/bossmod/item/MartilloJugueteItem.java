package com.tuusuario.bossmod.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class MartilloJugueteItem extends Item {
    private static final SoundEvent[] FUNNY_SOUNDS = new SoundEvent[]{
            SoundEvents.SLIME_BLOCK_HIT,
            SoundEvents.ITEM_PICKUP.value(),
            SoundEvents.GOAT_SCREAMING_HURT.value(),
            SoundEvents.SLIME_BLOCK_FALL,
            SoundEvents.NOTE_BLOCK_PLING.value()
    };

    public MartilloJugueteItem(Item.Properties settings) {
        super(settings);
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!target.level().isClientSide() && target.level() instanceof ServerLevel serverWorld) {
            int idx = serverWorld.getRandom().nextInt(FUNNY_SOUNDS.length);
            SoundEvent sound = FUNNY_SOUNDS[idx];
            float pitch = 1.35f + serverWorld.getRandom().nextFloat() * 0.65f;

            serverWorld.playSound(
                    null,
                    target.getX(),
                    target.getY() + target.getBbHeight() * 0.6,
                    target.getZ(),
                    sound,
                    SoundSource.PLAYERS,
                    1.2f,
                    pitch
            );

            serverWorld.sendParticles(
                    ParticleTypes.HAPPY_VILLAGER,
                    target.getX(),
                    target.getY() + target.getBbHeight() * 0.7,
                    target.getZ(),
                    8,
                    0.35,
                    0.35,
                    0.35,
                    0.05
            );
        }
    }
}
