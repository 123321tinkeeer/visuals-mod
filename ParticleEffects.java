package com.example.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.world.World;

public final class ParticleEffects {
    public enum Mode {
        OFF("Off"), AURA("Aura"), TRAIL("Trail"), BOTH("Aura + Trail");

        public final String label;

        Mode(String label) {
            this.label = label;
        }

        public Mode next() {
            Mode[] all = values();
            return all[(ordinal() + 1) % all.length];
        }

        boolean aura() {
            return this == AURA || this == BOTH;
        }

        boolean trail() {
            return this == TRAIL || this == BOTH;
        }
    }

    private static int ticks = 0;
    private static boolean wasOnGround = true;

    private ParticleEffects() {}

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        ClientWorld world = client.world;
        if (player == null || world == null || client.isPaused()) return;

        // Ring of clouds + sparkles when you jump
        boolean onGround = player.isOnGround();
        if (Settings.jumpRings && wasOnGround && !onGround && player.getVelocity().y > 0.1) {
            jumpRing(world, player);
        }
        wasOnGround = onGround;

        Mode mode = Settings.particleMode;
        if (mode == Mode.OFF) return;
        ticks++;

        // Two spiral arms rotating around the player, bobbing up and down
        if (mode.aura()) {
            double height = (Math.sin(ticks * 0.08) * 0.5 + 0.5) * player.getHeight();
            for (int arm = 0; arm < 2; arm++) {
                double angle = ticks * 0.25 + arm * Math.PI;
                double x = player.getX() + Math.cos(angle) * 0.9;
                double z = player.getZ() + Math.sin(angle) * 0.9;
                world.addParticle(ParticleTypes.END_ROD, x, player.getY() + height, z, 0.0, 0.01, 0.0);
            }
        }

        // Sparks behind the player while sprinting / moving fast
        if (mode.trail() && (player.isSprinting() || HudOverlay.speed > 4.0)) {
            for (int i = 0; i < 2; i++) {
                double ox = player.getRandom().nextDouble() - 0.5;
                double oz = player.getRandom().nextDouble() - 0.5;
                world.addParticle(ParticleTypes.FIREWORK,
                        player.getX() + ox * 0.6, player.getY() + 0.1, player.getZ() + oz * 0.6,
                        0.0, 0.02, 0.0);
            }
        }
    }

    private static void jumpRing(ClientWorld world, ClientPlayerEntity player) {
        int count = 24;
        for (int i = 0; i < count; i++) {
            double a = i * (Math.PI * 2.0 / count);
            double dx = Math.cos(a);
            double dz = Math.sin(a);
            world.addParticle(ParticleTypes.CLOUD,
                    player.getX() + dx * 0.3, player.getY() + 0.05, player.getZ() + dz * 0.3,
                    dx * 0.15, 0.02, dz * 0.15);
            if (i % 2 == 0) {
                world.addParticle(ParticleTypes.END_ROD,
                        player.getX() + dx * 0.2, player.getY() + 0.1, player.getZ() + dz * 0.2,
                        dx * 0.07, 0.04, dz * 0.07);
            }
        }
    }

    public static void hitBurst(World world, Entity target) {
        if (Settings.particleMode == Mode.OFF) return;
        for (int i = 0; i < 14; i++) {
            double vx = world.getRandom().nextGaussian() * 0.15;
            double vy = world.getRandom().nextDouble() * 0.25;
            double vz = world.getRandom().nextGaussian() * 0.15;
            world.addParticle(ParticleTypes.CRIT, target.getX(), target.getBodyY(0.5), target.getZ(), vx, vy, vz);
        }
    }
}
