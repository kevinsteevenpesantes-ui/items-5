package com.tuusuario.bossmod;

import com.tuusuario.bossmod.client.VehiculoHibridoRenderer;
import com.tuusuario.bossmod.entity.VehiculoHibridoEntity;
import com.tuusuario.bossmod.network.ToggleModoVehiculoPayload;
import com.tuusuario.bossmod.network.TotemAnimacionPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class BossModClient implements ClientModInitializer {
    public static final KeyBinding.Category VEHICULOS_CATEGORY =
            KeyBinding.Category.create(Identifier.of(BossMod.MOD_ID, "vehiculos"));

    public static KeyBinding keyCambiarModoVehiculo;
    private static boolean ultimoSubir = false;
    private static boolean ultimoBajar = false;

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(BossMod.BOLA_PIEDRAS_ENTITY, FlyingItemEntityRenderer::new);
        EntityRendererRegistry.register(BossMod.POCION_OSCURIDAD_ARROJADIZA_ENTITY, FlyingItemEntityRenderer::new);
        EntityRendererRegistry.register(BossMod.SUV_HELICOPTERO, VehiculoHibridoRenderer::new);
        EntityRendererRegistry.register(BossMod.DEPORTIVO_VOLADOR, VehiculoHibridoRenderer::new);

        ClientPlayNetworking.registerGlobalReceiver(TotemAnimacionPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                if (context.client().gameRenderer != null) {
                    context.client().gameRenderer.showFloatingItem(payload.stack());
                }
            });
        });

        keyCambiarModoVehiculo = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.bossmod.cambiar_modo_vehiculo",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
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

            long windowHandle = client.getWindow().getHandle();
            boolean toggle = keyCambiarModoVehiculo.wasPressed();
            boolean subir = InputUtil.isKeyPressed(windowHandle, GLFW.GLFW_KEY_X);
            boolean bajar = InputUtil.isKeyPressed(windowHandle, GLFW.GLFW_KEY_C);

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
