package com.tuusuario.bossmod.entity;

import com.tuusuario.bossmod.BossMod;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ShurikenEntity extends Projectile {

    // 6.0f = 3 corazones sin armadura (daño base similar a una flecha normal)
    private static final float BASE_ARROW_LIKE_DAMAGE = 6.0f;
    private static final double GRAVITY = 0.055;
    private static final int MAX_AIR_TICKS = 45;

    private ItemStack itemStack = new ItemStack(BossMod.SHURIKEN);

    public ShurikenEntity(EntityType<? extends Projectile> entityType, Level level) {
        super(entityType, level);
    }

    public ShurikenEntity(EntityType<? extends Projectile> entityType, Level level, LivingEntity owner, ItemStack stack) {
        super(entityType, level);
        this.setOwner(owner);
        this.setPos(owner.getX(), owner.getEyeY() - 0.1, owner.getZ());
        if (stack != null && !stack.isEmpty()) {
            this.itemStack = stack.copyWithCount(1);
        }
    }

    public ItemStack getItemStack() {
        return this.itemStack.isEmpty() ? new ItemStack(BossMod.SHURIKEN) : this.itemStack;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.tickCount > MAX_AIR_TICKS) {
            this.discard();
            return;
        }

        Vec3 start = this.position();
        Vec3 vel = this.getDeltaMovement();
        Vec3 next = start.add(vel);

        BlockHitResult blockHit = this.level().clip(new ClipContext(
                start,
                next,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                this
        ));

        Vec3 searchEnd = blockHit.getType() != HitResult.Type.MISS ? blockHit.getLocation() : next;
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                this.level(),
                this,
                start,
                searchEnd,
                this.getBoundingBox().expandTowards(vel).inflate(0.35),
                this::canHitEntity
        );

        if (entityHit != null) {
            this.onHitEntity(entityHit);
            return;
        }

        if (blockHit.getType() != HitResult.Type.MISS) {
            this.onHitBlock(blockHit);
            return;
        }

        this.setPos(next.x, next.y, next.z);
        this.setDeltaMovement(vel.x * 0.99, vel.y * 0.99 - GRAVITY, vel.z * 0.99);

        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.CRIT,
                    this.getX(), this.getY() + 0.05, this.getZ(),
                    1, 0.0, 0.0, 0.0, 0.0
            );
        }
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (!super.canHitEntity(target)) {
            return false;
        }
        Entity owner = this.getOwner();
        return owner == null || target != owner;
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
