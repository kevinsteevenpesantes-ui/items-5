package com.tuusuario.bossmod.item;

import com.tuusuario.bossmod.BossMod;
import com.tuusuario.bossmod.entity.BolaPiedrasEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

public class TirachinaItem extends Item {
    public TirachinaItem(Item.Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        boolean tieneMunicion = user.getAbilities().instabuild
                || user.getInventory().contains(s -> s.is(BossMod.BOLA_DE_PIEDRAS));
        if (!tieneMunicion) {
            return InteractionResult.FAIL;
        }
        user.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {
        if (!(user instanceof Player player)) return false;

        int tiempoUsado = this.getUseDuration(stack, user) - remainingUseTicks;
        float potencia = BowItem.getPowerForTime(tiempoUsado);
        if (potencia < 0.15f) return false;

        boolean creativo = player.getAbilities().instabuild;
        ItemStack municion = encontrarMunicion(player);
        if (municion.isEmpty() && !creativo) return false;

        if (!world.isClientSide()) {
            float danoArco = 2.0f + (potencia * 4.0f);
            if (potencia >= 1.0f) {
                danoArco = 6.0f;
            }

            BolaPiedrasEntity proyectil = new BolaPiedrasEntity(world, player, danoArco);
            proyectil.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, potencia * 3.0f, 1.0f);
            world.addFreshEntity(proyectil);

            world.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 0.9f, 1.4f + potencia * 0.4f);

            if (!creativo) {
                municion.shrink(1);
                if (municion.isEmpty()) {
                    player.getInventory().removeItem(municion);
                }
            }
        }
        return true;
    }

    private ItemStack encontrarMunicion(Player player) {
        if (player.getOffhandItem().is(BossMod.BOLA_DE_PIEDRAS)) {
            return player.getOffhandItem();
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack candidate = player.getInventory().getItem(i);
            if (candidate.is(BossMod.BOLA_DE_PIEDRAS)) {
                return candidate;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 72000;
    }
}
