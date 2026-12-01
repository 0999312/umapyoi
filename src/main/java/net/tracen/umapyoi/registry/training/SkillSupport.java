package net.tracen.umapyoi.registry.training;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.tracen.umapyoi.registry.UmaSkillRegistry;
import net.tracen.umapyoi.registry.skills.UmaSkill;
import net.tracen.umapyoi.utils.UmaSkillUtils;

public class SkillSupport extends TrainingSupport {
    public SkillSupport() {
        super();
    }

    @Override
    public boolean applySupport(ItemStack soul, RandomSource rand, SupportStack stack, HolderLookup.Provider provider) {
        ResourceLocation skill = ResourceLocation.tryParse(stack.getOrCreateTag().getString("skill"));
        if (rand.nextFloat() < (stack.getLevel() * 0.33)) {
                UmaSkillUtils.learnSkill(soul, skill, provider);
                return true;
        }
        return false;
    }

    @Override
    public Component getDescription(SupportStack stack, HolderLookup.Provider provider) {
        ResourceLocation skill = ResourceLocation.tryParse(stack.getOrCreateTag().getString("skill"));
        if (skill != null && UmaSkillRegistry.GLOBAL.containsKey(provider, skill)) {
            UmaSkill result = UmaSkillRegistry.GLOBAL.get(provider, skill);
            return result.getDescription(provider);
        }
        return super.getDescription(stack, provider);
    }
}
