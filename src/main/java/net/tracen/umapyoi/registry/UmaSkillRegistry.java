package net.tracen.umapyoi.registry;

import java.util.function.Supplier;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryBuilder;
import net.minecraftforge.registries.RegistryObject;
import net.tracen.umapyoi.Umapyoi;
import net.tracen.umapyoi.registry.custom.DatapackProvider;
import net.tracen.umapyoi.registry.custom.DefaultProvider;
import net.tracen.umapyoi.registry.custom.DeferredProvider;
import net.tracen.umapyoi.registry.custom.MapLikeCustomRegistry;
import net.tracen.umapyoi.registry.skills.*;
import net.tracen.umapyoi.registry.skills.passive.PassiveSkill;

public class UmaSkillRegistry {
    public static final DeferredRegister<UmaSkill> SKILLS = DeferredRegister.create(UmaSkill.REGISTRY_KEY,
            Umapyoi.MODID);

    public static final Supplier<IForgeRegistry<UmaSkill>> REGISTRY = SKILLS.makeRegistry(RegistryBuilder::new);

    public static final RegistryObject<UmaSkill> BASIC_PACE = SKILLS.register("basic_pace",
            () -> new SpeedSkill(new UmaSkill.Builder().level(1).type(SkillType.BUFF), 400));

    public static final RegistryObject<UmaSkill> LAST_LEG = SKILLS.register("last_leg",
            () -> new LastLegSkill(new UmaSkill.Builder().level(1).upperSkill(new ResourceLocation(Umapyoi.MODID, "heart_and_soul")).type(SkillType.BUFF).actionPoint(400).requiredWisdom(2), 
                    100));
    public static final RegistryObject<UmaSkill> HEART_AND_SOUL = SKILLS.register("heart_and_soul",
            () -> new LastLegSkill(new UmaSkill.Builder().level(2).type(SkillType.BUFF).actionPoint(900).requiredWisdom(4), 
                    100));

    public static final RegistryObject<UmaSkill> DEEP_BREATHS = SKILLS.register("deep_breaths",
            () -> new HealSkill(new UmaSkill.Builder().level(1).upperSkill(new ResourceLocation(Umapyoi.MODID, "cooldown")).type(SkillType.HEAL).actionPoint(400).requiredWisdom(2)));
    public static final RegistryObject<UmaSkill> COOLDOWN = SKILLS.register("cooldown",
            () -> new HealSkill(new UmaSkill.Builder().level(2).type(SkillType.HEAL).actionPoint(900).requiredWisdom(4)));
    
    public static final RegistryObject<UmaSkill> LOW_HEALTH_HEAL = SKILLS.register("low_health_heal",
            () -> new LowHealthHealSkill(new UmaSkill.Builder().level(1).upperSkill(new ResourceLocation(Umapyoi.MODID, "adv_low_health_heal")).type(SkillType.HEAL).actionPoint(400).requiredWisdom(2)));
    public static final RegistryObject<UmaSkill> ADV_LOWHEALTH_HEAL = SKILLS.register("adv_low_health_heal",
            () -> new LowHealthHealSkill(new UmaSkill.Builder().level(2).type(SkillType.HEAL).actionPoint(900).requiredWisdom(4)));
    
    public static final RegistryObject<UmaSkill> LOW_HEALTH_BUFF = SKILLS.register("low_health_buff",
            () -> new LowHealthBuffSkill(new UmaSkill.Builder().level(1).upperSkill(new ResourceLocation(Umapyoi.MODID, "adv_low_health_buff")).type(SkillType.BUFF).actionPoint(400).requiredWisdom(2)));
    public static final RegistryObject<UmaSkill> ADV_LOWHEALTH_BUFF = SKILLS.register("adv_low_health_buff",
            () -> new LowHealthBuffSkill(new UmaSkill.Builder().level(2).type(SkillType.BUFF).actionPoint(900).requiredWisdom(4)));
    
    
    public static final RegistryObject<UmaSkill> NUTRITIONAL_SUPPLEMENTS = SKILLS.register("nutritional_supplements",
            () -> new NutritionalSupplementsSkill(new UmaSkill.Builder().level(1).upperSkill(new ResourceLocation(Umapyoi.MODID, "big_eater")).type(SkillType.HEAL).actionPoint(600).requiredWisdom(3)));
    public static final RegistryObject<UmaSkill> BIG_EATER = SKILLS.register("big_eater",
            () -> new NutritionalSupplementsSkill(new UmaSkill.Builder().level(2).type(SkillType.HEAL).actionPoint(1000).requiredWisdom(5)));

    public static final RegistryObject<UmaSkill> SERENE = SKILLS.register("serene",
            () -> new SereneSkill(new UmaSkill.Builder().level(1).type(SkillType.HEAL).actionPoint(300).requiredWisdom(2)));
    
    public static final RegistryObject<UmaSkill> STEEL_WILL = SKILLS.register("steel_will",
            () -> new SteelWillSkill(new UmaSkill.Builder().level(2).type(SkillType.HEAL).actionPoint(1200).requiredWisdom(8).nonInheritable()));
    
    public static final RegistryObject<UmaSkill> MOUNTAIN_CLIMBER = SKILLS.register("mountain_climber",
            () -> new PassiveSkill(new UmaSkill.Builder().level(1).requiredWisdom(2)));
    
    public static final RegistryObject<UmaSkill> DIG_SPEED = SKILLS.register("dig_speed",
            () -> new PassiveSkill(new UmaSkill.Builder().level(1).requiredWisdom(2)));
    
    public static final RegistryObject<UmaSkill> TURF_RUNNER = SKILLS.register("turf_runner",
            () -> new PassiveSkill(new UmaSkill.Builder().level(1).requiredWisdom(2)));
    
    public static final RegistryObject<UmaSkill> DIRT_RUNNER = SKILLS.register("dirt_runner",
            () -> new PassiveSkill(new UmaSkill.Builder().level(1).requiredWisdom(2)));

    public static final RegistryObject<UmaSkill> SNOW_RUNNER = SKILLS.register("snow_runner",
            () -> new PassiveSkill(new UmaSkill.Builder().level(1).requiredWisdom(2)));
    
    public static final RegistryObject<UmaSkill> RAPID = SKILLS.register("rapid",
            () -> new DivineSpeedSkill(new UmaSkill.Builder().level(1).requiredWisdom(2).upperSkill(new ResourceLocation(Umapyoi.MODID, "divine_speed")).type(SkillType.BUFF), 200));
    
    public static final RegistryObject<UmaSkill> DIVINE_SPEED = SKILLS.register("divine_speed",
            () -> new DivineSpeedSkill(new UmaSkill.Builder().level(2).requiredWisdom(5).actionPoint(900).type(SkillType.BUFF), 400));
    
    public static final RegistryObject<UmaSkill> TOP_UMAMUSUME = SKILLS.register("top_umamusme",
            () -> new TopUmamusumeSkill(new UmaSkill.Builder().level(3).type(SkillType.BUFF).actionPoint(1200).requiredWisdom(8).nonInheritable()));
    
    public static final RegistryObject<UmaSkill> INQUISITIVE_MIND = SKILLS.register("inquisitive_mind",
            () -> new PassiveSkill(new UmaSkill.Builder().level(1).requiredWisdom(2)));
    
    public static final RegistryObject<UmaSkill> TETHER = SKILLS.register("tether",
            () -> new TetherSkill(new UmaSkill.Builder().level(1).upperSkill(new ResourceLocation(Umapyoi.MODID, "dominator")).type(SkillType.HINDER).actionPoint(400).requiredWisdom(2)));
    public static final RegistryObject<UmaSkill> DOMINATOR = SKILLS.register("dominator",
            () -> new TetherSkill(new UmaSkill.Builder().level(2).type(SkillType.HINDER).actionPoint(900).requiredWisdom(4)));

    public static final MapLikeCustomRegistry<ResourceLocation, UmaSkill> GLOBAL = new MapLikeCustomRegistry<>(new DeferredProvider<>(REGISTRY), new DatapackProvider<>(DataUmaSkill.REGISTRY_KEY), new DefaultProvider<>(() -> new ResourceLocation(Umapyoi.MODID, "basic_pace"), BASIC_PACE));
}
