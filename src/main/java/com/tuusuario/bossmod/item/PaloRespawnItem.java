package com.tuusuario.bossmod.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.Set;

public class PaloRespawnItem extends Item {
    public PaloRespawnItem(Settings settings) {
        super(settings);
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!target.getWorld().isClient() && target instanceof ServerPlayerEntity targetPlayer) {
            ServerWorld currentWorld = targetPlayer.getServerWorld();
            BlockPos spawnPos = targetPlayer.getSpawnPointPosition();
            RegistryKey<World> spawnDimKey = targetPlayer.getSpawnPointDimension();

            ServerWorld destinationWorld = currentWorld.getServer().getWorld(spawnDimKey);
            if (destinationWorld == null) {
                destinationWorld = currentWorld.getServer().getOverworld();
            }

            Vec3d targetCoords;
            if (spawnPos != null) {
                targetCoords = Vec3d.ofBottomCenter(spawnPos).add(0.0, 1.0, 0.0);
            } else {
                BlockPos worldSpawn = destinationWorld.getSpawnPos();
                targetCoords = Vec3d.ofBottomCenter(worldSpawn);
            }

            targetPlayer.teleport(
                    destinationWorld,
                    targetCoords.x,
                    targetCoords.y,
                    targetCoords.z,
                    Set.of(),
                    targetPlayer.getYaw(),
                    targetPlayer.getPitch(),
                    false
            );

            destinationWorld.playSound(
                    null,
                    targetCoords.x,
                    targetCoords.y,
                    targetCoords.z,
                    SoundEvents.ENTITY_ENDERMAN_TELEPORT,
                    SoundCategory.PLAYERS,
                    1.0f,
                    1.0f
            );

            targetPlayer.sendMessage(
                    Text.translatable("message.bossmod.palo_respawn.teleported"),
                    true
            );
        }

        return super.postHit(stack, target, attacker);
    }
}
