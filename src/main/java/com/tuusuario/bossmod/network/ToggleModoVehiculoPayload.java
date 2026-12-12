package com.tuusuario.bossmod.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ToggleModoVehiculoPayload(boolean alternarModo, boolean subir, boolean bajar) implements CustomPacketPayload {
    public static final Type<ToggleModoVehiculoPayload> ID =
            new Type<>(Identifier.fromNamespaceAndPath("bossmod", "control_vehiculo"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ToggleModoVehiculoPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL, ToggleModoVehiculoPayload::alternarModo,
                    ByteBufCodecs.BOOL, ToggleModoVehiculoPayload::subir,
                    ByteBufCodecs.BOOL, ToggleModoVehiculoPayload::bajar,
                    ToggleModoVehiculoPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
