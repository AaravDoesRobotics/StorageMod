package com.storagemod.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;

/**
 * Hypixel Storage GUI — mimics the /storage screen with:
 *   • 3 Ender Chest pages  (rows 1–2 of top section)
 *   • 6 Backpack slots     (rows 3–5)
 *   • Page tabs at bottom
 *   • Arrow navigation
 *
 * Items are populated from the currently opened server container when available,
 * otherwise slots are shown empty (greyed out) until the server responds.
 */
@OnlyIn(Dist.CLIENT)
public class StorageGui extends Screen {

    // ---- Layout constants ------------------------------------------------
    private static final int PANEL_W   = 352;
    private static final int PANEL_H   = 320;
    private static final int SLOT_SIZE = 18;
    private static final int SLOTS_PER_ROW = 9;
    private static final int EC_ROWS   = 3;   // rows per ender-chest page
    private static final int BP_ROWS   = 3;   // rows per backpack
    private static final int SECTION_GAP = 10;

    // Section top-left origins (relative to panel origin)
    private static final int EC_SECTION_Y = 20;
    private static final int BP_SECTION_Y = EC_SECTION_Y + (EC_ROWS * SLOT_SIZE) + SECTION_GAP + 14;

    // Number of pages / slots
    private static final int EC_PAGES = 3;
    private static final int BP_COUNT = 6;

    // ---- State -----------------------------------------------------------
    private final Minecraft mc;
    private int panelX, panelY;

    /** Which Ender Chest page (0-based) is currently displayed */
    private int ecPage = 0;

    /**
     * Cached item stacks per section.
     * We request them from the open container screen (if any) on each render.
     * ec[page][slot], bp[backpack][slot]
     */
    private final ItemStack[][] ecItems = new ItemStack[EC_PAGES][EC_ROWS * SLOTS_PER_ROW];
    private final ItemStack[][] bpItems = new ItemStack[BP_COUNT][EC_ROWS * SLOTS_PER_ROW];

    // Tabs at bottom (Ender Chest pages 1-3, then Storage Pages)
    private final List<PageTab> tabs = new ArrayList<>();

    // Slot rects for hover/tooltip detection
    private final List<SlotRect> slotRects = new ArrayList<>();

    // ---- Constructor -----------------------------------------------------
    public StorageGui(Minecraft mc) {
        super(Component.translatable("gui.storagemod.title"));
        this.mc = mc;
        // Pre-fill with empty stacks
        for (int p = 0; p < EC_PAGES; p++)
            for (int s = 0; s < ecItems[p].length; s++)
                ecItems[p][s] = ItemStack.EMPTY;
        for (int b = 0; b < BP_COUNT; b++)
            for (int s = 0; s < bpItems[b].length; s++)
                bpItems[b][s] = ItemStack.EMPTY;
    }

    // ---- Lifecycle -------------------------------------------------------
    @Override
    protected void init() {
        super.init();
        panelX = (width  - PANEL_W) / 2;
        panelY = (height - PANEL_H) / 2;

        buildTabButtons();
        buildNavButtons();
    }

    private void buildTabButtons() {
        tabs.clear();
        int tabY = panelY + PANEL_H - 24;
        // EC pages
        for (int i = 0; i < EC_PAGES; i++) {
            int tx = panelX + 4 + i * 22;
            final int page = i;
            Button btn = Button.builder(Component.literal(String.valueOf(i + 1)), b -> {
                ecPage = page;
                rebuildSlotRects();
            }).bounds(tx, tabY, 20, 14).build();
            addRenderableWidget(btn);
        }
    }

    private void buildNavButtons() {
        // Previous EC page
        addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            ecPage = (ecPage - 1 + EC_PAGES) % EC_PAGES;
            rebuildSlotRects();
        }).bounds(panelX + 4, panelY + EC_SECTION_Y + (EC_ROWS * SLOT_SIZE) / 2 - 8, 14, 14).build());

        // Next EC page
        addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            ecPage = (ecPage + 1) % EC_PAGES;
            rebuildSlotRects();
        }).bounds(panelX + PANEL_W - 18, panelY + EC_SECTION_Y + (EC_ROWS * SLOT_SIZE) / 2 - 8, 14, 14).build());
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTick) {
        // Darken background like vanilla GUI
        renderBackground(gfx, mouseX, mouseY, partialTick);

        drawPanel(gfx);
        drawEnderChestSection(gfx);
        drawBackpackSection(gfx);
        drawSectionLabels(gfx);

        // Render buttons on top
        super.render(gfx, mouseX, mouseY, partialTick);

        // Tooltips
        renderSlotTooltips(gfx, mouseX, mouseY);
    }

    // ---- Drawing ---------------------------------------------------------

    private void drawPanel(GuiGraphics gfx) {
        // Background panel — dark purple-ish to match Hypixel's storage
        gfx.fill(panelX, panelY, panelX + PANEL_W, panelY + PANEL_H, 0xCC1A1A2E);
        // Border
        gfx.fill(panelX,               panelY,                panelX + PANEL_W, panelY + 2,       0xFF6A3FA0);
        gfx.fill(panelX,               panelY + PANEL_H - 2,  panelX + PANEL_W, panelY + PANEL_H, 0xFF6A3FA0);
        gfx.fill(panelX,               panelY,                panelX + 2,       panelY + PANEL_H, 0xFF6A3FA0);
        gfx.fill(panelX + PANEL_W - 2, panelY,                panelX + PANEL_W, panelY + PANEL_H, 0xFF6A3FA0);
    }

    private void drawSectionLabels(GuiGraphics gfx) {
        int textColor = 0xFFE0C8FF;
        gfx.drawString(font,
            "Ender Chest — Page " + (ecPage + 1),
            panelX + 22, panelY + EC_SECTION_Y - 10, textColor);
        gfx.drawString(font,
            "Backpacks",
            panelX + 22, panelY + BP_SECTION_Y - 10, textColor);
    }

    private void drawEnderChestSection(GuiGraphics gfx) {
        int originX = panelX + 22;
        int originY = panelY + EC_SECTION_Y;
        ItemStack[] stacks = ecItems[ecPage];

        slotRects.removeIf(r -> r.section == Section.EC);

        for (int row = 0; row < EC_ROWS; row++) {
            for (int col = 0; col < SLOTS_PER_ROW; col++) {
                int sx = originX + col * SLOT_SIZE;
                int sy = originY + row * SLOT_SIZE;
                int idx = row * SLOTS_PER_ROW + col;
                ItemStack stack = idx < stacks.length ? stacks[idx] : ItemStack.EMPTY;
                drawSlot(gfx, sx, sy, stack);
                slotRects.add(new SlotRect(sx, sy, stack, Section.EC, idx));
            }
        }
    }

    private void drawBackpackSection(GuiGraphics gfx) {
        int cols = 3; // 3 backpacks per row of the section
        slotRects.removeIf(r -> r.section == Section.BP);

        for (int bp = 0; bp < BP_COUNT; bp++) {
            int sectionCol = bp % cols;
            int sectionRow = bp / cols;

            int labelX = panelX + 22 + sectionCol * (SLOTS_PER_ROW * SLOT_SIZE / cols + 6);
            int labelY = panelY + BP_SECTION_Y + sectionRow * (EC_ROWS * SLOT_SIZE + 16);

            // Draw sub-label
            gfx.drawString(font, "Backpack " + (bp + 1), labelX, labelY, 0xFFBBAACC);

            // Single-row preview (first 9 items of this backpack)
            for (int col = 0; col < SLOTS_PER_ROW / cols; col++) {
                int sx = labelX + col * SLOT_SIZE;
                int sy = labelY + 10;
                int idx = col;
                ItemStack stack = idx < bpItems[bp].length ? bpItems[bp][idx] : ItemStack.EMPTY;
                drawSlot(gfx, sx, sy, stack);
                slotRects.add(new SlotRect(sx, sy, stack, Section.BP, bp * 27 + idx));
            }
        }
    }

    private void drawSlot(GuiGraphics gfx, int x, int y, ItemStack stack) {
        // Slot background
        gfx.fill(x, y, x + 16, y + 16, 0xFF2D2040);
        // Slot border
        gfx.fill(x - 1, y - 1, x + 17, y,      0xFF555577);
        gfx.fill(x - 1, y - 1, x,      y + 17,  0xFF555577);
        gfx.fill(x,     y + 16, x + 17, y + 17,  0xFF888899);
        gfx.fill(x + 16, y,    x + 17, y + 17,   0xFF888899);

        if (!stack.isEmpty()) {
            gfx.renderItem(stack, x, y);
            gfx.renderItemDecorations(mc.font, stack, x, y, null);
        }
    }

    private void renderSlotTooltips(GuiGraphics gfx, int mouseX, int mouseY) {
        for (SlotRect rect : slotRects) {
            if (!rect.stack.isEmpty()
                && mouseX >= rect.x && mouseX < rect.x + 16
                && mouseY >= rect.y && mouseY < rect.y + 16) {
                gfx.renderTooltip(font, rect.stack, mouseX, mouseY);
                break;
            }
        }
    }

    private void rebuildSlotRects() {
        slotRects.clear();
    }

    // ---- Public API (called by ContainerSyncListener) --------------------

    /**
     * Populate ender chest items for a given page (0-based).
     * @param page  0-2
     * @param items array of up to 27 ItemStacks
     */
    public void setEnderChestPage(int page, ItemStack[] items) {
        if (page < 0 || page >= EC_PAGES) return;
        for (int i = 0; i < Math.min(items.length, ecItems[page].length); i++) {
            ecItems[page][i] = items[i] == null ? ItemStack.EMPTY : items[i];
        }
    }

    /**
     * Populate backpack items for a given slot (0-based).
     * @param slot  0-5
     * @param items array of up to 27 ItemStacks
     */
    public void setBackpackItems(int slot, ItemStack[] items) {
        if (slot < 0 || slot >= BP_COUNT) return;
        for (int i = 0; i < Math.min(items.length, bpItems[slot].length); i++) {
            bpItems[slot][i] = items[i] == null ? ItemStack.EMPTY : items[i];
        }
    }

    // ---- Misc ------------------------------------------------------------

    @Override
    public boolean isPauseScreen() { return false; }

    // ---- Inner types -----------------------------------------------------

    private enum Section { EC, BP }

    private static class SlotRect {
        int x, y;
        ItemStack stack;
        Section section;
        int index;
        SlotRect(int x, int y, ItemStack stack, Section section, int index) {
            this.x = x; this.y = y; this.stack = stack;
            this.section = section; this.index = index;
        }
    }

    private static class PageTab {
        Button button;
        int page;
        PageTab(Button button, int page) { this.button = button; this.page = page; }
    }
}
