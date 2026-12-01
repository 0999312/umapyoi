package net.tracen.umapyoi.registry.skills.dataactions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.tracen.umapyoi.Umapyoi;


public class ActionRegistry {
    public static final DeferredRegister<MapCodec<IAction>> ACTIONS = DeferredRegister.create(IAction.REGISTRY_KEY,
            Umapyoi.MODID);

    public static final Registry<MapCodec<IAction>> REGISTRY = ACTIONS.makeRegistry(builder -> 
            builder.defaultKey(ResourceLocation.fromNamespaceAndPath(Umapyoi.MODID, "unknown_action")));

    public static final DeferredHolder<MapCodec<IAction>,MapCodec<IAction>> UNKNOWN_ACTION = ACTIONS.register("unknown_action",
            () -> UnknownAction.CODEC);

    public static final DeferredHolder<MapCodec<IAction>,MapCodec<IAction>> EFFECT_TO_SELF = ACTIONS.register("effect_to_self",
            () -> EffectToSelf.CODEC);

    public static final DeferredHolder<MapCodec<IAction>,MapCodec<IAction>> RUN_IF_PREDICATE = ACTIONS.register("run_if_predicate",
            () -> RunIfPredicate.CODEC);

    public static final DeferredHolder<MapCodec<IAction>,MapCodec<IAction>> TRY_RUN = ACTIONS.register("try_run",
            () -> TryRun.CODEC);

    public static final DeferredHolder<MapCodec<IAction>,MapCodec<IAction>> EFFECT_TO_RANGED = ACTIONS.register("effect_to_ranged",
            () -> EffectToRanged.CODEC);

    public static final DeferredHolder<MapCodec<IAction>,MapCodec<IAction>> HEAL_SELF = ACTIONS.register("heal_self", () -> HealSelf.CODEC);

    public static final DeferredHolder<MapCodec<IAction>,MapCodec<IAction>> CHANGE_MOTIVATION = ACTIONS.register("change_motivation", () -> ChangeMotivation.CODEC);
}
