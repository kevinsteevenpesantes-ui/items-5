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
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class CyclopsVisorItem extends Item {
    private static final DustParticleOptions RED_BEAM = new DustParticleOptions(0xFF1E1E, 1.5f);
    private static final double BEAM_RANGE = 24.0;

    public CyclopsVisorItem(Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean equippedOnHead = player.getItemBySlot(EquipmentSlot.HEAD).is(this);

        if (!equippedOnHead && player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                ItemStack single = stack.copyWithCount(1);
                player.setItemSlot(EquipmentSlot.HEAD, single);
                stack.shrink(1);
                level.playSound(
                        null,
                        player.blockPosition(),
                        SoundEvents.ARMOR_EQUIP_GENERIC.value(),
                        SoundSource.PLAYERS,
                        1.0f,
                        1.0f
                );
            }
            return InteractionResult.SUCCESS;
        }

        if (equippedOnHead || hand == InteractionHand.MAIN_HAND) {
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                shootRedBeam(serverLevel, player);
            }
            player.getCooldowns().addCooldown(stack, 15);
            return InteractionResult.SUCCESS;
        }

        return super.use(level, player, hand);
    }

    public static void shootRedBeam(ServerLevel level, Player shooter) {
        Vec3 eyePos = shooter.getEyePosition();
        Vec3 lookDir = shooter.getLookAngle().normalize();
        Vec3 start = eyePos.add(lookDir.scale(0.6));
        Vec3 end = eyePos.add(lookDir.scale(BEAM_RANGE));

        AABB searchBox = shooter.getBoundingBox().expandTowards(lookDir.scale(BEAM_RANGE)).inflate(1.0);
        EntityHitResult hitResult = ProjectileUtil.getEntityHitResult(
                shooter,
                eyePos,
                end,
                searchBox,
                entity -> !entity.isSpectator() && entity.isPickable(),
                BEAM_RANGE * BEAM_RANGE
        );

        double maxDist = hitResult != null
                ? start.distanceTo(hitResult.getLocation())
                : BEAM_RANGE;

        for (double dist = 0.0; dist <= maxDist; dist += 0.35) {
            Vec3 pos = start.add(lookDir.scale(dist));
            level.sendParticles(RED_BEAM, pos.x, pos.y, pos.z, 2, 0.02, 0.02, 0.02, 0.0);
        }

        if (hitResult != null && hitResult.getEntity() instanceof LivingEntity target) {
            target.hurtServer(level, level.damageSources().playerAttack(shooter), 6.0f);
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
