package com.tuusuario.bossmod.entity;

import com.tuusuario.bossmod.BossMod;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class BolaPiedrasEntity extends ThrowableItemProjectile {
    private float dano = 4.5f;

    public BolaPiedrasEntity(EntityType<? extends ThrowableItemProjectile> entityType, Level world) {
        super(entityType, world);
    }

    public BolaPiedrasEntity(Level world, LivingEntity owner, ItemStack stack) {
        super(BossMod.BOLA_PIEDRAS_ENTITY, owner, world, stack);
    }

    public BolaPiedrasEntity(Level world, LivingEntity owner) {
        super(BossMod.BOLA_PIEDRAS_ENTITY, owner, world, new ItemStack(BossMod.BOLA_DE_PIEDRAS));
    }

    public BolaPiedrasEntity(Level world, LivingEntity owner, float dano) {
        super(BossMod.BOLA_PIEDRAS_ENTITY, owner, world, new ItemStack(BossMod.BOLA_DE_PIEDRAS));
        this.dano = dano;
    }

    @Override
    protected Item getDefaultItem() {
        return BossMod.BOLA_DE_PIEDRAS;
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        super.onHitEntity(entityHitResult);
        Entity target = entityHitResult.getEntity();
        if (this.level() instanceof ServerLevel serverWorld) {
            target.hurtServer(serverWorld, this.damageSources().thrown(this, this.getOwner()), this.dano);
        }
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (!this.level().isClientSide()) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.STONE_BREAK, SoundSource.NEUTRAL, 0.8f, 1.1f);
            if (this.level() instanceof ServerLevel serverWorld) {
                serverWorld.sendParticles(ParticleTypes.POOF,
                        this.getX(), this.getY(), this.getZ(), 8, 0.15, 0.15, 0.15, 0.04);
            }
            this.level().broadcastEntityEvent(this, (byte) 3);
            this.discard();
        }
    }
}
