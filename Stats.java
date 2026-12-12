package com.abdel.prism.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

/** Статистика за сессию. */
public final class Stats {
    static double walked, topSpeed;
    static int jumps, deaths;
    static float damage;
    private static final int[] FPS = new int[600];
    private static int index, filled;
    private static ClientPlayerEntity last;
    private static float health;
    private static boolean grounded, dead;

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null) { last = null; return; }
        FPS[index] = client.getCurrentFps();
        index = (index + 1) % FPS.length;
        filled = Math.min(FPS.length, filled + 1);

        if (p == last) {
            double step = Math.hypot(p.getX() - p.prevX, p.getZ() - p.prevZ);
            // большие скачки считаем телепортом
            if (step < 5) {
                walked += step;
                topSpeed = Math.max(topSpeed, step * 20);
            }
            if (grounded && !p.isOnGround() && p.getVelocity().y > 0.2) jumps++;
            if (p.getHealth() < health) damage += health - p.getHealth();
        }
        boolean nowDead = p.getHealth() <= 0;
        if (nowDead && !dead) deaths++;
        dead = nowDead;
        last = p;
        health = p.getHealth();
        grounded = p.isOnGround();
    }

    static int averageFps() {
        long sum = 0;
        for (int i = 0; i < filled; i++) sum += FPS[i];
        return filled == 0 ? 0 : (int) (sum / filled);
    }

    static int minFps() {
        int min = Integer.MAX_VALUE;
        for (int i = 0; i < filled; i++) min = Math.min(min, FPS[i]);
        return filled == 0 ? 0 : min;
    }
}
