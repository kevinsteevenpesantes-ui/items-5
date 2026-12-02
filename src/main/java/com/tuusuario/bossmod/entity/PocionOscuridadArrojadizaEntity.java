package com.tuusuario.bossmod.entity;

import com.tuusuario.bossmod.BossMod;
import com.tuusuario.bossmod.item.PocionOscuridadEfectos;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.List;

public class PocionOscuridadArrojadizaEntity extends ThrownItemEntity {
    public PocionOscuridadArrojadizaEntity(EntityType<? extends ThrownItemEntity> entityType, World world) {
        super(entityType, world);
    }

    public PocionOscuridadArrojadizaEntity(World world, LivingEntity owner, net.minecraft.item.ItemStack stack) {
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
            Box area = this.getBoundingBox().expand(4.0, 2.0, 4.0);
            List<LivingEntity> entidades = this.getWorld().getEntitiesByClass(
                    LivingEntity.class,
                    area,
                    LivingEntity::isAlive
            );
            for (LivingEntity entidad : entidades) {
                PocionOscuridadEfectos.aplicar(entidad);
            }
            this.getWorld().sendEntityStatus(this, (byte) 3);
            this.discard();
        }
    }
}
