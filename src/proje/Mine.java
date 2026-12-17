package proje;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Rectangle;

public class Mine {

    public static final int SIZE = 34;
    public static final double BLAST_RADIUS = 115;

    double x, y, vx, vy;
    boolean magnetic;
    int t = 0;

    public Mine(double x, double y, double vx, double vy, boolean magnetic) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.magnetic = magnetic;
    }

    public void update(double f, Player target) {
        t++;
        if (magnetic && target != null && target.isAlive()) {
            double cx = x + SIZE / 2.0;
            double cy = y + SIZE / 2.0;
            double tx = target.x + Player.WIDTH / 2.0;
            double ty = target.y + Player.HEIGHT / 2.0;
            double dx = tx - cx;
            double dy = ty - cy;
            double d = Math.sqrt(dx * dx + dy * dy);
            if (d < 230 && d > 1) {
                vx += (dx / d) * 0.05 * f;
                vy += (dy / d) * 0.03 * f;
            }
        }
        x += (vx + Math.sin(t / 14.0) * 0.35) * f;
        y += vy * f;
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

    public void draw(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawBody(g);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
    }

    void drawBody(Graphics2D g) {
        int cx = (int) (x + SIZE / 2.0);
        int cy = (int) (y + SIZE / 2.0);
        boolean blink = (t / 10) % 2 == 0;

        if (magnetic) {
            g.setColor(new Color(255, 70, 90, 28 + (blink ? 24 : 0)));
            g.drawOval(cx - 24, cy - 24, 48, 48);
        }

        g.setStroke(new BasicStroke(3));
        g.setColor(Theme.isOcean() ? new Color(55, 70, 82) : new Color(120, 110, 145));
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4.0 + (Theme.isOcean() ? 0 : t * 0.02);
            int x1 = cx + (int) (Math.cos(a) * 9);
            int y1 = cy + (int) (Math.sin(a) * 9);
            int x2 = cx + (int) (Math.cos(a) * 16);
            int y2 = cy + (int) (Math.sin(a) * 16);
            g.drawLine(x1, y1, x2, y2);
        }
        g.setStroke(new BasicStroke(1));

        if (Theme.isOcean()) {
            g.setColor(new Color(34, 46, 56));
            g.fillOval(cx - 12, cy - 12, 24, 24);
            g.setColor(new Color(75, 95, 110));
            g.fillOval(cx - 9, cy - 10, 11, 8);
            g.setColor(new Color(20, 26, 34));
            g.drawOval(cx - 12, cy - 12, 24, 24);
        } else {
            g.setColor(new Color(52, 46, 74));
            g.fillOval(cx - 12, cy - 12, 24, 24);
            g.setColor(new Color(145, 135, 185));
            g.drawOval(cx - 12, cy - 12, 24, 24);
        }

        if (blink) {
            Color led = magnetic ? new Color(255, 60, 220) : new Color(255, 55, 55);
            g.setColor(new Color(led.getRed(), led.getGreen(), led.getBlue(), 110));
            g.fillOval(cx - 7, cy - 7, 14, 14);
            g.setColor(led);
            g.fillOval(cx - 4, cy - 4, 8, 8);
            g.setColor(Color.WHITE);
            g.fillRect(cx - 1, cy - 1, 2, 2);
        } else {
            g.setColor(new Color(110, 25, 30));
            g.fillOval(cx - 3, cy - 3, 6, 6);
        }
    }
}
