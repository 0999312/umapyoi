package net.tracen.umapyoi.events;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;
import net.tracen.umapyoi.registry.training.SupportStack;

public abstract class ApplyTrainingSupportEvent extends Event {
    private final SupportStack support;
    private final ItemStack soul;
    private final HolderLookup.Provider lookup;

    public ApplyTrainingSupportEvent(SupportStack stack, ItemStack soul, HolderLookup.Provider lookup) {
        this.support = stack;
        this.soul = soul;
        this.lookup = lookup;
    }

    public SupportStack getSupport() {
        return support;
    }

    public ItemStack getUmaSoul() {
        return this.soul;
    }

    public HolderLookup.Provider holder() { return this.lookup; }

    @Cancelable
    public static class Pre extends ApplyTrainingSupportEvent {
        public Pre(SupportStack stack, ItemStack soul, HolderLookup.Provider lookup) {
            super(stack, soul, lookup);
        }
    }

    public static class Post extends ApplyTrainingSupportEvent {
        public Post(SupportStack stack, ItemStack soul, HolderLookup.Provider lookup) {
            super(stack, soul, lookup);
        }
    }
}
