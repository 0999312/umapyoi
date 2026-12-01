package net.tracen.umapyoi.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.tracen.umapyoi.item.data.DataComponentsTypeRegistry;

import java.util.List;

public record RequestCostume(List<ResourceLocation> allows, boolean inverted) {
    public static Codec<RequestCostume> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.listOf().optionalFieldOf("allows", List.of()).forGetter(RequestCostume::allows),
            Codec.BOOL.optionalFieldOf("inverted", false).forGetter(RequestCostume::inverted)
    ).apply(instance, RequestCostume::new));

    public static StreamCodec<FriendlyByteBuf, RequestCostume> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()), RequestCostume::allows,
            ByteBufCodecs.BOOL, RequestCostume::inverted,
            RequestCostume::new
    );

    public boolean test(ItemStack stack) {
        var rl = stack.get(DataComponentsTypeRegistry.COSMETIC_DATA);
        return rl == null ? inverted : (allows.contains(rl) ^ inverted);
    }
}
