package com.tuusuario.bossmod.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public class MartilloJugueteItem extends Item {
    private static final SoundEvent[] FUNNY_SOUNDS = new SoundEvent[]{
            SoundEvents.ENTITY_CHICKEN_HURT,
            SoundEvents.ENTITY_PIG_HURT,
            SoundEvents.ENTITY_GOAT_SCREAMING_HURT,
            SoundEvents.BLOCK_SLIME_BLOCK_HIT,
            SoundEvents.ENTITY_ITEM_PICKUP
    };

    public MartilloJugueteItem(Settings settings) {
        super(settings);
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!target.getWorld().isClient && target.getWorld() instanceof ServerWorld serverWorld) {
            int idx = serverWorld.random.nextInt(FUNNY_SOUNDS.length);
            SoundEvent sound = FUNNY_SOUNDS[idx];

            // Pitch agudo/variable para dar efecto cómico de martillo de juguete
            float pitch = 1.35f + serverWorld.random.nextFloat() * 0.65f;

            serverWorld.playSound(
                    null,
                    target.getX(),
                    target.getY() + target.getHeight() * 0.6,
                    target.getZ(),
                    sound,
                    SoundCategory.PLAYERS,
                    1.2f,
                    pitch
            );

            serverWorld.spawnParticles(
                    ParticleTypes.HAPPY_VILLAGER,
                    target.getX(),
                    target.getY() + target.getHeight() * 0.7,
                    target.getZ(),
                    8,
                    0.35,
                    0.35,
                    0.35,
                    0.05
            );
        }

        return super.postHit(stack, target, attacker);
    }
}
