package com.tuusuario.bossmod.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class FlautaOscuraItem extends Item {

    private static final double RADIO_REPULSION = 10.0;
    private static final int COOLDOWN_TICKS = 40;

    public FlautaOscuraItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            AABB area = player.getBoundingBox().inflate(RADIO_REPULSION);
            List<Mob> hostiles = serverLevel.getEntitiesOfClass(
                    Mob.class,
                    area,
                    mob -> mob instanceof Enemy && mob.isAlive()
            );

            for (Mob mob : hostiles) {
                Vec3 away = mob.position().subtract(player.position());
                double dist = Math.hypot(away.x, away.z);
                Vec3 dir = dist > 0.001
                        ? new Vec3(away.x / dist, 0.0, away.z / dist)
                        : new Vec3(1.0, 0.0, 0.0);

                double fuerza = Math.max(0.65, (RADIO_REPULSION - dist) * 0.16);
                mob.setTarget(null);
                mob.getNavigation().stop();
                mob.push(dir.x * fuerza, 0.28, dir.z * fuerza);
                mob.hasImpulse = true;
                mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1, false, true));
            }

            serverLevel.sendParticles(
                    ParticleTypes.NOTE,
                    player.getX(), player.getY() + 1.4, player.getZ(),
                    20, 1.4, 0.6, 1.4, 0.15
            );
            serverLevel.playSound(
                    null,
                    player.blockPosition(),
                    SoundEvents.NOTE_BLOCK_FLUTE.value(),
                    SoundSource.PLAYERS,
                    0.85f,
                    0.75f
            );
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }
}
