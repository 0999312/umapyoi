package net.tracen.umapyoi.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderGetter;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.tracen.umapyoi.item.data.DataComponentsTypeRegistry;
import net.tracen.umapyoi.item.data.DataLocation;
import net.tracen.umapyoi.registry.training.card.SupportCard;
import net.tracen.umapyoi.utils.GachaRanking;

import java.util.List;
import java.util.Optional;

public record RequestCard(
        Optional<ResourceLocation> id,
        List<GachaRanking> ranking
) {
    public static final Codec<RequestCard> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.optionalFieldOf("id").forGetter(RequestCard::id),
            GachaRanking.CODEC.listOf().optionalFieldOf("ranking", List.of()).forGetter(RequestCard::ranking)
    ).apply(instance, RequestCard::new));

    public static final StreamCodec<FriendlyByteBuf, RequestCard> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), t -> t.id,
            NeoForgeStreamCodecs.enumCodec(GachaRanking.class).apply(ByteBufCodecs.list()), t -> t.ranking,
            RequestCard::new
    );

    public RequestCard() {
        this(Optional.empty(), List.of());
    }

    public boolean test(ItemStack stack, HolderGetter<SupportCard> getter) {
        var cardID = stack.getOrDefault(DataComponentsTypeRegistry.DATA_LOCATION.get(), new DataLocation(SupportCard.EMPTY_ID)).name();
        var idMatch = this.id
                .map(i -> i.equals(cardID))
                .orElse(true);
        var rankingMatch = this.ranking.isEmpty() || this.ranking.contains(GachaRanking.getGachaRanking(stack));
        return idMatch && rankingMatch;
    }
}
