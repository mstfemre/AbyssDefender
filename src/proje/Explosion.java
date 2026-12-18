package proje;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Random;

public class Explosion {

    static Random random = new Random();

    double[] particleX, particleY, velocityX, velocityY;
    int[] particleSize;
    int life;
    int maxLife;
    double centerX, centerY;
    Color rockColor;

    public Explosion(double centerX, double centerY, int count, Color rockColor) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.rockColor = rockColor;
        particleX = new double[count];
        particleY = new double[count];
        velocityX = new double[count];
        velocityY = new double[count];
        particleSize = new int[count];
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = 0.5 + random.nextDouble() * 4;
            particleX[i] = centerX;
            particleY[i] = centerY;
            velocityX[i] = Math.cos(angle) * speed;
            velocityY[i] = Math.sin(angle) * speed;
            particleSize[i] = 3 + random.nextInt(3) * 2;
        }
        maxLife = 40;
        life = maxLife;
    }

    public boolean update() {
        boolean oceanBubbles = rockColor == null;
        for (int i = 0; i < particleX.length; i++) {
            particleX[i] += velocityX[i];
            particleY[i] += velocityY[i] - (oceanBubbles ? 0.35 : 0);
            velocityX[i] *= 0.95;
            velocityY[i] *= 0.95;
        }
        life--;
        return life > 0;
    }

    public void draw(Graphics2D graphics) {
        double lifeRatio = (double) life / maxLife;
        if (life > maxLife - 6 && rockColor == null) {
            int flashRadius = (maxLife - life) * 5 + 6;
            graphics.setColor(new Color(180, 245, 255, 145));
            graphics.drawOval((int) centerX - flashRadius, (int) centerY - flashRadius, flashRadius * 2, flashRadius * 2);
            graphics.setColor(new Color(220, 255, 255, 90));
            graphics.fillOval((int) centerX - flashRadius / 2, (int) centerY - flashRadius / 2, flashRadius, flashRadius);
        }
        if (rockColor == null) {
            int alpha = Math.min(230, (int) (lifeRatio * 240));
            for (int i = 0; i < particleX.length; i++) {
                int size = particleSize[i] + 1;
                int drawX = (int) particleX[i];
                int drawY = (int) particleY[i];
                graphics.setColor(new Color(145, 235, 255, alpha));
                graphics.drawOval(drawX, drawY, size, size);
                graphics.setColor(new Color(240, 255, 255, alpha));
                graphics.fillRect(drawX + 1, drawY + 1, 2, 2);
            }
            return;
        }

        Color particleColor = lifeRatio > 0.5 ? rockColor : rockColor.darker();
        graphics.setColor(particleColor);
        for (int i = 0; i < particleX.length; i++) {
            int size = particleSize[i];
            if (lifeRatio < 0.4 && size > 3) {
                size -= 2;
            }
            int snapX = ((int) particleX[i] / 3) * 3;
            int snapY = ((int) particleY[i] / 3) * 3;
            graphics.fillRect(snapX, snapY, size, size);
        }
    }
}
