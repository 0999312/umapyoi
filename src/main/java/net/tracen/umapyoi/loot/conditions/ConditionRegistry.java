package net.tracen.umapyoi.loot.conditions;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.tracen.umapyoi.Umapyoi;

public class ConditionRegistry {
    public static final DeferredRegister<LootItemConditionType> LOOT_CONDITIONS =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, Umapyoi.MODID);

    public static final RegistryObject<LootItemConditionType> HEALTH =
            LOOT_CONDITIONS.register("health", () -> new LootItemConditionType(HealthCondition.SERIALIZER));

    public static final RegistryObject<LootItemConditionType> UMA_PROPERTY =
            LOOT_CONDITIONS.register("uma_property", () -> new LootItemConditionType(UmaPropertyCondition.SERIALIZER));
}
