package com.tuusuario.bossmod.entity;

import com.tuusuario.bossmod.BossMod;
import com.tuusuario.bossmod.item.PocionOscuridadEfectos;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.EntityEffectParticleEffect;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.List;

public class PocionOscuridadArrojadizaEntity extends ThrownItemEntity {
    // ID del evento de mundo vainilla para salpicadura de pocion arrojadiza
    private static final int EVENTO_SALPICADURA_POCION = 2002;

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

            // 1. Efecto nativo de salpicadura de pocion arrojadiza (espiral de particulas moradas + sonido)
            serverWorld.syncWorldEvent(
                    EVENTO_SALPICADURA_POCION,
                    this.getBlockPos(),
                    0x8A2BE2
            );

            // 2. Particulas moradas extra en el area de impacto y fragmentos de la botella
            EntityEffectParticleEffect particulaMorada = EntityEffectParticleEffect.create(
                    ParticleTypes.ENTITY_EFFECT,
                    PocionOscuridadEfectos.COLOR_PARTICULAS_OSCURIDAD
            );
            serverWorld.spawnParticles(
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

            serverWorld.spawnParticles(
                    new ItemStackParticleEffect(ParticleTypes.ITEM, this.getStack()),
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
                    SoundEvents.ENTITY_SPLASH_POTION_BREAK,
                    SoundCategory.NEUTRAL,
                    1.0f,
                    serverWorld.getRandom().nextFloat() * 0.1f + 0.9f
            );

            this.discard();
        }
    }
}
