package proje;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Rectangle;

/** Deniz mayini: vurulunca cevresine hasar verir. */
public class Mine {

    public static final int SIZE = 34;
    public static final double BLAST_RADIUS = 115;

    double positionX, positionY, velocityX, velocityY;
    boolean magnetic;
    int ticks = 0;

    public Mine(double positionX, double positionY, double velocityX, double velocityY, boolean magnetic) {
        this.positionX = positionX;
        this.positionY = positionY;
        this.velocityX = velocityX;
        this.velocityY = velocityY;
        this.magnetic = magnetic;
    }

    // Her karede cagrilir: durumu bir adim ilerletir.
    public void update(double f, Player target) {
        ticks++;
        if (magnetic && target != null && target.isAlive()) {
            double centerX = positionX + SIZE / 2.0;
            double centerY = positionY + SIZE / 2.0;
            double targetX = target.positionX + Player.WIDTH / 2.0;
            double targetY = target.positionY + Player.HEIGHT / 2.0;
            double deltaX = targetX - centerX;
            double deltaY = targetY - centerY;
            double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
            if (distance < 230 && distance > 1) {
                velocityX += (deltaX / distance) * 0.05 * f;
                velocityY += (deltaY / distance) * 0.03 * f;
            }
        }
        positionX += (velocityX + Math.sin(ticks / 14.0) * 0.35) * f;
        positionY += velocityY * f;
        if (positionX < 6 && velocityX < 0) {
            velocityX = -velocityX;
        }
        if (positionX + SIZE > AbyssDefender.SCREEN_WIDTH - 6 && velocityX > 0) {
            velocityX = -velocityX;
        }
    }

    public boolean isOut() {
        return positionY > AbyssDefender.SCREEN_HEIGHT + 24;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) positionX + 4, (int) positionY + 4, SIZE - 8, SIZE - 8);
    }

    // Bu nesneyi ekrana cizer.
    public void draw(Graphics2D graphics) {
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawBody(graphics);
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
    }

    void drawBody(Graphics2D graphics) {
        int centerX = (int) (positionX + SIZE / 2.0);
        int centerY = (int) (positionY + SIZE / 2.0);
        boolean blink = (ticks / 10) % 2 == 0;

        if (magnetic) {
            graphics.setColor(new Color(255, 70, 90, 28 + (blink ? 24 : 0)));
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

        if (blink) {
            Color lightColor = magnetic ? new Color(255, 60, 220) : new Color(255, 55, 55);
            graphics.setColor(new Color(lightColor.getRed(), lightColor.getGreen(), lightColor.getBlue(), 110));
            graphics.fillOval(centerX - 7, centerY - 7, 14, 14);
            graphics.setColor(lightColor);
            graphics.fillOval(centerX - 4, centerY - 4, 8, 8);
            graphics.setColor(Color.WHITE);
            graphics.fillRect(centerX - 1, centerY - 1, 2, 2);
        } else {
            graphics.setColor(new Color(110, 25, 30));
            graphics.fillOval(centerX - 3, centerY - 3, 6, 6);
        }
    }
}
