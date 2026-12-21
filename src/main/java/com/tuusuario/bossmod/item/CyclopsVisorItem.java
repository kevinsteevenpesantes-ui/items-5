package com.tuusuario.bossmod.item;

import net.minecraft.core.component.DataComponents;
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
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class CyclopsVisorItem extends Item {
    private static final DustParticleOptions RED_BEAM = new DustParticleOptions(0xFF1E1E, 1.4f);

    public CyclopsVisorItem(Properties settings) {
        super(settings.component(
                DataComponents.EQUIPPABLE,
                Equippable.builder(EquipmentSlot.HEAD)
                        .setEquipSound(SoundEvents.ARMOR_EQUIP_GENERIC)
                        .build()
        ));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (player.getItemBySlot(EquipmentSlot.HEAD).is(this)) {
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                shootRedBeam(serverLevel, player);
            }
            player.getCooldowns().addCooldown(stack, 15);
            return InteractionResult.SUCCESS;
        }

        return super.use(level, player, hand);
    }

    private void shootRedBeam(ServerLevel level, LivingEntity shooter) {
        Vec3 start = shooter.getEyePosition().add(shooter.getLookAngle().scale(0.6));
        Vec3 dir = shooter.getLookAngle().normalize();

        for (double dist = 0.0; dist <= 24.0; dist += 0.35) {
            Vec3 pos = start.add(dir.scale(dist));
            level.sendParticles(RED_BEAM, pos.x, pos.y, pos.z, 2, 0.02, 0.02, 0.02, 0.0);
        }

        level.playSound(
                null,
                shooter.blockPosition(),
                SoundEvents.BEACON_AMBIENT,
                SoundSource.PLAYERS,
                0.8f,
                1.6f
        );
    }
}
