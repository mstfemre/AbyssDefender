package proje;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Random;

public class Explosion {

    static Random rnd = new Random();

    double[] x, y, vx, vy;
    int[] size;
    int life;
    int maxLife;
    double cx, cy;
    Color rock;

    public Explosion(double cx, double cy, int count, Color rock) {
        this.cx = cx;
        this.cy = cy;
        this.rock = rock;
        x = new double[count];
        y = new double[count];
        vx = new double[count];
        vy = new double[count];
        size = new int[count];
        for (int i = 0; i < count; i++) {
            double a = rnd.nextDouble() * Math.PI * 2;
            double s = 0.5 + rnd.nextDouble() * 4;
            x[i] = cx;
            y[i] = cy;
            vx[i] = Math.cos(a) * s;
            vy[i] = Math.sin(a) * s;
            size[i] = 3 + rnd.nextInt(3) * 2;
        }
        maxLife = 40;
        life = maxLife;
    }

    public boolean update() {
        boolean oceanBubbles = Theme.isOcean() && rock == null;
        for (int i = 0; i < x.length; i++) {
            x[i] += vx[i];
            y[i] += vy[i] - (oceanBubbles ? 0.35 : 0);
            vx[i] *= 0.95;
            vy[i] *= 0.95;
        }
        life--;
        return life > 0;
    }

    public void draw(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawParts(g);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
    }

    void drawParts(Graphics2D g) {
        double t = (double) life / maxLife;
        boolean ocean = Theme.isOcean();
        if (life > maxLife - 6 && rock == null) {
            int rad = (maxLife - life) * 5 + 6;
            g.setColor(ocean ? new Color(180, 245, 255, 145) : new Color(255, 255, 220, 160));
            if (ocean) {
                g.drawOval((int) cx - rad, (int) cy - rad, rad * 2, rad * 2);
                g.setColor(new Color(220, 255, 255, 90));
                g.fillOval((int) cx - rad / 2, (int) cy - rad / 2, rad, rad);
            } else {
                g.fillOval((int) cx - rad, (int) cy - rad, rad * 2, rad * 2);
            }
        }
        if (ocean && rock == null) {
            int alpha = Math.min(230, (int) (t * 240));
            for (int i = 0; i < x.length; i++) {
                int s = size[i] + 1;
                int px = (int) x[i];
                int py = (int) y[i];
                g.setColor(new Color(145, 235, 255, alpha));
                g.drawOval(px, py, s, s);
                g.setColor(new Color(240, 255, 255, alpha));
                g.fillRect(px + 1, py + 1, 2, 2);
            }
            return;
        }

        Color c;
        if (rock != null) {
            if (t > 0.5) {
                c = rock;
            } else {
                c = rock.darker();
            }
        } else if (t > 0.75) {
            c = new Color(255, 255, 200);
        } else if (t > 0.5) {
            c = new Color(255, 210, 60);
        } else if (t > 0.25) {
            c = new Color(255, 120, 30);
        } else {
            c = new Color(180, 40, 30);
        }
        g.setColor(c);
        for (int i = 0; i < x.length; i++) {
            int s = size[i];
            if (t < 0.4 && s > 3) {
                s = s - 2;
            }
            int px = ((int) x[i] / 3) * 3;
            int py = ((int) y[i] / 3) * 3;
            g.fillRect(px, py, s, s);
        }
    }
}
