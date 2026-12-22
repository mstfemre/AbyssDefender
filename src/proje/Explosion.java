package proje;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Random;

/** Patlama parcacik efekti. */
public class Explosion {

    static Random random = new Random();

    double[] x, y, vx, vy;
    int[] size;
    int life;
    int maxLife;
    double centerX, centerY;
    Color rock;

    public Explosion(double centerX, double centerY, int count, Color rock) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.rock = rock;
        x = new double[count];
        y = new double[count];
        vx = new double[count];
        vy = new double[count];
        size = new int[count];
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = 0.5 + random.nextDouble() * 4;
            x[i] = centerX;
            y[i] = centerY;
            vx[i] = Math.cos(angle) * speed;
            vy[i] = Math.sin(angle) * speed;
            size[i] = 3 + random.nextInt(3) * 2;
        }
        maxLife = 40;
        life = maxLife;
    }

    // Her karede cagrilir: durumu bir adim ilerletir.
    public boolean update() {
        boolean bubbles = rock == null;
        for (int i = 0; i < x.length; i++) {
            x[i] += vx[i];
            y[i] += vy[i] - (bubbles ? 0.35 : 0);
            vx[i] *= 0.95;
            vy[i] *= 0.95;
        }
        life--;
        return life > 0;
    }

    // Bu nesneyi ekrana cizer.
    public void draw(Graphics2D graphics) {
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawParts(graphics);
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
    }

    void drawParts(Graphics2D graphics) {
        double lifeRatio = (double) life / maxLife;
        if (life > maxLife - 6 && rock == null) {
            int radius = (maxLife - life) * 5 + 6;
            graphics.setColor(new Color(180, 245, 255, 145));
            graphics.drawOval((int) centerX - radius, (int) centerY - radius, radius * 2, radius * 2);
            graphics.setColor(new Color(220, 255, 255, 90));
            graphics.fillOval((int) centerX - radius / 2, (int) centerY - radius / 2, radius, radius);
        }
        if (rock == null) {
            int alpha = Math.min(230, (int) (lifeRatio * 240));
            for (int i = 0; i < x.length; i++) {
                int particleSize = size[i] + 1;
                int particleX = (int) x[i];
                int particleY = (int) y[i];
                graphics.setColor(new Color(145, 235, 255, alpha));
                graphics.drawOval(particleX, particleY, particleSize, particleSize);
                graphics.setColor(new Color(240, 255, 255, alpha));
                graphics.fillRect(particleX + 1, particleY + 1, 2, 2);
            }
            return;
        }

        Color color;
        if (rock != null) {
            if (lifeRatio > 0.5) {
                color = rock;
            } else {
                color = rock.darker();
            }
        } else if (lifeRatio > 0.75) {
            color = new Color(255, 255, 200);
        } else if (lifeRatio > 0.5) {
            color = new Color(255, 210, 60);
        } else if (lifeRatio > 0.25) {
            color = new Color(255, 120, 30);
        } else {
            color = new Color(180, 40, 30);
        }
        graphics.setColor(color);
        for (int i = 0; i < x.length; i++) {
            int particleSize = size[i];
            if (lifeRatio < 0.4 && particleSize > 3) {
                particleSize = particleSize - 2;
            }
            int particleX = ((int) x[i] / 3) * 3;
            int particleY = ((int) y[i] / 3) * 3;
            graphics.fillRect(particleX, particleY, particleSize, particleSize);
        }
    }
}
