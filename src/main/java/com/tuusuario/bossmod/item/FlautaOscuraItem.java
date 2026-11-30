package com.tuusuario.bossmod.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.consume.UseAction;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.List;

public class FlautaOscuraItem extends Item {
    private static final float[] NOTAS_PITCH = {0.75f, 0.89f, 1.0f, 1.12f, 1.33f};

    public FlautaOscuraItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        user.setCurrentHand(hand);

        if (!world.isClient) {
            int notaIndex = world.random.nextInt(NOTAS_PITCH.length);
            float pitch = NOTAS_PITCH[notaIndex];

            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.BLOCK_NOTE_BLOCK_FLUTE.value(), SoundCategory.PLAYERS, 1.5f, pitch);

            if (world instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(ParticleTypes.NOTE,
                        user.getX(), user.getEyeY() + 0.3, user.getZ(),
                        5, 0.4, 0.2, 0.4, notaIndex / 24.0);
            }

            Box area = user.getBoundingBox().expand(8.0);
            List<LivingEntity> entidades = world.getEntitiesByClass(LivingEntity.class, area, e -> e != user);
            for (LivingEntity entidad : entidades) {
                if (entidad instanceof PlayerEntity aliado) {
                    aliado.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 160, 0));
                    aliado.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 80, 0));
                } else {
                    double dx = entidad.getX() - user.getX();
                    double dz = entidad.getZ() - user.getZ();
                    entidad.takeKnockback(0.6, -dx, -dz);
                }
            }
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 160, 0));
            user.getItemCooldownManager().set(stack, 25);
        }

        return ActionResult.CONSUME;
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.TOOT_HORN;
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        return 30;
    }
}
