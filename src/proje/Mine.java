package proje;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class Mine {

    public static final int SIZE = 34;
    public static final double BLAST_RADIUS = 115;

    double x, y, vx, vy;
    boolean magnetic;
    int tick = 0;

    public Mine(double x, double y, double vx, double vy, boolean magnetic) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.magnetic = magnetic;
    }

    public void update(double timeScale, Player targetPlayer) {
        tick++;
        if (magnetic && targetPlayer != null && targetPlayer.isAlive()) {
            double centerX = x + SIZE / 2.0;
            double centerY = y + SIZE / 2.0;
            double targetX = targetPlayer.x + Player.WIDTH / 2.0;
            double targetY = targetPlayer.y + Player.HEIGHT / 2.0;
            double deltaX = targetX - centerX;
            double deltaY = targetY - centerY;
            double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
            if (distance < 230 && distance > 1) {
                vx += (deltaX / distance) * 0.05 * timeScale;
                vy += (deltaY / distance) * 0.03 * timeScale;
            }
        }
        x += (vx + Math.sin(tick / 14.0) * 0.35) * timeScale;
        y += vy * timeScale;
        if (x < 6 && vx < 0) {
            vx = -vx;
        }
        if (x + SIZE > GalaxyDefender.W - 6 && vx > 0) {
            vx = -vx;
        }
    }

    public boolean isOut() {
        return y > GalaxyDefender.H + 24;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x + 4, (int) y + 4, SIZE - 8, SIZE - 8);
    }

    public void draw(Graphics2D graphics) {
        int centerX = (int) (x + SIZE / 2.0);
        int centerY = (int) (y + SIZE / 2.0);
        boolean blinkOn = (tick / 10) % 2 == 0;

        if (magnetic) {
            graphics.setColor(new Color(255, 70, 90, 28 + (blinkOn ? 24 : 0)));
            graphics.drawOval(centerX - 24, centerY - 24, 48, 48);
        }

        graphics.setStroke(new BasicStroke(3));
        graphics.setColor(new Color(55, 70, 82));
        for (int i = 0; i < 8; i++) {
            double angle = i * Math.PI / 4.0;
            int x1 = centerX + (int) (Math.cos(angle) * 9);
            int y1 = centerY + (int) (Math.sin(angle) * 9);
            int x2 = centerX + (int) (Math.cos(angle) * 16);
            int y2 = centerY + (int) (Math.sin(angle) * 16);
            graphics.drawLine(x1, y1, x2, y2);
        }
        graphics.setStroke(new BasicStroke(1));

        graphics.setColor(new Color(34, 46, 56));
        graphics.fillOval(centerX - 12, centerY - 12, 24, 24);
        graphics.setColor(new Color(75, 95, 110));
        graphics.fillOval(centerX - 9, centerY - 10, 11, 8);
        graphics.setColor(new Color(20, 26, 34));
        graphics.drawOval(centerX - 12, centerY - 12, 24, 24);

        if (blinkOn) {
            Color ledColor = magnetic ? new Color(255, 60, 220) : new Color(255, 55, 55);
            graphics.setColor(new Color(ledColor.getRed(), ledColor.getGreen(), ledColor.getBlue(), 110));
            graphics.fillOval(centerX - 7, centerY - 7, 14, 14);
            graphics.setColor(ledColor);
            graphics.fillOval(centerX - 4, centerY - 4, 8, 8);
            graphics.setColor(Color.WHITE);
            graphics.fillRect(centerX - 1, centerY - 1, 2, 2);
        } else {
            graphics.setColor(new Color(110, 25, 30));
            graphics.fillOval(centerX - 3, centerY - 3, 6, 6);
        }
    }
}
