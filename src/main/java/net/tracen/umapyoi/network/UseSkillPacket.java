package net.tracen.umapyoi.network;

import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.tracen.umapyoi.api.UmapyoiAPI;
import net.tracen.umapyoi.events.SkillEvent;
import net.tracen.umapyoi.registry.UmaSkillRegistry;
import net.tracen.umapyoi.registry.skills.UmaSkill;
import net.tracen.umapyoi.utils.UmaSoulUtils;

public class UseSkillPacket {
    private final String message;

    public UseSkillPacket(FriendlyByteBuf buffer) {
        message = buffer.readUtf(Short.MAX_VALUE);
    }

    public UseSkillPacket(String message) {
        this.message = message;
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeUtf(this.message);
    }

    public void handler(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player.isSpectator())
                return;
            ItemStack umaSoul = UmapyoiAPI.getUmaSoul(player);

            if (!umaSoul.isEmpty()) {
                var lookup = player.level().registryAccess();
                ResourceLocation selectedSkillName = UmaSoulUtils.getSelectedSkill(umaSoul);
                UmaSkill selectedSkill = UmaSkillRegistry.GLOBAL.get(lookup, selectedSkillName);
                if (selectedSkill == null) {
                    player.displayClientMessage(Component.translatable("umapyoi.unknown_skill"), true);
                    return;
                }
                int ap = UmaSoulUtils.getActionPoint(umaSoul);
                SkillEvent.UseSkillEvent evt = new SkillEvent.UseSkillEvent(selectedSkillName, player.level(), player, selectedSkill.getActionPoint());
                if (MinecraftForge.EVENT_BUS
                        .post(evt))
                    return;
                int apNeeded = evt.getAp();
                if (ap >= apNeeded) {
                    player.connection.send(new ClientboundSoundPacket(ForgeRegistries.SOUND_EVENTS.getHolder(selectedSkill.getSound()).get(), SoundSource.PLAYERS,
                            player.getX(), player.getY(), player.getZ(), 1F, 1F, player.getRandom().nextLong()));
                    selectedSkill.applySkill(player.level(), player);
                    UmaSoulUtils.setActionPoint(umaSoul, ap - apNeeded);
                    MinecraftForge.EVENT_BUS.post(
                            new SkillEvent.ApplySkillEvent(UmaSkillRegistry.GLOBAL.getKey(lookup, selectedSkill), player.level(), player));
                } else {
                    player.displayClientMessage(Component.translatable("umapyoi.not_enough_ap"), true);
                }
            }
        });
        ctx.get().setPacketHandled(true);
    }

}
