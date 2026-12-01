package net.tracen.umapyoi.compat.jei.interpreter;

import mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.world.item.ItemStack;
import net.tracen.umapyoi.registry.factors.UmaFactorStack;
import net.tracen.umapyoi.utils.UmaFactorUtils;

public class FactorShardInterpreter implements IIngredientSubtypeInterpreter<ItemStack> {
    @Override
    public String apply(ItemStack ingredient, UidContext context) {
        var tag = ingredient.getOrCreateTag();
        var factors = tag.contains("factors") ? UmaFactorUtils.deserializeNBT(tag.getCompound("factors")) : null;
        return factors == null ? "null" :
                String.join("_", factors.stream().sorted(UmaFactorStack.UmaFactorStackComparator.INSTANCE)
                .map(UmaFactorStack::toString)
                .toList());
    }
}
