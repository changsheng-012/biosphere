package com.biosphere.ui;

import com.biosphere.core.Experiment;
import com.biosphere.util.LabSetup.Entry;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

public final class BioSphereGUI extends JFrame {
    private final List<Entry> roster;
    private final PetriPanel left = new PetriPanel("A    Scattered");
    private final PetriPanel right = new PetriPanel("B    Clustered");
    private final JLabel tick = new JLabel();
    private final JSpinner seed = new JSpinner(new SpinnerNumberModel(42, 0, 999999, 1));
    private final JSpinner food = new JSpinner(new SpinnerNumberModel(144, 0, 400, 8));
    private final JButton play = new JButton("Play");
    private final Timer clock = new Timer(115, e -> advance());
    private Experiment run;

    public BioSphereGUI(List<Entry> roster) {
        super("BioSphere   /   Twin worlds");
        this.roster = List.copyOf(roster);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 590));
        var controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 12));
        controls.add(new JLabel("  Seed")); controls.add(seed);
        controls.add(new JLabel("Pellets")); controls.add(food);
        controls.add(button("Apply & reset", this::reset));
        play.addActionListener(e -> {
            if (clock.isRunning()) pause();
            else {
                if (run.tick() == Experiment.END) reset();
                clock.start();
                play.setText("Pause");
            }
        });
        controls.add(play);
        controls.add(button("Step", () -> { pause(); advance(); }));
        controls.add(tick);
        var panels = new JPanel(new GridLayout(1, 2, 5, 0));
        panels.add(left); panels.add(right);
        var actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
        actions.add(new JLabel("Both worlds"));
        actions.add(button("Add circle", () -> addMarker(true)));
        actions.add(button("Add diamond", () -> addMarker(false)));
        actions.add(button("Pulse (-15 points)", () -> { run.pulse(); refresh(); }));
        actions.add(button("Save CSV", this::save));
        add(controls, BorderLayout.NORTH);
        add(panels, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
        reset();
        pack();
        setLocationRelativeTo(null);
    }

    private JButton button(String name, Runnable callback) {
        JButton button = new JButton(name);
        button.addActionListener(e -> callback.run());
        return button;
    }

    private void pause() {
        clock.stop();
        play.setText("Play");
    }

    private void reset() {
        pause();
        run = new Experiment((int) seed.getValue(), (int) food.getValue(), roster);
        refresh();
    }

    private void advance() {
        run.step();
        if (run.tick() == Experiment.END) { pause(); play.setText("Replay"); }
        refresh();
    }

    private void addMarker(boolean circle) {
        if (run.left.agents().size() == 50) {
            pause();
            JOptionPane.showMessageDialog(this, "Maximum 50 markers. Reset to start again.");
            return;
        }
        run.add(new Entry(circle, "New marker", circle ? 100 : 50));
        refresh();
    }

    private void refresh() {
        left.display(run.left);
        right.display(run.right);
        tick.setText("Step " + run.tick() + " / " + Experiment.END);
    }

    private void save() {
        pause();
        JFileChooser picker = new JFileChooser();
        picker.setSelectedFile(new java.io.File("biosphere.csv"));
        if (picker.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        var path = picker.getSelectedFile().toPath();
        if (Files.exists(path) && JOptionPane.showConfirmDialog(this, "Replace this file?",
            "Save CSV", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            Files.writeString(path, run.csv());
        } catch (IOException error) {
            JOptionPane.showMessageDialog(this, error.getMessage());
        }
    }
}
