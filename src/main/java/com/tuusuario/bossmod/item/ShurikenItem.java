package com.tuusuario.bossmod.item;

import com.tuusuario.bossmod.BossMod;
import com.tuusuario.bossmod.entity.ShurikenEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ShurikenItem extends Item {

    private static final float THROW_SPEED = 1.65f;
    private static final float DIVERGENCE = 1.0f;
    private static final int COOLDOWN_TICKS = 8;

    public ShurikenItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);

        level.playSound(
                null,
                player.blockPosition(),
                SoundEvents.SNOWBALL_THROW,
                SoundSource.PLAYERS,
                0.7f,
                1.35f / (level.getRandom().nextFloat() * 0.4f + 0.8f)
        );

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            ShurikenEntity shuriken = new ShurikenEntity(BossMod.SHURIKEN_ENTITY, serverLevel, player, stack);
            shuriken.setItem(stack);
            shuriken.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, THROW_SPEED, DIVERGENCE);
            serverLevel.addFreshEntity(shuriken);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        stack.consume(1, player);

        return InteractionResult.SUCCESS;
    }
}
