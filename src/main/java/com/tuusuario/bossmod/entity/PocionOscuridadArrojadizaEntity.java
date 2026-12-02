package com.tuusuario.bossmod.entity;

import com.tuusuario.bossmod.BossMod;
import com.tuusuario.bossmod.item.PocionOscuridadEfectos;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.EntityEffectParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.List;

public class PocionOscuridadArrojadizaEntity extends ThrownItemEntity {
    public PocionOscuridadArrojadizaEntity(EntityType<? extends ThrownItemEntity> entityType, World world) {
        super(entityType, world);
    }

    public PocionOscuridadArrojadizaEntity(World world, LivingEntity owner, ItemStack stack) {
        super(BossMod.POCION_OSCURIDAD_ARROJADIZA_ENTITY, owner, world, stack);
    }

    @Override
    protected Item getDefaultItem() {
        return BossMod.POCION_OSCURIDAD_ARROJADIZA;
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (this.getWorld() instanceof ServerWorld serverWorld) {
            // Mismo radio/alcance horizontal (4.0) y vertical (2.0) que una pocion arrojadiza vainilla
            Box area = this.getBoundingBox().expand(4.0, 2.0, 4.0);
            List<LivingEntity> entidades = serverWorld.getEntitiesByClass(
                    LivingEntity.class,
                    area,
                    LivingEntity::isAlive
            );

            for (LivingEntity entidad : entidades) {
                if (this.squaredDistanceTo(entidad) < 16.0) {
                    PocionOscuridadEfectos.aplicar(entidad);
                }
            }

            // Sonido de pocion arrojadiza y particulas de efecto con el color de oscuridad
            serverWorld.playSound(
                    null,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    SoundEvents.ENTITY_SPLASH_POTION_BREAK,
                    SoundCategory.NEUTRAL,
                    1.0f,
                    serverWorld.getRandom().nextFloat() * 0.1f + 0.9f
            );

            EntityEffectParticleEffect particulaOscuridad = EntityEffectParticleEffect.create(
                    ParticleTypes.ENTITY_EFFECT,
                    PocionOscuridadEfectos.COLOR_PARTICULAS_OSCURIDAD
            );
            serverWorld.spawnParticles(
                    particulaOscuridad,
                    this.getX(),
                    this.getY() + 0.2,
                    this.getZ(),
                    35,
                    1.2,
                    0.6,
                    1.2,
                    0.05
            );

            this.discard();
        }
    }
}
