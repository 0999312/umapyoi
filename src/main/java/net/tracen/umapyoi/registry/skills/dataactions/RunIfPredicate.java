package net.tracen.umapyoi.registry.skills.dataactions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.tracen.umapyoi.Umapyoi;
import net.tracen.umapyoi.registry.skills.DataUmaSkill;

import java.util.List;

public class RunIfPredicate implements IAction {
    private ResourceLocation predicate;
    private List<IAction> actions;
    private boolean inverted;
    public static MapCodec<IAction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("predicate").forGetter(r -> ((RunIfPredicate) r).predicate),
            Codec.list(DataUmaSkill.DISPATCH_CODEC).fieldOf("actions").forGetter(r -> ((RunIfPredicate) r).actions),
            Codec.BOOL.optionalFieldOf("inverted", false).forGetter(r -> ((RunIfPredicate) r).inverted)
    ).apply(instance, RunIfPredicate::new));

    public RunIfPredicate(ResourceLocation predicate, List<IAction> action, boolean inverted) {
        this.predicate = predicate;
        this.actions = action;
        this.inverted = inverted;
    }

    @Override
    public ResourceLocation getIdentifier() {
        return ResourceLocation.fromNamespaceAndPath(Umapyoi.MODID, "run_if_predicate");
    }

    @Override
    public boolean execute(DataUmaSkill skill, Level level, LivingEntity user) {
        if (level == null) {
            Umapyoi.getLogger().warn("Error while running run_if_prediacte: Level is null!");
            return false;
        }
        ResourceKey<LootItemCondition> key = ResourceKey.create(Registries.PREDICATE, predicate);
        LootItemCondition condition = level.getServer()
                .reloadableRegistries()
                .lookup()
                .lookup(Registries.PREDICATE)
                .flatMap(registry -> registry.get(key))
                .map(Holder::value)
                .orElse(null);
        if (condition == null) return inverted;
        LootParams params = new LootParams.Builder((ServerLevel) level)
                .withParameter(LootContextParams.THIS_ENTITY, user)
                .withParameter(LootContextParams.ORIGIN, user.position())
                .create(LootContextParamSets.COMMAND);

        LootContext context = new LootContext.Builder(params).create(null);
        if (condition.test(context) ^ inverted) {
            for (var action: actions) {
                if (!action.execute(skill, level, user)) return false;
            }
        }
        return true;
    }
}
