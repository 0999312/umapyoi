package net.tracen.umapyoi.events;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import net.tracen.umapyoi.registry.training.SupportStack;

public abstract class ApplyTrainingSupportEvent extends Event implements ICancellableEvent{
    private final SupportStack support;
    private final ItemStack soul;
    private final HolderLookup.Provider provider;

    public ApplyTrainingSupportEvent(SupportStack stack, ItemStack soul, HolderLookup.Provider provider) {
        this.support = stack;
        this.soul = soul;
        this.provider = provider;
    }

    public SupportStack getSupport() {
        return support;
    }

    public ItemStack getUmaSoul() {
        return this.soul;
    }

    public HolderLookup.Provider getProvider() { return this.provider; }

    public static class Pre extends ApplyTrainingSupportEvent {
        public Pre(SupportStack stack, ItemStack soul, HolderLookup.Provider provider) {
            super(stack, soul, provider);
        }
    }

    public static class Post extends ApplyTrainingSupportEvent {
        public Post(SupportStack stack, ItemStack soul, HolderLookup.Provider provider) {
            super(stack, soul, provider);
        }
    }
}
