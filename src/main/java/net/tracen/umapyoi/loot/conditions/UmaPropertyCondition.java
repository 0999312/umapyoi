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
import net.tracen.umapyoi.api.UmapyoiAPI;
import net.tracen.umapyoi.utils.UmaSoulUtils;

public record UmaPropertyCondition(int propertyType, int property, NumberOperations op) implements LootItemCondition {
    public static SerializerClass SERIALIZER = new SerializerClass();

    @Override
    public boolean test(LootContext lootContext) {
        Entity entity = lootContext.getParamOrNull(LootContextParams.THIS_ENTITY);
        if (entity == null) return false;
        if (!(entity instanceof LivingEntity living)) {
            return false;
        }
        var soul = UmapyoiAPI.getUmaSoul(living);
        if (soul.isEmpty()) return false;
        var propStatus = UmaSoulUtils.getProperty(soul)[propertyType];
        return switch (op) {
            case GREATER -> propStatus > property;
            case GREATER_OR_EQUAL -> propStatus >= property;
            case EQUAL -> propStatus == property;
            case LESS_OR_EQUAL -> propStatus <= property;
            case LESS -> propStatus < property;
        };
    }

    @Override
    public LootItemConditionType getType() {
        return ConditionRegistry.UMA_PROPERTY.get();
    }

    public static class SerializerClass implements Serializer<UmaPropertyCondition> {

        @Override
        public void serialize(JsonObject pJson, UmaPropertyCondition pValue, JsonSerializationContext pSerializationContext) {
            pJson.addProperty("property", pValue.propertyType);
            pJson.addProperty("value", pValue.property);
            pJson.addProperty("operation", pValue.op.getSerializedName());
        }

        @Override
        public UmaPropertyCondition deserialize(JsonObject pJson, JsonDeserializationContext pSerializationContext) {
            var propertyType = pJson.get("property").getAsInt();
            if (propertyType < 0 || propertyType > 4) throw new IllegalArgumentException("Property type not in range");
            var property = pJson.get("value").getAsInt();
            var operation = NumberOperations.CODEC.byName(pJson.get("operation").getAsString());
            return new UmaPropertyCondition(propertyType, property, operation);
        }
    }
}
