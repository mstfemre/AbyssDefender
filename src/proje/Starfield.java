package proje;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.image.BufferedImage;
import java.util.Random;

public class Starfield {

    int count = 150;
    double[] x = new double[count];
    double[] y = new double[count];
    double[] speed = new double[count];
    int[] size = new int[count];
    int[] shade = new int[count];
    Random rnd = new Random();
    BufferedImage nebula;
    Ocean ocean = new Ocean();
    public int tick = 0;

    public Starfield() {
        int w = GalaxyDefender.W;
        int h = GalaxyDefender.H;
        for (int i = 0; i < count; i++) {
            x[i] = rnd.nextInt(w);
            y[i] = rnd.nextInt(h);
            int layer = rnd.nextInt(3);
            speed[i] = 0.3 + layer * 0.6 + rnd.nextDouble() * 0.3;
            if (layer == 2) {
                size[i] = 3;
            } else if (layer == 1) {
                size[i] = 2;
            } else {
                size[i] = 1;
            }
            shade[i] = 120 + rnd.nextInt(136);
        }
        nebula = makeNebula(w, h, null);
    }

    public void setTheme(Color tint) {
        nebula = makeNebula(GalaxyDefender.W, GalaxyDefender.H, tint);
        ocean.setTheme(tint);
    }

    BufferedImage makeNebula(int w, int h, Color tint) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setPaint(new GradientPaint(0, 0, new Color(4, 4, 16), 0, h, new Color(10, 6, 28)));
        g.fillRect(0, 0, w, h);
        Color[] colors = {
            new Color(110, 40, 170), new Color(40, 70, 190), new Color(30, 120, 150),
            new Color(140, 40, 120), new Color(50, 50, 160)
        };
        if (tint != null) {
            colors = new Color[]{tint, tint.darker(), new Color(40, 60, 170), tint, tint.darker().darker()};
        }
        for (int i = 0; i < 7; i++) {
            float cx = rnd.nextInt(w);
            float cy = rnd.nextInt(h);
            float r = 120 + rnd.nextInt(220);
            Color c = colors[rnd.nextInt(colors.length)];
            g.setPaint(new RadialGradientPaint(cx, cy, r, new float[]{0f, 1f},
                    new Color[]{new Color(c.getRed(), c.getGreen(), c.getBlue(), 55),
                        new Color(c.getRed(), c.getGreen(), c.getBlue(), 0)}));
            g.fillRect(0, 0, w, h);
        }
        for (int i = 0; i < 400; i++) {
            int v = 40 + rnd.nextInt(60);
            g.setColor(new Color(v, v, v + 30));
            g.fillRect(rnd.nextInt(w), rnd.nextInt(h), 1, 1);
        }
        g.dispose();
        return img;
    }

    public void update(double factor) {
        tick++;
        if (Theme.isOcean()) {
            ocean.update(factor);
            return;
        }
        for (int i = 0; i < count; i++) {
            y[i] += speed[i] * factor;
            if (y[i] > GalaxyDefender.H) {
                y[i] = -3;
                x[i] = rnd.nextInt(GalaxyDefender.W);
            }
        }
    }

    public void draw(Graphics2D g) {
        if (Theme.isOcean()) {
            ocean.draw(g);
            return;
        }
        g.drawImage(nebula, 0, 0, null);
        for (int i = 0; i < count; i++) {
            int s = shade[i];
            if ((tick / 8 + i) % 23 == 0) {
                s = 255;
            }
            g.setColor(new Color(s, s, Math.min(255, s + 20)));
            g.fillRect((int) x[i], (int) y[i], size[i], size[i]);
        }
    }
}
