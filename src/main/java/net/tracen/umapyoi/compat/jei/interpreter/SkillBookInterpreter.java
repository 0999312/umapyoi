package net.tracen.umapyoi.compat.jei.interpreter;

import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.tracen.umapyoi.item.data.DataComponentsTypeRegistry;
import net.tracen.umapyoi.item.data.DataLocation;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class SkillBookInterpreter implements ISubtypeInterpreter<ItemStack> {
    @Override
    public @Nullable Object getSubtypeData(ItemStack ingredient, UidContext context) {
        return Optional.ofNullable(ingredient.get(DataComponentsTypeRegistry.DATA_LOCATION)).map(DataLocation::name).orElse(null);
    }

    @Override
    public String getLegacyStringSubtypeInfo(ItemStack ingredient, UidContext context) {
        return Optional.ofNullable(ingredient.get(DataComponentsTypeRegistry.DATA_LOCATION)).map(DataLocation::name).map(ResourceLocation::toString).orElse("");
    }
}
