package net.tracen.umapyoi.recipe.predicates;

import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import net.tracen.umapyoi.item.ItemRegistry;
import net.tracen.umapyoi.item.data.DataComponentsTypeRegistry;

public class CostumePredicate {
    public static ItemPredicate build(ItemLike item, ResourceLocation rl) {
        return ItemPredicate.Builder.item().of(item)
                .hasComponents(DataComponentPredicate.builder().expect(DataComponentsTypeRegistry.COSMETIC_DATA.get(), rl).build())
                .build();
    }

    public static ItemPredicate build(ResourceLocation rl) {
        return build(ItemRegistry.UMA_COSTUME.get(), rl);
    }
}
