package com.tuusuario.bossmod.item;

import com.tuusuario.bossmod.BossMod;
import com.tuusuario.bossmod.entity.BolaPiedrasEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.consume.UseAction;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class TirachinaItem extends Item {
    public TirachinaItem(Item.Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        boolean tieneMunicion = user.getAbilities().creativeMode
                || user.getInventory().contains(s -> s.isOf(BossMod.BOLA_DE_PIEDRAS));
        if (!tieneMunicion) {
            return ActionResult.FAIL;
        }
        user.setCurrentHand(hand);
        return ActionResult.CONSUME;
    }

    @Override
    public boolean onStoppedUsing(ItemStack stack, World world, LivingEntity user, int remainingUseTicks) {
        if (!(user instanceof PlayerEntity player)) return false;

        int tiempoUsado = this.getMaxUseTime(stack, user) - remainingUseTicks;
        float potencia = BowItem.getPullProgress(tiempoUsado);
        if (potencia < 0.15f) return false;

        boolean creativo = player.getAbilities().creativeMode;
        ItemStack municion = encontrarMunicion(player);
        if (municion.isEmpty() && !creativo) return false;

        if (!world.isClient) {
            float danoArco = 2.0f + (potencia * 4.0f);
            if (potencia >= 1.0f) {
                danoArco = 6.0f;
            }

            BolaPiedrasEntity proyectil = new BolaPiedrasEntity(world, player, danoArco);
            proyectil.setVelocity(player, player.getPitch(), player.getYaw(), 0.0f, potencia * 3.0f, 1.0f);
            world.spawnEntity(proyectil);

            world.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS, 0.9f, 1.4f + potencia * 0.4f);

            if (!creativo) {
                municion.decrement(1);
                if (municion.isEmpty()) {
                    player.getInventory().removeOne(municion);
                }
            }
        }
        return true;
    }

    private ItemStack encontrarMunicion(PlayerEntity player) {
        if (player.getOffHandStack().isOf(BossMod.BOLA_DE_PIEDRAS)) {
            return player.getOffHandStack();
        }
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack candidate = player.getInventory().getStack(i);
            if (candidate.isOf(BossMod.BOLA_DE_PIEDRAS)) {
                return candidate;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.BOW;
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        return 72000;
    }
}
