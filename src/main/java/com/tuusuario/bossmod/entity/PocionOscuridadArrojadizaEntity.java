package com.tuusuario.bossmod.entity;

import com.tuusuario.bossmod.BossMod;
import com.tuusuario.bossmod.item.PocionOscuridadEfectos;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldEvents;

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
        if (!this.getWorld().isClient) {
            // Mismo radio/alcance horizontal (4.0) y vertical (2.0) que una pocion arrojadiza vainilla
            Box area = this.getBoundingBox().expand(4.0, 2.0, 4.0);
            List<LivingEntity> entidades = this.getWorld().getEntitiesByClass(
                    LivingEntity.class,
                    area,
                    LivingEntity::isAlive
            );

            for (LivingEntity entidad : entidades) {
                double distanciaSq = this.squaredDistanceTo(entidad);
                if (distanciaSq < 16.0) {
                    PocionOscuridadEfectos.aplicar(entidad);
                }
            }

            // Particulas y sonido de pocion arrojadiza con el color de oscuridad
            this.getWorld().syncWorldEvent(
                    WorldEvents.SPLASH_POTION_SPLASH,
                    this.getBlockPos(),
                    PocionOscuridadEfectos.COLOR_PARTICULAS_OSCURIDAD
            );
            this.discard();
        }
    }
}
