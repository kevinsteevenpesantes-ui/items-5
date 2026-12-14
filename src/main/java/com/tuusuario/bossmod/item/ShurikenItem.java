package com.example.bossmod.item;

import com.example.bossmod.entity.ModEntities;
import com.example.bossmod.entity.ShurikenEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class ShurikenItem extends Item {

    private static final float THROW_SPEED = 1.65f;
    private static final float DIVERGENCE = 1.0f;
    private static final int COOLDOWN_TICKS = 8;

    public ShurikenItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        user.getItemCooldownManager().set(this, COOLDOWN_TICKS);

        world.playSound(
                null,
                user.getBlockPos(),
                SoundEvents.ENTITY_SNOWBALL_THROW,
                SoundCategory.PLAYERS,
                0.7f,
                1.35f / (world.getRandom().nextFloat() * 0.4f + 0.8f)
        );

        if (!world.isClient() && world instanceof ServerWorld serverWorld) {
            ShurikenEntity shuriken = new ShurikenEntity(ModEntities.SHURIKEN, serverWorld, user, stack);
            shuriken.setItem(stack);
            shuriken.setVelocity(user, user.getPitch(), user.getYaw(), 0.0f, THROW_SPEED, DIVERGENCE);
            serverWorld.spawnEntity(shuriken);
        }

        user.incrementStat(Stats.USED.getOrCreateStat(this));
        stack.decrementUnlessCreative(1, user);

        return ActionResult.SUCCESS;
    }
}
