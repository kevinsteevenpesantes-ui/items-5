package com.tuusuario.bossmod.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class NieblaItem extends Item {

    private static final int DURATION_TICKS = 20 * 12; // 12 segundos
    private static final int COOLDOWN_TICKS = 20 * 5;
    private static final Set<UUID> OCULTOS_COMPLETOS = ConcurrentHashMap.newKeySet();

    public NieblaItem(Settings settings) {
        super(settings);
    }

    public static boolean estaOcultoPorNiebla(Player player) {
        if (player == null) {
            return false;
        }
        return OCULTOS_COMPLETOS.contains(player.getUUID()) || player.hasEffect(MobEffects.INVISIBILITY);
    }

    public static void limpiarOcultos(ServerLevel level) {
        level.players().forEach(player -> {
            if (!player.hasEffect(MobEffects.INVISIBILITY)) {
                OCULTOS_COMPLETOS.remove(player.getUUID());
            }
        });
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            OCULTOS_COMPLETOS.add(player.getUUID());
            player.addEffect(new MobEffectInstance(
                    MobEffects.INVISIBILITY,
                    DURATION_TICKS,
                    0,
                    false,
                    false,
                    true
            ));
            player.setInvisible(true);

            serverLevel.sendParticles(
                    ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    player.getX(), player.getY() + 1.0, player.getZ(),
                    36, 0.7, 0.8, 0.7, 0.02
            );
            serverLevel.playSound(
                    null,
                    player.blockPosition(),
                    SoundEvents.GENERIC_EXTINGUISH_FIRE,
                    SoundSource.PLAYERS,
                    0.9f,
                    1.15f
            );
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        stack.consume(1, player);
        return InteractionResult.SUCCESS;
    }
}
