package net.tracen.umapyoi.loot.conditions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Serializer;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

public record HealthCondition(float health, NumberOperations ops) implements LootItemCondition {
    public static final SerializerClass SERIALIZER = new SerializerClass();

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

    public static class SerializerClass implements Serializer<HealthCondition> {
        @Override
        public void serialize(JsonObject pJson, HealthCondition pValue, JsonSerializationContext pSerializationContext) {
            pJson.addProperty("operation", pValue.ops.getSerializedName());
            pJson.addProperty("health", pValue.health);
        }

        @Override
        public HealthCondition deserialize(JsonObject pJson, JsonDeserializationContext pSerializationContext) {
            float health = pJson.get("health").getAsFloat();
            var ops = NumberOperations.CODEC.byName(pJson.get("operation").getAsString());
            return new HealthCondition(health, ops);
        }
    }
}
