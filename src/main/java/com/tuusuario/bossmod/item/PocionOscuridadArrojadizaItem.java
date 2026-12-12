package com.tuusuario.bossmod.item;

import com.tuusuario.bossmod.BossMod;
import com.tuusuario.bossmod.entity.PocionOscuridadArrojadizaEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;

public class PocionOscuridadArrojadizaItem extends Item implements ProjectileItem {
    public static final float VELOCIDAD_LANZAMIENTO = 0.5f;

    public PocionOscuridadArrojadizaItem(Item.Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        world.playSound(
                null,
                user.getX(),
                user.getY(),
                user.getZ(),
                SoundEvents.SPLASH_POTION_THROW,
                SoundSource.NEUTRAL,
                0.5f,
                0.4f / (world.getRandom().nextFloat() * 0.4f + 0.8f)
        );

        if (!world.isClientSide() && world instanceof ServerLevel serverWorld) {
            ItemStack copia = stack.copyWithCount(1);
            PocionOscuridadArrojadizaEntity pocion = new PocionOscuridadArrojadizaEntity(serverWorld, user, copia);
            pocion.setPos(user.getX(), user.getEyeY() - 0.1, user.getZ());
            pocion.shootFromRotation(user, user.getXRot(), user.getYRot(), -20.0f, VELOCIDAD_LANZAMIENTO, 1.0f);
            serverWorld.addFreshEntity(pocion);
        }

        user.awardStat(Stats.ITEM_USED.get(this));
        stack.consume(1, user);
        return InteractionResult.SUCCESS;
    }

    @Override
    public Projectile asProjectile(Level world, Position pos, ItemStack stack, Direction direction) {
        PocionOscuridadArrojadizaEntity entity = new PocionOscuridadArrojadizaEntity(
                BossMod.POCION_OSCURIDAD_ARROJADIZA_ENTITY, world
        );
        entity.setPos(pos.x(), pos.y(), pos.z());
        entity.setItem(stack);
        return entity;
    }
}
