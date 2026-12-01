package net.tracen.umapyoi.registry.skills.dataactions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.tracen.umapyoi.Umapyoi;
import net.tracen.umapyoi.registry.skills.DataUmaSkill;
import net.tracen.umapyoi.utils.UmaStatusUtils;

public record ChangeMotivation(int by) implements IAction {
    public static MapCodec<IAction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.intRange(-4, 4).fieldOf("by").forGetter(i -> ((ChangeMotivation) i).by)
    ).apply(instance, ChangeMotivation::new));

    @Override
    public ResourceLocation getIdentifier() {
        return ResourceLocation.fromNamespaceAndPath(Umapyoi.MODID, "change_motivation");
    }

    @Override
    public boolean execute(DataUmaSkill skill, Level level, LivingEntity user) {
        UmaStatusUtils.changeMotivation(user, by);
        return true;
    }
}
