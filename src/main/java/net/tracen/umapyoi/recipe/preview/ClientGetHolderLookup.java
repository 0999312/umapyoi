package net.tracen.umapyoi.recipe.preview;

import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public class ClientGetHolderLookup {
    public static <T> HolderLookup<T> getHolderLookup(ResourceKey<Registry<T>> key) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection == null) return null;
        return connection.registryAccess().lookup(key).orElse(null);
    }
}
