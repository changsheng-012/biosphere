package com.biosphere.entities;

import com.biosphere.core.FoodSource;

/** The original green circle. All values are fictional game points. */
public final class Bacteria extends Organism {
    public Bacteria(String name, int health, int seed) {
        super(name, health, seed);
    }

    @Override protected void performAction(FoodSource food) {
        if (food.tryToEat(x(), y())) health = Math.min(100, health + 20);
        else takeDamage(1);
    }
}
