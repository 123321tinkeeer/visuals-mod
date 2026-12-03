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
    public static boolean hudEnabled = true;
    public static ParticleEffects.Mode particleMode = ParticleEffects.Mode.BOTH;

    private static KeyBinding toggleHudKey;
    private static KeyBinding cycleParticlesKey;

    @Override
    public void onInitializeClient() {
        toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visuals.toggle_hud", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, "category.visuals"));
        cycleParticlesKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visuals.cycle_particles", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, "category.visuals"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleHudKey.wasPressed()) {
                hudEnabled = !hudEnabled;
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("HUD: " + (hudEnabled ? "ON" : "OFF")), true);
                }
            }
            while (cycleParticlesKey.wasPressed()) {
                particleMode = particleMode.next();
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("Particles: " + particleMode.label), true);
                }
            }
            HudOverlay.tickSpeed(client);
            ParticleEffects.tick(client);
        });

        HudRenderCallback.EVENT.register(HudOverlay::render);

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient) {
                ParticleEffects.hitBurst(world, entity);
            }
            return ActionResult.PASS;
        });
    }
}
