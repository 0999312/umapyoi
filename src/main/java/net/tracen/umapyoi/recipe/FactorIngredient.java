package net.tracen.umapyoi.recipe;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.IIngredientSerializer;
import net.minecraftforge.registries.ForgeRegistries;
import net.tracen.umapyoi.item.ItemRegistry;
import net.tracen.umapyoi.registry.UmaFactorRegistry;
import net.tracen.umapyoi.registry.factors.FactorType;
import net.tracen.umapyoi.registry.factors.UmaFactorStack;
import net.tracen.umapyoi.registry.umadata.UmaData;
import net.tracen.umapyoi.utils.UmaFactorUtils;

import javax.annotation.CheckForNull;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class FactorIngredient extends Ingredient {
    private final Set<Item> items;
    public FactorIngredient(Set<Item> items) {
        super(items.stream().map(ItemStack::new).map(Ingredient.ItemValue::new));
        this.items = items;
    }

    public static FactorIngredient of() {
        return new FactorIngredient(Set.of(ItemRegistry.UMA_FACTOR_ITEM.get()));
    }

    @Override
    public ItemStack[] getItems() {
        return UmaFactorRegistry.REGISTRY.get().getValues().stream()
                .filter(f -> !(f == UmaFactorRegistry.SKILL_FACTOR.get() || f.getFactorType() == FactorType.UNIQUE))
                .flatMap(f -> IntStream.rangeClosed(1, f.getFactorType().getMaxLevel()).mapToObj(i -> new UmaFactorStack(f, i)))
                .flatMap(st -> items.stream().map(ItemStack::new).map(s -> {
                    s.getOrCreateTag().putString("name", UmaData.DEFAULT_UMA_ID.toString());
                    s.getOrCreateTag().put("factors", UmaFactorUtils.serializeNBT(List.of(st)));
                    return s;
                }))
                .toArray(ItemStack[]::new);
    }

    @Override
    public boolean test(@CheckForNull ItemStack pStack) {
        if (pStack == null) return false;
        return items.stream().anyMatch(pStack::is);
    }

    @Override
    public JsonElement toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("type", CraftingHelper.getID(Serializer.INSTANCE).toString());
        if (items.size() == 1) {
            json.addProperty("item", ForgeRegistries.ITEMS.getKey(items.iterator().next()).toString());
        } else {
            JsonArray items = new JsonArray();
            // ensure the order of items in the set is deterministic when saved to JSON
            this.items.stream().map(ForgeRegistries.ITEMS::getKey).sorted().forEach(name -> items.add(name.toString()));
            json.add("items", items);
        }
        return json;
    }

    @Override
    public IIngredientSerializer<? extends Ingredient> getSerializer() {
        return super.getSerializer();
    }

    @Override
    public boolean isSimple() {
        return super.isSimple();
    }

    public static class Serializer implements IIngredientSerializer<FactorIngredient> {
        public static final Serializer INSTANCE = new Serializer();

        @Override
        public FactorIngredient parse(FriendlyByteBuf buffer) {
            Set<Item> items = Stream.generate(() -> buffer.readRegistryIdUnsafe(ForgeRegistries.ITEMS))
                    .limit(buffer.readVarInt()).collect(Collectors.toSet());
            return new FactorIngredient(items);
        }

        @Override
        public FactorIngredient parse(JsonObject json) {
            // parse items
            Set<Item> items;
            if (json.has("item"))
                items = Set.of(CraftingHelper.getItem(GsonHelper.getAsString(json, "item"), true));
            else if (json.has("items")) {
                ImmutableSet.Builder<Item> builder = ImmutableSet.builder();
                JsonArray itemArray = GsonHelper.getAsJsonArray(json, "items");
                for (int i = 0; i < itemArray.size(); i++) {
                    builder.add(CraftingHelper.getItem(GsonHelper.convertToString(itemArray.get(i), "items[" + i + ']'),
                            true));
                }
                items = builder.build();
            } else {
                items = Set.of(ItemRegistry.BLANK_UMA_SOUL.get());
            }
            return new FactorIngredient(items);
        }

        @Override
        public void write(FriendlyByteBuf buffer, FactorIngredient ingredient) {
            buffer.writeVarInt(ingredient.items.size());
            for (Item item : ingredient.items)
                buffer.writeRegistryIdUnsafe(ForgeRegistries.ITEMS, item);
        }

    }
}
