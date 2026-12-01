package net.tracen.umapyoi.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.tracen.umapyoi.Umapyoi;

import java.util.List;

public record RequestCostume(List<ResourceLocation> allows, boolean inverted) {
    public static final Codec<RequestCostume> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.listOf().optionalFieldOf("allows", List.of()).forGetter(RequestCostume::allows),
            Codec.BOOL.optionalFieldOf("inverted", false).forGetter(RequestCostume::inverted)
    ).apply(instance, RequestCostume::new));

    public static RequestCostume fromJSON(JsonObject json) {
        return CODEC.parse(JsonOps.INSTANCE, json).resultOrPartial(Umapyoi.getLogger()::error).orElseThrow();
    }

    public JsonElement toJson() {
        return CODEC.encodeStart(JsonOps.INSTANCE, this).resultOrPartial(Umapyoi.getLogger()::error).orElseThrow();
    }

    public void toNetwork(FriendlyByteBuf buffer) {
        buffer.writeUtf(toJson().toString());
    }

    public static RequestCostume fromNetwork(FriendlyByteBuf buffer) {
        return fromJSON(JsonParser.parseString(buffer.readUtf()).getAsJsonObject());
    }

    public boolean test(ItemStack stack) {
        var tag = stack.getOrCreateTag();
        if (!tag.contains("cosmetic")) return inverted;
        var rl = ResourceLocation.tryParse(tag.getString("cosmetic"));
        return rl == null ? inverted : (allows.contains(rl) ^ inverted);
    }
}
