package net.tracen.umapyoi.events;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import net.tracen.umapyoi.registry.factors.UmaFactorStack;

public abstract class ApplyFactorEvent extends Event implements ICancellableEvent{
    private final UmaFactorStack factor;
    private final ItemStack soul;
    private final HolderLookup.Provider provider;

    public ApplyFactorEvent(UmaFactorStack stack, ItemStack soul, HolderLookup.Provider provider) {
        this.factor = stack;
        this.soul = soul;
        this.provider = provider;
    }

    public UmaFactorStack getFactor() {
        return factor;
    }

    public ItemStack getUmaSoul() {
        return this.soul;
    }

    public HolderLookup.Provider getProvider() {
        return provider;
    }

    public static class Pre extends ApplyFactorEvent {
        public Pre(UmaFactorStack stack, ItemStack soul, HolderLookup.Provider provider) {
            super(stack, soul, provider);
        }
    }

    public static class Post extends ApplyFactorEvent {
        public Post(UmaFactorStack stack, ItemStack soul, HolderLookup.Provider provider) {
            super(stack, soul, provider);
        }
    }
}
