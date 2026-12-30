package dev.nexora.client.ui;

import dev.nexora.client.NexoraClient;
import dev.nexora.client.module.ClientModule;
import dev.nexora.client.module.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ClickGuiScreen extends Screen {
    private static final int PANEL_W = 560;
    private static final int PANEL_H = 344;
    private static final int SIDEBAR_W = 142;
    private static final int BG = 0xF20B0E16;
    private static final int CARD = 0xD9161B27;
    private static final int CARD_HOVER = 0xF01D2638;
    private static final int TEXT = 0xFFF0F3FA;
    private static final int MUTED = 0xFF8994A8;
    private static final int ACCENT = 0xFF829BFF;

    private ModuleCategory selected = ModuleCategory.VISUALS;
    private long openedAt = System.currentTimeMillis();
    private long lastFrameAt = openedAt;

    public ClickGuiScreen() {
        super(Component.literal("NEXORA Client"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        int cx = graphics.guiWidth() / 2;
        int cy = graphics.guiHeight() / 2;
        long now = System.currentTimeMillis();
        float frameDelta = Math.min(0.05f, Math.max(0.0f, (now - lastFrameAt) / 1000.0f));
        lastFrameAt = now;
        float t = Math.min(1.0f, (now - openedAt) / 190.0f);
        float eased = 1.0f - (1.0f - t) * (1.0f - t) * (1.0f - t);
        int w = Math.max(1, (int) (PANEL_W * (0.92f + 0.08f * eased)));
        int h = Math.max(1, (int) (PANEL_H * (0.92f + 0.08f * eased)));
        int x = cx - w / 2;
        int y = cy - h / 2;
        int alpha = (int) (242 * eased) << 24;

        // The menu owns its layout and drawing; Minecraft only composites the final GUI layer.
        graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), 0x55030812);
        graphics.fill(x, y, x + w, y + h, (BG & 0x00FFFFFF) | alpha);
        graphics.fill(x, y, x + 3, y + h, (ACCENT & 0x00FFFFFF) | alpha);
        graphics.fill(x + SIDEBAR_W, y, x + SIDEBAR_W + 1, y + h, 0x553A455B);

        graphics.text(Minecraft.getInstance().font, "NEXORA", x + 20, y + 18, TEXT, true);
        graphics.text(Minecraft.getInstance().font, "CLIENT  /  26.3", x + 20, y + 34, MUTED, false);
        graphics.text(Minecraft.getInstance().font, "BUILD 0.1.0", x + w - 92, y + 21, MUTED, false);

        int navY = y + 72;
        for (ModuleCategory category : ModuleCategory.values()) {
            boolean active = category == selected;
            int rowY = navY + category.ordinal() * 37;
            if (active) {
                graphics.fill(x + 12, rowY - 7, x + SIDEBAR_W - 12, rowY + 22, 0xCC283754);
                graphics.fill(x + 12, rowY - 7, x + 15, rowY + 22, ACCENT);
            }
            graphics.text(Minecraft.getInstance().font, category.title(), x + 25, rowY, active ? TEXT : MUTED, active);
        }

        int contentX = x + SIDEBAR_W + 20;
        int contentY = y + 68;
        graphics.text(Minecraft.getInstance().font, selected.title(), contentX, contentY - 19, TEXT, true);
        graphics.text(Minecraft.getInstance().font, "Toggle modules  /  Changes apply instantly", contentX, contentY - 4, MUTED, false);

        int index = 0;
        for (ClientModule module : NexoraClient.MODULES.in(selected)) {
            module.animate(frameDelta);
            int col = index % 2;
            int row = index / 2;
            int cardX = contentX + col * 190;
            int cardY = contentY + 22 + row * 72;
            int cardW = 178;
            int cardH = 60;
            boolean hovered = mouseX >= cardX && mouseX <= cardX + cardW && mouseY >= cardY && mouseY <= cardY + cardH;
            graphics.fill(cardX, cardY, cardX + cardW, cardY + cardH, hovered ? CARD_HOVER : CARD);
            graphics.fill(cardX, cardY, cardX + 2, cardY + cardH, module.enabled() ? ACCENT : 0xFF394253);
            graphics.text(Minecraft.getInstance().font, module.name(), cardX + 12, cardY + 12, TEXT, true);
            graphics.text(Minecraft.getInstance().font, module.description(), cardX + 12, cardY + 29, MUTED, false);
            int switchX = cardX + cardW - 34;
            int switchY = cardY + 42;
            int trackR = (int) (57 + 26 * module.visualProgress());
            int trackG = (int) (66 + 45 * module.visualProgress());
            int trackB = (int) (83 + 113 * module.visualProgress());
            graphics.fill(switchX, switchY, switchX + 22, switchY + 10, 0xFF000000 | (trackR << 16) | (trackG << 8) | trackB);
            int knobX = switchX + 2 + Math.round(11 * module.visualProgress());
            graphics.fill(knobX, switchY + 2, knobX + 7, switchY + 8, 0xFFFFFFFF);
            index++;
        }

        graphics.text(Minecraft.getInstance().font, "RIGHT SHIFT  ·  CLOSE", x + 18, y + h - 22, MUTED, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int x = (width - PANEL_W) / 2;
        int y = (height - PANEL_H) / 2;
        int navY = y + 72;
        for (ModuleCategory category : ModuleCategory.values()) {
            int rowY = navY + category.ordinal() * 37;
            if (mouseX >= x + 10 && mouseX <= x + SIDEBAR_W - 8 && mouseY >= rowY - 8 && mouseY <= rowY + 23) {
                selected = category;
                return true;
            }
        }

        int contentX = x + SIDEBAR_W + 20;
        int contentY = y + 68;
        int index = 0;
        for (ClientModule module : NexoraClient.MODULES.in(selected)) {
            int col = index % 2;
            int row = index / 2;
            int cardX = contentX + col * 190;
            int cardY = contentY + 22 + row * 72;
            if (mouseX >= cardX && mouseX <= cardX + 178 && mouseY >= cardY && mouseY <= cardY + 60) {
                module.toggle();
                return true;
            }
            index++;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
