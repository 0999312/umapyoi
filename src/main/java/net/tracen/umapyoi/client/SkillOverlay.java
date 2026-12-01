package net.tracen.umapyoi.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.tracen.umapyoi.Umapyoi;
import net.tracen.umapyoi.UmapyoiConfig;
import net.tracen.umapyoi.api.UmapyoiAPI;
import net.tracen.umapyoi.registry.UmaSkillRegistry;
import net.tracen.umapyoi.registry.skills.UmaSkill;
import net.tracen.umapyoi.utils.UmaSoulUtils;

import java.util.Optional;

public class SkillOverlay implements IGuiOverlay {
    public static final SkillOverlay INSTANCE = new SkillOverlay();
    private final Minecraft minecraft = Minecraft.getInstance();

    private SkillOverlay() {
    }

    public static final ResourceLocation HUD = new ResourceLocation(Umapyoi.MODID, "textures/gui/skill_hud.png");

    @Override
    public void render(ForgeGui gui, GuiGraphics guiGraphics, float partialTick, int width, int height) {
        if (!UmapyoiConfig.OVERLAY_SWITCH.get())
            return;
        
        if(minecraft.options.hideGui)
        	return;
        
        int x = width / 2;
        int y = height;

        Player player = minecraft.player;
        if (player.isSpectator())
            return;

        if (!UmapyoiAPI.getUmaSoul(player).isEmpty()) {
            int xOffset = UmapyoiConfig.TOPLEFT_COORD_SKILL_X.get();
            int yOffset = UmapyoiConfig.TOPLEFT_COORD_SKILL_Y.get();
            guiGraphics.blit(HUD, x + xOffset, y + yOffset, 0, 0, 96, 20, 128, 64);
            renderSkill(UmapyoiAPI.getUmaSoul(player), gui, guiGraphics, x + xOffset, y + yOffset);
        }
    }

    private void renderSkill(ItemStack soul, ForgeGui gui, GuiGraphics guiGraphics, int x, int y) {
        UmaSkill skill = UmaSkillRegistry.GLOBAL.get(
                Minecraft.getInstance().getConnection().registryAccess(), UmaSoulUtils.getSelectedSkill(soul));
        renderSkill(skill, gui.getFont(), guiGraphics, x, y, minecraft);
    }

    public static void renderSkill(UmaSkill skill, Font font, GuiGraphics guiGraphics, int x, int y, Minecraft minecraft) {
        if (skill != null) {
            switch (skill.getType()) {
                case BUFF -> guiGraphics.blit(HUD, x + 3, y + 2, 0, 48, 16, 16, 128, 64);
                case HINDER -> guiGraphics.blit(HUD, x + 3, y + 2, 16, 48, 16, 16, 128, 64);
                case HEAL -> guiGraphics.blit(HUD, x + 3, y + 2, 32, 48, 16, 16, 128, 64);
                case PASSIVE -> guiGraphics.blit(HUD, x + 3, y + 2, 48, 48, 16, 16, 128, 64);
            }
            guiGraphics.drawString(font, skill.getDescription(Minecraft.getInstance().getConnection().registryAccess()), x + 22, y + 6, 0x794016);
        } else {
            guiGraphics.blit(HUD, x, y, 0, 20, 96, 20, 128, 64);
        }
    }

}
