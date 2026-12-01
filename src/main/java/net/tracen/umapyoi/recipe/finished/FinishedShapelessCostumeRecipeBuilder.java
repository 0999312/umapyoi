package net.tracen.umapyoi.recipe.finished;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import net.tracen.umapyoi.item.ItemRegistry;
import net.tracen.umapyoi.recipe.RecipeSerializerRegistry;

import java.util.function.Consumer;

public class FinishedShapelessCostumeRecipeBuilder extends ShapelessRecipeBuilder {
    public static ShapelessRecipeBuilder shapeless(RecipeCategory pCategory, ResourceLocation cid) {
        return shapeless(pCategory, ItemRegistry.UMA_COSTUME.get(), cid);
    }

    public static ShapelessRecipeBuilder shapeless(RecipeCategory pCategory, ResourceLocation cid, int count) {
        return shapeless(pCategory, ItemRegistry.UMA_COSTUME.get(), cid, count);
    }

    public static ShapelessRecipeBuilder shapeless(RecipeCategory pCategory, ItemLike pResult, ResourceLocation cid) {
        return shapeless(pCategory, pResult, cid, 1);
    }

    public static FinishedShapelessCostumeRecipeBuilder shapeless(RecipeCategory pCategory, ItemLike pResult, ResourceLocation cid, int pCount) {
        return new FinishedShapelessCostumeRecipeBuilder(pCategory, pResult, pCount, cid);
    }

    public ResourceLocation costumeID;
    public FinishedShapelessCostumeRecipeBuilder(RecipeCategory pCategory, ItemLike pResult, int pCount, ResourceLocation cid) {
        super(pCategory, pResult, pCount);
        costumeID = cid;
    }

    @Override
    public void save(Consumer<FinishedRecipe> pFinishedRecipeConsumer, ResourceLocation pRecipeId) {
        super.save((r) -> {
            pFinishedRecipeConsumer.accept(new FinishedCostumeRecipe(r, costumeID, RecipeSerializerRegistry.SHAPELESS_COSTUME.get()));
        }, pRecipeId);
    }

    @Override
    public void save(Consumer<FinishedRecipe> pFinishedRecipeConsumer) {
        save(pFinishedRecipeConsumer, costumeID);
    }
}
