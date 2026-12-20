package com.biosphere.core;

import com.biosphere.util.LabSetup.Entry;
import java.util.List;

public final class Experiment {
    public static final int END = 180;
    public static final String HEADER = "tick,scattered_active,clustered_active,scattered_points,clustered_points,scattered_food,clustered_food";
    public final World left, right;
    private final StringBuilder history = new StringBuilder(HEADER).append('\n');
    private int tick;

    public Experiment(int seed, int food, List<Entry> roster) {
        if (seed < 0 || seed > 999999 || food < 0 || food > 400 || roster.isEmpty() || roster.size() > 50)
            throw new IllegalArgumentException("Choose seed 0–999999, food 0–400 and 1–50 markers.");
        left = new World(seed, food, false, roster);
        right = new World(seed, food, true, roster);
        record();
    }

    public void step() {
        if (tick >= END) return;
        left.step();
        right.step();
        tick++;
        record();
    }

    public void add(Entry entry) {
        left.add(entry);
        right.add(entry);
        revise();
    }

    public void pulse() {
        left.pulse();
        right.pulse();
        revise();
    }

    private void revise() {
        history.setLength(history.lastIndexOf("\n", history.length() - 2) + 1);
        record();
    }

    private void record() {
        history.append(tick).append(',').append(left.active()).append(',').append(right.active())
            .append(',').append(left.points()).append(',').append(right.points())
            .append(',').append(left.food().count()).append(',').append(right.food().count()).append('\n');
    }

    public int tick() { return tick; }
    public String csv() { return history.toString(); }
}
