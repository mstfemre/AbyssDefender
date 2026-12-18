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
    double[] bubbleX = new double[bubbleCount];
    double[] bubbleY = new double[bubbleCount];
    double[] bubbleSpeed = new double[bubbleCount];
    int[] bubbleSize = new int[bubbleCount];
    double[] bubblePhase = new double[bubbleCount];

    int moteCount = 70;
    double[] moteX = new double[moteCount];
    double[] moteY = new double[moteCount];
    double[] moteSpeed = new double[moteCount];
    int[] moteHue = new int[moteCount];

    int fishCount = 7;
    double[] fishX = new double[fishCount];
    double[] fishY = new double[fishCount];
    double[] fishSpeed = new double[fishCount];
    int[] fishSize = new int[fishCount];

    double kelpScroll = 0;
    Random random = new Random();
    BufferedImage backdrop;
    Color currentTint = null;
    boolean abyssMode = false;
    int tick = 0;

    public Ocean() {
        int width = GalaxyDefender.W;
        int height = GalaxyDefender.H;
        for (int i = 0; i < bubbleCount; i++) {
            bubbleX[i] = random.nextInt(width);
            bubbleY[i] = random.nextInt(height);
            int layer = random.nextInt(3);
            bubbleSpeed[i] = 0.4 + layer * 0.55 + random.nextDouble() * 0.35;
            bubbleSize[i] = 2 + layer * 2;
            bubblePhase[i] = random.nextDouble() * 6.28;
        }
        for (int i = 0; i < moteCount; i++) {
            moteX[i] = random.nextInt(width);
            moteY[i] = random.nextInt(height);
            moteSpeed[i] = 0.25 + random.nextDouble() * 0.5;
            moteHue[i] = random.nextInt(3);
        }
        for (int i = 0; i < fishCount; i++) {
            fishX[i] = random.nextInt(width);
            fishY[i] = 70 + random.nextInt(height - 160);
            fishSpeed[i] = (random.nextBoolean() ? 1 : -1) * (0.45 + random.nextDouble() * 0.65);
            fishSize[i] = 10 + random.nextInt(10);
        }
        backdrop = makeBackdrop(width, height, null);
    }

    public void setTheme(Color tintColor) {
        currentTint = tintColor;
        abyssMode = tintColor != null && tintColor.getBlue() > 200 && tintColor.getRed() > 140 && tintColor.getGreen() < 120;
        backdrop = makeBackdrop(GalaxyDefender.W, GalaxyDefender.H, tintColor);
    }

    BufferedImage makeBackdrop(int width, int height, Color tintColor) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = img.createGraphics();

        Color topColor = new Color(10, 78, 120);
        Color bottomColor = new Color(3, 18, 42);
        if (tintColor != null) {
            if (abyssMode) {
                topColor = new Color(6, 16, 40);
                bottomColor = new Color(1, 4, 14);
            } else {
                topColor = new Color(
                        Math.min(255, (12 + tintColor.getRed() / 4)),
                        Math.min(255, (55 + tintColor.getGreen() / 3)),
                        Math.min(255, (85 + tintColor.getBlue() / 3)));
                bottomColor = new Color(
                        Math.max(2, tintColor.getRed() / 12),
                        Math.max(8, tintColor.getGreen() / 8),
                        Math.max(20, 18 + tintColor.getBlue() / 7));
            }
        }
        graphics.setPaint(new GradientPaint(0, 0, topColor, 0, height, bottomColor));
        graphics.fillRect(0, 0, width, height);

        for (int i = 0; i < 6; i++) {
            float centerX = random.nextInt(width);
            float centerY = random.nextInt(height);
            float radius = 130 + random.nextInt(210);
            Color glowColor = tintColor != null ? tintColor : new Color(35, 165, 195);
            int alpha = abyssMode ? 28 : 42;
            graphics.setPaint(new RadialGradientPaint(centerX, centerY, radius, new float[]{0f, 1f},
                    new Color[]{new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(), alpha),
                        new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(), 0)}));
            graphics.fillRect(0, 0, width, height);
        }

        graphics.dispose();
        return img;
    }

    public void update(double timeScale) {
        tick++;
        int width = GalaxyDefender.W;
        int height = GalaxyDefender.H;
        kelpScroll += 0.9 * timeScale;

        for (int i = 0; i < bubbleCount; i++) {
            bubbleY[i] -= bubbleSpeed[i] * timeScale;
            bubbleX[i] += Math.sin(tick / 18.0 + bubblePhase[i]) * 0.25;
            if (bubbleY[i] < -10) {
                bubbleY[i] = height + 6;
                bubbleX[i] = random.nextInt(width);
            }
        }
        for (int i = 0; i < moteCount; i++) {
            moteY[i] += moteSpeed[i] * timeScale;
            if (moteY[i] > height + 4) {
                moteY[i] = -4;
                moteX[i] = random.nextInt(width);
            }
        }
        for (int i = 0; i < fishCount; i++) {
            fishX[i] += fishSpeed[i] * (0.6 + timeScale * 0.4);
            if (fishSpeed[i] > 0 && fishX[i] > width + 40) {
                fishX[i] = -40;
                fishY[i] = 70 + random.nextInt(height - 160);
            } else if (fishSpeed[i] < 0 && fishX[i] < -40) {
                fishX[i] = width + 40;
                fishY[i] = 70 + random.nextInt(height - 160);
            }
        }
    }

    public void draw(Graphics2D graphics) {
        int width = GalaxyDefender.W;
        int height = GalaxyDefender.H;
        graphics.drawImage(backdrop, 0, 0, null);

        if (!abyssMode && !GalaxyDefender.webMode) {
            for (int i = 0; i < 4; i++) {
                int swayOffset = (int) (Math.sin(tick / 45.0 + i * 1.4) * 26);
                int topX = 70 + i * 155 + swayOffset;
                Polygon lightRay = new Polygon(
                        new int[]{topX, topX + 46, topX + 125, topX - 55},
                        new int[]{0, 0, height, height}, 4);
                int alpha = 14 + (int) (Math.sin(tick / 30.0 + i) * 5);
                graphics.setColor(new Color(140, 235, 255, Math.max(5, alpha)));
                graphics.fillPolygon(lightRay);
            }
        }

        int fishLimit = GalaxyDefender.webMode ? 0 : fishCount;
        graphics.setColor(new Color(6, 30, 52, 95));
        for (int i = 0; i < fishLimit; i++) {
            int baseX = (int) fishX[i];
            int baseY = (int) fishY[i] + (int) (Math.sin(tick / 16.0 + i) * 4);
            int size = fishSize[i];
            int dir = fishSpeed[i] >= 0 ? 1 : -1;
            for (int fishIdx = 0; fishIdx < 3; fishIdx++) {
                int drawX = baseX - dir * fishIdx * (size + 5);
                int drawY = baseY + (fishIdx % 2 == 0 ? 0 : 7);
                graphics.fillOval(drawX, drawY, size, size / 2 + 2);
                int tailX = dir > 0 ? drawX - 4 : drawX + size;
                graphics.fillPolygon(
                        new int[]{tailX, tailX - dir * 5, tailX - dir * 5},
                        new int[]{drawY + size / 4 + 1, drawY - 1, drawY + size / 2 + 3}, 3);
            }
        }

        if (!GalaxyDefender.webMode) {
            drawKelp(graphics, 8, height, 1);
            drawKelp(graphics, width - 22, height, -1);
        }

        int moteStep = GalaxyDefender.webMode ? 3 : 1;
        for (int i = 0; i < moteCount; i += moteStep) {
            int pulse = 90 + (int) (Math.sin(tick / 10.0 + i) * 65);
            if (abyssMode) {
                Color glowColor = moteHue[i] == 0 ? new Color(70, 245, 255, pulse)
                        : (moteHue[i] == 1 ? new Color(180, 110, 255, pulse) : new Color(90, 255, 170, pulse));
                graphics.setColor(glowColor);
                graphics.fillRect((int) moteX[i], (int) moteY[i], 3, 3);
            } else {
                graphics.setColor(new Color(160, 235, 245, pulse / 2));
                graphics.fillRect((int) moteX[i], (int) moteY[i], 2, 2);
            }
        }

        int bubbleStep = GalaxyDefender.webMode ? 3 : 1;
        for (int i = 0; i < bubbleCount; i += bubbleStep) {
            int drawX = (int) bubbleX[i];
            int drawY = (int) bubbleY[i];
            int size = bubbleSize[i];
            if (GalaxyDefender.webMode) {
                graphics.setColor(new Color(165, 240, 255, 95));
                graphics.fillRect(drawX, drawY, size, size);
            } else {
                graphics.setColor(new Color(150, 235, 255, 70));
                graphics.drawOval(drawX, drawY, size, size);
                if (size >= 4) {
                    graphics.setColor(new Color(230, 255, 255, 140));
                    graphics.fillRect(drawX + 1, drawY + 1, 1, 1);
                }
            }
        }
    }

    void drawKelp(Graphics2D graphics, int baseX, int height, int side) {
        graphics.setColor(abyssMode ? new Color(8, 32, 38, 120) : new Color(12, 68, 62, 115));
        int segmentHeight = 18;
        int scrollOffset = (int) (kelpScroll % segmentHeight);
        for (int drawY = -segmentHeight + scrollOffset; drawY < height + segmentHeight; drawY += segmentHeight) {
            int segmentIndex = (drawY - scrollOffset) / segmentHeight;
            int swayX = (int) (Math.sin((tick / 18.0) + segmentIndex * 0.45) * 7) * side;
            graphics.fillRect(baseX + swayX, drawY, 10, segmentHeight - 2);
            if (segmentIndex % 2 == 0) {
                graphics.fillRect(baseX + swayX + side * 8, drawY + 4, 8, 5);
            }
        }
    }
}
