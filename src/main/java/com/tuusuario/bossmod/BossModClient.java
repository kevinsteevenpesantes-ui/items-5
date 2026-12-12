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
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class BossModClient implements ClientModInitializer {
    private static final int KEY_V = 86;
    private static final int KEY_X = 88;
    private static final int KEY_C = 67;
    private static final int DURACION_ANIMACION_TOTEM = 40;

    public static final KeyMapping.Category VEHICULOS_CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(BossMod.MOD_ID, "vehiculos"));

    public static KeyMapping keyCambiarModoVehiculo;
    private static boolean ultimoSubir = false;
    private static boolean ultimoBajar = false;

    private static ItemStack totemActivoStack = ItemStack.EMPTY;
    private static int ticksRestantesTotem = 0;

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(BossMod.BOLA_PIEDRAS_ENTITY, ThrownItemRenderer::new);
        EntityRendererRegistry.register(BossMod.POCION_OSCURIDAD_ARROJADIZA_ENTITY, ThrownItemRenderer::new);
        EntityRendererRegistry.register(BossMod.SUV_HELICOPTERO, VehiculoHibridoRenderer::new);
        EntityRendererRegistry.register(BossMod.DEPORTIVO_VOLADOR, VehiculoHibridoRenderer::new);

        ClientPlayNetworking.registerGlobalReceiver(TotemAnimacionPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                ItemStack recibido = payload.stack();
                totemActivoStack = (recibido != null && !recibido.isEmpty())
                        ? recibido.copy()
                        : new ItemStack(BossMod.TOTEM);
                ticksRestantesTotem = DURACION_ANIMACION_TOTEM;
            });
        });

        HudRenderCallback.EVENT.register((guiGraphics, deltaTracker) -> {
            if (ticksRestantesTotem <= 0 || totemActivoStack.isEmpty()) {
                return;
            }
            int width = guiGraphics.guiWidth();
            int height = guiGraphics.guiHeight();
            float progreso = 1.0f - (ticksRestantesTotem / (float) DURACION_ANIMACION_TOTEM);
            float escala = 2.5f + progreso * 2.5f;

            guiGraphics.pose().pushMatrix();
            guiGraphics.pose().translate(width / 2.0f, height / 2.0f);
            guiGraphics.pose().scale(escala, escala);
            guiGraphics.renderItem(totemActivoStack, -8, -8);
            guiGraphics.pose().popMatrix();
        });

        InputConstants.Type keyboardType = InputConstants.Type.values()[0];
        keyCambiarModoVehiculo = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.bossmod.cambiar_modo_vehiculo",
                keyboardType,
                KEY_V,
                VEHICULOS_CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (ticksRestantesTotem > 0) {
                ticksRestantesTotem--;
                if (ticksRestantesTotem == 0) {
                    totemActivoStack = ItemStack.EMPTY;
                }
            }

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
