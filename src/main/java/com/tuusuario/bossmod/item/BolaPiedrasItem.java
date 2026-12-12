package com.tuusuario.bossmod.item;

import com.tuusuario.bossmod.BossMod;
import com.tuusuario.bossmod.entity.BolaPiedrasEntity;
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

public class BolaPiedrasItem extends Item implements ProjectileItem {
    public BolaPiedrasItem(Item.Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        world.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.SNOWBALL_THROW, SoundSource.NEUTRAL, 0.5f, 0.8f);

        if (!world.isClientSide() && world instanceof ServerLevel serverWorld) {
            BolaPiedrasEntity bola = new BolaPiedrasEntity(serverWorld, user, stack.copyWithCount(1));
            bola.setPos(user.getX(), user.getEyeY() - 0.1, user.getZ());
            bola.shootFromRotation(user, user.getXRot(), user.getYRot(), 0.0f, 1.5f, 1.0f);
            serverWorld.addFreshEntity(bola);
        }

        user.awardStat(Stats.ITEM_USED.get(this));
        if (!user.getAbilities().instabuild) {
            stack.consume(1, user);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public Projectile asProjectile(Level world, Position pos, ItemStack stack, Direction direction) {
        BolaPiedrasEntity bola = new BolaPiedrasEntity(BossMod.BOLA_PIEDRAS_ENTITY, world);
        bola.setPos(pos.x(), pos.y(), pos.z());
        bola.setItem(stack);
        return bola;
    }
}
