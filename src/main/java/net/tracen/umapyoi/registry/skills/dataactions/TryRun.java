package net.tracen.umapyoi.registry.skills.dataactions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.tracen.umapyoi.Umapyoi;
import net.tracen.umapyoi.registry.skills.DataUmaSkill;

import java.util.List;

public class TryRun implements IAction {
    private List<IAction> actions;
    public static MapCodec<IAction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.list(DataUmaSkill.DISPATCH_CODEC).fieldOf("actions").forGetter(r -> ((TryRun) r).actions)
    ).apply(instance, TryRun::new));

    public TryRun(List<IAction> action) {
        this.actions = action;
    }

    @Override
    public ResourceLocation getIdentifier() {
        return ResourceLocation.fromNamespaceAndPath(Umapyoi.MODID, "try_run");
    }

    @Override
    public boolean execute(DataUmaSkill skill, Level level, LivingEntity user) {
        for (var action: actions) {
            if (!action.execute(skill, level, user)) break;;
        }
        return true;
    }
}
