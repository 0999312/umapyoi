package net.tracen.umapyoi.recipe.preview;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.server.ServerLifecycleHooks;

public class GenericGetHolderLookup {
    public static <T> HolderLookup<T> getHolderLookup(ResourceKey<Registry<T>> key) {
        var hook = ServerLifecycleHooks.getCurrentServer();
        if (hook == null) return null;
        return hook.registryAccess().lookup(key).orElse(null);
    }
}
