package net.tracen.umapyoi.registry.skills.dataactions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.tracen.umapyoi.Umapyoi;
import net.tracen.umapyoi.api.TargetSelector;
import net.tracen.umapyoi.registry.skills.DataUmaSkill;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class EffectToRanged implements IAction {
    public static MapCodec<IAction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    ResourceLocation.CODEC.fieldOf("effect").forGetter(e -> ((EffectToRanged) e).effect),
                    Codec.intRange(-1, Integer.MAX_VALUE).optionalFieldOf("duration", 0).forGetter(e -> ((EffectToRanged) e).duration),
                    Codec.intRange(0, 255).fieldOf("amplifier").forGetter(e -> ((EffectToRanged) e).amplifier),
                    Codec.BOOL.optionalFieldOf("ambient", false).forGetter(e -> ((EffectToRanged) e).ambient),
                    Codec.BOOL.optionalFieldOf("visible", true).forGetter(e -> ((EffectToRanged) e).visible),
                    Codec.BOOL.optionalFieldOf("show_icon", true).forGetter(e -> ((EffectToRanged) e).showIcon),
                    ResourceLocation.CODEC.optionalFieldOf("predicate").forGetter(e -> Optional.ofNullable(((EffectToRanged) e).predicate)),
                    Vec3.CODEC.fieldOf("range").forGetter(e -> ((EffectToRanged) e).range)
            ).apply(instance, EffectToRanged::new)
    );
    
    private ResourceLocation effect;
    private int duration;
    private int amplifier;
    private boolean ambient;
    private boolean visible;
    private boolean showIcon;
    private ResourceLocation predicate;
    private Vec3 range;

    public EffectToRanged(ResourceLocation effect, int dpl, int apl, boolean ambient, boolean visible, boolean showIcon, Optional<ResourceLocation> predicate, Vec3 range) {
        this.effect = effect;
        this.duration = dpl;
        this.amplifier = apl;
        this.ambient = ambient;
        this.visible = visible;
        this.showIcon = showIcon;
        this.predicate = predicate.orElse(null);
        this.range = range;
    }

    @Override
    public ResourceLocation getIdentifier() {
        return ResourceLocation.fromNamespaceAndPath(Umapyoi.MODID, "effect_to_ranged");
    }

    @Override
    public boolean execute(DataUmaSkill skill, Level level, LivingEntity user) {
        if (level == null) {
            Umapyoi.getLogger().warn("Error when executing effect_to_ranged: level is null!");
            return false;
        };
        var effect_inst = BuiltInRegistries.MOB_EFFECT.getHolder(effect);
        if (effect_inst.isEmpty()) {
            Umapyoi.getLogger().warn("Error when executing effect_to_self: effect {} not found", effect);
            return false;
        }
        Function<LivingEntity, Boolean> examine = (entity) -> true;
        if (this.predicate != null) {
            ResourceKey<LootItemCondition> key = ResourceKey.create(Registries.PREDICATE, predicate);
            LootItemCondition condition = level.getServer()
                    .reloadableRegistries()
                    .lookup()
                    .lookup(Registries.PREDICATE)
                    .flatMap(registry -> registry.get(key))
                    .map(Holder::value)
                    .orElse(null);
            if (condition == null) {
                Umapyoi.getLogger().warn("Error when executing effect_to_ranged: Condition is null!");
            } else {
                examine = (entity) -> {
                    LootParams params = new LootParams.Builder((ServerLevel) level)
                            .withParameter(LootContextParams.THIS_ENTITY, entity)
                            .withParameter(LootContextParams.ORIGIN, entity.position())
                            .create(LootContextParamSets.COMMAND);
                    LootContext ctx = new LootContext.Builder(params).create(Optional.empty());
                    return condition.test(ctx);
                };
            }
        }
        List<Entity> entities_candidate = TargetSelector.getTargettableEntitiesWithinAABB(level, user,
                user.getBoundingBox().inflate(range.x / 2, range.y / 2, range.z / 2), TargetSelector.getResolvedReach(user) + range.length() / 2);
        var success = false;
        for (var candidate: entities_candidate) {
            if (candidate instanceof LivingEntity livingCandidate) {
                if (examine.apply(livingCandidate)) {
                    success |= livingCandidate.addEffect(new MobEffectInstance(effect_inst.get(), duration, amplifier, ambient, visible, showIcon), user);
                }
            }
        }
        return success;
    }
}
