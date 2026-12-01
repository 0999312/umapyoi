package net.tracen.umapyoi.recipe.finished;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.tracen.umapyoi.item.ItemRegistry;
import net.tracen.umapyoi.recipe.ShapedCostumeRecipe;
import org.jetbrains.annotations.Nullable;

public class FinishedShapedCostumeRecipeBuilder extends ShapedRecipeBuilder {
    public ResourceLocation costumeID;
    public FinishedShapedCostumeRecipeBuilder(RecipeCategory category, ItemStack result, ResourceLocation cid) {
        super(category, result);
        this.costumeID = cid;
    }

    public static FinishedShapedCostumeRecipeBuilder shaped(RecipeCategory category, ResourceLocation cid) {
        return new FinishedShapedCostumeRecipeBuilder(category, new ItemStack(ItemRegistry.UMA_COSTUME.get()), cid);
    }

    public static FinishedShapedCostumeRecipeBuilder shaped(RecipeCategory category, int count, ResourceLocation cid) {
        return new FinishedShapedCostumeRecipeBuilder(category, new ItemStack(ItemRegistry.UMA_COSTUME.get(), count), cid);
    }

    public static FinishedShapedCostumeRecipeBuilder shaped(RecipeCategory category, ItemLike result, ResourceLocation cid) {
        return new FinishedShapedCostumeRecipeBuilder(category, new ItemStack(result), cid);
    }

    public static FinishedShapedCostumeRecipeBuilder shaped(RecipeCategory category, ItemLike result, int count, ResourceLocation cid) {
        return new FinishedShapedCostumeRecipeBuilder(category, new ItemStack(result, count), cid);
    }

    public static FinishedShapedCostumeRecipeBuilder shaped(RecipeCategory p_252339_, ItemStack result, ResourceLocation cid) {
        return new FinishedShapedCostumeRecipeBuilder(p_252339_, result, cid);
    }

    @Override
    public void save(RecipeOutput recipeOutput, ResourceLocation id) {
        super.save(new RecipeOutput() {
            @Override
            public Advancement.Builder advancement() {
                return recipeOutput.advancement();
            }

            @Override
            public void accept(ResourceLocation resourceLocation, Recipe<?> recipe, @Nullable AdvancementHolder advancementHolder, ICondition... iConditions) {
                if (recipe instanceof ShapedRecipe sr) {
                    recipeOutput.accept(resourceLocation, new ShapedCostumeRecipe(sr, costumeID), advancementHolder, iConditions);
                    return;
                }
                throw new ClassCastException("Recipe given is not an Shaped Recipe.");
            }
        }, id);
    }

    @Override
    public void save(RecipeOutput recipeOutput) {
        save(recipeOutput, costumeID);
    }
}
