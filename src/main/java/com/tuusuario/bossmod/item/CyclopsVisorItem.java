package com.example.bossmod.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import org.joml.Vector3f;

public class CyclopsVisorItem extends Item {

    private static final double MAX_RANGE = 24.0;
    // 0.0f = daño nulo real como bola de nieve estándar; sube a 0.25f si deseas un toque mínimo
    private static final float BEAM_DAMAGE = 0.0f;
    private static final double KNOCKBACK_STRENGTH = 0.25;
    private static final int COOLDOWN_TICKS = 6;

    private static final DustParticleEffect OPTIC_RED =
            new DustParticleEffect(new Vector3f(1.0f, 0.05f, 0.05f), 1.35f);

    public CyclopsVisorItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        user.getItemCooldownManager().set(this, COOLDOWN_TICKS);

        Vec3d eyePos = user.getEyePos();
        Vec3d lookVec = user.getRotationVec(1.0f);
        Vec3d endPos = eyePos.add(lookVec.multiply(MAX_RANGE));

        HitResult blockHit = world.raycast(new RaycastContext(
                eyePos,
                endPos,
                RaycastContext.ShapeType.OUTLINE,
                RaycastContext.FluidHandling.NONE,
                user
        ));

        Vec3d finalEnd = blockHit.getType() != HitResult.Type.MISS ? blockHit.getPos() : endPos;
        double distSq = eyePos.squaredDistanceTo(finalEnd);

        Box searchBox = user.getBoundingBox().stretch(lookVec.multiply(MAX_RANGE)).expand(1.0);
        EntityHitResult entityHit = ProjectileUtil.raycast(
                user,
                eyePos,
                finalEnd,
                searchBox,
                entity -> !entity.isSpectator() && entity.isCollidable() && entity != user,
                distSq
        );

        Vec3d impactPos = entityHit != null ? entityHit.getPos() : finalEnd;

        if (!world.isClient() && world instanceof ServerWorld serverWorld) {
            spawnBeamParticles(serverWorld, eyePos, lookVec, impactPos);

            if (entityHit != null) {
                Entity target = entityHit.getEntity();
                applySnowballLikeImpact(serverWorld, user, target, lookVec);
            } else if (blockHit.getType() != HitResult.Type.MISS) {
                serverWorld.spawnParticles(
                        ParticleTypes.SMOKE,
                        impactPos.x, impactPos.y, impactPos.z,
                        4, 0.05, 0.05, 0.05, 0.01
                );
            }

            serverWorld.playSound(
                    null,
                    user.getBlockPos(),
                    SoundEvents.ENTITY_BLAZE_SHOOT,
                    SoundCategory.PLAYERS,
                    0.55f,
                    1.65f
            );
        }

        return ActionResult.SUCCESS;
    }

    private void spawnBeamParticles(ServerWorld world, Vec3d start, Vec3d dir, Vec3d end) {
        Vec3d origin = start.add(dir.multiply(0.65)).subtract(0.0, 0.08, 0.0);
        double totalDistance = origin.distanceTo(end);
        int steps = Math.max(1, (int) (totalDistance * 6.0));

        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            double x = origin.x + (end.x - origin.x) * t;
            double y = origin.y + (end.y - origin.y) * t;
            double z = origin.z + (end.z - origin.z) * t;

            world.spawnParticles(OPTIC_RED, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
            if (i % 3 == 0) {
                world.spawnParticles(ParticleTypes.FLAME, x, y, z, 1, 0.01, 0.01, 0.01, 0.0);
            }
        }
    }

    private void applySnowballLikeImpact(ServerWorld world, PlayerEntity shooter, Entity target, Vec3d dir) {
        var source = world.getDamageSources().playerAttack(shooter);
        target.damage(world, source, BEAM_DAMAGE);
        if (target instanceof LivingEntity living) {
            living.takeKnockback(KNOCKBACK_STRENGTH, -dir.x, -dir.z);
        }
        world.spawnParticles(
                ParticleTypes.CRIT,
                target.getX(), target.getBodyY(0.5), target.getZ(),
                5, 0.15, 0.15, 0.15, 0.05
        );
    }
}
