package com.tuusuario.bossmod.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class FlautaOscuraItem extends Item {
    private static final float[] NOTAS_PITCH = {0.75f, 0.89f, 1.0f, 1.12f, 1.33f};

    public FlautaOscuraItem(Item.Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        user.startUsingItem(hand);

        if (!world.isClientSide() && world instanceof ServerLevel serverWorld) {
            int notaIndex = serverWorld.getRandom().nextInt(NOTAS_PITCH.length);
            float pitch = NOTAS_PITCH[notaIndex];

            serverWorld.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.PLAYERS, 1.5f, pitch);

            serverWorld.sendParticles(ParticleTypes.NOTE,
                    user.getX(), user.getEyeY() + 0.3, user.getZ(),
                    5, 0.4, 0.2, 0.4, notaIndex / 24.0);

            AABB area = user.getBoundingBox().inflate(8.0);
            List<LivingEntity> entidades = serverWorld.getEntitiesOfClass(LivingEntity.class, area, e -> e != user);
            for (LivingEntity entidad : entidades) {
                if (entidad instanceof Player aliado) {
                    aliado.addEffect(new MobEffectInstance(MobEffects.SPEED, 160, 0));
                    aliado.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0));
                } else {
                    double dx = entidad.getX() - user.getX();
                    double dz = entidad.getZ() - user.getZ();
                    Vec3 empuje = new Vec3(-dx, 0.0, -dz).normalize().scale(0.6);
                    entidad.push(empuje.x, 0.25, empuje.z);
                }
            }
            user.addEffect(new MobEffectInstance(MobEffects.SPEED, 160, 0));
            user.getCooldowns().addCooldown(stack, 25);
        }

        return InteractionResult.CONSUME;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.TOOT_HORN;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 30;
    }
}
