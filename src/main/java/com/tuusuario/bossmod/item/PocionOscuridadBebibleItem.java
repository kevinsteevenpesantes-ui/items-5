package com.tuusuario.bossmod.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

public class PocionOscuridadBebibleItem extends Item {
    public PocionOscuridadBebibleItem(Item.Properties settings) {
        super(settings);
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.DRINK;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
        if (!world.isClientSide()) {
            PocionOscuridadEfectos.aplicar(user);
        }

        ItemStack resultado = super.finishUsingItem(stack, world, user);
        if (user instanceof Player player && player.getAbilities().instabuild) {
            return stack;
        }
        return resultado;
    }
}
