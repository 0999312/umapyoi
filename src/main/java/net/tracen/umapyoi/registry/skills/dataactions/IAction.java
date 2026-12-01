package net.tracen.umapyoi.registry.skills.dataactions;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.tracen.umapyoi.Umapyoi;
import net.tracen.umapyoi.registry.skills.DataUmaSkill;

public interface IAction {
    ResourceLocation getIdentifier();

    ResourceKey<Registry<Codec<IAction>>> REGISTRY_KEY = ResourceKey
            .createRegistryKey(new ResourceLocation(Umapyoi.MODID, "action_handler"));

    boolean execute(DataUmaSkill skill, Level level, LivingEntity user);
}
