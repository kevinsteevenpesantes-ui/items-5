package com.tuusuario.bossmod.item;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class CyclopsVisorItem extends Item {
    private static final DustParticleOptions RED_BEAM_PARTICLE =
            new DustParticleOptions(0xFF1E1E, 1.4f);

    public CyclopsVisorItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Si no lo llevas en HEAD y pulsas Shift+clic derecho, equiparlo; si ya está equipado, disparar rayo rojo
        if (player.isShiftKeyDown() && player.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            if (!level.isClientSide()) {
                player.setItemSlot(EquipmentSlot.HEAD, stack.copyWithCount(1));
                stack.shrink(1);
                level.playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_GENERIC.value(),
                        SoundSource.PLAYERS, 1.0f, 1.0f);
            }
            return InteractionResult.SUCCESS;
        }

        if (player.getItemBySlot(EquipmentSlot.HEAD).is(this) || hand == InteractionHand.MAIN_HAND) {
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                fireRedBeam(serverLevel, player);
            }
            player.getCooldowns().addCooldown(stack, 15);
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    private void fireRedBeam(ServerLevel level, LivingEntity shooter) {
        Vec3 start = shooter.getEyePosition().add(shooter.getLookAngle().scale(0.6));
        Vec3 dir = shooter.getLookAngle().normalize();

        double maxDistance = 24.0;
        for (double d = 0.0; d <= maxDistance; d += 0.35) {
            Vec3 pos = start.add(dir.scale(d));
            level.sendParticles(RED_BEAM_PARTICLE, pos.x, pos.y, pos.z, 2, 0.02, 0.02, 0.02, 0.0);
        }

        level.playSound(null, shooter.blockPosition(), SoundEvents.BEACON_AMBIENT,
                SoundSource.PLAYERS, 0.8f, 1.6f);
    }
}
