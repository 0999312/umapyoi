package net.tracen.umapyoi.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.tracen.umapyoi.item.ItemRegistry;
import net.tracen.umapyoi.item.UmaCostumeItem;
import net.tracen.umapyoi.item.data.DataComponentsTypeRegistry;
import net.tracen.umapyoi.registry.cosmetics.CosmeticData;

import java.util.*;
import java.util.stream.Stream;

public class CostumeIngredient implements ICustomIngredient {
    public static final MapCodec<CostumeIngredient> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            BuiltInRegistries.ITEM.byNameCodec().validate(item -> item == Items.AIR ? DataResult.error(() -> "Item must not be minecraft:air") : DataResult.success(item)).optionalFieldOf("item").forGetter(f -> f.items.size() == 1 ? Optional.of(f.items.iterator().next()) : Optional.empty()),
            Codec.list(BuiltInRegistries.ITEM.byNameCodec()).validate(item -> item == Items.AIR ? DataResult.error(() -> "Item must not be minecraft:air") : DataResult.success(item)).optionalFieldOf("items").forGetter(f -> f.items.size() == 1 ? Optional.empty() : Optional.of(new ArrayList<>(f.items))),
            RequestCostume.CODEC.fieldOf("request").forGetter(c -> c.request)
    ).apply(inst, (item, items, request) -> {
        Set<Item> finalItems;
        if (item.isPresent()) {
            finalItems = Set.of(item.get());
        } else if (items.isPresent()) {
            finalItems = new HashSet<>(items.get());
        } else {
            finalItems = Set.of(ItemRegistry.UMA_COSTUME.get());
        }
        return new CostumeIngredient(finalItems, request);
    }));

    public static final StreamCodec<RegistryFriendlyByteBuf, CostumeIngredient> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.registry(Registries.ITEM).apply(ByteBufCodecs.list()), r -> new ArrayList<>(r.items),
            RequestCostume.STREAM_CODEC, r -> r.request,
            (items, request) -> new CostumeIngredient(new HashSet<>(items), request)
    );

    public CostumeIngredient(Set<Item> items, RequestCostume rq) {
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Cannot create a UmasoulIngredient with no items");
        }
        this.items = Collections.unmodifiableSet(items);
        this.request = rq;
    }

    public static CostumeIngredient of(RequestCostume rq) {
        return new CostumeIngredient(Set.of(ItemRegistry.UMA_COSTUME.get()), rq);
    }

    private final Set<Item> items;
    private final RequestCostume request;

    @Override
    public boolean test(ItemStack itemStack) {
        return false;
    }

    @Override
    public Stream<ItemStack> getItems() {
        HolderLookup<CosmeticData> lookup = null;
        if (FMLEnvironment.dist == Dist.CLIENT) {
            var connection = Minecraft.getInstance().getConnection();
            if (connection != null) {
                var opt = connection.registryAccess().lookup(CosmeticData.REGISTRY_KEY);
                if (opt.isPresent()) lookup = opt.get();
            }
        }
        if (lookup == null) return items.stream().map(Item::getDefaultInstance);
        final var lookupf = lookup;
        return items.stream().flatMap(item -> UmaCostumeItem.sortedCosmeticDataList(lookupf).map(
                entry -> {
                    var result = item.getDefaultInstance();
                    result.set(DataComponentsTypeRegistry.COSMETIC_DATA, entry.key().location());
                    return result;
                }
        )).filter(request::test);
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public IngredientType<?> getType() {
        return IngredientRegistry.COSTUME_INGREDIENT.get();
    }
}
