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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class NieblaItem extends Item {
    private static final double RADIO_NIEBLA = 16.0;

    public NieblaItem(Item.Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);

        if (!world.isClientSide() && world instanceof ServerLevel serverWorld) {
            serverWorld.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.9f, 0.6f);

            serverWorld.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    user.getX(), user.getY() + 0.8, user.getZ(),
                    180, 6.0, 2.0, 6.0, 0.02);
            serverWorld.sendParticles(ParticleTypes.CLOUD,
                    user.getX(), user.getY() + 1.0, user.getZ(),
                    140, 5.5, 1.5, 5.5, 0.03);

            AABB zona = user.getBoundingBox().inflate(RADIO_NIEBLA);
            List<LivingEntity> objetivos = serverWorld.getEntitiesOfClass(LivingEntity.class, zona, e -> e != user);
            for (LivingEntity objetivo : objetivos) {
                objetivo.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 140, 0));
                objetivo.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 140, 1));
            }
            user.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 140, 0));
            user.getCooldowns().addCooldown(stack, 60);

            if (!user.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }

        return InteractionResult.SUCCESS;
    }
}
