package com.tuusuario.bossmod.item;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SerpentinaItem extends Item {
    private static final int[] COLORES_CONFETI = {
            0xFF3333,
            0x33CCFF,
            0xFFE61A,
            0x4DFF66,
            0xE64DFF
    };

    public SerpentinaItem(Item.Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);

        if (!world.isClientSide() && world instanceof ServerLevel serverWorld) {
            Vec3 mirada = user.getLookAngle();
            Vec3 origen = user.getEyePosition().add(mirada.scale(0.8));

            serverWorld.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.FIREWORK_ROCKET_BLAST.value(), SoundSource.PLAYERS, 0.7f, 1.6f);

            for (int i = 0; i < 35; i++) {
                int color = COLORES_CONFETI[serverWorld.getRandom().nextInt(COLORES_CONFETI.length)];
                DustParticleOptions confeti = new DustParticleOptions(color, 1.1f);

                double vx = mirada.x * 0.4 + (serverWorld.getRandom().nextDouble() - 0.5) * 0.6;
                double vy = mirada.y * 0.4 + serverWorld.getRandom().nextDouble() * 0.35;
                double vz = mirada.z * 0.4 + (serverWorld.getRandom().nextDouble() - 0.5) * 0.6;

                serverWorld.sendParticles(confeti,
                        origen.x + vx, origen.y + vy, origen.z + vz,
                        1, 0.05, 0.05, 0.05, 0.02);
            }

            serverWorld.sendParticles(ParticleTypes.END_ROD,
                    origen.x, origen.y, origen.z, 6, 0.3, 0.3, 0.3, 0.05);

            user.getCooldowns().addCooldown(stack, 15);
            if (!user.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }

        return InteractionResult.SUCCESS;
    }
}
