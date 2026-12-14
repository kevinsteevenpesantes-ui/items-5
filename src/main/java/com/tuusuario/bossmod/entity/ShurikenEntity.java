package com.tuusuario.bossmod.entity;

import com.tuusuario.bossmod.BossMod;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class ShurikenEntity extends ThrowableItemProjectile {

    // Daño similar al de una flecha normal (6.0f = 3 corazones sin armadura)
    private static final float BASE_ARROW_LIKE_DAMAGE = 6.0f;
    private static final int MAX_AIR_TICKS = 45;

    public ShurikenEntity(EntityType<? extends ThrowableItemProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public ShurikenEntity(EntityType<? extends ThrowableItemProjectile> entityType, Level level, LivingEntity owner, ItemStack stack) {
        super(entityType, owner, level, stack);
    }

    @Override
    protected Item getDefaultItem() {
        return BossMod.SHURIKEN;
    }

    @Override
    protected double getDefaultGravity() {
        // Alcance medio con curva clara
        return 0.055;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.tickCount > MAX_AIR_TICKS) {
            this.discard();
            return;
        }

        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.CRIT,
                    this.getX(), this.getY() + 0.05, this.getZ(),
                    1, 0.0, 0.0, 0.0, 0.0
            );
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        Entity owner = this.getOwner();

        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            var source = owner instanceof LivingEntity livingOwner
                    ? serverLevel.damageSources().thrown(this, livingOwner)
                    : serverLevel.damageSources().thrown(this, null);

            target.hurtServer(serverLevel, source, BASE_ARROW_LIKE_DAMAGE);

            serverLevel.playSound(
                    null,
                    this.blockPosition(),
                    SoundEvents.ARROW_HIT,
                    SoundSource.PLAYERS,
                    0.9f,
                    1.25f
            );
            serverLevel.sendParticles(
                    ParticleTypes.SWEEP_ATTACK,
                    target.getX(), target.getY(0.5), target.getZ(),
                    1, 0.0, 0.0, 0.0, 0.0
            );
            this.discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            Vec3 pos = result.getLocation();
            serverLevel.playSound(
                    null,
                    this.blockPosition(),
                    SoundEvents.METAL_HIT,
                    SoundSource.PLAYERS,
                    0.6f,
                    1.4f
            );
            serverLevel.sendParticles(
                    ParticleTypes.CRIT,
                    pos.x, pos.y, pos.z,
                    4, 0.05, 0.05, 0.05, 0.02
            );
            this.discard();
        }
    }
}
