package net.tracen.umapyoi.registry.skills;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import net.tracen.umapyoi.Umapyoi;
import net.tracen.umapyoi.registry.skills.dataactions.ActionRegistry;
import net.tracen.umapyoi.registry.skills.dataactions.IAction;
import net.tracen.umapyoi.registry.skills.dataactions.UnknownAction;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Function;

public class DataUmaSkill extends UmaSkill {
    public static final ResourceKey<Registry<UmaSkill>> REGISTRY_KEY = ResourceKey
            .createRegistryKey(new ResourceLocation(Umapyoi.MODID, "skills"));
    public static Codec<IAction> DISPATCH_CODEC = ResourceLocation.CODEC.dispatch("type",
            IAction::getIdentifier,
            r ->
                    Optional.ofNullable(ActionRegistry.REGISTRY.get().getValue(r)).orElse(
                            ActionRegistry.UNKNOWN_ACTION.get().xmap(i -> {
                                ((UnknownAction) i).SetLocation(r);
                                return i;
                            }, Function.identity())
                    )
    );

    public record PassiveModifier(Attribute attribute, AttributeModifier modifier) {
        public static Codec<PassiveModifier> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        UUIDUtil.CODEC.optionalFieldOf("uuid").forGetter(m -> Optional.of(m.modifier().getId())),
                        ResourceLocation.CODEC.fieldOf("id").forGetter(m -> ResourceLocation.tryParse(m.modifier.getName())),
                        ResourceLocation.CODEC.xmap(
                                ForgeRegistries.ATTRIBUTES::getValue,
                                ForgeRegistries.ATTRIBUTES::getKey
                        ).fieldOf("attribute").forGetter(PassiveModifier::attribute),
                        Codec.DOUBLE.fieldOf("amount").forGetter(p -> p.modifier().getAmount()),
                        Codec.STRING.xmap(s -> AttributeModifier.Operation.valueOf(s.toUpperCase()), s -> s.name().toLowerCase()).fieldOf("operation").forGetter(p -> p.modifier().getOperation())
                ).apply(instance, (uid, id, attr, val, op) -> {
                    var uuid = uid.orElseGet(() -> UUID.nameUUIDFromBytes(id.toString().getBytes(StandardCharsets.UTF_8)));
                    var modifier = new AttributeModifier(uuid, id.toString(), val, op);
                    return new PassiveModifier(attr, modifier);
                })
        );
    }

    public record PassiveDescriber(ResourceLocation predicate,
                                  boolean inverted,
                                  List<PassiveModifier> modifiers
    ) {
        public static Codec<PassiveDescriber> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        ResourceLocation.CODEC.optionalFieldOf("predicate").forGetter(t -> Optional.ofNullable(t.predicate)),
                        Codec.BOOL.optionalFieldOf("inverted", false).forGetter(t -> t.inverted),
                        Codec.list(PassiveModifier.CODEC).fieldOf("modifiers").forGetter(t -> t.modifiers)
                ).apply(instance, (p, i, m) -> new PassiveDescriber(p.orElse(null), i, m))
        );
    }

    public static final Codec<DataUmaSkill> DCODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.STRING.xmap(s -> SkillType.valueOf(s.toUpperCase()), s -> s.name().toLowerCase()).fieldOf("type").forGetter(DataUmaSkill::getType),
                    Codec.INT.optionalFieldOf("required_wisdom", 0).forGetter(DataUmaSkill::getRequiredWisdom),
                    Codec.INT.fieldOf("action_point").forGetter(DataUmaSkill::getActionPoint),
                    Codec.INT.fieldOf("level").forGetter(DataUmaSkill::getSkillLevel),
                    ResourceLocation.CODEC.optionalFieldOf("sound", new ResourceLocation("minecraft:entity.player.attack.sweep")).forGetter(s -> s.getSound().getLocation()),
                    ResourceLocation.CODEC.optionalFieldOf("upper_skill").forGetter(s -> Optional.ofNullable(s.getUpperSkill())),
                    Codec.BOOL.optionalFieldOf("inheritable", true).forGetter(DataUmaSkill::isInheritable),
                    Codec.list(DISPATCH_CODEC).optionalFieldOf("actions").forGetter(s -> Optional.ofNullable(s.actions)),
                    Codec.list(PassiveDescriber.CODEC).optionalFieldOf("passive_action").forGetter(s -> Optional.ofNullable(s.passiveDescribers))
            ).apply(instance, (type, w, ap, l, s, us, i, action, passive) -> {
                var builder = new Builder()
                        .type(type)
                        .requiredWisdom(w)
                        .actionPoint(ap)
                        .level(l)
                        .sound(Objects.requireNonNullElseGet(ForgeRegistries.SOUND_EVENTS.getValue(s), () -> {
                            Umapyoi.getLogger().warn("Sound event {} not found!", s);
                            return SoundEvents.PLAYER_ATTACK_SWEEP;
                        }));
                us.ifPresent(builder::upperSkill);
                if (!i) builder.nonInheritable();
                return new DataUmaSkill(builder, action.orElse(null), passive.orElse(null));
            })
    );

    public static final Codec<UmaSkill> CODEC = DCODEC.xmap(s -> s, s -> (DataUmaSkill) s);

    protected List<IAction> actions;
    public List<PassiveDescriber> passiveDescribers;

    public DataUmaSkill(Builder builder, List<IAction> actions, List<PassiveDescriber> passives) {
        super(builder);
        this.actions = actions;
        this.passiveDescribers = passives;
    }

    @Override
    public void applySkill(Level level, LivingEntity user) {
        if (this.getType() == SkillType.PASSIVE) {
            if(user instanceof Player player)
                player.displayClientMessage(Component.translatable("umapyoi.skill.passive"), true);
            return;
        }
        if (actions == null) {
            if(user instanceof Player player)
                player.displayClientMessage(Component.translatable("umapyoi.skill.data.no_action"), true);
            Umapyoi.getLogger().warn("Skill has no action!");
            return;
        }
        if (level.getServer() == null) {
            Umapyoi.getLogger().error("Critical error: skill are executed in clietn side!");
            return;
        }
        for (var act: actions) {
            if (!act.execute(this, level, user)) {
                break;
            }
        }
    }
}
