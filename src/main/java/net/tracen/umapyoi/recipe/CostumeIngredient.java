package net.tracen.umapyoi.recipe;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.IIngredientSerializer;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.ForgeRegistries;
import net.tracen.umapyoi.item.ItemRegistry;
import net.tracen.umapyoi.item.UmaCostumeItem;
import net.tracen.umapyoi.recipe.preview.ClientGetHolderLookup;
import net.tracen.umapyoi.recipe.preview.GenericGetHolderLookup;
import net.tracen.umapyoi.registry.cosmetics.CosmeticData;
import net.tracen.umapyoi.registry.umadata.UmaData;

import javax.annotation.CheckForNull;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CostumeIngredient extends Ingredient {
    private final Set<Item> items;
    private final RequestCostume request;

    public CostumeIngredient(Set<Item> items, RequestCostume request) {
        super(items.stream().map(ItemStack::new).map(Ingredient.ItemValue::new));
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Cannot create a CostumeIngredient with no items");
        }
        this.items = Collections.unmodifiableSet(items);
        this.request = request;
    }

    public static CostumeIngredient of(RequestCostume request) {
        return new CostumeIngredient(Set.of(ItemRegistry.UMA_COSTUME.get()), request);
    }

    @Override
    public ItemStack[] getItems() {
        HolderLookup<CosmeticData> access = null;
        if (FMLEnvironment.dist == Dist.CLIENT) {
            access = ClientGetHolderLookup.getHolderLookup(CosmeticData.REGISTRY_KEY);
        }
        if (access == null) {
            access = GenericGetHolderLookup.getHolderLookup(CosmeticData.REGISTRY_KEY);
        }
        if(access == null) return super.getItems();
        HolderLookup<CosmeticData> finalAccess = access;
        return items.stream().flatMap(item -> UmaCostumeItem.sortedCosmeticDataList(finalAccess).map(
                entry -> {
                    var result = item.getDefaultInstance();
                    result.getOrCreateTag().putString("cosmetic", entry.key().location().toString());
                    return result;
                }
        )).filter(request::test).toArray(ItemStack[]::new);
    }

    @Override
    public boolean test(@CheckForNull ItemStack pStack) {
        if (pStack == null) return false;
        return items.contains(pStack.getItem()) && request.test(pStack);
    }

    @Override
    public boolean isSimple() {
        return false;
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
        json.add("request", this.request.toJson());
        return json;
    }

    @Override
    public IIngredientSerializer<? extends Ingredient> getSerializer() {
        return Serializer.INSTANCE;
    }

    public static class Serializer implements IIngredientSerializer<CostumeIngredient> {
        public static final Serializer INSTANCE = new Serializer();

        @Override
        public CostumeIngredient parse(FriendlyByteBuf buffer) {
            Set<Item> items = Stream.generate(() -> buffer.readRegistryIdUnsafe(ForgeRegistries.ITEMS))
                    .limit(buffer.readVarInt()).collect(Collectors.toSet());
            RequestCostume request = RequestCostume.fromNetwork(buffer);
            return new CostumeIngredient(items, request);
        }

        @Override
        public CostumeIngredient parse(JsonObject json) {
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
                items = Set.of(ItemRegistry.UMA_COSTUME.get());
            }
            var request = RequestCostume.fromJSON(json.getAsJsonObject("request"));
            return new CostumeIngredient(items, request);
        }

        @Override
        public void write(FriendlyByteBuf buffer, CostumeIngredient ingredient) {
            buffer.writeVarInt(ingredient.items.size());
            for (Item item : ingredient.items)
                buffer.writeRegistryIdUnsafe(ForgeRegistries.ITEMS, item);
            ingredient.request.toNetwork(buffer);
        }

    }
}
