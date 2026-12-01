package net.tracen.umapyoi.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.tracen.umapyoi.Umapyoi;
import net.tracen.umapyoi.utils.GachaRanking;

import java.util.HashSet;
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

    public RequestCard() {
        this(Optional.empty(), List.of());
    }

    public static RequestCard fromJSON(JsonObject json) {
        return CODEC.parse(JsonOps.INSTANCE, json).resultOrPartial(msg -> {
            Umapyoi.getLogger().error("Failed to parse : {}", msg);
        }).orElseGet(RequestCard::new);
    }

    public JsonElement toJson() {
        return CODEC.encodeStart(JsonOps.INSTANCE, this).resultOrPartial(msg -> {
            Umapyoi.getLogger().error("Failed to encode : {}", msg);
        }).orElseThrow();
    }

    public void toNetwork(FriendlyByteBuf buffer) {
        String utf = this.toJson().toString();
        buffer.writeUtf(utf);
    }

    public static RequestCard fromNetwork(FriendlyByteBuf buffer) {
        String utf = buffer.readUtf();
        return fromJSON(JsonParser.parseString(utf).getAsJsonObject());
    }

    public boolean test(ItemStack stack) {
        var cardID = ResourceLocation.tryParse(stack.getOrCreateTag().getString("support_card"));
        var idMatch = this.id
                .map(i -> i.equals(cardID))
                .orElse(true);
        var rankingMatch = this.ranking.isEmpty() || this.ranking.contains(GachaRanking.getGachaRanking(stack));
        return idMatch && rankingMatch;
    }

    public void initItemStack(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        this.id.ifPresent(rl -> tag.putString("support_card", rl.toString()));
    }
}
