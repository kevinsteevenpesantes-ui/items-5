package com.tuusuario.bossmod.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record ToggleModoVehiculoPayload(boolean alternarModo, boolean subir, boolean bajar) implements CustomPayload {
    public static final Id<ToggleModoVehiculoPayload> ID =
            new Id<>(Identifier.of("bossmod", "control_vehiculo"));

    public static final PacketCodec<RegistryByteBuf, ToggleModoVehiculoPayload> CODEC =
            PacketCodec.tuple(
                    PacketCodecs.BOOLEAN, ToggleModoVehiculoPayload::alternarModo,
                    PacketCodecs.BOOLEAN, ToggleModoVehiculoPayload::subir,
                    PacketCodecs.BOOLEAN, ToggleModoVehiculoPayload::bajar,
                    ToggleModoVehiculoPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
