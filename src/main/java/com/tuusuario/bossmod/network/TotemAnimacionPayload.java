package com.tuusuario.bossmod.network;

import com.tuusuario.bossmod.BossMod;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record TotemAnimacionPayload(ItemStack stack) implements CustomPayload {
    public static final Id<TotemAnimacionPayload> ID =
            new Id<>(Identifier.of(BossMod.MOD_ID, "totem_animacion"));

    public static final PacketCodec<RegistryByteBuf, TotemAnimacionPayload> CODEC =
            PacketCodec.tuple(
                    ItemStack.PACKET_CODEC,
                    TotemAnimacionPayload::stack,
                    TotemAnimacionPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
