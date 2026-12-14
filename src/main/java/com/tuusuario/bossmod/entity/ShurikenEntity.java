package com.example.bossmod.entity;

import com.example.bossmod.item.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;

public class ShurikenEntity extends ThrownItemEntity {

    // 6.0f equivale a 3 corazones sin armadura (similar a una flecha estándar)
    private static final float BASE_ARROW_LIKE_DAMAGE = 6.0f;
    private static final int MAX_AIR_TICKS = 45;

    public ShurikenEntity(EntityType<? extends ThrownItemEntity> entityType, World world) {
        super(entityType, world);
    }

    public ShurikenEntity(EntityType<? extends ThrownItemEntity> entityType, World world, LivingEntity owner, ItemStack stack) {
        super(entityType, owner, world, stack);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.SHURIKEN;
    }

    @Override
    protected double getGravity() {
        // Alcance medio: caída progresiva controlada
        return 0.055;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.age > MAX_AIR_TICKS) {
            this.discard();
            return;
        }

        if (this.getEntityWorld() instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(
                    ParticleTypes.CRIT,
                    this.getX(), this.getY() + 0.05, this.getZ(),
                    1, 0.0, 0.0, 0.0, 0.0
            );
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult entityHitResult) {
        super.onEntityHit(entityHitResult);
        Entity target = entityHitResult.getEntity();
        Entity owner = this.getOwner();

        if (!this.getEntityWorld().isClient() && this.getEntityWorld() instanceof ServerWorld serverWorld) {
            var damageSource = owner instanceof LivingEntity livingOwner
                    ? serverWorld.getDamageSources().thrown(this, livingOwner)
                    : serverWorld.getDamageSources().thrown(this, null);

            target.damage(serverWorld, damageSource, BASE_ARROW_LIKE_DAMAGE);

            serverWorld.playSound(
                    null,
                    this.getBlockPos(),
                    SoundEvents.ENTITY_ARROW_HIT,
                    SoundCategory.PLAYERS,
                    0.9f,
                    1.25f
            );
            serverWorld.spawnParticles(
                    ParticleTypes.SWEEP_ATTACK,
                    target.getX(), target.getBodyY(0.5), target.getZ(),
                    1, 0.0, 0.0, 0.0, 0.0
            );
            this.discard();
        }
    }

    @Override
    protected void onBlockHit(BlockHitResult blockHitResult) {
        super.onBlockHit(blockHitResult);
        if (!this.getEntityWorld().isClient() && this.getEntityWorld() instanceof ServerWorld serverWorld) {
            var pos = blockHitResult.getPos();
            serverWorld.playSound(
                    null,
                    pos.x, pos.y, pos.z,
                    SoundEvents.BLOCK_METAL_HIT,
                    SoundCategory.PLAYERS,
                    0.6f,
                    1.4f
            );
            serverWorld.spawnParticles(
                    ParticleTypes.CRIT,
                    pos.x, pos.y, pos.z,
                    4, 0.05, 0.05, 0.05, 0.02
            );
            this.discard();
        }
    }
}
