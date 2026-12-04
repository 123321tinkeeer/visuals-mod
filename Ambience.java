package com.example.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.random.Random;

/** Client-side ambience: fixed time of day, weather and floating ambient particles. Visual only. */
public final class Ambience {

    public enum TimeMode {
        OFF("Server", -1),
        SUNRISE("Sunrise", 23000),
        DAY("Day", 1000),
        NOON("Noon", 6000),
        SUNSET("Sunset", 12500),
        NIGHT("Night", 15000),
        MIDNIGHT("Midnight", 18000),
        SPIN("Time-lapse", -2);

        public final String label;
        public final long ticks;

        TimeMode(String label, long ticks) {
            this.label = label;
            this.ticks = ticks;
        }

        public TimeMode next() {
            TimeMode[] all = values();
            return all[(ordinal() + 1) % all.length];
        }
    }

    public enum WeatherMode {
        OFF("Server"), CLEAR("Clear"), RAIN("Rain"), STORM("Storm");

        public final String label;

        WeatherMode(String label) {
            this.label = label;
        }

        public WeatherMode next() {
            WeatherMode[] all = values();
            return all[(ordinal() + 1) % all.length];
        }
    }

    public enum AmbientParticles {
        OFF("Off"), SNOW("Snow"), ASH("Ash"), PETALS("Petals"), SPARKLES("Sparkles");

        public final String label;

        AmbientParticles(String label) {
            this.label = label;
        }

        public AmbientParticles next() {
            AmbientParticles[] all = values();
            return all[(ordinal() + 1) % all.length];
        }
    }

    private static long spin = 0;

    private Ambience() {}

    public static void tick(MinecraftClient client) {
        ClientWorld world = client.world;
        ClientPlayerEntity player = client.player;
        if (world == null || player == null) return;

        applyTime(world);
        applyWeather(world);

        if (!client.isPaused()) {
            spawnAmbient(world, player);
        }
    }

    private static void applyTime(ClientWorld world) {
        TimeMode mode = Settings.timeMode;
        if (mode == TimeMode.OFF) return;

        long value;
        if (mode == TimeMode.SPIN) {
            spin = (spin + 60) % 24000;
            value = spin;
        } else {
            value = mode.ticks;
        }

        if (world.getLevelProperties() instanceof ClientWorld.Properties props) {
            props.setTimeOfDay(value);
        }
    }

    private static void applyWeather(ClientWorld world) {
        switch (Settings.weatherMode) {
            case CLEAR -> {
                world.setRainGradient(0f);
                world.setThunderGradient(0f);
            }
            case RAIN -> {
                world.setRainGradient(1f);
                world.setThunderGradient(0f);
            }
            case STORM -> {
                world.setRainGradient(1f);
                world.setThunderGradient(1f);
            }
            default -> {
            }
        }
    }

    private static void spawnAmbient(ClientWorld world, ClientPlayerEntity player) {
        AmbientParticles mode = Settings.ambientParticles;
        if (mode == AmbientParticles.OFF) return;

        Random rnd = world.getRandom();
        for (int i = 0; i < 4; i++) {
            double x = player.getX() + (rnd.nextDouble() - 0.5) * 20.0;
            double y = player.getY() + rnd.nextDouble() * 8.0 - 1.0;
            double z = player.getZ() + (rnd.nextDouble() - 0.5) * 20.0;

            switch (mode) {
                case SNOW -> world.addParticle(ParticleTypes.SNOWFLAKE, x, y, z, 0.0, -0.04, 0.0);
                case ASH -> world.addParticle(ParticleTypes.ASH, x, y, z, 0.0, -0.02, 0.0);
                case PETALS -> world.addParticle(ParticleTypes.CHERRY_LEAVES, x, y, z, 0.0, -0.02, 0.0);
                case SPARKLES -> world.addParticle(ParticleTypes.END_ROD, x, y, z,
                        (rnd.nextDouble() - 0.5) * 0.02, 0.01, (rnd.nextDouble() - 0.5) * 0.02);
                default -> {
                }
            }
        }
    }
}
