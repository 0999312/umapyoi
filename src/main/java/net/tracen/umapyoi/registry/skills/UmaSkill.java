package net.tracen.umapyoi.registry.skills;

import net.minecraft.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.tracen.umapyoi.Umapyoi;
import net.tracen.umapyoi.registry.UmaSkillRegistry;

public class UmaSkill{
    private final SkillType type;
    private final int requiredWisdom;
    private final int actionPoint;
    private final int level;
    private final SoundEvent sound;
    private final ResourceLocation upperSkill;
    private final boolean inheritable;
    private String descriptionId;

    public static final ResourceKey<Registry<UmaSkill>> REGISTRY_KEY = ResourceKey
            .createRegistryKey(ResourceLocation.fromNamespaceAndPath(Umapyoi.MODID, "skill"));

    public UmaSkill(Builder builder) {
        this.type = builder.type;
        this.requiredWisdom = builder.requiredWisdom;
        this.level = builder.level;
        this.actionPoint = builder.actionPoint;
        this.sound = builder.sound;
        this.upperSkill = builder.upperSkill;
        this.inheritable = builder.inheritable;
    }

    public SkillType getType() {
        return type;
    }

    public int getRequiredWisdom() {
        return requiredWisdom;
    }
    
    public int getSkillLevel() {
        return level;
    }

    public int getActionPoint() {
        return actionPoint;
    }

    public Component getDescription(HolderLookup.Provider provider) {
        return Component.translatable(this.getDescriptionId(provider));
    }

    protected String getOrCreateDescriptionId(HolderLookup.Provider provider) {
        if (this.descriptionId == null) {
            this.descriptionId = Util.makeDescriptionId("uma_skill", UmaSkillRegistry.GLOBAL.getKey(provider, this));
        }
        return this.descriptionId;
    }

    public String getDescriptionId(HolderLookup.Provider provider) {
        return this.getOrCreateDescriptionId(provider);
    }

    public Component getDescriptionDetail(HolderLookup.Provider provider) {
        return Component.translatable(this.getDetailDescriptionId(provider));
    }

    protected String getOrCreateDescriptionDetail(HolderLookup.Provider provider) {
        return this.getDescriptionId(provider)+".desc";
    }

    public String getDetailDescriptionId(HolderLookup.Provider provider) {
        return this.getOrCreateDescriptionDetail(provider);
    }

    public void applySkill(Level level, LivingEntity user) {
        Umapyoi.getLogger().error("Wait, {} is an empty skill! Call the dev!", UmaSkillRegistry.GLOBAL.getKey(level.registryAccess(), this));
    }

    public SoundEvent getSound() {
        return sound;
    }

    public ResourceLocation getUpperSkill() {
        return upperSkill;
    }
    
    public boolean isInheritable() {
		return inheritable;
	}

	public static class Builder {
        private SkillType type = SkillType.BUFF;
        private int requiredWisdom = 0;
        private int actionPoint = 200;
        private int level = 1;
        private SoundEvent sound = SoundEvents.PLAYER_ATTACK_SWEEP;
        private ResourceLocation upperSkill;
        private boolean inheritable = true;
        public Builder type(SkillType type) {
            this.type = type;
            return this;
        }

        public Builder requiredWisdom(int requiredWisdom) {
            this.requiredWisdom = requiredWisdom;
            return this;
        }

        public Builder sound(SoundEvent sound) {
            this.sound = sound;
            return this;
        }

        public Builder actionPoint(int ap) {
            this.actionPoint = ap;
            return this;
        }
        
        public Builder level(int level) {
            this.level = level;
            return this;
        }
        
        public Builder nonInheritable() {
            this.inheritable = false;
            return this;
        }

        public Builder upperSkill(ResourceLocation upperSkill) {
            this.upperSkill = upperSkill;
            return this;
        }
    }

}
