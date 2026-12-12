package com.tuusuario.bossmod.entity;

import com.tuusuario.bossmod.BossMod;
import com.tuusuario.bossmod.item.PocionOscuridadEfectos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;

import java.util.List;

public class PocionOscuridadArrojadizaEntity extends ThrowableItemProjectile {
    private static final int EVENTO_SALPICADURA_POCION = 2002;

    public PocionOscuridadArrojadizaEntity(EntityType<? extends ThrowableItemProjectile> entityType, Level world) {
        super(entityType, world);
    }

    public PocionOscuridadArrojadizaEntity(Level world, LivingEntity owner, ItemStack stack) {
        super(BossMod.POCION_OSCURIDAD_ARROJADIZA_ENTITY, owner, world, stack);
    }

    @Override
    protected Item getDefaultItem() {
        return BossMod.POCION_OSCURIDAD_ARROJADIZA;
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (this.level() instanceof ServerLevel serverWorld) {
            AABB area = this.getBoundingBox().inflate(4.0, 2.0, 4.0);
            List<LivingEntity> entidades = serverWorld.getEntitiesOfClass(
                    LivingEntity.class,
                    area,
                    LivingEntity::isAlive
            );

            for (LivingEntity entidad : entidades) {
                if (this.distanceToSqr(entidad) < 16.0) {
                    PocionOscuridadEfectos.aplicar(entidad);
                }
            }

            serverWorld.levelEvent(
                    EVENTO_SALPICADURA_POCION,
                    this.blockPosition(),
                    0x8A2BE2
            );

            ColorParticleOption particulaMorada = ColorParticleOption.create(
                    ParticleTypes.ENTITY_EFFECT,
                    PocionOscuridadEfectos.COLOR_PARTICULAS_OSCURIDAD
            );
            serverWorld.sendParticles(
                    particulaMorada,
                    this.getX(),
                    this.getY() + 0.15,
                    this.getZ(),
                    45,
                    1.6,
                    0.4,
                    1.6,
                    0.08
            );

            serverWorld.sendParticles(
                    new ItemParticleOption(ParticleTypes.ITEM, this.getItem().getItem()),
                    this.getX(),
                    this.getY() + 0.15,
                    this.getZ(),
                    16,
                    0.35,
                    0.25,
                    0.35,
                    0.12
            );

            serverWorld.playSound(
                    null,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    SoundEvents.SPLASH_POTION_BREAK,
                    SoundSource.NEUTRAL,
                    1.0f,
                    serverWorld.getRandom().nextFloat() * 0.1f + 0.9f
            );

            this.discard();
        }
    }
}
