package net.tracen.umapyoi.recipe;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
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
import net.tracen.umapyoi.item.SupportCardItem;
import net.tracen.umapyoi.recipe.preview.ClientGetHolderLookup;
import net.tracen.umapyoi.recipe.preview.GenericGetHolderLookup;
import net.tracen.umapyoi.registry.training.card.SupportCard;
import net.tracen.umapyoi.registry.umadata.UmaData;

import javax.annotation.CheckForNull;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SupportCardIngredient extends Ingredient {
    private final Set<Item> items;
    private final RequestCard request;

    public SupportCardIngredient(Set<Item> items, RequestCard request) {
        super(items.stream().map(item -> {
            var stack = new ItemStack(item);
            request.initItemStack(stack);
            return new Ingredient.ItemValue(stack);
        }));
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Cannot create SupportCardIngredient with no items.");
        }
        this.items = Collections.unmodifiableSet(items);
        this.request = request;
    }

    public static ItemStack genData(Item item, String id, SupportCard data) {
        ItemStack result = new ItemStack(item);
        result.getOrCreateTag().putString("support_card", id);
        result.getOrCreateTag().putString("ranking", data.getGachaRanking().name().toLowerCase());
        return result;
    }

    @Override
    public ItemStack[] getItems() {
        HolderLookup<SupportCard> access = null;
        if (FMLEnvironment.dist == Dist.CLIENT) {
            access = ClientGetHolderLookup.getHolderLookup(SupportCard.REGISTRY_KEY);
        }
        if (access == null) {
            access = GenericGetHolderLookup.getHolderLookup(SupportCard.REGISTRY_KEY);
        }
        if(access == null) return super.getItems();
        ArrayList<ItemStack> result = new ArrayList<>();
        HolderLookup<SupportCard> finalAccess = access;
        items.forEach(item ->
            SupportCardItem.sortedCardDataList(finalAccess)
                    .map(entry -> genData(item, entry.key().location().toString(), entry.value()))
                    .filter(request::test)
                    .forEach(result::add)
        );
        return result.toArray(ItemStack[]::new);
    }

    @Override
    public boolean test(@CheckForNull ItemStack input) {
        if (input == null)
            return false;
        return items.contains(input.getItem()) && request.test(input);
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

    public static class Serializer implements IIngredientSerializer<SupportCardIngredient> {
        public static final Serializer INSTANCE = new Serializer();

        @Override
        public SupportCardIngredient parse(FriendlyByteBuf buffer) {
            Set<Item> item = Stream.generate(() -> buffer.readRegistryIdUnsafe(ForgeRegistries.ITEMS))
                    .limit(buffer.readVarInt()).collect(Collectors.toSet());
            var request = RequestCard.fromNetwork(buffer);
            return new SupportCardIngredient(item, request);
        }

        @Override
        public SupportCardIngredient parse(JsonObject json) {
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
                items = Set.of(ItemRegistry.SUPPORT_CARD.get());
            }
            var request = RequestCard.fromJSON(json.getAsJsonObject("request"));
            return new SupportCardIngredient(items, request);
        }

        @Override
        public void write(FriendlyByteBuf buffer, SupportCardIngredient ingredient) {
            buffer.writeVarInt(ingredient.items.size());
            for (Item item : ingredient.items)
                buffer.writeRegistryIdUnsafe(ForgeRegistries.ITEMS, item);
            ingredient.request.toNetwork(buffer);
        }
    }
}
