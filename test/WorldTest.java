import com.biosphere.core.*;
import com.biosphere.util.LabSetup;
import com.biosphere.ui.PetriPanel;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import javax.swing.SwingUtilities;

public final class WorldTest {
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("Unexpected simulation state");
    }

    public static void main(String[] args) throws Exception {
        var roster = LabSetup.defaults();
        check(roster.size() == 28 && LabSetup.loadConfig(Path.of("setup.example.txt")).size() == 5);
        var pair = new Experiment(42, 144, roster);
        var repeat = new Experiment(42, 144, roster);
        check(pair.left.points() == 2400 && pair.left.active() == 24);
        check(pair.left.food().count() == pair.right.food().count());
        check(!pair.left.food().pellets().equals(pair.right.food().pellets()));
        for (int i = 0; i < roster.size(); i++) {
            var a = pair.left.agents().get(i);
            var b = pair.right.agents().get(i);
            check(a.x() == b.x() && a.y() == b.y());
        }
        for (int i = 0; i < 200; i++) {
            var remaining = pair.left.food().count();
            pair.step(); repeat.step();
            check(pair.left.food().count() <= remaining);
            for (var a : pair.left.agents()) {
                check(a.x() >= 10 && a.x() <= 530 && a.y() >= 10 && a.y() <= 320);
                check(a.health() >= 0 && a.health() <= 100);
            }
        }
        check(pair.tick() == 180 && pair.csv().lines().count() == 182);
        check(pair.csv().equals(repeat.csv()));
        var empty = new Experiment(15, 0, roster);
        empty.pulse();
        check(empty.left.points() == 24*85 && empty.right.points() == 24*85);
        empty.step();
        check(empty.left.points() == 24*84);
        for (int i = 0; i < 22; i++) empty.add(new LabSetup.Entry(true,"Extra",80));
        check(empty.csv().lines().count() == 3 && empty.left.agents().size() == 50);
        try {
            empty.add(new LabSetup.Entry(true,"Extra",80));
            throw new AssertionError("Expected marker cap");
        } catch (IllegalStateException expected) { check(empty.right.agents().size() == 50); }
        SwingUtilities.invokeAndWait(() -> {
            PetriPanel p = new PetriPanel("Test");
            p.setSize(560,440);
            p.display(pair.left);
            var img = new BufferedImage(560,440,BufferedImage.TYPE_INT_RGB);
            var graphics = img.createGraphics();
            p.paint(graphics);
            graphics.dispose();
            check(img.getRGB(5,5) != img.getRGB(200,100));
        });
        System.out.println("Java simulation and offscreen rendering checks passed.");
    }
}
