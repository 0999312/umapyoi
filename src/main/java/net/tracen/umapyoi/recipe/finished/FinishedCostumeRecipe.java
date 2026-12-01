package net.tracen.umapyoi.recipe.finished;

import com.google.gson.JsonObject;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;

import javax.annotation.Nullable;

public record FinishedCostumeRecipe(FinishedRecipe wrapper, ResourceLocation rid, RecipeSerializer<?> type)
        implements FinishedRecipe {
    @Nullable
    @Override
    public ResourceLocation getAdvancementId() {
        return wrapper.getAdvancementId();
    }

    @Nullable
    @Override
    public JsonObject serializeAdvancement() {
        return wrapper.serializeAdvancement();
    }

    @Override
    public RecipeSerializer<?> getType() {
        return type;
    }

    @Override
    public ResourceLocation getId() {
        return wrapper.getId();
    }

    @Override
    public void serializeRecipeData(JsonObject pJson) {
        wrapper.serializeRecipeData(pJson);
        pJson.addProperty("cosmetic", rid.toString());
    }
}
