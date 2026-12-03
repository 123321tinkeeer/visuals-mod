package com.example.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class HudOverlay {
    /** Horizontal speed in blocks per second (updated every client tick). */
    public static double speed = 0.0;

    private HudOverlay() {}

    public static void tickSpeed(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null) {
            speed = 0.0;
            return;
        }
        double dx = p.getX() - p.prevX;
        double dz = p.getZ() - p.prevZ;
        speed = Math.sqrt(dx * dx + dz * dz) * 20.0;
    }

    public static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity player = mc.player;
        if (player == null || mc.options.hudHidden) return;

        drawLowHealthVignette(ctx, player);

        if (!VisualsClient.hudEnabled || mc.getDebugHud().shouldShowDebugHud()) return;

        TextRenderer tr = mc.textRenderer;
        List<String> lines = new ArrayList<>();
        lines.add("FPS: " + mc.getCurrentFps());
        lines.add(String.format(Locale.ROOT, "XYZ: %.1f / %.1f / %.1f", player.getX(), player.getY(), player.getZ()));
        lines.add("Facing: " + player.getHorizontalFacing().asString().toUpperCase(Locale.ROOT));
        lines.add(String.format(Locale.ROOT, "Speed: %.1f b/s", speed));

        PlayerListEntry entry = mc.getNetworkHandler() != null
                ? mc.getNetworkHandler().getPlayerListEntry(player.getUuid())
                : null;
        if (entry != null) {
            lines.add("Ping: " + entry.getLatency() + " ms");
        }

        int pad = 4;
        int lineH = tr.fontHeight + 2;
        int textW = 0;
        for (String s : lines) {
            textW = Math.max(textW, tr.getWidth(s));
        }
        int x = 6, y = 6;
        int boxW = textW + pad * 2;
        int boxH = lines.size() * lineH + pad * 2 + 2;

        // Background panel
        ctx.fill(x, y, x + boxW, y + boxH, 0x90000000);

        // Animated rainbow accent bar on top
        long time = System.currentTimeMillis();
        for (int i = 0; i < boxW; i += 2) {
            float hue = ((time % 4000L) / 4000f + i / 200f) % 1f;
            int color = 0xFF000000 | MathHelper.hsvToRgb(hue, 0.7f, 1f);
            ctx.fill(x + i, y, Math.min(x + i + 2, x + boxW), y + 2, color);
        }

        // Text
        for (int i = 0; i < lines.size(); i++) {
            ctx.drawText(tr, lines.get(i), x + pad, y + pad + 2 + i * lineH, 0xFFFFFFFF, true);
        }
    }

    /** Pulsing red glow at the top and bottom of the screen when health is low. */
    private static void drawLowHealthVignette(DrawContext ctx, ClientPlayerEntity player) {
        float health = player.getHealth();
        if (!player.isAlive() || health > 6f) return;

        float strength = 1f - health / 6f; // 0..1
        float pulse = 0.5f + 0.5f * (float) Math.sin(System.currentTimeMillis() / 250.0);
        int alpha = (int) ((40 + 60 * pulse) * (0.5f + 0.5f * strength));

        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();
        int band = h / 5;
        int edge = (alpha << 24) | 0xCC0000;
        int clear = 0x00CC0000;

        ctx.fillGradient(0, 0, w, band, edge, clear);
        ctx.fillGradient(0, h - band, w, h, clear, edge);
    }
}
