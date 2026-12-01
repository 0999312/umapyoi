package net.tracen.umapyoi.recipe.predicates;

import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import net.tracen.umapyoi.item.ItemRegistry;

public class CostumePredicate {
    public static ItemPredicate build(ItemLike item, ResourceLocation rl) {
        var tag = new CompoundTag();
        tag.putString("cosmetic", rl.toString());
        return ItemPredicate.Builder.item().of(item)
                .hasNbt(tag)
                .build();
    }

    public static ItemPredicate build(ResourceLocation rl) {
        return build(ItemRegistry.UMA_COSTUME.get(), rl);
    }
}
