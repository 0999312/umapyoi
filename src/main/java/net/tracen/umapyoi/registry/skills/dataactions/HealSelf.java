package net.tracen.umapyoi.registry.skills.dataactions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.tracen.umapyoi.Umapyoi;
import net.tracen.umapyoi.registry.skills.DataUmaSkill;

public record HealSelf(float amount) implements IAction {
    public static Codec<IAction> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.FLOAT.fieldOf("amount").forGetter(e -> ((HealSelf) e).amount)
    ).apply(instance, HealSelf::new));

    @Override
    public ResourceLocation getIdentifier() {
        return new ResourceLocation(Umapyoi.MODID, "heal_self");
    }

    @Override
    public boolean execute(DataUmaSkill skill, Level level, LivingEntity user) {
        if (user == null) {
            Umapyoi.getLogger().warn("Error when executing effect_to_self: user is null");
            return false;
        }
        user.heal(amount);
        return true;
    }
}
