package proje;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RadialGradientPaint;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.Random;

/** Hareketli deniz arka plani. */
public class Ocean {

    int bubbleCount = 95;
    double[] bubbleX = new double[bubbleCount];
    double[] bubbleY = new double[bubbleCount];
    double[] bSpeed = new double[bubbleCount];
    int[] bSize = new int[bubbleCount];
    double[] bPhase = new double[bubbleCount];

    int moteCount = 70;
    double[] moteX = new double[moteCount];
    double[] moteY = new double[moteCount];
    double[] mSpeed = new double[moteCount];
    int[] mHue = new int[moteCount];

    int fishCount = 7;
    double[] fishX = new double[fishCount];
    double[] fishY = new double[fishCount];
    double[] fSpeed = new double[fishCount];
    int[] fSize = new int[fishCount];

    double kelpScroll = 0;
    Random random = new Random();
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
    static final int STRIPS = AbyssDefender.WEB ? 8 : 4;
    BufferedImage[] bubbleImg = new BufferedImage[8];
    BufferedImage[][] fishImg = new BufferedImage[2][24];

    public Ocean() {
        int screenWidth = AbyssDefender.SCREEN_WIDTH;
        int screenHeight = AbyssDefender.SCREEN_HEIGHT;
        for (int i = 0; i < bubbleCount; i++) {
            bubbleX[i] = random.nextInt(screenWidth);
            bubbleY[i] = random.nextInt(screenHeight);
            int layer = random.nextInt(3);
            bSpeed[i] = 0.4 + layer * 0.55 + random.nextDouble() * 0.35;
            bSize[i] = 2 + layer * 2;
            bPhase[i] = random.nextDouble() * 6.28;
        }
        for (int i = 0; i < moteCount; i++) {
            moteX[i] = random.nextInt(screenWidth);
            moteY[i] = random.nextInt(screenHeight);
            mSpeed[i] = 0.25 + random.nextDouble() * 0.5;
            mHue[i] = random.nextInt(3);
        }
        for (int i = 0; i < fishCount; i++) {
            fishX[i] = random.nextInt(screenWidth);
            fishY[i] = 70 + random.nextInt(screenHeight - 160);
            fSpeed[i] = (random.nextBoolean() ? 1 : -1) * (0.45 + random.nextDouble() * 0.65);
            fSize[i] = 10 + random.nextInt(10);
        }
        backdrop = makeBackdrop(screenWidth, screenHeight, null);
    }

    public void setTheme(Color tint) {
        currentTint = tint;
        abyssMode = tint != null && tint.getBlue() > 200 && tint.getRed() > 140 && tint.getGreen() < 120;
        backdrop = makeBackdrop(AbyssDefender.SCREEN_WIDTH, AbyssDefender.SCREEN_HEIGHT, tint);
        resetLayers();
    }

    void resetLayers() {
        for (int keyCode = 0; keyCode < 2; keyCode++) {
            if (layers[keyCode] == null) {
                layers[keyCode] = new BufferedImage(AbyssDefender.SCREEN_WIDTH, AbyssDefender.SCREEN_HEIGHT, BufferedImage.TYPE_INT_RGB);
                layerPx[keyCode] = ((DataBufferInt) layers[keyCode].getRaster().getDataBuffer()).getData();
            }
            backPx = ((DataBufferInt) backdrop.getRaster().getDataBuffer()).getData();
            System.arraycopy(backPx, 0, layerPx[keyCode], 0, backPx.length);
            if (!abyssMode) {
                drawRays(layerPx[keyCode], tick, 0, AbyssDefender.SCREEN_HEIGHT);
            }
        }
        strip = 0;
        stripTick = tick;
    }

    void drawRays(int[] rayX, int time, int startY, int endY) {
        int width = AbyssDefender.SCREEN_WIDTH;
        int height = AbyssDefender.SCREEN_HEIGHT;
        for (int i = 0; i < 4; i++) {
            int sway = (int) (Math.sin(time / 45.0 + i * 1.4) * 26);
            rayLeft[i] = 70 + i * 155 + sway;
            rayAlpha[i] = Math.max(5, 14 + (int) (Math.sin(time / 30.0 + i) * 5));
        }
        for (int drawY = startY; drawY < endY; drawY++) {
            int row = drawY * width;
            for (int i = 0; i < 4; i++) {
                int left = rayLeft[i] - 55 * drawY / height;
                int right = rayLeft[i] + 46 + 79 * drawY / height;
                if (left < 0) {
                    left = 0;
                }
                if (right > width) {
                    right = width;
                }
                int alpha = rayAlpha[i];
                for (int drawX = left; drawX < right; drawX++) {
                    int column = rayX[row + drawX];
                    int red = (column >> 16) & 255;
                    int green = (column >> 8) & 255;
                    int blue = column & 255;
                    red += (140 - red) * alpha / 255;
                    green += (235 - green) * alpha / 255;
                    blue += (255 - blue) * alpha / 255;
                    rayX[row + drawX] = (red << 16) | (green << 8) | blue;
                }
            }
        }
    }

    void renderStrip() {
        int width = AbyssDefender.SCREEN_WIDTH;
        int height = AbyssDefender.SCREEN_HEIGHT;
        if (strip == 0) {
            stripTick = tick;
        }
        int stripHeight = height / STRIPS;
        int startY = strip * stripHeight;
        int endY = strip == STRIPS - 1 ? height : startY + stripHeight;
        System.arraycopy(backPx, startY * width, layerPx[1 - front], startY * width, (endY - startY) * width);
        drawRays(layerPx[1 - front], stripTick, startY, endY);
        strip++;
        if (strip == STRIPS) {
            strip = 0;
            front = 1 - front;
        }
    }

    BufferedImage[][][] kelpImg = new BufferedImage[2][2][2];
    BufferedImage[][] moteImg = new BufferedImage[4][32];

    BufferedImage kelp(int side, boolean leaf) {
        int mirrored = abyssMode ? 1 : 0;
        int seed = side > 0 ? 0 : 1;
        int leafIndex = leaf ? 1 : 0;
        if (kelpImg[mirrored][seed][leafIndex] == null) {
            BufferedImage image = new BufferedImage(18, 16, BufferedImage.TYPE_INT_ARGB);
            Graphics2D kelpGraphics = image.createGraphics();
            kelpGraphics.setColor(abyssMode ? kelpAbyss : kelpSea);
            int offsetX = side > 0 ? 0 : 8;
            kelpGraphics.fillRect(offsetX, 0, 10, 16);
            if (leaf) {
                kelpGraphics.fillRect(offsetX + side * 8, 4, 8, 5);
            }
            kelpGraphics.dispose();
            kelpImg[mirrored][seed][leafIndex] = image;
        }
        return kelpImg[mirrored][seed][leafIndex];
    }

    BufferedImage moteImage(int hue, int alpha) {
        int level = Math.max(0, Math.min(31, alpha / 8));
        if (moteImg[hue][level] == null) {
            int size = hue == 3 ? 2 : 3;
            BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D moteGraphics = image.createGraphics();
            moteGraphics.setColor(mote(hue, level * 8 + 4));
            moteGraphics.fillRect(0, 0, size, size);
            moteGraphics.dispose();
            moteImg[hue][level] = image;
        }
        return moteImg[hue][level];
    }

    Color mote(int hue, int alpha) {
        alpha = Math.max(0, Math.min(255, alpha));
        if (moteColor[hue][alpha] == null) {
            if (hue == 0) {
                moteColor[hue][alpha] = new Color(70, 245, 255, alpha);
            } else if (hue == 1) {
                moteColor[hue][alpha] = new Color(180, 110, 255, alpha);
            } else if (hue == 2) {
                moteColor[hue][alpha] = new Color(90, 255, 170, alpha);
            } else {
                moteColor[hue][alpha] = new Color(160, 235, 245, alpha);
            }
        }
        return moteColor[hue][alpha];
    }

    BufferedImage bubble(int size) {
        if (bubbleImg[size] == null) {
            BufferedImage image = new BufferedImage(size + 2, size + 2, BufferedImage.TYPE_INT_ARGB);
            Graphics2D bubbleGraphics = image.createGraphics();
            bubbleGraphics.setColor(new Color(150, 235, 255, 70));
            bubbleGraphics.drawOval(0, 0, size, size);
            if (size >= 4) {
                bubbleGraphics.setColor(new Color(230, 255, 255, 140));
                bubbleGraphics.fillRect(1, 1, 1, 1);
            }
            bubbleGraphics.dispose();
            bubbleImg[size] = image;
        }
        return bubbleImg[size];
    }

    BufferedImage fish(int size, int direction) {
        int bodyDepth = direction > 0 ? 0 : 1;
        if (fishImg[bodyDepth][size] == null) {
            BufferedImage image = new BufferedImage(size + 20, size / 2 + 8, BufferedImage.TYPE_INT_ARGB);
            Graphics2D fishGraphics = image.createGraphics();
            fishGraphics.setColor(new Color(6, 30, 52, 95));
            int offsetX = 10;
            int offsetY = 2;
            fishGraphics.fillOval(offsetX, offsetY, size, size / 2 + 2);
            int tailX = direction > 0 ? offsetX - 4 : offsetX + size;
            fishGraphics.fillPolygon(
                    new int[]{tailX, tailX - direction * 5, tailX - direction * 5},
                    new int[]{offsetY + size / 4 + 1, offsetY - 1, offsetY + size / 2 + 3}, 3);
            fishGraphics.dispose();
            fishImg[bodyDepth][size] = image;
        }
        return fishImg[bodyDepth][size];
    }

    BufferedImage makeBackdrop(int width, int height, Color tint) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();

        Color topColor = new Color(10, 78, 120);
        Color bottom = new Color(3, 18, 42);
        if (tint != null) {
            if (abyssMode) {
                topColor = new Color(6, 16, 40);
                bottom = new Color(1, 4, 14);
            } else {
                topColor = new Color(
                        Math.min(255, (12 + tint.getRed() / 4)),
                        Math.min(255, (55 + tint.getGreen() / 3)),
                        Math.min(255, (85 + tint.getBlue() / 3)));
                bottom = new Color(
                        Math.max(2, tint.getRed() / 12),
                        Math.max(8, tint.getGreen() / 8),
                        Math.max(20, 18 + tint.getBlue() / 7));
            }
        }
        graphics.setPaint(new GradientPaint(0, 0, topColor, 0, height, bottom));
        graphics.fillRect(0, 0, width, height);

        for (int i = 0; i < 6; i++) {
            float glowX = random.nextInt(width);
            float glowY = random.nextInt(height);
            float glowRadius = 130 + random.nextInt(210);
            Color glow = tint != null ? tint : new Color(35, 165, 195);
            int alpha = abyssMode ? 28 : 42;
            graphics.setPaint(new RadialGradientPaint(glowX, glowY, glowRadius, new float[]{0f, 1f},
                    new Color[]{new Color(glow.getRed(), glow.getGreen(), glow.getBlue(), alpha),
                        new Color(glow.getRed(), glow.getGreen(), glow.getBlue(), 0)}));
            graphics.fillRect(0, 0, width, height);
        }

        graphics.dispose();
        return image;
    }

    // Her karede cagrilir: durumu bir adim ilerletir.
    public void update(double factor) {
        tick++;
        int width = AbyssDefender.SCREEN_WIDTH;
        int height = AbyssDefender.SCREEN_HEIGHT;
        kelpScroll += 0.9 * factor;

        for (int i = 0; i < bubbleCount; i++) {
            bubbleY[i] -= bSpeed[i] * factor;
            bubbleX[i] += Math.sin(tick / 18.0 + bPhase[i]) * 0.25;
            if (bubbleY[i] < -10) {
                bubbleY[i] = height + 6;
                bubbleX[i] = random.nextInt(width);
            }
        }
        for (int i = 0; i < moteCount; i++) {
            moteY[i] += mSpeed[i] * factor;
            if (moteY[i] > height + 4) {
                moteY[i] = -4;
                moteX[i] = random.nextInt(width);
            }
        }
        for (int i = 0; i < fishCount; i++) {
            fishX[i] += fSpeed[i] * (0.6 + factor * 0.4);
            if (fSpeed[i] > 0 && fishX[i] > width + 40) {
                fishX[i] = -40;
                fishY[i] = 70 + random.nextInt(height - 160);
            } else if (fSpeed[i] < 0 && fishX[i] < -40) {
                fishX[i] = width + 40;
                fishY[i] = 70 + random.nextInt(height - 160);
            }
        }
    }

    // Bu nesneyi ekrana cizer.
    public void draw(Graphics2D graphics) {
        int width = AbyssDefender.SCREEN_WIDTH;
        int height = AbyssDefender.SCREEN_HEIGHT;
        if (abyssMode) {
            graphics.drawImage(backdrop, 0, 0, null);
        } else {
            if (layers[0] == null) {
                resetLayers();
            }
            renderStrip();
            graphics.drawImage(layers[front], 0, 0, null);
        }

        for (int i = 0; i < fishCount; i++) {
            int drawX = (int) fishX[i];
            int drawY = (int) fishY[i] + (int) (Math.sin(tick / 16.0 + i) * 4);
            int size = fSize[i];
            int direction = fSpeed[i] >= 0 ? 1 : -1;
            for (int fishIndex = 0; fishIndex < 3; fishIndex++) {
                int offsetX = drawX - direction * fishIndex * (size + 5);
                int offsetY = drawY + (fishIndex % 2 == 0 ? 0 : 7);
                graphics.drawImage(fish(size, direction), offsetX - 10, offsetY - 2, null);
            }
        }

        drawKelp(graphics, 8, height, 1);
        drawKelp(graphics, width - 22, height, -1);

        for (int i = 0; i < moteCount; i++) {
            int pulse = 90 + (int) (Math.sin(tick / 10.0 + i) * 65);
            if (abyssMode) {
                graphics.drawImage(moteImage(mHue[i], pulse), (int) moteX[i], (int) moteY[i], null);
            } else {
                graphics.drawImage(moteImage(3, pulse / 2), (int) moteX[i], (int) moteY[i], null);
            }
        }

        for (int i = 0; i < bubbleCount; i++) {
            int drawX = (int) bubbleX[i];
            int drawY = (int) bubbleY[i];
            int size = bSize[i];
            graphics.drawImage(bubble(size), drawX, drawY, null);
        }
    }

    void drawKelp(Graphics2D graphics, int baseX, int height, int side) {
        int segH = 18;
        int offset = (int) (kelpScroll % segH);
        for (int drawY = -segH + offset; drawY < height + segH; drawY += segH) {
            int index = (int) ((drawY - offset) / segH);
            int sway = (int) (Math.sin((tick / 18.0) + index * 0.45) * 7) * side;
            graphics.drawImage(kelp(side, index % 2 == 0), baseX + sway - (side > 0 ? 0 : 8), drawY, null);
        }
    }
}
