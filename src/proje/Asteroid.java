package proje;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.Random;

/** Kaya engeli: boyutuna gore cani vardir, mermiyi durdurur. */
public class Asteroid {

    static Random random = new Random();

    double positionX, positionY, velocityX, velocityY;
    int size;
    int sizePixels;
    int health;
    BufferedImage image;

    public Asteroid(int size, double positionX, double positionY, double velocityX, double velocityY) {
        this.size = size;
        this.positionX = positionX;
        this.positionY = positionY;
        this.velocityX = velocityX;
        this.velocityY = velocityY;
        if (size == 0) {
            sizePixels = 24;
            health = 10;
        } else if (size == 1) {
            sizePixels = 39;
            health = 18;
        } else {
            sizePixels = 63;
            health = 28;
        }
        image = makeImage();
    }

    public int contactDamage() {
        return 12 + size * 9;
    }

    public boolean hit(int damage) {
        health -= damage;
        return health <= 0;
    }

    BufferedImage makeImage() {
        int gridSize = sizePixels / 3;
        BufferedImage image = new BufferedImage(sizePixels, sizePixels, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();

        int red, green, blue;
        if (random.nextBoolean()) {
            red = 68;
            green = 112;
            blue = 118;
        } else {
            red = 82;
            green = 102;
            blue = 92;
        }

        double phaseOne = random.nextDouble() * 6.28;
        double phaseTwo = random.nextDouble() * 6.28;
        double[] craterX = new double[3];
        double[] craterY = new double[3];
        double[] craterRadius = new double[3];
        for (int craterIndex = 0; craterIndex < 3; craterIndex++) {
            craterX[craterIndex] = gridSize * (0.3 + random.nextDouble() * 0.4);
            craterY[craterIndex] = gridSize * (0.3 + random.nextDouble() * 0.4);
            craterRadius[craterIndex] = gridSize * (0.08 + random.nextDouble() * 0.1);
        }

        double center = (gridSize - 1) / 2.0;
        for (int row = 0; row < gridSize; row++) {
            for (int column = 0; column < gridSize; column++) {
                double offsetX = column - center;
                double offsetY = row - center;
                double dist = Math.sqrt(offsetX * offsetX + offsetY * offsetY);
                double angle = Math.atan2(offsetY, offsetX);
                double edge = center * (0.82 + 0.1 * Math.sin(angle * 3 + phaseOne) + 0.07 * Math.sin(angle * 5 + phaseTwo));
                if (dist > edge) {
                    continue;
                }
                double light = 1.0 - (offsetX + offsetY) / (2.5 * center);
                if (dist > edge - 1.2) {
                    light -= 0.35;
                }
                boolean mossSpot = false;
                for (int craterIndex = 0; craterIndex < 3; craterIndex++) {
                    double deltaCraterX = column - craterX[craterIndex];
                    double deltaCraterY = row - craterY[craterIndex];
                    if (deltaCraterX * deltaCraterX + deltaCraterY * deltaCraterY < craterRadius[craterIndex] * craterRadius[craterIndex]) {
                        mossSpot = true;
                    }
                }
                if (random.nextInt(9) == 0) {
                    light -= 0.12;
                }
                if (light < 0.3) {
                    light = 0.3;
                }
                if (light > 1.4) {
                    light = 1.4;
                }
                if (mossSpot) {
                    if ((column + row) % 3 == 0) {
                        graphics.setColor(new Color(clamp(220 * light), clamp(105 * light), clamp(135 * light)));
                    } else {
                        graphics.setColor(new Color(clamp(45 * light), clamp(165 * light), clamp(120 * light)));
                    }
                } else {
                    graphics.setColor(new Color(clamp(red * light), clamp(green * light), clamp(blue * light)));
                }
                graphics.fillRect(column * 3, row * 3, 3, 3);
            }
        }
        graphics.dispose();
        return image;
    }

    int clamp(double value) {
        if (value > 255) {
            return 255;
        }
        if (value < 0) {
            return 0;
        }
        return (int) value;
    }

    // Her karede cagrilir: durumu bir adim ilerletir.
    public void update(double f) {
        positionX += velocityX * f;
        positionY += velocityY * f;
        if (positionX < 0 && velocityX < 0) {
            velocityX = -velocityX;
        }
        if (positionX + sizePixels > AbyssDefender.SCREEN_WIDTH && velocityX > 0) {
            velocityX = -velocityX;
        }
    }

    public boolean isOut() {
        return positionY > AbyssDefender.SCREEN_HEIGHT + 10;
    }

    public Rectangle getBounds() {
        int margin = sizePixels / 6;
        return new Rectangle((int) positionX + margin, (int) positionY + margin, sizePixels - 2 * margin, sizePixels - 2 * margin);
    }

    public Color getColor() {
        return new Color(image.getRGB(sizePixels / 2, sizePixels / 2));
    }

    // Bu nesneyi ekrana cizer.
    public void draw(Graphics2D graphics) {
        graphics.drawImage(image, (int) positionX, (int) positionY, null);
    }
}
