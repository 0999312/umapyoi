package net.tracen.umapyoi.events;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;
import net.tracen.umapyoi.registry.factors.UmaFactorStack;
import net.tracen.umapyoi.registry.training.SupportStack;

public abstract class ApplyFactorEvent extends Event {
    private final UmaFactorStack factor;
    private final ItemStack soul;
    private final HolderLookup.Provider lookup;

    public ApplyFactorEvent(UmaFactorStack stack, ItemStack soul, HolderLookup.Provider lookup) {
        this.factor = stack;
        this.soul = soul;
        this.lookup = lookup;
    }

    public UmaFactorStack getFactor() {
        return factor;
    }

    public ItemStack getUmaSoul() {
        return this.soul;
    }
    public HolderLookup.Provider holder() { return this.lookup; }

    @Cancelable
    public static class Pre extends ApplyFactorEvent {
        public Pre(UmaFactorStack stack, ItemStack soul, HolderLookup.Provider lookup) {
            super(stack, soul, lookup);
        }
    }

    public static class Post extends ApplyFactorEvent {
        public Post(UmaFactorStack stack, ItemStack soul, HolderLookup.Provider lookup) {
            super(stack, soul, lookup);
        }
    }
}
