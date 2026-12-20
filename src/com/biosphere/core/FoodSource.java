package com.biosphere.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class FoodSource {
    public record Pellet(int x, int y) {}
    private final List<Pellet> pellets = new ArrayList<>();

    public FoodSource(int count, int seed, boolean grouped) {
        Sequence rng = new Sequence(seed);
        for (int i = 0; i < count; i++) {
            int x = 12 + rng.next(517), y = 12 + rng.next(307);
            if (grouped) {
                x = (i % 2 == 0 ? 135 : 405) + (x - 270) / 3;
                y = (i % 4 < 2 ? 85 : 245) + (y - 165) / 3;
            }
            pellets.add(new Pellet(x, y));
        }
    }

    public boolean tryToEat(int x, int y) {
        for (int i = 0; i < pellets.size(); i++) {
            Pellet p = pellets.get(i);
            int dx = p.x() - x, dy = p.y() - y;
            if (dx * dx + dy * dy <= 196) {
                pellets.remove(i);
                return true;
            }
        }
        return false;
    }

    public List<Pellet> pellets() { return Collections.unmodifiableList(pellets); }
    public int count() { return pellets.size(); }
}
