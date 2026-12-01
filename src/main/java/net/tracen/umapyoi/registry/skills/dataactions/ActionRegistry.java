package net.tracen.umapyoi.registry.skills.dataactions;

import com.mojang.serialization.Codec;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryBuilder;
import net.minecraftforge.registries.RegistryObject;
import net.tracen.umapyoi.Umapyoi;

import java.util.function.Supplier;

public class ActionRegistry {
    public static final DeferredRegister<Codec<IAction>> ACTIONS = DeferredRegister.create(IAction.REGISTRY_KEY,
            Umapyoi.MODID);

    public static final Supplier<IForgeRegistry<Codec<IAction>>> REGISTRY = ACTIONS.makeRegistry(RegistryBuilder::new);

    public static final RegistryObject<Codec<IAction>> UNKNOWN_ACTION = ACTIONS.register("unknown_action",
            () -> UnknownAction.CODEC);

    public static final RegistryObject<Codec<IAction>> EFFECT_TO_SELF = ACTIONS.register("effect_to_self",
            () -> EffectToSelf.CODEC);

    public static final RegistryObject<Codec<IAction>> RUN_IF_PREDICATE = ACTIONS.register("run_if_predicate",
            () -> RunIfPredicate.CODEC);

    public static final RegistryObject<Codec<IAction>> TRY_RUN = ACTIONS.register("try_run",
            () -> TryRun.CODEC);

    public static final RegistryObject<Codec<IAction>> EFFECT_TO_RANGED = ACTIONS.register("effect_to_ranged",
            () -> EffectToRanged.CODEC);

    public static final RegistryObject<Codec<IAction>> HEAL_SELF = ACTIONS.register("heal_self", () -> HealSelf.CODEC);

    public static final RegistryObject<Codec<IAction>> CHANGE_MOTIVATION = ACTIONS.register("change_motivation", () -> ChangeMotivation.CODEC);
}
