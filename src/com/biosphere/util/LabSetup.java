package com.biosphere.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class LabSetup {
    public record Entry(boolean circle, String name, int points) {
        public Entry {
            if (name.isBlank() || points < 1 || points > 100)
                throw new IllegalArgumentException("Use a name and 1 to 100 points.");
        }
    }

    public static List<Entry> defaults() {
        var entries = new ArrayList<Entry>();
        for (int i = 0; i < 28; i++)
            entries.add(new Entry(i < 24, "Marker " + (i + 1), i < 24 ? 100 : 50));
        return List.copyOf(entries);
    }

    public static List<Entry> loadConfig(Path path) throws IOException {
        var entries = new ArrayList<Entry>();
        for (String line : Files.readAllLines(path)) {
            if (line.isBlank() || line.stripLeading().startsWith("#")) continue;
            var parts = line.trim().split("\\s*,\\s*", -1);
            if (parts.length != 3 || !(parts[0].equalsIgnoreCase("Bacteria") ||
                    parts[0].equalsIgnoreCase("Virus")))
                throw new IllegalArgumentException("Expected Bacteria or Virus, then name and points.");
            entries.add(new Entry(parts[0].equalsIgnoreCase("Bacteria"), parts[1], Integer.parseInt(parts[2])));
            if (entries.size() > 50) throw new IllegalArgumentException("Maximum 50 markers.");
        }
        if (entries.isEmpty()) throw new IllegalArgumentException("The selected setup is empty.");
        return List.copyOf(entries);
    }

    private LabSetup() {}
}
