package proje;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RadialGradientPaint;
import java.awt.image.BufferedImage;
import java.util.Random;

public class Ocean {

    int bubbleCount = 95;
    double[] bx = new double[bubbleCount];
    double[] by = new double[bubbleCount];
    double[] bSpeed = new double[bubbleCount];
    int[] bSize = new int[bubbleCount];
    double[] bPhase = new double[bubbleCount];

    int moteCount = 70;
    double[] mx = new double[moteCount];
    double[] my = new double[moteCount];
    double[] mSpeed = new double[moteCount];
    int[] mHue = new int[moteCount];

    int fishCount = 7;
    double[] fx = new double[fishCount];
    double[] fy = new double[fishCount];
    double[] fSpeed = new double[fishCount];
    int[] fSize = new int[fishCount];

    double kelpScroll = 0;
    Random rnd = new Random();
    BufferedImage backdrop;
    Color currentTint = null;
    boolean abyssMode = false;
    int tick = 0;

    public Ocean() {
        int w = GalaxyDefender.W;
        int h = GalaxyDefender.H;
        for (int i = 0; i < bubbleCount; i++) {
            bx[i] = rnd.nextInt(w);
            by[i] = rnd.nextInt(h);
            int layer = rnd.nextInt(3);
            bSpeed[i] = 0.4 + layer * 0.55 + rnd.nextDouble() * 0.35;
            bSize[i] = 2 + layer * 2;
            bPhase[i] = rnd.nextDouble() * 6.28;
        }
        for (int i = 0; i < moteCount; i++) {
            mx[i] = rnd.nextInt(w);
            my[i] = rnd.nextInt(h);
            mSpeed[i] = 0.25 + rnd.nextDouble() * 0.5;
            mHue[i] = rnd.nextInt(3);
        }
        for (int i = 0; i < fishCount; i++) {
            fx[i] = rnd.nextInt(w);
            fy[i] = 70 + rnd.nextInt(h - 160);
            fSpeed[i] = (rnd.nextBoolean() ? 1 : -1) * (0.45 + rnd.nextDouble() * 0.65);
            fSize[i] = 10 + rnd.nextInt(10);
        }
        backdrop = makeBackdrop(w, h, null);
    }

    public void setTheme(Color tint) {
        currentTint = tint;
        abyssMode = tint != null && tint.getBlue() > 200 && tint.getRed() > 140 && tint.getGreen() < 120;
        backdrop = makeBackdrop(GalaxyDefender.W, GalaxyDefender.H, tint);
    }

    BufferedImage makeBackdrop(int w, int h, Color tint) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();

        Color top = new Color(10, 78, 120);
        Color bottom = new Color(3, 18, 42);
        if (tint != null) {
            if (abyssMode) {
                top = new Color(6, 16, 40);
                bottom = new Color(1, 4, 14);
            } else {
                top = new Color(
                        Math.min(255, (12 + tint.getRed() / 4)),
                        Math.min(255, (55 + tint.getGreen() / 3)),
                        Math.min(255, (85 + tint.getBlue() / 3)));
                bottom = new Color(
                        Math.max(2, tint.getRed() / 12),
                        Math.max(8, tint.getGreen() / 8),
                        Math.max(20, 18 + tint.getBlue() / 7));
            }
        }
        g.setPaint(new GradientPaint(0, 0, top, 0, h, bottom));
        g.fillRect(0, 0, w, h);

        for (int i = 0; i < 6; i++) {
            float cx = rnd.nextInt(w);
            float cy = rnd.nextInt(h);
            float r = 130 + rnd.nextInt(210);
            Color glow = tint != null ? tint : new Color(35, 165, 195);
            int alpha = abyssMode ? 28 : 42;
            g.setPaint(new RadialGradientPaint(cx, cy, r, new float[]{0f, 1f},
                    new Color[]{new Color(glow.getRed(), glow.getGreen(), glow.getBlue(), alpha),
                        new Color(glow.getRed(), glow.getGreen(), glow.getBlue(), 0)}));
            g.fillRect(0, 0, w, h);
        }

        g.dispose();
        return img;
    }

    public void update(double factor) {
        tick++;
        int w = GalaxyDefender.W;
        int h = GalaxyDefender.H;
        kelpScroll += 0.9 * factor;

        for (int i = 0; i < bubbleCount; i++) {
            by[i] -= bSpeed[i] * factor;
            bx[i] += Math.sin(tick / 18.0 + bPhase[i]) * 0.25;
            if (by[i] < -10) {
                by[i] = h + 6;
                bx[i] = rnd.nextInt(w);
            }
        }
        for (int i = 0; i < moteCount; i++) {
            my[i] += mSpeed[i] * factor;
            if (my[i] > h + 4) {
                my[i] = -4;
                mx[i] = rnd.nextInt(w);
            }
        }
        for (int i = 0; i < fishCount; i++) {
            fx[i] += fSpeed[i] * (0.6 + factor * 0.4);
            if (fSpeed[i] > 0 && fx[i] > w + 40) {
                fx[i] = -40;
                fy[i] = 70 + rnd.nextInt(h - 160);
            } else if (fSpeed[i] < 0 && fx[i] < -40) {
                fx[i] = w + 40;
                fy[i] = 70 + rnd.nextInt(h - 160);
            }
        }
    }

    public void draw(Graphics2D g) {
        int w = GalaxyDefender.W;
        int h = GalaxyDefender.H;
        g.drawImage(backdrop, 0, 0, null);

        if (!abyssMode) {
            for (int i = 0; i < 4; i++) {
                int sway = (int) (Math.sin(tick / 45.0 + i * 1.4) * 26);
                int topX = 70 + i * 155 + sway;
                Polygon ray = new Polygon(
                        new int[]{topX, topX + 46, topX + 125, topX - 55},
                        new int[]{0, 0, h, h}, 4);
                int a = 14 + (int) (Math.sin(tick / 30.0 + i) * 5);
                g.setColor(new Color(140, 235, 255, Math.max(5, a)));
                g.fillPolygon(ray);
            }
        }

        g.setColor(new Color(6, 30, 52, 95));
        for (int i = 0; i < fishCount; i++) {
            int x = (int) fx[i];
            int y = (int) fy[i] + (int) (Math.sin(tick / 16.0 + i) * 4);
            int s = fSize[i];
            int dir = fSpeed[i] >= 0 ? 1 : -1;
            for (int f = 0; f < 3; f++) {
                int ox = x - dir * f * (s + 5);
                int oy = y + (f % 2 == 0 ? 0 : 7);
                g.fillOval(ox, oy, s, s / 2 + 2);
                int tailX = dir > 0 ? ox - 4 : ox + s;
                g.fillPolygon(
                        new int[]{tailX, tailX - dir * 5, tailX - dir * 5},
                        new int[]{oy + s / 4 + 1, oy - 1, oy + s / 2 + 3}, 3);
            }
        }

        drawKelp(g, 8, h, 1);
        drawKelp(g, w - 22, h, -1);

        for (int i = 0; i < moteCount; i++) {
            int pulse = 90 + (int) (Math.sin(tick / 10.0 + i) * 65);
            if (abyssMode) {
                Color bc = mHue[i] == 0 ? new Color(70, 245, 255, pulse)
                        : (mHue[i] == 1 ? new Color(180, 110, 255, pulse) : new Color(90, 255, 170, pulse));
                g.setColor(bc);
                g.fillRect((int) mx[i], (int) my[i], 3, 3);
            } else {
                g.setColor(new Color(160, 235, 245, pulse / 2));
                g.fillRect((int) mx[i], (int) my[i], 2, 2);
            }
        }

        for (int i = 0; i < bubbleCount; i++) {
            int x = (int) bx[i];
            int y = (int) by[i];
            int s = bSize[i];
            g.setColor(new Color(150, 235, 255, 70));
            g.drawOval(x, y, s, s);
            if (s >= 4) {
                g.setColor(new Color(230, 255, 255, 140));
                g.fillRect(x + 1, y + 1, 1, 1);
            }
        }
    }

    void drawKelp(Graphics2D g, int baseX, int h, int side) {
        g.setColor(abyssMode ? new Color(8, 32, 38, 120) : new Color(12, 68, 62, 115));
        int segH = 18;
        int offset = (int) (kelpScroll % segH);
        for (int y = -segH + offset; y < h + segH; y += segH) {
            int idx = (int) ((y - offset) / segH);
            int sway = (int) (Math.sin((tick / 18.0) + idx * 0.45) * 7) * side;
            g.fillRect(baseX + sway, y, 10, segH - 2);
            if (idx % 2 == 0) {
                g.fillRect(baseX + sway + side * 8, y + 4, 8, 5);
            }
        }
    }
}
