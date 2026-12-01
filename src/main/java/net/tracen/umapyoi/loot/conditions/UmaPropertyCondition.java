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
import net.tracen.umapyoi.api.UmapyoiAPI;
import net.tracen.umapyoi.utils.UmaSoulUtils;

public record UmaPropertyCondition(int propertyType, int property, NumberOperations op) implements LootItemCondition {
    @Override
    public boolean test(LootContext lootContext) {
        Entity entity = lootContext.getParamOrNull(LootContextParams.THIS_ENTITY);
        if (entity == null) return false;
        if (!(entity instanceof LivingEntity living)) {
            return false;
        }
        var soul = UmapyoiAPI.getUmaSoul(living);
        if (soul.isEmpty()) return false;
        var propStatus = UmaSoulUtils.getProperty(soul).toArray()[propertyType];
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

    public static final MapCodec<UmaPropertyCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.intRange(0, 4).fieldOf("property").forGetter(UmaPropertyCondition::propertyType),
            Codec.INT.fieldOf("value").forGetter(UmaPropertyCondition::property),
            NumberOperations.CODEC.fieldOf("operation").forGetter(UmaPropertyCondition::op)
    ).apply(instance, UmaPropertyCondition::new));
}
