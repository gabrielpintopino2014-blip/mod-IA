package com.corruptai;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, CorruptAI.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CorruptAI.MODID);

    public static final RegistryObject<EntityType<InfectedEntity>> INFECTED = ENTITIES.register("infected",
            () -> EntityType.Builder.of(InfectedEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F).clientTrackingRange(8).build("infected"));

    public static final RegistryObject<Item> EGG = ITEMS.register("infected_spawn_egg",
            () -> new ForgeSpawnEggItem(INFECTED, 0x3a0000, 0xff1111, new Item.Properties()));
}
