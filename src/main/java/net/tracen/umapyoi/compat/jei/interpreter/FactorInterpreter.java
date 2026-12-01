package net.tracen.umapyoi.compat.jei.interpreter;

import mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.tracen.umapyoi.registry.factors.UmaFactorStack;
import net.tracen.umapyoi.utils.UmaFactorUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

public class FactorInterpreter implements IIngredientSubtypeInterpreter<ItemStack> {
    public record FactorRecord(@Nullable ResourceLocation rl, @Nullable List<UmaFactorStack> factors) {
        @Override
        public int hashCode() {
            return Objects.hashCode(rl) * 31 + Objects.hashCode(factors);
        }

        @Override
        public boolean equals(Object obj) {
            if (!(obj instanceof FactorRecord record)) return false;
            if (!Objects.equals(rl, record.rl)) return false;
            return Objects.equals(factors, record.factors);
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


    @Override
    public String apply(ItemStack ingredient, UidContext context) {
        var tag = ingredient.getOrCreateTag();
        var rl = tag.contains("name") ? new ResourceLocation(tag.getString("name")) : null;
        var factors = tag.contains("factors") ? UmaFactorUtils.deserializeNBT(tag.getCompound("factors")) : null;
        return new FactorRecord(rl, factors != null ? factors.stream().sorted(UmaFactorStack.UmaFactorStackComparator.INSTANCE).toList() : null).toString();
    }
}
