package com.tuusuario.bossmod.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class SerpentinaItem extends Item {
    private static final int[] COLORES_CONFETI = {
            0xFF3333,
            0x33CCFF,
            0xFFE61A,
            0x4DFF66,
            0xE64DFF
    };

    public SerpentinaItem(Item.Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (!world.isClient && world instanceof ServerWorld serverWorld) {
            Vec3d mirada = user.getRotationVector();
            Vec3d origen = user.getEyePos().add(mirada.multiply(0.8));

            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, SoundCategory.PLAYERS, 0.7f, 1.6f);

            for (int i = 0; i < 35; i++) {
                int color = COLORES_CONFETI[world.random.nextInt(COLORES_CONFETI.length)];
                DustParticleEffect confeti = new DustParticleEffect(color, 1.1f);

                double vx = mirada.x * 0.4 + (world.random.nextDouble() - 0.5) * 0.6;
                double vy = mirada.y * 0.4 + world.random.nextDouble() * 0.35;
                double vz = mirada.z * 0.4 + (world.random.nextDouble() - 0.5) * 0.6;

                serverWorld.spawnParticles(confeti,
                        origen.x + vx, origen.y + vy, origen.z + vz,
                        1, 0.05, 0.05, 0.05, 0.02);
            }

            serverWorld.spawnParticles(ParticleTypes.END_ROD,
                    origen.x, origen.y, origen.z, 6, 0.3, 0.3, 0.3, 0.05);

            user.getItemCooldownManager().set(stack, 15);
            if (!user.getAbilities().creativeMode) {
                stack.decrement(1);
            }
        }

        return ActionResult.SUCCESS;
    }
}
