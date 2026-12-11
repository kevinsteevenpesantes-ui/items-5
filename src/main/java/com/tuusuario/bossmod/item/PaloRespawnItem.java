package com.tuusuario.bossmod.item;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

public class PaloRespawnItem extends Item {
    public PaloRespawnItem(Item.Properties settings) {
        super(settings);
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!target.level().isClientSide() && target instanceof ServerPlayer targetPlayer) {
            ServerLevel currentWorld = targetPlayer.level();
            var respawnConfig = targetPlayer.getRespawnConfig();
            BlockPos spawnPos = respawnConfig != null ? respawnConfig.pos() : null;
            ResourceKey<Level> spawnDimKey = respawnConfig != null ? respawnConfig.dimension() : Level.OVERWORLD;

            ServerLevel destinationWorld = currentWorld.getServer().getLevel(spawnDimKey);
            if (destinationWorld == null) {
                destinationWorld = currentWorld.getServer().overworld();
            }

            Vec3 targetCoords;
            if (spawnPos != null) {
                targetCoords = Vec3.atBottomCenterOf(spawnPos).add(0.0, 1.0, 0.0);
            } else {
                BlockPos worldSpawn = destinationWorld.getRespawnData().pos();
                targetCoords = Vec3.atBottomCenterOf(worldSpawn);
            }

            targetPlayer.teleportTo(
                    destinationWorld,
                    targetCoords.x,
                    targetCoords.y,
                    targetCoords.z,
                    Set.of(),
                    targetPlayer.getYRot(),
                    targetPlayer.getXRot(),
                    false
            );

            destinationWorld.playSound(
                    null,
                    targetCoords.x,
                    targetCoords.y,
                    targetCoords.z,
                    SoundEvents.ENDERMAN_TELEPORT,
                    SoundSource.PLAYERS,
                    1.0f,
                    1.0f
            );

            targetPlayer.sendSystemMessage(
                    Component.translatable("message.bossmod.palo_respawn.teleported"),
                    true
            );
        }
    }
}
