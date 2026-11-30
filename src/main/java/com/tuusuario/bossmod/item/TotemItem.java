package com.tuusuario.bossmod.item;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class TotemItem extends Item {
    public TotemItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (!world.isClient) {
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 400, 1));
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 300, 0));
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 200, 1));

            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.ITEM_TOTEM_USE, SoundCategory.PLAYERS, 1.0f, 1.0f);

            if (world instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING,
                        user.getX(), user.getY() + 1.0, user.getZ(),
                        35, 0.6, 0.8, 0.6, 0.15);
            }

            user.getItemCooldownManager().set(stack, 100);
        }

        return ActionResult.SUCCESS;
    }
}
