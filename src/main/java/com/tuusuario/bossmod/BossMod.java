package com.tuusuario.bossmod;

import com.tuusuario.bossmod.entity.BolaPiedrasEntity;
import com.tuusuario.bossmod.entity.PocionOscuridadArrojadizaEntity;
import com.tuusuario.bossmod.entity.ShurikenEntity;
import com.tuusuario.bossmod.entity.VehiculoHibridoEntity;
import com.tuusuario.bossmod.item.BolaPiedrasItem;
import com.tuusuario.bossmod.item.CyclopsVisorItem;
import com.tuusuario.bossmod.item.FlautaOscuraItem;
import com.tuusuario.bossmod.item.GafasPixelItem;
import com.tuusuario.bossmod.item.MartilloJugueteItem;
import com.tuusuario.bossmod.item.NieblaItem;
import com.tuusuario.bossmod.item.PaloRespawnItem;
import com.tuusuario.bossmod.item.PocionOscuridadArrojadizaItem;
import com.tuusuario.bossmod.item.PocionOscuridadBebibleItem;
import com.tuusuario.bossmod.item.SerpentinaItem;
import com.tuusuario.bossmod.item.ShurikenItem;
import com.tuusuario.bossmod.item.TirachinaItem;
import com.tuusuario.bossmod.item.TotemItem;
import com.tuusuario.bossmod.network.ToggleModoVehiculoPayload;
import com.tuusuario.bossmod.network.TotemAnimacionPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Function;

public class BossMod implements ModInitializer {
    public static final String MOD_ID = "bossmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final Equippable HEAD_VISOR_EQUIPPABLE = Equippable.builder(EquipmentSlot.HEAD)
            .setEquipSound(SoundEvents.ARMOR_EQUIP_GENERIC)
            .build();

    public static final Item TOTEM = registerItem(
            "totem", TotemItem::new, new Item.Properties().stacksTo(1)
    );

    public static final Item TIRACHINA = registerItem(
            "tirachina", TirachinaItem::new, new Item.Properties().stacksTo(1)
    );

    public static final Item BOLA_DE_PIEDRAS = registerItem(
            "bola_de_piedras", BolaPiedrasItem::new, new Item.Properties().stacksTo(64)
    );

    public static final Item NIEBLA = registerItem(
            "niebla", NieblaItem::new, new Item.Properties().stacksTo(16)
    );

    public static final Item FLAUTA_OSCURA = registerItem(
            "flauta_oscura", FlautaOscuraItem::new, new Item.Properties().stacksTo(1)
    );

    public static final Item SERPENTINA = registerItem(
            "serpentina", SerpentinaItem::new, new Item.Properties().stacksTo(64)
    );

    public static final Item POCION_OSCURIDAD_BEBIBLE = registerItem(
            "pocion_oscuridad_bebible",
            PocionOscuridadBebibleItem::new,
            new Item.Properties().stacksTo(1).food(
                    new FoodProperties.Builder().nutrition(0).saturationModifier(0.0f).alwaysEdible().build()
            )
    );

    public static final Item POCION_OSCURIDAD_ARROJADIZA = registerItem(
            "pocion_oscuridad_arrojadiza",
            PocionOscuridadArrojadizaItem::new,
            new Item.Properties().stacksTo(1)
    );

    public static final Item GAFAS_PIXEL = registerItem(
            "gafas_pixel",
            GafasPixelItem::new,
            new Item.Properties().stacksTo(1).component(DataComponents.EQUIPPABLE, HEAD_VISOR_EQUIPPABLE)
    );

    public static final Item PALO_RESPAWN = registerItem(
            "palo_respawn", PaloRespawnItem::new, new Item.Properties().stacksTo(1)
    );

    public static final Item MARTILLO_JUGUETE = registerItem(
            "martillo_juguete", MartilloJugueteItem::new, new Item.Properties().stacksTo(1)
    );

    public static final Item CYCLOPS_VISOR = registerItem(
            "cyclops_visor",
            CyclopsVisorItem::new,
            new Item.Properties().stacksTo(1).component(DataComponents.EQUIPPABLE, HEAD_VISOR_EQUIPPABLE)
    );

    public static final Item SHURIKEN = registerItem(
            "shuriken", ShurikenItem::new, new Item.Properties().stacksTo(16)
    );

    public static final EntityType<BolaPiedrasEntity> BOLA_PIEDRAS_ENTITY = registerEntity(
            MOD_ID,
            "bola_piedras",
            EntityType.Builder.<BolaPiedrasEntity>of(BolaPiedrasEntity::new, MobCategory.MISC)
                    .sized(0.35f, 0.35f)
    );

    public static final EntityType<PocionOscuridadArrojadizaEntity> POCION_OSCURIDAD_ARROJADIZA_ENTITY = registerEntity(
            MOD_ID,
            "pocion_oscuridad_arrojadiza",
            EntityType.Builder.<PocionOscuridadArrojadizaEntity>of(PocionOscuridadArrojadizaEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f)
    );

    public static final EntityType<ShurikenEntity> SHURIKEN_ENTITY = registerEntity(
            MOD_ID,
            "shuriken",
            EntityType.Builder.<ShurikenEntity>of(ShurikenEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f)
    );

    public static final EntityType<VehiculoHibridoEntity> SUV_HELICOPTERO = registerEntity(
            MOD_ID,
            "suv_helicoptero",
            EntityType.Builder.of(VehiculoHibridoEntity::new, MobCategory.MISC)
                    .sized(1.8f, 1.6f)
    );

    public static final EntityType<VehiculoHibridoEntity> DEPORTIVO_VOLADOR = registerEntity(
            MOD_ID,
            "deportivo_volador",
            EntityType.Builder.of(VehiculoHibridoEntity::new, MobCategory.MISC)
                    .sized(1.8f, 1.3f)
    );

    public static final ResourceKey<CreativeModeTab> BOSSMOD_GROUP_KEY =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath(MOD_ID, "bossmod_tab"));

    public static final CreativeModeTab BOSSMOD_GROUP = CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
            .icon(() -> new ItemStack(TOTEM))
            .title(Component.translatable("itemGroup.bossmod.bossmod_tab"))
            .displayItems((displayContext, entries) -> {
                entries.accept(TOTEM);
                entries.accept(TIRACHINA);
                entries.accept(BOLA_DE_PIEDRAS);
                entries.accept(NIEBLA);
                entries.accept(FLAUTA_OSCURA);
                entries.accept(SERPENTINA);
                entries.accept(POCION_OSCURIDAD_BEBIBLE);
                entries.accept(POCION_OSCURIDAD_ARROJADIZA);
                entries.accept(GAFAS_PIXEL);
                entries.accept(PALO_RESPAWN);
                entries.accept(MARTILLO_JUGUETE);
                entries.accept(CYCLOPS_VISOR);
                entries.accept(SHURIKEN);
            })
            .build();

    private static Item registerItem(String name, Function<Item.Properties, Item> factory, Item.Properties settings) {
        Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, name);
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
        Item item = factory.apply(settings.setId(key));
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    private static <T extends Entity> EntityType<T> registerEntity(String namespace, String name, EntityType.Builder<T> builder) {
        Identifier id = Identifier.fromNamespaceAndPath(namespace, name);
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id);
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    @Override
    public void onInitialize() {
        LOGGER.info("Inicializando BossMod para Minecraft 26.3...");

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, BOSSMOD_GROUP_KEY, BOSSMOD_GROUP);

        PayloadTypeRegistry.serverboundPlay().register(ToggleModoVehiculoPayload.ID, ToggleModoVehiculoPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(TotemAnimacionPayload.ID, TotemAnimacionPayload.CODEC);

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
