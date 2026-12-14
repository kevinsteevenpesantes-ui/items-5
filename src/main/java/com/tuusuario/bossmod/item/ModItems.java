package com.example.bossmod.item;

import com.example.bossmod.BossMod;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

import java.util.function.Function;

public class ModItems {

    public static final Item CYCLOPS_VISOR = registerItem(
            "cyclops_visor",
            settings -> new CyclopsVisorItem(settings.maxCount(1))
    );

    public static final Item SHURIKEN = registerItem(
            "shuriken",
            settings -> new ShurikenItem(settings.maxCount(16))
    );

    public static Item registerItem(String name, Function<Item.Settings, Item> factory) {
        Identifier id = Identifier.of(BossMod.MOD_ID, name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        Item item = factory.apply(new Item.Settings().registryKey(key));
        return Registry.register(Registries.ITEM, key, item);
    }

    public static void registerModItems() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> {
            entries.add(CYCLOPS_VISOR);
            entries.add(SHURIKEN);
        });
    }
}
