package net.tracen.umapyoi.recipe.preview;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.Optional;

public class ClientGetHolderLookup {
    public static <T> HolderLookup<T> getHolderLookup(ResourceKey<Registry<T>> key) {
        var holderProvider = Optional.ofNullable(Minecraft.getInstance().getConnection()).map(ClientPacketListener::registryAccess)
                .orElseGet(() -> Optional.ofNullable(ServerLifecycleHooks.getCurrentServer()).map(MinecraftServer::registryAccess).orElse(null));
        if (holderProvider == null) return null;
        return holderProvider.lookup(key).orElse(null);
    }
}
