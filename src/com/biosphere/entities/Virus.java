package com.biosphere.entities;

import com.biosphere.core.FoodSource;

/** The original diamond, used as a passive motion reference. */
public final class Virus extends Organism {
    public Virus(String name, int health, int seed) {
        super(name, health, seed);
    }

    @Override protected void performAction(FoodSource food) {
        // Reference markers move without consuming points or interacting with circles.
    }
}
