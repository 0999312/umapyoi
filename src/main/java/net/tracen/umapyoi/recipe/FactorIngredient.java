package net.tracen.umapyoi.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.tracen.umapyoi.item.ItemRegistry;
import net.tracen.umapyoi.item.data.DataComponentsTypeRegistry;
import net.tracen.umapyoi.item.data.DataLocation;
import net.tracen.umapyoi.registry.UmaFactorRegistry;
import net.tracen.umapyoi.registry.factors.FactorType;
import net.tracen.umapyoi.registry.factors.UmaFactorStack;
import net.tracen.umapyoi.registry.umadata.UmaData;
import net.tracen.umapyoi.utils.UmaFactorUtils;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class FactorIngredient implements ICustomIngredient {
    public static final MapCodec<FactorIngredient> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            BuiltInRegistries.ITEM.byNameCodec().validate(item -> item == Items.AIR ? DataResult.error(() -> "Item must not be minecraft:air") : DataResult.success(item)).optionalFieldOf("item").forGetter(f -> f.items.size() == 1 ? Optional.of(f.items.iterator().next()) : Optional.empty()),
            Codec.list(BuiltInRegistries.ITEM.byNameCodec()).validate(item -> item == Items.AIR ? DataResult.error(() -> "Item must not be minecraft:air") : DataResult.success(item)).optionalFieldOf("items").forGetter(f -> f.items.size() == 1 ? Optional.empty() : Optional.of(new ArrayList<>(f.items)))
    ).apply(inst, (item, items) -> {
        Set<Item> finalItems;
        if (item.isPresent()) {
            finalItems = Set.of(item.get());
        } else if (items.isPresent()) {
            finalItems = new HashSet<>(items.get());
        } else {
            finalItems = Set.of(ItemRegistry.UMA_FACTOR_ITEM.get());
        }
        return new FactorIngredient(finalItems);
    }));

    public static final StreamCodec<RegistryFriendlyByteBuf, FactorIngredient> STREAM_CODEC =
            StreamCodec.composite(
                    ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()), t -> t.items.stream().map(BuiltInRegistries.ITEM::getKey).toList(),
                    (items) ->
                            new FactorIngredient(
                                    items.stream().map(BuiltInRegistries.ITEM::get).collect(Collectors.toSet())
                            )
            );

    public FactorIngredient(Set<Item> items) {
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Cannot create a UmasoulIngredient with no items");
        }
        this.items = Collections.unmodifiableSet(items);
        dummyStack = items.stream().map(ItemStack::new).collect(Collectors.toSet());
    }

    public static FactorIngredient of() {
        return new FactorIngredient(Set.of(ItemRegistry.UMA_FACTOR_ITEM.get()));
    }

    private final Set<Item> items;
    private final Set<ItemStack> dummyStack;

    @Override
    public boolean test(ItemStack itemStack) {
        return items.stream().anyMatch(itemStack::is);
    }

    @Override
    public Stream<ItemStack> getItems() {
        return UmaFactorRegistry.REGISTRY.stream()
                .filter(f -> !(f == UmaFactorRegistry.SKILL_FACTOR.get() || f.getFactorType() == FactorType.UNIQUE))
                .flatMap(f -> IntStream.rangeClosed(1, f.getFactorType().getMaxLevel()).mapToObj(i -> new UmaFactorStack(f, i)))
                .flatMap(st -> items.stream().map(ItemStack::new).map(s -> {
                    s.set(DataComponentsTypeRegistry.DATA_LOCATION, new DataLocation(UmaData.DEFAULT_UMA_ID));
                    s.set(DataComponentsTypeRegistry.FACTOR_DATA, UmaFactorUtils.serializeData(List.of(st)));
                    return s;
                }));
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public IngredientType<?> getType() {
        return IngredientRegistry.FACTOR_INGREDIENT.get();
    }
}
