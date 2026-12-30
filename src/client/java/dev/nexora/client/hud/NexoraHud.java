package dev.nexora.client.hud;

import dev.nexora.client.NexoraClient;
import dev.nexora.client.module.ClientModule;
import dev.nexora.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.DeltaTracker;

import java.util.ArrayList;
import java.util.List;

public final class NexoraHud {
    private static long sessionStartedAt = -1L;

    private NexoraHud() {}

    public static void register() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                net.minecraft.resources.Identifier.fromNamespaceAndPath(NexoraClient.MOD_ID, "main_hud"),
                NexoraHud::extract
        );
    }

    private static void extract(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.gui.hud.isHidden()) return;
        if (sessionStartedAt < 0L) sessionStartedAt = System.currentTimeMillis();

        int x = 10;
        int y = 10;
        int line = 13;
        int white = 0xFFF1F4FC;
        int muted = 0xFF9BA7BC;

        graphics.fill(x - 5, y - 5, x + 138, y + 58, 0xA90A0E18);
        graphics.fill(x - 5, y - 5, x - 2, y + 58, 0xFF829BFF);
        graphics.text(mc.font, "NEXORA", x + 3, y, white, true);
        y += line + 3;

        if (enabled("FPS")) {
            graphics.text(mc.font, "FPS  " + mc.getFps(), x + 3, y, muted, false);
            y += line;
        }
        if (enabled("Coordinates")) {
            graphics.text(mc.font, String.format(java.util.Locale.ROOT, "XYZ  %.1f / %.1f / %.1f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ()), x + 3, y, muted, false);
            y += line;
        }
        if (enabled("Sprint Status")) {
            graphics.text(mc.font, "SPRINT  " + (mc.player.isSprinting() ? "ON" : "OFF"), x + 3, y,
                    mc.player.isSprinting() ? 0xFF9BC7FF : muted, false);
            y += line;
        }
        if (enabled("Attack Cooldown")) {
            int percent = Math.round(mc.player.getAttackStrengthScale(0.0F) * 100.0F);
            graphics.text(mc.font, "ATTACK  " + percent + "%", x + 3, y, muted, false);
            y += line;
        }
        if (enabled("Session Timer")) {
            long seconds = Math.max(0L, (System.currentTimeMillis() - sessionStartedAt) / 1000L);
            graphics.text(mc.font, String.format(java.util.Locale.ROOT, "SESSION  %02d:%02d", seconds / 60, seconds % 60), x + 3, y, muted, false);
        }

        if (enabled("Active Modules")) drawArrayList(graphics, mc);
        if (enabled("Potion Effects")) drawEffects(graphics, mc);
    }

    private static boolean enabled(String name) {
        ClientModule module = NexoraClient.MODULES.find(name);
        return module != null && module.enabled();
    }

    private static void drawArrayList(GuiGraphicsExtractor graphics, Minecraft mc) {
        List<String> names = new ArrayList<>();
        for (ClientModule module : NexoraClient.MODULES.all()) {
            if (module.enabled()) names.add(module.name());
        }
        names.sort((a, b) -> Integer.compare(mc.font.width(b), mc.font.width(a)));
        int y = 10;
        for (String name : names) {
            int width = mc.font.width(name);
            int x = graphics.guiWidth() - width - 15;
            graphics.fill(x - 5, y - 3, graphics.guiWidth() - 7, y + 11, 0xA90A0E18);
            graphics.fill(graphics.guiWidth() - 9, y - 3, graphics.guiWidth() - 7, y + 11, 0xFF829BFF);
            graphics.text(mc.font, name, x, y - 1, 0xFFF1F4FC, true);
            y += 16;
        }
    }

    private static void drawEffects(GuiGraphicsExtractor graphics, Minecraft mc) {
        var effects = mc.player.getActiveEffects();
        if (effects.isEmpty()) return;
        int x = 10;
        int y = graphics.guiHeight() - 42 - effects.size() * 13;
        graphics.fill(x - 5, y - 5, x + 154, y + effects.size() * 13 + 2, 0xA90A0E18);
        graphics.text(mc.font, "ACTIVE EFFECTS", x, y - 1, 0xFFF1F4FC, true);
        y += 13;
        for (var effect : effects) {
            String label = effect.getEffect().value().getDisplayName().getString();
            graphics.text(mc.font, label, x, y, 0xFFB7C2D7, false);
            y += 13;
        }
    }
}
