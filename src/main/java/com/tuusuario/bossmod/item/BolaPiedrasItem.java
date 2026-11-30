package com.tuusuario.bossmod.item;

import com.tuusuario.bossmod.BossMod;
import com.tuusuario.bossmod.entity.BolaPiedrasEntity;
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

public class BolaPiedrasItem extends Item implements ProjectileItem {
    public BolaPiedrasItem(Item.Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        world.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.ENTITY_SNOWBALL_THROW, SoundCategory.NEUTRAL, 0.5f, 0.8f);

        if (!world.isClient && world instanceof ServerWorld serverWorld) {
            ProjectileEntity.spawnWithVelocity(BolaPiedrasEntity::new, serverWorld, stack, user, 0.0f, 1.35f, 1.0f);
        }

        user.incrementStat(Stats.USED.getOrCreateStat(this));
        if (!user.getAbilities().creativeMode) {
            stack.decrement(1);
        }

        return ActionResult.SUCCESS;
    }

    @Override
    public ProjectileEntity createEntity(World world, Position pos, ItemStack stack, Direction direction) {
        BolaPiedrasEntity bola = new BolaPiedrasEntity(BossMod.BOLA_PIEDRAS_ENTITY, world);
        bola.setPosition(pos.getX(), pos.getY(), pos.getZ());
        bola.setItem(stack);
        return bola;
    }
}
