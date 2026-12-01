package net.tracen.umapyoi.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.tracen.umapyoi.Umapyoi;
import net.tracen.umapyoi.container.SkillLearningMenu;
import net.tracen.umapyoi.item.SkillBookItem;
import net.tracen.umapyoi.item.data.DataComponentsTypeRegistry;
import net.tracen.umapyoi.registry.UmaSkillRegistry;
import net.tracen.umapyoi.registry.skills.UmaSkill;
import net.tracen.umapyoi.utils.UmaSoulUtils;
import net.tracen.umapyoi.utils.UmaStatusUtils;

public class SkillLearningScreen extends ItemCombinerScreen<SkillLearningMenu> {
    private static final ResourceLocation BACKGROUND_TEXTURE = ResourceLocation.fromNamespaceAndPath(Umapyoi.MODID,
            "textures/gui/skill_learning.png");

    public SkillLearningScreen(SkillLearningMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle, BACKGROUND_TEXTURE);
    }

    @Override
    protected void renderLabels(GuiGraphics graphic, int mouseX, int mouseY) {
        graphic.drawString(this.font, this.title,
                (this.imageWidth / 2) - (this.font.width(this.title.getVisualOrderText()) / 2),
                this.titleLabelY - 3, 0xFFFFFF);
        graphic.drawString(this.font, this.playerInventoryTitle, 8, this.imageHeight - 96 + 2, 4210752);
        UmaSkill skill = this.getBookSkill();
        if (skill != null) {
            var provider = Minecraft.getInstance().getConnection().registryAccess();
            graphic.drawString(this.font, skill.getDescription(provider), 51, 20, 0x794016);
            ItemStack soul = this.getMenu().getSlot(0).hasItem() ? this.getMenu().getSlot(0).getItem()
                    : ItemStack.EMPTY;
            boolean has_retired = !soul.has(DataComponentsTypeRegistry.UMADATA_TRAINING);
            boolean has_learned = UmaSoulUtils.getSkills(soul)
                    .contains(UmaSkillRegistry.GLOBAL.getKey(provider, skill));
            boolean has_learned_upper = skill.getUpperSkill() != null && 
                    UmaSoulUtils.getSkills(soul).contains(skill.getUpperSkill());
            boolean slot_needed = !soul.isEmpty() && !UmaSoulUtils.hasEmptySkillSlot(soul);
            if (has_learned || has_learned_upper)
                graphic.drawString(this.font, Component.translatable("umapyoi.skill.has_learned_skill"), 51, 31, 0x794016);
            else if (has_retired)
                graphic.drawString(this.font, Component.translatable("umapyoi.skill.has_retired"), 51, 31, 0x794016);
            else if (slot_needed)
                graphic.drawString(this.font, Component.translatable("umapyoi.skill.slot_needed"), 51, 31, 0x794016);
            else if (skill.getRequiredWisdom() > 0)
                graphic.drawString(this.font, Component.translatable("umapyoi.skill.require_wisdom",
                        UmaStatusUtils.getStatusLevel(skill.getRequiredWisdom())), 51, 31, 0x794016);
            else
                graphic.drawString(this.font, Component.translatable("umapyoi.skill.no_require"), 51, 31, 0x794016);
        }

    }

    @Override
    protected void renderBg(GuiGraphics graphic, float pPartialTick, int pX, int pY) {
        super.renderBg(graphic, pPartialTick, pX, pY);
        UmaSkill skill = this.getBookSkill();
        if (skill != null) {
            int i = (this.width - this.imageWidth) / 2;
            int j = (this.height - this.imageHeight) / 2;
            switch (skill.getType()) {
            case BUFF -> graphic.blit(BACKGROUND_TEXTURE, i + 31, j + 21, 176, 21, 16, 16);
            case HINDER -> graphic.blit(BACKGROUND_TEXTURE, i + 31, j + 21, 176, 37, 16, 16);
            case HEAL -> graphic.blit(BACKGROUND_TEXTURE, i + 31, j + 21, 176, 53, 16, 16);
            case PASSIVE -> graphic.blit(BACKGROUND_TEXTURE, i + 31, j + 21, 176, 69, 16, 16);
            default -> throw new IllegalArgumentException("Unexpected value: " + skill.getType());
            }
        }
    }

    private UmaSkill getBookSkill() {
        ItemStack book = this.getMenu().getSlot(1).hasItem() ? this.getMenu().getSlot(1).getItem() : ItemStack.EMPTY;
        if (book.getItem()instanceof SkillBookItem skillBook) {
            UmaSkill skill = skillBook.getSkill(book, Minecraft.getInstance().getConnection().registryAccess());
            return skill;
        }
        return null;
    }

    @Override
    protected void renderErrorIcon(GuiGraphics graphic, int x, int y) {
        if ((this.menu.getSlot(0).hasItem() || this.menu.getSlot(1).hasItem()) && !this.menu.getSlot(this.menu.getResultSlot()).hasItem()) {
            graphic.blit(BACKGROUND_TEXTURE, x + 99, y + 45, this.imageWidth, 0, 28, 21);
         }
    }
}
