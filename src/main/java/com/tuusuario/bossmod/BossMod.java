package com.tuusuario.bossmod;

import com.tuusuario.bossmod.entity.BolaPiedrasEntity;
import com.tuusuario.bossmod.entity.PocionOscuridadArrojadizaEntity;
import com.tuusuario.bossmod.entity.VehiculoHibridoEntity;
import com.tuusuario.bossmod.item.BolaPiedrasItem;
import com.tuusuario.bossmod.item.FlautaOscuraItem;
import com.tuusuario.bossmod.item.GafasPixelItem;
import com.tuusuario.bossmod.item.MartilloJugueteItem;
import com.tuusuario.bossmod.item.NieblaItem;
import com.tuusuario.bossmod.item.PaloRespawnItem;
import com.tuusuario.bossmod.item.PocionOscuridadArrojadizaItem;
import com.tuusuario.bossmod.item.PocionOscuridadBebibleItem;
import com.tuusuario.bossmod.item.SerpentinaItem;
import com.tuusuario.bossmod.item.TirachinaItem;
import com.tuusuario.bossmod.item.TotemItem;
import com.tuusuario.bossmod.network.ToggleModoVehiculoPayload;
import com.tuusuario.bossmod.network.TotemAnimacionPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Function;

public class BossMod implements ModInitializer {
    public static final String MOD_ID = "bossmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Item TOTEM = registerItem(
            "totem", TotemItem::new, new Item.Settings().maxCount(1)
    );

    public static final Item TIRACHINA = registerItem(
            "tirachina", TirachinaItem::new, new Item.Settings().maxCount(1)
    );

    public static final Item BOLA_DE_PIEDRAS = registerItem(
            "bola_de_piedras", BolaPiedrasItem::new, new Item.Settings().maxCount(64)
    );

    public static final Item NIEBLA = registerItem(
            "niebla", NieblaItem::new, new Item.Settings().maxCount(16)
    );

    public static final Item FLAUTA_OSCURA = registerItem(
            "flauta_oscura", FlautaOscuraItem::new, new Item.Settings().maxCount(1)
    );

    public static final Item SERPENTINA = registerItem(
            "serpentina", SerpentinaItem::new, new Item.Settings().maxCount(64)
    );

    public static final Item POCION_OSCURIDAD_BEBIBLE = registerItem(
            "pocion_oscuridad_bebible",
            PocionOscuridadBebibleItem::new,
            new Item.Settings().maxCount(1).food(
                    new FoodComponent.Builder().nutrition(0).saturationModifier(0.0f).alwaysEdible().build()
            )
    );

    public static final Item POCION_OSCURIDAD_ARROJADIZA = registerItem(
            "pocion_oscuridad_arrojadiza",
            PocionOscuridadArrojadizaItem::new,
            new Item.Settings().maxCount(1)
    );

    public static final Item GAFAS_PIXEL = registerItem(
            "gafas_pixel", GafasPixelItem::new, new Item.Settings().maxCount(1)
    );

    public static final Item PALO_RESPAWN = registerItem(
            "palo_respawn", PaloRespawnItem::new, new Item.Settings().maxCount(1)
    );

    public static final Item MARTILLO_JUGUETE = registerItem(
            "martillo_juguete", MartilloJugueteItem::new, new Item.Settings().maxCount(1)
    );

    public static final EntityType<BolaPiedrasEntity> BOLA_PIEDRAS_ENTITY = registerEntity(
            MOD_ID,
            "bola_piedras",
            EntityType.Builder.<BolaPiedrasEntity>create(BolaPiedrasEntity::new, SpawnGroup.MISC)
                    .dimensions(0.35f, 0.35f)
    );

    public static final EntityType<PocionOscuridadArrojadizaEntity> POCION_OSCURIDAD_ARROJADIZA_ENTITY = registerEntity(
            MOD_ID,
            "pocion_oscuridad_arrojadiza",
            EntityType.Builder.<PocionOscuridadArrojadizaEntity>create(PocionOscuridadArrojadizaEntity::new, SpawnGroup.MISC)
                    .dimensions(0.25f, 0.25f)
    );

    public static final EntityType<VehiculoHibridoEntity> SUV_HELICOPTERO = registerEntity(
            "item",
            "suv_helicoptero",
            EntityType.Builder.create(VehiculoHibridoEntity::new, SpawnGroup.MISC)
                    .dimensions(1.8f, 1.6f)
    );

    public static final EntityType<VehiculoHibridoEntity> DEPORTIVO_VOLADOR = registerEntity(
            "item",
            "deportivo_volador",
            EntityType.Builder.create(VehiculoHibridoEntity::new, SpawnGroup.MISC)
                    .dimensions(1.8f, 1.3f)
    );

    public static final RegistryKey<ItemGroup> BOSSMOD_GROUP_KEY =
            RegistryKey.of(RegistryKeys.ITEM_GROUP, Identifier.of(MOD_ID, "bossmod_tab"));

    public static final ItemGroup BOSSMOD_GROUP = FabricItemGroup.builder()
            .icon(() -> new ItemStack(TOTEM))
            .displayName(Text.translatable("itemGroup.bossmod.bossmod_tab"))
            .entries((displayContext, entries) -> {
                entries.add(TOTEM);
                entries.add(TIRACHINA);
                entries.add(BOLA_DE_PIEDRAS);
                entries.add(NIEBLA);
                entries.add(FLAUTA_OSCURA);
                entries.add(SERPENTINA);
                entries.add(POCION_OSCURIDAD_BEBIBLE);
                entries.add(POCION_OSCURIDAD_ARROJADIZA);
                entries.add(GAFAS_PIXEL);
                entries.add(PALO_RESPAWN);
                entries.add(MARTILLO_JUGUETE);
            })
            .build();

    private static Item registerItem(String name, Function<Item.Settings, Item> factory, Item.Settings settings) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        Item item = factory.apply(settings.registryKey(key));
        return Registry.register(Registries.ITEM, key, item);
    }

    private static <T extends Entity> EntityType<T> registerEntity(String namespace, String name, EntityType.Builder<T> builder) {
        Identifier id = Identifier.of(namespace, name);
        RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, id);
        return Registry.register(Registries.ENTITY_TYPE, key, builder.build(key));
    }

    @Override
    public void onInitialize() {
        LOGGER.info("Inicializando BossMod para Minecraft 1.21.4...");

        Registry.register(Registries.ITEM_GROUP, BOSSMOD_GROUP_KEY, BOSSMOD_GROUP);

        PayloadTypeRegistry.playC2S().register(ToggleModoVehiculoPayload.ID, ToggleModoVehiculoPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(TotemAnimacionPayload.ID, TotemAnimacionPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ToggleModoVehiculoPayload.ID, (payload, context) -> {
            context.server().execute(() -> {
                if (context.player().getVehicle() instanceof VehiculoHibridoEntity vehiculo
                        && vehiculo.getControllingPassenger() == context.player()) {
                    if (payload.alternarModo()) {
                        vehiculo.alternarModo(context.player());
                    }
                    vehiculo.setInputsVerticales(payload.subir(), payload.bajar());
                }
            });
        });
    }
}
