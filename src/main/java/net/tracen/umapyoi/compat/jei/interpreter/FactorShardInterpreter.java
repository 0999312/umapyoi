package net.tracen.umapyoi.compat.jei.interpreter;

import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.world.item.ItemStack;
import net.tracen.umapyoi.item.data.DataComponentsTypeRegistry;
import net.tracen.umapyoi.registry.factors.UmaFactorStack;
import net.tracen.umapyoi.utils.UmaFactorUtils;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class FactorShardInterpreter implements ISubtypeInterpreter<ItemStack> {
    public Optional<List<UmaFactorStack>> getTypicalRecord(ItemStack stack) {
        var factors = stack.get(DataComponentsTypeRegistry.FACTOR_DATA);
        return Optional.ofNullable(factors).map(UmaFactorUtils::deserializeData).map(l -> l.stream().sorted(UmaFactorStack.UmaFactorStackComparator.INSTANCE).toList());
    }

    @Override
    public @Nullable Object getSubtypeData(ItemStack ingredient, UidContext context) {
        return getTypicalRecord(ingredient);
    }

    @Override
    public String getLegacyStringSubtypeInfo(ItemStack ingredient, UidContext context) {
        return getTypicalRecord(ingredient).map(l -> String.join("_", l.stream().map(UmaFactorStack::toString).toList())).orElse("null");
    }
}
