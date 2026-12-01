package net.tracen.umapyoi.compat.jei.interpreter;

import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.tracen.umapyoi.item.data.DataComponentsTypeRegistry;
import net.tracen.umapyoi.item.data.DataLocation;
import net.tracen.umapyoi.registry.factors.UmaFactorStack;
import net.tracen.umapyoi.utils.UmaFactorUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

public class FactorInterpreter implements ISubtypeInterpreter<ItemStack> {
    public record FactorRecord(@Nullable ResourceLocation rl, @Nullable List<UmaFactorStack> factors) {
        @Override
        public int hashCode() {
            return Objects.hashCode(rl) * 31 + Objects.hashCode(factors);
        }

        @Override
        public boolean equals(Object obj) {
            if (!(obj instanceof FactorRecord(ResourceLocation rl1, List<UmaFactorStack> factors1))) return false;
            if (!Objects.equals(rl, rl1)) return false;
            return Objects.equals(factors, factors1);
        }

        @Override
        public @NotNull String toString() {
            return String.format("%s_%s",
                    rl == null ? "null" : rl.toString(),
                    factors == null ? "null" : String.format("[%s]", String.join("_",
                                    factors.stream().map(UmaFactorStack::toString).toList()
                    ))
            );
        }
    }

    public FactorRecord getTypicalRecord(ItemStack stack) {
        var location = Optional.ofNullable(stack.get(DataComponentsTypeRegistry.DATA_LOCATION)).map(DataLocation::name).orElse(null);
        var factors = Optional.ofNullable(stack.get(DataComponentsTypeRegistry.FACTOR_DATA))
                .map(UmaFactorUtils::deserializeData).map(Collection::stream)
                .map(l -> l.sorted(UmaFactorStack.UmaFactorStackComparator.INSTANCE))
                .map(Stream::toList).orElse(null);
        return new FactorRecord(location, factors);
    }

    @Override
    public @Nullable Object getSubtypeData(ItemStack ingredient, UidContext context) {
        return getTypicalRecord(ingredient);
    }

    @Override
    public String getLegacyStringSubtypeInfo(ItemStack ingredient, UidContext context) {
        return getTypicalRecord(ingredient).toString();
    }
}
