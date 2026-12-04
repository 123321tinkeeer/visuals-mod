package com.example.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class VisualsClient implements ClientModInitializer {
    private static KeyBinding menuKey;
    private static KeyBinding toggleHudKey;
    private static KeyBinding cycleParticlesKey;
    private static KeyBinding zoomKey;

    @Override
    public void onInitializeClient() {
        Settings.load();

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visuals.open_menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.visuals"));
        toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visuals.toggle_hud", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, "category.visuals"));
        cycleParticlesKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visuals.cycle_particles", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, "category.visuals"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visuals.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.visuals"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new VisualsScreen());
                }
            }
            while (toggleHudKey.wasPressed()) {
                Settings.hud = !Settings.hud;
                Settings.save();
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("HUD: " + (Settings.hud ? "ON" : "OFF")), true);
                }
            }
            while (cycleParticlesKey.wasPressed()) {
                Settings.particleMode = Settings.particleMode.next();
                Settings.save();
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("Particles: " + Settings.particleMode.label), true);
                }
            }

            Zoom.tick(client, zoomKey.isPressed());
            HudOverlay.tickSpeed(client);
            ParticleEffects.tick(client);
            Ambience.tick(client);
        });

        HudRenderCallback.EVENT.register(HudOverlay::render);

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient) {
                HudOverlay.lastHitMs = System.currentTimeMillis();
                ParticleEffects.hitBurst(world, entity);
            }
            return ActionResult.PASS;
        });
    }
}
