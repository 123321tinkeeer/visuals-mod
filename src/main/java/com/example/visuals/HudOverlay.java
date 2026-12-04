package com.example.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class HudOverlay {
    /** Horizontal speed in blocks per second (updated every client tick). */
    public static double speed = 0.0;
    /** Time of the last attack on an entity (for the hit marker). */
    public static long lastHitMs = 0L;

    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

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
        if (Settings.rainbowBorder) drawRainbowBorder(ctx);
        if (Settings.hitMarker) drawHitMarker(ctx);

        if (mc.getDebugHud().shouldShowDebugHud()) return;

        if (Settings.hud) drawInfoPanel(ctx, mc, player);
        if (Settings.keystrokes) drawKeystrokes(ctx, mc);
        if (Settings.armorHud) drawArmor(ctx, mc, player);
    }

    // ---------------------------------------------------------------- info panel

    private static void drawInfoPanel(DrawContext ctx, MinecraftClient mc, ClientPlayerEntity player) {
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

        ctx.fill(x, y, x + boxW, y + boxH, 0x90000000);

        long time = System.currentTimeMillis();
        for (int i = 0; i < boxW; i += 2) {
            float hue = ((time % 4000L) / 4000f + i / 200f) % 1f;
            ctx.fill(x + i, y, Math.min(x + i + 2, x + boxW), y + 2, rainbow(hue));
        }

        for (int i = 0; i < lines.size(); i++) {
            ctx.drawText(tr, lines.get(i), x + pad, y + pad + 2 + i * lineH, 0xFFFFFFFF, true);
        }
    }

    // ---------------------------------------------------------------- keystrokes

    private static void drawKeystrokes(DrawContext ctx, MinecraftClient mc) {
        TextRenderer tr = mc.textRenderer;
        int size = 22, gap = 2;
        int col = size + gap;
        int x0 = 6;
        int y0 = ctx.getScaledWindowHeight() / 2 - 30;

        drawKey(ctx, tr, "W", x0 + col, y0, size, size, mc.options.forwardKey.isPressed());
        drawKey(ctx, tr, "A", x0, y0 + col, size, size, mc.options.leftKey.isPressed());
        drawKey(ctx, tr, "S", x0 + col, y0 + col, size, size, mc.options.backKey.isPressed());
        drawKey(ctx, tr, "D", x0 + col * 2, y0 + col, size, size, mc.options.rightKey.isPressed());

        int fullW = size * 3 + gap * 2;
        int rowY = y0 + col * 2;
        drawKey(ctx, tr, "SPACE", x0, rowY, fullW, 14, mc.options.jumpKey.isPressed());

        int half = (fullW - gap) / 2;
        int mouseY = rowY + 14 + gap;
        drawKey(ctx, tr, "LMB", x0, mouseY, half, 16, mc.options.attackKey.isPressed());
        drawKey(ctx, tr, "RMB", x0 + half + gap, mouseY, half, 16, mc.options.useKey.isPressed());
    }

    private static void drawKey(DrawContext ctx, TextRenderer tr, String label,
                                int x, int y, int w, int h, boolean pressed) {
        ctx.fill(x, y, x + w, y + h, pressed ? 0xB0FFFFFF : 0x80000000);
        int textColor = pressed ? 0xFF000000 : 0xFFFFFFFF;
        ctx.drawText(tr, label, x + (w - tr.getWidth(label)) / 2, y + (h - 8) / 2, textColor, false);
    }

    // ---------------------------------------------------------------- armor HUD

    private static void drawArmor(DrawContext ctx, MinecraftClient mc, ClientPlayerEntity player) {
        TextRenderer tr = mc.textRenderer;
        int x = ctx.getScaledWindowWidth() - 22;
        int y = ctx.getScaledWindowHeight() / 2 - 40;

        for (EquipmentSlot slot : ARMOR) {
            ItemStack stack = player.getEquippedStack(slot);
            if (!stack.isEmpty()) {
                ctx.drawItem(stack, x, y);
                ctx.drawStackOverlay(tr, stack, x, y);
                if (stack.isDamageable()) {
                    int max = stack.getMaxDamage();
                    int left = max - stack.getDamage();
                    float pct = max == 0 ? 0f : (float) left / max;
                    int rgb = MathHelper.hsvToRgb(pct * 0.33f, 1f, 1f);
                    String s = String.valueOf(left);
                    ctx.drawText(tr, s, x - tr.getWidth(s) - 3, y + 4, 0xFF000000 | rgb, true);
                }
            }
            y += 18;
        }
    }

    // ---------------------------------------------------------------- effects

    /** Red X around the crosshair for a moment after you hit something. */
    private static void drawHitMarker(DrawContext ctx) {
        long age = System.currentTimeMillis() - lastHitMs;
        if (age > 300) return;

        int alpha = (int) (255 * (1f - age / 300f));
        int color = (alpha << 24) | 0xFF3030;
        int cx = ctx.getScaledWindowWidth() / 2;
        int cy = ctx.getScaledWindowHeight() / 2;

        for (int i = 3; i <= 7; i++) {
            ctx.fill(cx + i, cy + i, cx + i + 1, cy + i + 1, color);
            ctx.fill(cx - i - 1, cy + i, cx - i, cy + i + 1, color);
            ctx.fill(cx + i, cy - i - 1, cx + i + 1, cy - i, color);
            ctx.fill(cx - i - 1, cy - i - 1, cx - i, cy - i, color);
        }
    }

    /** Animated rainbow frame around the whole screen. */
    private static void drawRainbowBorder(DrawContext ctx) {
        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();
        int t = 2;
        int seg = 6;
        float base = (System.currentTimeMillis() % 3000L) / 3000f;

        for (int x = 0; x < w; x += seg) {
            int c = rainbow(base + x / (float) w);
            int x2 = Math.min(x + seg, w);
            ctx.fill(x, 0, x2, t, c);
            ctx.fill(x, h - t, x2, h, c);
        }
        for (int y = 0; y < h; y += seg) {
            int c = rainbow(base + 1f + y / (float) h);
            int y2 = Math.min(y + seg, h);
            ctx.fill(0, y, t, y2, c);
            ctx.fill(w - t, y, w, y2, c);
        }
    }

    /** Pulsing red glow at the top and bottom of the screen when health is low. */
    private static void drawLowHealthVignette(DrawContext ctx, ClientPlayerEntity player) {
        float health = player.getHealth();
        if (!player.isAlive() || health > 6f) return;

        float strength = 1f - health / 6f;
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

    private static int rainbow(float hue) {
        float h = hue - (float) Math.floor(hue);
        return 0xFF000000 | MathHelper.hsvToRgb(h, 0.8f, 1f);
    }
}
