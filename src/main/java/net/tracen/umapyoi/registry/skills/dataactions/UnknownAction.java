package net.tracen.umapyoi.registry.skills.dataactions;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.tracen.umapyoi.Umapyoi;
import net.tracen.umapyoi.registry.skills.DataUmaSkill;

import java.util.Objects;

public class UnknownAction implements IAction {
    public static Codec<IAction> CODEC = Codec.unit(UnknownAction::new);

    private ResourceLocation rl;
    public void SetLocation(ResourceLocation rl) {
        this.rl = rl;
    }

    @Override
    public ResourceLocation getIdentifier() {
        return Objects.requireNonNullElse(rl, new ResourceLocation(Umapyoi.MODID, "unknown_action"));
    }

    @Override
    public boolean execute(DataUmaSkill skill, Level level, LivingEntity user) {
        if (user instanceof Player player)
            player.displayClientMessage(Component.translatable("umapyoi.skill.data.unknownaction", rl), true);
        Umapyoi.getLogger().warn("Unknown Action: {}", rl);
        return false;
    }
}
