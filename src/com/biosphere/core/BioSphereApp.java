package com.biosphere.core;

import com.biosphere.ui.BioSphereGUI;
import com.biosphere.util.LabSetup;
import java.io.IOException;
import java.nio.file.Path;
import javax.swing.SwingUtilities;

public final class BioSphereApp {
    public static void main(String[] args) throws IOException {
        if (args.length > 0 && args[0].equals("--csv")) {
            int seed = args.length > 1 ? Integer.parseInt(args[1]) : 42;
            int food = args.length > 2 ? Integer.parseInt(args[2]) : 144;
            var roster = args.length > 3 ? LabSetup.loadConfig(Path.of(args[3])) : LabSetup.defaults();
            Experiment run = new Experiment(seed, food, roster);
            for (int i = 0; i < Experiment.END; i++) run.step();
            System.out.print(run.csv());
            return;
        }
        var roster = args.length == 0 ? LabSetup.defaults() : LabSetup.loadConfig(Path.of(args[0]));
        SwingUtilities.invokeLater(() -> new BioSphereGUI(roster).setVisible(true));
    }
}
