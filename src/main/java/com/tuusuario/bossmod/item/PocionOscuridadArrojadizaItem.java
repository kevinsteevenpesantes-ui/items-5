package com.tuusuario.bossmod.item;

import com.tuusuario.bossmod.BossMod;
import com.tuusuario.bossmod.entity.PocionOscuridadArrojadizaEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ProjectileItem;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Position;
import net.minecraft.world.World;

public class PocionOscuridadArrojadizaItem extends Item implements ProjectileItem {
    public static final float VELOCIDAD_LANZAMIENTO = 0.5f;

    public PocionOscuridadArrojadizaItem(Item.Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        world.playSound(
                null,
                user.getX(),
                user.getY(),
                user.getZ(),
                SoundEvents.ENTITY_SPLASH_POTION_THROW,
                SoundCategory.NEUTRAL,
                0.5f,
                0.4f / (world.getRandom().nextFloat() * 0.4f + 0.8f)
        );

        if (world instanceof ServerWorld serverWorld) {
            ItemStack copia = stack.copyWithCount(1);
            ProjectileEntity.spawnWithVelocity(
                    (w, owner, s) -> new PocionOscuridadArrojadizaEntity(w, owner, copia),
                    serverWorld,
                    stack,
                    user,
                    -20.0f,
                    VELOCIDAD_LANZAMIENTO,
                    1.0f
            );
        }

        user.incrementStat(Stats.USED.getOrCreateStat(this));
        stack.decrementUnlessCreative(1, user);
        return ActionResult.SUCCESS;
    }

    @Override
    public ProjectileEntity createEntity(World world, Position pos, ItemStack stack, Direction direction) {
        PocionOscuridadArrojadizaEntity entity = new PocionOscuridadArrojadizaEntity(
                BossMod.POCION_OSCURIDAD_ARROJADIZA_ENTITY, world
        );
        entity.setPosition(pos.getX(), pos.getY(), pos.getZ());
        entity.setItem(stack);
        return entity;
    }
}
