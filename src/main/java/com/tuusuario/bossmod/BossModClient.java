package com.tuusuario.bossmod;

import com.mojang.blaze3d.platform.InputConstants;
import com.tuusuario.bossmod.client.VehiculoHibridoRenderer;
import com.tuusuario.bossmod.entity.VehiculoHibridoEntity;
import com.tuusuario.bossmod.network.ToggleModoVehiculoPayload;
import com.tuusuario.bossmod.network.TotemAnimacionPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.Identifier;

public class BossModClient implements ClientModInitializer {
    private static final int KEY_V = 86;
    private static final int KEY_X = 88;
    private static final int KEY_C = 67;

    public static final KeyMapping.Category VEHICULOS_CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(BossMod.MOD_ID, "vehiculos"));

    public static KeyMapping keyCambiarModoVehiculo;
    private static boolean ultimoSubir = false;
    private static boolean ultimoBajar = false;

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(BossMod.BOLA_PIEDRAS_ENTITY, ThrownItemRenderer::new);
        EntityRendererRegistry.register(BossMod.POCION_OSCURIDAD_ARROJADIZA_ENTITY, ThrownItemRenderer::new);
        EntityRendererRegistry.register(BossMod.SUV_HELICOPTERO, VehiculoHibridoRenderer::new);
        EntityRendererRegistry.register(BossMod.DEPORTIVO_VOLADOR, VehiculoHibridoRenderer::new);

        ClientPlayNetworking.registerGlobalReceiver(TotemAnimacionPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                // Animación de tótem gestionada por el estado de entidad en el servidor
            });
        });

        InputConstants.Type keyboardType = InputConstants.Type.values()[0];
        keyCambiarModoVehiculo = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.bossmod.cambiar_modo_vehiculo",
                keyboardType,
                KEY_V,
                VEHICULOS_CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.getWindow() == null) {
                ultimoSubir = false;
                ultimoBajar = false;
                return;
            }

            if (!(client.player.getVehicle() instanceof VehiculoHibridoEntity)) {
                ultimoSubir = false;
                ultimoBajar = false;
                return;
            }

            boolean toggle = keyCambiarModoVehiculo.consumeClick();
            boolean subir = InputConstants.isKeyDown(KEY_X);
            boolean bajar = InputConstants.isKeyDown(KEY_C);

            if (subir && bajar) {
                subir = false;
                bajar = false;
            }

            if (toggle || subir != ultimoSubir || bajar != ultimoBajar) {
                ultimoSubir = subir;
                ultimoBajar = bajar;
                ClientPlayNetworking.send(new ToggleModoVehiculoPayload(toggle, subir, bajar));
            }
        });
    }
}
