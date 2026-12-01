package net.tracen.umapyoi.loot.conditions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

public record HealthCondition(float health, NumberOperations ops) implements LootItemCondition {
    @Override
    public LootItemConditionType getType() {
        return ConditionRegistry.HEALTH.get();
    }

    @Override
    public boolean test(LootContext lootContext) {
        Entity entity = lootContext.getParamOrNull(LootContextParams.THIS_ENTITY);
        if (entity == null) return false;
        if (!(entity instanceof LivingEntity living)) {
            return false;
        }
        return switch (ops) {
            case GREATER -> living.getHealth() > health;
            case GREATER_OR_EQUAL -> living.getHealth() >= health;
            case EQUAL -> living.getHealth() == health;
            case LESS_OR_EQUAL -> living.getHealth() <= health;
            case LESS -> living.getHealth() < health;
        };
    }

    public static final MapCodec<HealthCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.FLOAT.fieldOf("health").forGetter(HealthCondition::health),
            NumberOperations.CODEC.fieldOf("operation").forGetter(HealthCondition::ops)
    ).apply(instance, HealthCondition::new));
}
