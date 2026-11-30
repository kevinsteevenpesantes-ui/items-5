package com.tuusuario.bossmod.entity;

import com.tuusuario.bossmod.BossMod;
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
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

public class BolaPiedrasEntity extends ThrownItemEntity {
    private float dano = 4.5f;

    public BolaPiedrasEntity(EntityType<? extends ThrownItemEntity> entityType, World world) {
        super(entityType, world);
    }

    public BolaPiedrasEntity(World world, LivingEntity owner, ItemStack stack) {
        super(BossMod.BOLA_PIEDRAS_ENTITY, owner, world, stack);
    }

    public BolaPiedrasEntity(World world, LivingEntity owner) {
        super(BossMod.BOLA_PIEDRAS_ENTITY, owner, world, new ItemStack(BossMod.BOLA_DE_PIEDRAS));
    }

    public BolaPiedrasEntity(World world, LivingEntity owner, float dano) {
        super(BossMod.BOLA_PIEDRAS_ENTITY, owner, world, new ItemStack(BossMod.BOLA_DE_PIEDRAS));
        this.dano = dano;
    }

    @Override
    protected Item getDefaultItem() {
        return BossMod.BOLA_DE_PIEDRAS;
    }

    @Override
    protected void onEntityHit(EntityHitResult entityHitResult) {
        super.onEntityHit(entityHitResult);
        Entity target = entityHitResult.getEntity();
        if (this.getWorld() instanceof ServerWorld serverWorld) {
            target.damage(serverWorld, this.getDamageSources().thrown(this, this.getOwner()), this.dano);
        }
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (!this.getWorld().isClient) {
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.BLOCK_STONE_BREAK, SoundCategory.NEUTRAL, 0.8f, 1.1f);
            if (this.getWorld() instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(ParticleTypes.POOF,
                        this.getX(), this.getY(), this.getZ(), 8, 0.15, 0.15, 0.15, 0.04);
            }
            this.getWorld().sendEntityStatus(this, (byte) 3);
            this.discard();
        }
    }
}
