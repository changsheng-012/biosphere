package com.biosphere.entities;

import com.biosphere.core.FoodSource;
import com.biosphere.core.Sequence;

public abstract class Organism {
    private final String name;
    private final Sequence motion;
    private int x, y, dx, dy;
    protected int health;

    protected Organism(String name, int health, int seed) {
        this.name = name;
        this.health = health;
        motion = new Sequence(seed);
        x = 14 + motion.next(513);
        y = 14 + motion.next(303);
        dx = (motion.next(4) + 2) * (motion.next(2) == 1 ? 1 : -1);
        dy = (motion.next(4) + 2) * (motion.next(2) == 1 ? 1 : -1);
    }

    public final void step(FoodSource food) {
        if (!isAlive()) return;
        int nx = x + dx + motion.next(7) - 3;
        int ny = y + dy + motion.next(7) - 3;
        if (nx < 10 || nx > 530) dx = -dx;
        if (ny < 10 || ny > 320) dy = -dy;
        x = Math.max(10, Math.min(530, nx));
        y = Math.max(10, Math.min(320, ny));
        performAction(food);
    }

    protected abstract void performAction(FoodSource food);

    public void takeDamage(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Negative damage");
        health = Math.max(0, health - amount);
    }

    public String getStatus() { return name + " (HP " + health + ")"; }
    public boolean isAlive() { return health > 0; }
    public int health() { return health; }
    public int x() { return x; }
    public int y() { return y; }
}
