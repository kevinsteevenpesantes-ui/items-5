package com.tuusuario.bossmod;

import com.mojang.blaze3d.platform.InputConstants;
import com.tuusuario.bossmod.client.CyclopsVisorLayer;
import com.tuusuario.bossmod.client.ShurikenRenderer;
import com.tuusuario.bossmod.client.VehiculoHibridoRenderer;
import com.tuusuario.bossmod.entity.VehiculoHibridoEntity;
import com.tuusuario.bossmod.network.ToggleModoVehiculoPayload;
import com.tuusuario.bossmod.network.TotemAnimacionPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public class BossModClient implements ClientModInitializer {
    private static final int KEY_V = 86;
    private static final int KEY_X = 88;
    private static final int KEY_C = 67;
    private static final int DURACION_ANIMACION_TOTEM = 40;

    private static final Identifier TOTEM_HUD_ELEMENT_ID =
            Identifier.fromNamespaceAndPath(BossMod.MOD_ID, "totem_animacion");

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
        EntityRendererRegistry.register(BossMod.SHURIKEN_ENTITY, ShurikenRenderer::new);
        EntityRendererRegistry.register(BossMod.SUV_HELICOPTERO, VehiculoHibridoRenderer::new);
        EntityRendererRegistry.register(BossMod.DEPORTIVO_VOLADOR, VehiculoHibridoRenderer::new);

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof LivingEntityRenderer<?, ?, ?> livingRenderer
                    && livingRenderer.getModel() instanceof HumanoidModel<?>) {
                @SuppressWarnings("unchecked")
                RenderLayerParent<HumanoidRenderState, HumanoidModel<HumanoidRenderState>> parent =
                        (RenderLayerParent<HumanoidRenderState, HumanoidModel<HumanoidRenderState>>) entityRenderer;
                registrationHelper.register(new CyclopsVisorLayer<>(parent));
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(TotemAnimacionPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                ItemStack recibido = payload.stack();
                totemActivoStack = (recibido != null && !recibido.isEmpty())
                        ? recibido.copy()
                        : new ItemStack(BossMod.TOTEM);
                ticksRestantesTotem = DURACION_ANIMACION_TOTEM;
            });
        });

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.MISC_OVERLAYS,
                TOTEM_HUD_ELEMENT_ID,
                BossModClient::renderTotemHud
        );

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

    private static void renderTotemHud(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (ticksRestantesTotem <= 0 || totemActivoStack.isEmpty()) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.getWindow() == null) {
            return;
        }

        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
        float progreso = 1.0f - Mth.clamp((ticksRestantesTotem - partialTick) / DURACION_ANIMACION_TOTEM, 0.0f, 1.0f);

        int width = client.getWindow().getGuiScaledWidth();
        int height = client.getWindow().getGuiScaledHeight();

        float escala = 2.0f + Mth.sin(progreso * Mth.PI) * 1.15f;
        float flotacionY = Mth.sin(progreso * Mth.TWO_PI * 1.5f) * 8.0f - (progreso * 14.0f);

        int centerX = width / 2;
        int centerY = (int) (height * 0.42f + flotacionY);

        graphics.pose().pushMatrix();
        graphics.pose().translate(centerX, centerY);
        graphics.pose().scale(escala, escala);
        graphics.item(totemActivoStack, -8, -8);
        graphics.pose().popMatrix();
    }
}
