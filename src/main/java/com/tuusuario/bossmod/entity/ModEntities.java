package com.example.bossmod.entity;

import com.example.bossmod.BossMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class ModEntities {

    public static final EntityType<ShurikenEntity> SHURIKEN = registerEntity(
            "shuriken",
            EntityType.Builder.<ShurikenEntity>create(ShurikenEntity::new, SpawnGroup.MISC)
                    .dimensions(0.25f, 0.25f)
                    .maxTrackingRange(4)
                    .trackingTickInterval(10)
    );

    public static <T extends Entity> EntityType<T> registerEntity(String name, EntityType.Builder<T> builder) {
        Identifier id = Identifier.of(BossMod.MOD_ID, name);
        RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, id);
        return Registry.register(Registries.ENTITY_TYPE, key, builder.build(key));
    }

    public static void registerModEntities() {
        // Conserva aquí la inicialización de BossOscuridad, MiniBossOscuro, SombraVoraz
        // y tus mobs oscuros/cobblestone si los registras desde aquí.
    }
}
