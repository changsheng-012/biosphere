package com.biosphere.ui;

import com.biosphere.core.World;
import com.biosphere.entities.Bacteria;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import javax.swing.JPanel;

public final class PetriPanel extends JPanel {
    private final String label;
    private World world;

    public PetriPanel(String label) {
        this.label = label;
        setBackground(new Color(0x102937));
        setPreferredSize(new Dimension(560, 440));
    }

    public void display(World value) {
        world = value;
        repaint();
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (world == null) return;
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        g.drawString(label, 18, 30);
        g.setColor(new Color(0xb8ccda));
        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g.drawString(world.active() + " active circles     " + world.points() + " points     " +
            world.food().count() + " pellets", 18, getHeight() - 18);
        double scale = Math.min((getWidth() - 20) / 540.0, (getHeight() - 90) / 330.0);
        g.translate((getWidth() - 540 * scale) / 2, (getHeight() - 330 * scale) / 2);
        g.scale(scale, scale);
        g.setColor(new Color(0x0b202e));
        g.fillRoundRect(0, 0, 540, 330, 16, 16);
        g.setColor(new Color(0x254655));
        for (int i = 12; i < 540; i += 18)
            for (int j = 12; j < 330; j += 18) g.fillOval(i, j, 2, 2);
        g.setColor(new Color(0xffcd6e));
        for (var p : world.food().pellets()) g.fillOval(p.x()-2, p.y()-2, 5, 5);
        for (var a : world.agents()) {
            if (!a.isAlive()) continue;
            int x = a.x(), y = a.y();
            if (a instanceof Bacteria) {
                int r = 5 + a.health()/25;
                g.setColor(new Color(0x276258));
                g.fill(new Ellipse2D.Double(x-r, y-r, 2*r, 2*r));
                g.setColor(new Color(0x78edba));
                g.drawOval(x-r, y-r, 2*r, 2*r);
                g.fillOval(x-2, y-2, 5, 5);
            } else {
                g.setColor(new Color(0xc0adff));
                g.fillPolygon(new int[]{x-8,x,x+8,x}, new int[]{y,y-8,y,y+8}, 4);
            }
        }
        g.dispose();
    }
}
