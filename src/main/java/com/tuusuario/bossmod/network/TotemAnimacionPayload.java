package com.tuusuario.bossmod.network;

import com.tuusuario.bossmod.BossMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public record TotemAnimacionPayload(ItemStack stack) implements CustomPacketPayload {
    public static final Type<TotemAnimacionPayload> ID =
            new Type<>(Identifier.fromNamespaceAndPath(BossMod.MOD_ID, "totem_animacion"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TotemAnimacionPayload> CODEC =
            StreamCodec.composite(
                    ItemStack.STREAM_CODEC,
                    TotemAnimacionPayload::stack,
                    TotemAnimacionPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
