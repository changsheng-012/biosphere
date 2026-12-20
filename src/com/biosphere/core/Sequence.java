package com.biosphere.core;

/** Small, reproducible sequence for the toy's integer coordinates. */
public final class Sequence {
    private int state;

    public Sequence(int seed) {
        state = seed;
    }

    public int next(int bound) {
        state = 1664525 * state + 1013904223;
        return (state >>> 8) % bound;
    }
}
