package net.tracen.umapyoi.loot.conditions;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.tracen.umapyoi.Umapyoi;

public class ConditionRegistry {
    public static final DeferredRegister<LootItemConditionType> LOOT_CONDITIONS =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, Umapyoi.MODID);

    public static final DeferredHolder<LootItemConditionType, LootItemConditionType> HEALTH =
            LOOT_CONDITIONS.register("health", () -> new LootItemConditionType(HealthCondition.CODEC));

    public static final DeferredHolder<LootItemConditionType, LootItemConditionType> UMA_PROPERTY =
            LOOT_CONDITIONS.register("uma_property", () -> new LootItemConditionType(UmaPropertyCondition.CODEC));
}
