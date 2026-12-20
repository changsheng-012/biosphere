# BioSphere

**If two worlds start with the same resources, does their layout change who lasts longer?**

BioSphere is a Java Swing simulation with an interactive browser companion. Two worlds share a starting roster, motion sequences and pellet count. One scatters its pellets across the field. The other groups them into four patches.

**[Run the live simulation](https://changsheng-012.github.io/biosphere/)** · [Java engine](src/com/biosphere/core) · [Browser engine](docs/engine.js) · [Cross-platform checks](test/parity.js)

![Twin worlds at step 18 with identical motion and different food layouts](docs/twin-worlds.jpg)

## Watch the lead change

Keep seed **42** and **144 pellets**. Drag the timeline to step 119 and then to step 180.

| Step | A · Scattered | B · Clustered |
| --- | ---: | ---: |
| 0 | 24 active | 24 active |
| 119 | 23 active | 19 active |
| 180 | 2 active | 5 active |

The early leader finishes behind in this run. Try another seed before drawing any conclusion about placement. The **Export CSV** button gives you all 181 rows, including the initial state, for a spreadsheet or notebook.

## What the simulation models

- **Green circles** move with their own deterministic sequence. Each step costs one point unless a circle picks up a nearby gold pellet. A pickup restores up to 20 points, capped at 100. At zero the circle stops.
- **Purple diamonds** follow the same kind of movement and serve as visual reference markers. They do not consume pellets or affect the circles.
- **The two worlds** update in the same order. Each circle has its own motion sequence, so removing one circle never changes the random draws of another.
- **The timeline** shows active circles throughout the run. The solid mint line tracks A and the dashed blue line tracks B.

The names `Bacteria` and `Virus` come from the original Java exercise. The rules are fictional and designed to demonstrate object-oriented programming and reproducible comparisons. They carry no real biological interpretation.

## Desktop version

Install a JDK 21. On Windows, double-click [run.bat](run.bat). On macOS or Linux, run these commands from the repository root.

```sh
javac -encoding UTF-8 -d out -sourcepath src src/com/biosphere/core/BioSphereApp.java
java -cp out com.biosphere.core.BioSphereApp
```

Use **Apply & reset** after changing the seed or pellet count. Add markers to both worlds, pause, step forward or apply a one-time 15-point pulse to all circles. The desktop CSV contains the elapsed steps, including any manual changes. Resetting starts the original roster again.

To supply a custom roster, pass [setup.example.txt](setup.example.txt) as the first argument. The loader accepts up to 50 markers and validates their initial points. No configuration file is needed for the default run.

## Terminal and browser

```sh
java -cp out com.biosphere.core.BioSphereApp --csv 42 144 > run.csv
java -cp out com.biosphere.core.BioSphereApp --csv 42 144 setup.example.txt > custom.csv
```

The [browser version](docs/index.html) also runs by opening `docs/index.html` directly. It supports seeds, pellet counts, playback speed, trails and timeline scrubbing. Custom rosters and manual interventions are desktop features.

## Engineering notes

A single Swing timer drives both worlds. Rendering reads the state on the event dispatch thread. This removes per-marker threads and prevents repeated background loops when the pulse button is pressed. The browser precomputes states and interpolates drawing positions without changing the integer simulation.

Run the Java checks and the browser comparison with JDK 21 and Node.js 22.

```sh
javac -encoding UTF-8 -cp out -d out test/WorldTest.java
java -Djava.awt.headless=true -cp out WorldTest
node test/parity.js out
```

The Java checks cover deterministic replay, boundaries, starting conditions, the marker limit, one-time pulses and offscreen drawing. The comparison checks all seven CSV fields across six scenarios and **1,086 data rows**. It compares aggregate outputs, not individual pixels.

The 180-step horizon and 400-pellet cap keep this a small interactive experiment. Each active circle checks the remaining pellets in insertion order. For larger scenes, a spatial grid could reduce the number of distance checks while preserving the original tie order.

[![Test](https://github.com/changsheng-012/biosphere/actions/workflows/test.yml/badge.svg)](https://github.com/changsheng-012/biosphere/actions/workflows/test.yml)
