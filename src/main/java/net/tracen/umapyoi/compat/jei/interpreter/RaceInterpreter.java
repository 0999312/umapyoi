package net.tracen.umapyoi.compat.jei.interpreter;

import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.tracen.umapyoi.item.data.DataComponentsTypeRegistry;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class RaceInterpreter implements ISubtypeInterpreter<ItemStack> {
    @Override
    public @Nullable Object getSubtypeData(ItemStack ingredient, UidContext context) {
        return ingredient.get(DataComponentsTypeRegistry.RACE_DATA);
    }

    @Override
    public String getLegacyStringSubtypeInfo(ItemStack ingredient, UidContext context) {
        return Optional.ofNullable(ingredient.get(DataComponentsTypeRegistry.RACE_DATA)).map(ResourceLocation::toString).orElse("");
    }
}
