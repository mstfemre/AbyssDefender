package proje;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RadialGradientPaint;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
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

    BufferedImage[] layers = new BufferedImage[2];
    int[][] layerPx = new int[2][];
    int[] backPx;
    int[] rayLeft = new int[4];
    int[] rayAlpha = new int[4];
    Color[][] moteColor = new Color[4][256];
    Color kelpSea = new Color(12, 68, 62, 115);
    Color kelpAbyss = new Color(8, 32, 38, 120);
    int front = 0;
    int strip = 0;
    int stripTick = 0;
    static final int STRIPS = GalaxyDefender.WEB ? 8 : 4;
    BufferedImage[] bubbleImg = new BufferedImage[8];
    BufferedImage[][] fishImg = new BufferedImage[2][24];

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
        resetLayers();
    }

    void resetLayers() {
        for (int k = 0; k < 2; k++) {
            if (layers[k] == null) {
                layers[k] = new BufferedImage(GalaxyDefender.W, GalaxyDefender.H, BufferedImage.TYPE_INT_RGB);
                layerPx[k] = ((DataBufferInt) layers[k].getRaster().getDataBuffer()).getData();
            }
            backPx = ((DataBufferInt) backdrop.getRaster().getDataBuffer()).getData();
            System.arraycopy(backPx, 0, layerPx[k], 0, backPx.length);
            if (!abyssMode) {
                drawRays(layerPx[k], tick, 0, GalaxyDefender.H);
            }
        }
        strip = 0;
        stripTick = tick;
    }

    void drawRays(int[] px, int t, int y0, int y1) {
        int w = GalaxyDefender.W;
        int h = GalaxyDefender.H;
        for (int i = 0; i < 4; i++) {
            int sway = (int) (Math.sin(t / 45.0 + i * 1.4) * 26);
            rayLeft[i] = 70 + i * 155 + sway;
            rayAlpha[i] = Math.max(5, 14 + (int) (Math.sin(t / 30.0 + i) * 5));
        }
        for (int y = y0; y < y1; y++) {
            int row = y * w;
            for (int i = 0; i < 4; i++) {
                int left = rayLeft[i] - 55 * y / h;
                int right = rayLeft[i] + 46 + 79 * y / h;
                if (left < 0) {
                    left = 0;
                }
                if (right > w) {
                    right = w;
                }
                int a = rayAlpha[i];
                for (int x = left; x < right; x++) {
                    int c = px[row + x];
                    int r = (c >> 16) & 255;
                    int g = (c >> 8) & 255;
                    int b = c & 255;
                    r += (140 - r) * a / 255;
                    g += (235 - g) * a / 255;
                    b += (255 - b) * a / 255;
                    px[row + x] = (r << 16) | (g << 8) | b;
                }
            }
        }
    }

    void renderStrip() {
        int w = GalaxyDefender.W;
        int h = GalaxyDefender.H;
        if (strip == 0) {
            stripTick = tick;
        }
        int sh = h / STRIPS;
        int y0 = strip * sh;
        int y1 = strip == STRIPS - 1 ? h : y0 + sh;
        System.arraycopy(backPx, y0 * w, layerPx[1 - front], y0 * w, (y1 - y0) * w);
        drawRays(layerPx[1 - front], stripTick, y0, y1);
        strip++;
        if (strip == STRIPS) {
            strip = 0;
            front = 1 - front;
        }
    }

    BufferedImage[][][] kelpImg = new BufferedImage[2][2][2];
    BufferedImage[][] moteImg = new BufferedImage[4][32];

    BufferedImage kelp(int side, boolean leaf) {
        int m = abyssMode ? 1 : 0;
        int sd = side > 0 ? 0 : 1;
        int lf = leaf ? 1 : 0;
        if (kelpImg[m][sd][lf] == null) {
            BufferedImage img = new BufferedImage(18, 16, BufferedImage.TYPE_INT_ARGB);
            Graphics2D kg = img.createGraphics();
            kg.setColor(abyssMode ? kelpAbyss : kelpSea);
            int ox = side > 0 ? 0 : 8;
            kg.fillRect(ox, 0, 10, 16);
            if (leaf) {
                kg.fillRect(ox + side * 8, 4, 8, 5);
            }
            kg.dispose();
            kelpImg[m][sd][lf] = img;
        }
        return kelpImg[m][sd][lf];
    }

    BufferedImage moteImage(int hue, int a) {
        int lv = Math.max(0, Math.min(31, a / 8));
        if (moteImg[hue][lv] == null) {
            int s = hue == 3 ? 2 : 3;
            BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
            Graphics2D mg = img.createGraphics();
            mg.setColor(mote(hue, lv * 8 + 4));
            mg.fillRect(0, 0, s, s);
            mg.dispose();
            moteImg[hue][lv] = img;
        }
        return moteImg[hue][lv];
    }

    Color mote(int hue, int a) {
        a = Math.max(0, Math.min(255, a));
        if (moteColor[hue][a] == null) {
            if (hue == 0) {
                moteColor[hue][a] = new Color(70, 245, 255, a);
            } else if (hue == 1) {
                moteColor[hue][a] = new Color(180, 110, 255, a);
            } else if (hue == 2) {
                moteColor[hue][a] = new Color(90, 255, 170, a);
            } else {
                moteColor[hue][a] = new Color(160, 235, 245, a);
            }
        }
        return moteColor[hue][a];
    }

    BufferedImage bubble(int s) {
        if (bubbleImg[s] == null) {
            BufferedImage img = new BufferedImage(s + 2, s + 2, BufferedImage.TYPE_INT_ARGB);
            Graphics2D bg = img.createGraphics();
            bg.setColor(new Color(150, 235, 255, 70));
            bg.drawOval(0, 0, s, s);
            if (s >= 4) {
                bg.setColor(new Color(230, 255, 255, 140));
                bg.fillRect(1, 1, 1, 1);
            }
            bg.dispose();
            bubbleImg[s] = img;
        }
        return bubbleImg[s];
    }

    BufferedImage fish(int s, int dir) {
        int d = dir > 0 ? 0 : 1;
        if (fishImg[d][s] == null) {
            BufferedImage img = new BufferedImage(s + 20, s / 2 + 8, BufferedImage.TYPE_INT_ARGB);
            Graphics2D fg = img.createGraphics();
            fg.setColor(new Color(6, 30, 52, 95));
            int ox = 10;
            int oy = 2;
            fg.fillOval(ox, oy, s, s / 2 + 2);
            int tailX = dir > 0 ? ox - 4 : ox + s;
            fg.fillPolygon(
                    new int[]{tailX, tailX - dir * 5, tailX - dir * 5},
                    new int[]{oy + s / 4 + 1, oy - 1, oy + s / 2 + 3}, 3);
            fg.dispose();
            fishImg[d][s] = img;
        }
        return fishImg[d][s];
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
        if (abyssMode) {
            g.drawImage(backdrop, 0, 0, null);
        } else {
            if (layers[0] == null) {
                resetLayers();
            }
            renderStrip();
            g.drawImage(layers[front], 0, 0, null);
        }

        for (int i = 0; i < fishCount; i++) {
            int x = (int) fx[i];
            int y = (int) fy[i] + (int) (Math.sin(tick / 16.0 + i) * 4);
            int s = fSize[i];
            int dir = fSpeed[i] >= 0 ? 1 : -1;
            for (int f = 0; f < 3; f++) {
                int ox = x - dir * f * (s + 5);
                int oy = y + (f % 2 == 0 ? 0 : 7);
                g.drawImage(fish(s, dir), ox - 10, oy - 2, null);
            }
        }

        drawKelp(g, 8, h, 1);
        drawKelp(g, w - 22, h, -1);

        for (int i = 0; i < moteCount; i++) {
            int pulse = 90 + (int) (Math.sin(tick / 10.0 + i) * 65);
            if (abyssMode) {
                g.drawImage(moteImage(mHue[i], pulse), (int) mx[i], (int) my[i], null);
            } else {
                g.drawImage(moteImage(3, pulse / 2), (int) mx[i], (int) my[i], null);
            }
        }

        for (int i = 0; i < bubbleCount; i++) {
            int x = (int) bx[i];
            int y = (int) by[i];
            int s = bSize[i];
            g.drawImage(bubble(s), x, y, null);
        }
    }

    void drawKelp(Graphics2D g, int baseX, int h, int side) {
        int segH = 18;
        int offset = (int) (kelpScroll % segH);
        for (int y = -segH + offset; y < h + segH; y += segH) {
            int idx = (int) ((y - offset) / segH);
            int sway = (int) (Math.sin((tick / 18.0) + idx * 0.45) * 7) * side;
            g.drawImage(kelp(side, idx % 2 == 0), baseX + sway - (side > 0 ? 0 : 8), y, null);
        }
    }
}
