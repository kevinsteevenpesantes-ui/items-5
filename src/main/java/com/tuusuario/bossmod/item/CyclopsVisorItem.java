package com.tuusuario.bossmod.item;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class CyclopsVisorItem extends Item {

    private static final double MAX_RANGE = 24.0;
    // Daño tipo bola de nieve (0.0f = daño nulo real; sube a 0.25f si quieres un leve toque)
    private static final float BEAM_DAMAGE = 0.0f;
    private static final double KNOCKBACK_STRENGTH = 0.25;
    private static final int COOLDOWN_TICKS = 6;

    // Color rojo óptico en formato RGB empaquetado (0xRRGGBB) para DustParticleOptions en 26.3
    private static final DustParticleOptions OPTIC_RED = new DustParticleOptions(0xFF0D0D, 1.35f);

    public CyclopsVisorItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);

        Vec3 eyePos = player.getEyePosition();
        Vec3 lookVec = player.getLookAngle();
        Vec3 endPos = eyePos.add(lookVec.scale(MAX_RANGE));

        BlockHitResult blockHit = level.clip(new ClipContext(
                eyePos,
                endPos,
                ClipContext.Block.OUTLINE,
                ClipContext.Fluid.NONE,
                player
        ));

        Vec3 finalEnd = blockHit.getType() != HitResult.Type.MISS ? blockHit.getLocation() : endPos;
        double distSq = eyePos.distanceToSqr(finalEnd);

        AABB searchBox = player.getBoundingBox().expandTowards(lookVec.scale(MAX_RANGE)).inflate(1.0);
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                player,
                eyePos,
                finalEnd,
                searchBox,
                entity -> !entity.isSpectator() && entity.isPickable() && entity != player,
                distSq
        );

        Vec3 impactPos = entityHit != null ? entityHit.getLocation() : finalEnd;

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            spawnBeamParticles(serverLevel, eyePos, lookVec, impactPos);

            if (entityHit != null) {
                Entity target = entityHit.getEntity();
                var source = serverLevel.damageSources().playerAttack(player);
                target.hurtServer(serverLevel, source, BEAM_DAMAGE);
                if (target instanceof LivingEntity living) {
                    living.knockback(KNOCKBACK_STRENGTH, -lookVec.x, -lookVec.z, source, 1.0f, true);
                }
                serverLevel.sendParticles(
                        ParticleTypes.CRIT,
                        target.getX(), target.getY(0.5), target.getZ(),
                        5, 0.15, 0.15, 0.15, 0.05
                );
            } else if (blockHit.getType() != HitResult.Type.MISS) {
                serverLevel.sendParticles(
                        ParticleTypes.SMOKE,
                        impactPos.x, impactPos.y, impactPos.z,
                        4, 0.05, 0.05, 0.05, 0.01
                );
            }

            serverLevel.playSound(
                    null,
                    player.blockPosition(),
                    SoundEvents.BLAZE_SHOOT,
                    SoundSource.PLAYERS,
                    0.55f,
                    1.65f
            );
        }

        return InteractionResult.SUCCESS;
    }

    private void spawnBeamParticles(ServerLevel level, Vec3 start, Vec3 dir, Vec3 end) {
        Vec3 origin = start.add(dir.scale(0.65)).subtract(0.0, 0.08, 0.0);
        double totalDistance = origin.distanceTo(end);
        int steps = Math.max(1, (int) (totalDistance * 6.0));

        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            double x = origin.x + (end.x - origin.x) * t;
            double y = origin.y + (end.y - origin.y) * t;
            double z = origin.z + (end.z - origin.z) * t;

            level.sendParticles(OPTIC_RED, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
            if (i % 3 == 0) {
                level.sendParticles(ParticleTypes.FLAME, x, y, z, 1, 0.01, 0.01, 0.01, 0.0);
            }
        }
    }
}
