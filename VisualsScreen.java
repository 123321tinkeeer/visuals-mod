package com.example.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class VisualsScreen extends Screen {
    private static final int BTN_W = 150;
    private static final int BTN_H = 20;
    private static final int GAP = 6;
    private static final int ROW = BTN_H + GAP;
    private static final int FULL_W = BTN_W * 2 + GAP;

    public VisualsScreen() {
        super(Text.literal("Visuals"));
    }

    private int top() {
        return this.height / 2 - 84;
    }

    @Override
    protected void init() {
        int left = this.width / 2 - BTN_W - GAP / 2;
        int right = this.width / 2 + GAP / 2;
        int top = top();

        addDrawableChild(toggle("HUD", () -> Settings.hud, v -> Settings.hud = v, left, top));
        addDrawableChild(toggle("Keystrokes", () -> Settings.keystrokes, v -> Settings.keystrokes = v, right, top));
        addDrawableChild(toggle("Armor HUD", () -> Settings.armorHud, v -> Settings.armorHud = v, left, top + ROW));
        addDrawableChild(toggle("Hit marker", () -> Settings.hitMarker, v -> Settings.hitMarker = v, right, top + ROW));
        addDrawableChild(toggle("Rainbow border", () -> Settings.rainbowBorder, v -> Settings.rainbowBorder = v, left, top + ROW * 2));
        addDrawableChild(toggle("Jump rings", () -> Settings.jumpRings, v -> Settings.jumpRings = v, right, top + ROW * 2));

        addDrawableChild(cycle(() -> "Particles: " + Settings.particleMode.label,
                () -> Settings.particleMode = Settings.particleMode.next(),
                left, top + ROW * 3, FULL_W));

        addDrawableChild(cycle(() -> "Time: " + Settings.timeMode.label,
                () -> Settings.timeMode = Settings.timeMode.next(),
                left, top + ROW * 4, BTN_W));
        addDrawableChild(cycle(() -> "Weather: " + Settings.weatherMode.label,
                () -> Settings.weatherMode = Settings.weatherMode.next(),
                right, top + ROW * 4, BTN_W));

        addDrawableChild(cycle(() -> "Ambient: " + Settings.ambientParticles.label,
                () -> Settings.ambientParticles = Settings.ambientParticles.next(),
                left, top + ROW * 5, FULL_W));

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(left, top + ROW * 6 + 4, FULL_W, BTN_H).build());
    }

    private ButtonWidget toggle(String name, BooleanSupplier getter, Consumer<Boolean> setter, int x, int y) {
        return ButtonWidget.builder(label(name, getter.getAsBoolean()), b -> {
            setter.accept(!getter.getAsBoolean());
            Settings.save();
            b.setMessage(label(name, getter.getAsBoolean()));
        }).dimensions(x, y, BTN_W, BTN_H).build();
    }

    private ButtonWidget cycle(Supplier<String> text, Runnable action, int x, int y, int w) {
        return ButtonWidget.builder(Text.literal(text.get()), b -> {
            action.run();
            Settings.save();
            b.setMessage(Text.literal(text.get()));
        }).dimensions(x, y, w, BTN_H).build();
    }

    private static Text label(String name, boolean on) {
        return Text.literal(name + ": ")
                .append(Text.literal(on ? "ON" : "OFF").formatted(on ? Formatting.GREEN : Formatting.RED));
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.renderBackground(ctx, mouseX, mouseY, delta);

        int x1 = this.width / 2 - 170;
        int x2 = this.width / 2 + 170;
        int y1 = top() - 40;
        int y2 = top() + 204;

        ctx.fill(x1, y1, x2, y2, 0xC0101018);

        long time = System.currentTimeMillis();
        for (int i = x1; i < x2; i += 2) {
            float hue = ((time % 4000L) / 4000f + (i - x1) / 340f) % 1f;
            int color = 0xFF000000 | MathHelper.hsvToRgb(hue, 0.7f, 1f);
            ctx.fill(i, y1, Math.min(i + 2, x2), y1 + 3, color);
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(this.textRenderer, "Visuals", this.width / 2, top() - 26, 0xFFFFFFFF);
        ctx.drawCenteredTextWithShadow(this.textRenderer, "H - HUD   J - particles   C - zoom",
                this.width / 2, top() + 190, 0xFFAAAAAA);
    }
}
