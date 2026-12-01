package net.tracen.umapyoi.recipe.finished;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import net.tracen.umapyoi.item.ItemRegistry;
import net.tracen.umapyoi.recipe.RecipeSerializerRegistry;

import java.util.function.Consumer;

public class FinishedShapedCostumeRecipeBuilder extends ShapedRecipeBuilder {
    public static ShapedRecipeBuilder shaped(RecipeCategory pCategory, ResourceLocation cid) {
        return shaped(pCategory, ItemRegistry.UMA_COSTUME.get(), cid);
    }

    public static ShapedRecipeBuilder shaped(RecipeCategory pCategory, ResourceLocation cid, int count) {
        return shaped(pCategory, ItemRegistry.UMA_COSTUME.get(), cid, count);
    }

    public static ShapedRecipeBuilder shaped(RecipeCategory pCategory, ItemLike pResult, ResourceLocation cid) {
        return shaped(pCategory, pResult, cid, 1);
    }

    public static FinishedShapedCostumeRecipeBuilder shaped(RecipeCategory pCategory, ItemLike pResult, ResourceLocation cid, int pCount) {
        return new FinishedShapedCostumeRecipeBuilder(pCategory, pResult, pCount, cid);
    }

    public ResourceLocation costumeID;
    public FinishedShapedCostumeRecipeBuilder(RecipeCategory pCategory, ItemLike pResult, int pCount, ResourceLocation cid) {
        super(pCategory, pResult, pCount);
        costumeID = cid;
    }

    @Override
    public void save(Consumer<FinishedRecipe> pFinishedRecipeConsumer, ResourceLocation pRecipeId) {
        super.save((r) -> {
            pFinishedRecipeConsumer.accept(new FinishedCostumeRecipe(r, costumeID, RecipeSerializerRegistry.SHAPED_COSTUME.get()));
        }, pRecipeId);
    }

    @Override
    public void save(Consumer<FinishedRecipe> pFinishedRecipeConsumer) {
        save(pFinishedRecipeConsumer, costumeID);
    }
}
