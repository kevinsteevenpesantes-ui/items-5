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
    private static final SoundEvent[] MOB_SOUNDS = new SoundEvent[]{
            SoundEvents.PIG_AMBIENT,
            SoundEvents.COW_HURT,
            SoundEvents.SHEEP_AMBIENT,
            SoundEvents.CHICKEN_HURT,
            SoundEvents.WOLF_BARK.value(),
            SoundEvents.CAT_MEOW.value(),
            SoundEvents.SLIME_SQUISH,
            SoundEvents.GOAT_SCREAMING_HURT,
            SoundEvents.ZOMBIE_HURT,
            SoundEvents.SKELETON_HURT,
            SoundEvents.CREEPER_HURT,
            SoundEvents.ENDERMAN_SCREAM,
            SoundEvents.VILLAGER_YES,
            SoundEvents.VILLAGER_NO,
            SoundEvents.FROG_AMBIENT.value(),
            SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM.value()
    };

    public MartilloJugueteItem(Item.Properties settings) {
        super(settings);
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!target.level().isClientSide() && target.level() instanceof ServerLevel serverWorld) {
            int idx = serverWorld.getRandom().nextInt(MOB_SOUNDS.length);
            SoundEvent sound = MOB_SOUNDS[idx];
            float pitch = 1.15f + serverWorld.getRandom().nextFloat() * 0.75f;

            serverWorld.playSound(
                    null,
                    target.getX(),
                    target.getY() + target.getBbHeight() * 0.6,
                    target.getZ(),
                    sound,
                    SoundSource.PLAYERS,
                    1.25f,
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
