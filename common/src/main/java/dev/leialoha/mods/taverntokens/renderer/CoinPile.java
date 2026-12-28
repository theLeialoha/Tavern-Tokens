package dev.leialoha.mods.taverntokens.renderer;

import java.util.ArrayList;
import java.util.List;

final class CoinPile {

    record Resting(float x, float y, float z, float direction, float tilt) {
    }

    private static final int CELLS = 32;
    private static final float WIDTH = 7.4F;
    private static final float CELL = WIDTH / CELLS;
    private static final float REACH = 1.9F;
    private static final int TRIES = 3;
    private static final int SLOPES = 6;
    private static final float SLOPE_STEP = 0.12F;
    private static final float SLOPE_COST = 0.05F;

    static List<Resting> settle(int coins, float radius, float thickness) {
        float[][] ground = new float[CELLS][CELLS];
        List<Resting> pile = new ArrayList<>();
        for (int coin = 0; coin < coins; coin++) {
            float[] best = null;
            for (int attempt = 0; attempt < TRIES; attempt++) {
                int step = coin * TRIES + attempt + 1;
                float x = spread(step * 0.7548777F);
                float z = spread(step * 0.5698403F);
                float[] rest = rest(ground, x, z, radius);
                if (best == null || rest[5] < best[5]) best = rest;
            }
            cover(ground, best, radius, thickness);
            pile.add(new Resting(best[0], best[2] + thickness / 2, best[1],
                (float) Math.toDegrees(Math.atan2(best[4], best[3])),
                (float) Math.toDegrees(Math.atan(Math.hypot(best[3], best[4])))));
        }
        return List.copyOf(pile);
    }

    private static float spread(float value) {
        return (value - (float) Math.floor(value)) * REACH * 2 - REACH;
    }

    private static float middle(int cell) {
        return (cell + 0.5F) * CELL - WIDTH / 2;
    }

    private static float[] rest(float[][] ground, float x, float z, float radius) {
        float[] best = null;
        for (int east = -SLOPES; east <= SLOPES; east++) {
            for (int south = -SLOPES; south <= SLOPES; south++) {
                if (east * east + south * south > SLOPES * SLOPES) continue;
                float slopeX = east * SLOPE_STEP;
                float slopeZ = south * SLOPE_STEP;
                float height = 0;
                for (int i = 0; i < CELLS; i++) {
                    for (int j = 0; j < CELLS; j++) {
                        float dx = middle(i) - x;
                        float dz = middle(j) - z;
                        if (dx * dx + dz * dz > radius * radius) continue;
                        height = Math.max(height, ground[i][j] - slopeX * dx - slopeZ * dz);
                    }
                }
                float cost = height + SLOPE_COST * (float) Math.hypot(slopeX, slopeZ);
                if (best == null || cost < best[5]) best = new float[] {x, z, height, slopeX, slopeZ, cost};
            }
        }
        return best;
    }

    private static void cover(float[][] ground, float[] rest, float radius, float thickness) {
        float top = thickness * (float) Math.sqrt(1 + rest[3] * rest[3] + rest[4] * rest[4]);
        for (int i = 0; i < CELLS; i++) {
            for (int j = 0; j < CELLS; j++) {
                float dx = middle(i) - rest[0];
                float dz = middle(j) - rest[1];
                if (dx * dx + dz * dz > radius * radius) continue;
                ground[i][j] = Math.max(ground[i][j], rest[2] + rest[3] * dx + rest[4] * dz + top);
            }
        }
    }

    private CoinPile() {
    }
}
