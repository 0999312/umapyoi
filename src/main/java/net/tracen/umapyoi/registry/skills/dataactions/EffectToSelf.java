package net.tracen.umapyoi.registry.skills.dataactions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.tracen.umapyoi.Umapyoi;
import net.tracen.umapyoi.registry.skills.DataUmaSkill;

public class EffectToSelf implements IAction {
    public static MapCodec<IAction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    ResourceLocation.CODEC.fieldOf("effect").forGetter(e -> ((EffectToSelf) e).effect),
                    Codec.INT.fieldOf("duration").forGetter(e -> ((EffectToSelf) e).duration),
                    Codec.intRange(-1, 255).fieldOf("amplifier").forGetter(e -> ((EffectToSelf) e).amplifier),
                    Codec.BOOL.optionalFieldOf("ambient", false).forGetter(e -> ((EffectToSelf) e).ambient),
                    Codec.BOOL.optionalFieldOf("visible", true).forGetter(e -> ((EffectToSelf) e).visible),
                    Codec.BOOL.optionalFieldOf("show_icon", true).forGetter(e -> ((EffectToSelf) e).showIcon)
            ).apply(instance, EffectToSelf::new)
    );

    private ResourceLocation effect;
    private int duration;
    private int amplifier;
    private boolean ambient;
    private boolean visible;
    private boolean showIcon;

    public EffectToSelf(ResourceLocation effect, int duration, int amplifier, boolean ambient, boolean visible, boolean showIcon) {
        this.effect = effect;
        this.duration = duration;
        this.amplifier = amplifier;
        this.ambient = ambient;
        this.visible = visible;
        this.showIcon = showIcon;
    }

    @Override
    public ResourceLocation getIdentifier() {
        return ResourceLocation.fromNamespaceAndPath(Umapyoi.MODID, "effect_to_self");
    }

    @Override
    public boolean execute(DataUmaSkill skill, Level level, LivingEntity user) {
        if (user == null) {
            Umapyoi.getLogger().warn("Error when executing effect_to_self: user is null");
            return false;
        }
        var effect_inst = BuiltInRegistries.MOB_EFFECT.getHolder(effect);
        if (effect_inst.isEmpty()) {
            Umapyoi.getLogger().warn("Error when executing effect_to_self: effect {} not found", effect);
            return false;
        }
        user.addEffect(new MobEffectInstance(effect_inst.get(), duration, amplifier, ambient, visible, showIcon), user);
        return true;
    }
}
