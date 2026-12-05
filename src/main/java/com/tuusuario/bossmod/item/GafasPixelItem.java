package com.tuusuario.bossmod.item;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.sound.SoundEvents;

public class GafasPixelItem extends Item {
    public GafasPixelItem(Settings settings) {
        super(settings.component(
                DataComponentTypes.EQUIPPABLE,
                EquippableComponent.builder(EquipmentSlot.HEAD)
                        .equipSound(SoundEvents.ITEM_ARMOR_EQUIP_GENERIC)
                        .build()
        ));
    }
}
