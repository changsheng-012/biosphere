package com.biosphere.core;

import com.biosphere.entities.Bacteria;
import com.biosphere.entities.Organism;
import com.biosphere.entities.Virus;
import com.biosphere.util.LabSetup.Entry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class World {
    private final int seed;
    private final FoodSource food;
    private final List<Organism> agents = new ArrayList<>();

    public World(int seed, int pellets, boolean grouped, List<Entry> roster) {
        this.seed = seed;
        food = new FoodSource(pellets, seed, grouped);
        roster.forEach(this::add);
    }

    public void add(Entry entry) {
        if (agents.size() >= 50) throw new IllegalStateException("Maximum 50 markers.");
        int motion = seed + (agents.size() + 1) * 7919;
        agents.add(entry.circle() ? new Bacteria(entry.name(), entry.points(), motion)
                                 : new Virus(entry.name(), entry.points(), motion));
    }

    public void step() {
        for (Organism agent : agents) agent.step(food);
    }

    public void pulse() {
        for (Organism agent : agents)
            if (agent instanceof Bacteria) agent.takeDamage(15);
    }

    public int active() {
        int n = 0;
        for (Organism agent : agents)
            if (agent instanceof Bacteria && agent.isAlive()) n++;
        return n;
    }

    public int points() {
        int total = 0;
        for (Organism agent : agents)
            if (agent instanceof Bacteria) total += agent.health();
        return total;
    }

    public List<Organism> agents() { return Collections.unmodifiableList(agents); }
    public FoodSource food() { return food; }
}
