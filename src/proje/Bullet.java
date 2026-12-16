package proje;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class Bullet {

    double x, y, vx, vy;
    int style;
    boolean enemy;
    int w, h;
    int damage = 10;
    boolean explosive = false;
    boolean skillBomb = false;
    double blastRadius = 70;
    int ownerIndex = 0;
    int tick = 0;

    public Bullet(double cx, double y, double vx, double vy, int style) {
        this.style = style;
        enemy = style < 0;
        if (style == 6) {
            // Ship 4 E-skill forward AoE bomb
            w = 18;
            h = 18;
            damage = 95;
            explosive = true;
            skillBomb = true;
            blastRadius = 140;
        } else if (style <= -2) {
            w = 10;
            h = 10;
            damage = style == -3 ? 18 : 15;
        } else if (enemy) {
            w = 6;
            h = 12;
            damage = 11;
        } else if (style == 1) {
            w = 4;
            h = 16;
            damage = 8;
        } else if (style == 2) {
            w = 7;
            h = 14;
            damage = 17;
        } else if (style == 5) {
            w = 11;
            h = 19;
            damage = 30;
            explosive = true;
            blastRadius = 75;
        } else {
            w = 5;
            h = 15;
            damage = 12;
        }
        this.x = cx - w / 2.0;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
    }

    public void update() {
        tick++;
        x += vx;
        y += vy;
    }

    public void update(double f) {
        tick++;
        x += vx * f;
        y += vy * f;
    }

    public boolean isOut() {
        return y < -28 || y > GalaxyDefender.H + 28 || x < -28 || x > GalaxyDefender.W + 28;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, w, h);
    }

    public void draw(Graphics2D g) {
        boolean ocean = Theme.isOcean();
        if (skillBomb) {
            int pulse = (tick % 10) < 5 ? 3 : 0;
            Color c = ocean ? new Color(180, 95, 255) : new Color(235, 90, 255);
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 130));
            g.fillOval((int) x - 5 - pulse, (int) y - 5 - pulse, w + 10 + pulse * 2, h + 10 + pulse * 2);
            g.setColor(c);
            g.fillOval((int) x, (int) y, w, h);
            g.setColor(Color.WHITE);
            g.fillOval((int) x + 4, (int) y + 4, w - 8, h - 8);
            return;
        }

        if (style <= -2) {
            if (ocean) {
                Color outer = style == -2 ? new Color(255, 130, 50, 135) : new Color(205, 80, 255, 145);
                Color inner = style == -2 ? new Color(255, 225, 140) : new Color(245, 200, 255);
                g.setColor(outer);
                g.fillOval((int) x - 4, (int) y - 4, w + 8, h + 8);
                g.setColor(inner);
                g.fillOval((int) x, (int) y, w, h);
                g.setColor(Color.WHITE);
                g.fillOval((int) x + 2, (int) y + 2, w - 5, h - 5);
            } else {
                g.setColor(style == -2 ? new Color(255, 140, 40, 110) : new Color(200, 80, 255, 110));
                g.fillOval((int) x - 3, (int) y - 3, w + 6, h + 6);
                g.setColor(style == -2 ? new Color(255, 225, 150) : new Color(240, 200, 255));
                g.fillOval((int) x, (int) y, w, h);
            }
            return;
        }

        if (!enemy && style == 5) {
            Color body = ocean ? new Color(255, 165, 55) : new Color(255, 110, 60);
            g.setColor(new Color(body.getRed(), body.getGreen(), body.getBlue(), 125));
            g.fillOval((int) x - 4, (int) y - 3, w + 8, h + 6);
            g.setColor(body);
            g.fillRoundRect((int) x, (int) y, w, h, 6, 6);
            g.setColor(Color.WHITE);
            g.fillRect((int) x + 3, (int) y + 3, w - 6, 6);
            return;
        }

        if (!enemy && ocean && style == 0) {
            int cx = (int) (x + w / 2.0);
            int tipY = vy >= 0 ? (int) (y + h + 3) : (int) y - 3;
            int baseY = vy >= 0 ? (int) (y + h - 5) : (int) y + 5;
            g.setColor(new Color(65, 205, 255, 130));
            g.fillRect((int) x - 3, (int) y - 2, w + 6, h + 6);
            g.setColor(new Color(180, 245, 255));
            g.fillRect((int) x, (int) y, w, h);
            g.setColor(Color.WHITE);
            g.fillRect((int) x + w / 2 - 1, (int) y + 1, 2, h - 3);
            g.fillPolygon(new int[]{cx, cx - 5, cx + 5}, new int[]{tipY, baseY, baseY}, 3);
            return;
        }

        Color glow;
        Color core;
        if (enemy) {
            glow = ocean ? new Color(255, 65, 110, 135) : new Color(255, 60, 120, 110);
            core = ocean ? new Color(255, 175, 200) : new Color(255, 150, 190);
        } else if (style == 1) {
            glow = new Color(255, 60, 80, 130);
            core = new Color(255, 195, 195);
        } else if (style == 2) {
            glow = new Color(90, 255, 120, 125);
            core = new Color(210, 255, 190);
        } else if (style == 3) {
            glow = ocean ? new Color(160, 110, 255, 145) : new Color(190, 90, 255, 120);
            core = ocean ? new Color(235, 215, 255) : new Color(240, 200, 255);
        } else if (style == 4) {
            glow = new Color(255, 200, 40, 135);
            core = new Color(255, 250, 200);
        } else {
            glow = new Color(60, 150, 255, 125);
            core = new Color(170, 240, 255);
        }
        g.setColor(glow);
        g.fillRect((int) x - 3, (int) y - 2, w + 6, h + 6);
        g.setColor(core);
        g.fillRect((int) x, (int) y, w, h);
        if (!enemy) {
            g.setColor(Color.WHITE);
            g.fillRect((int) x + w / 2 - 1, (int) y + 1, 2, Math.max(2, h - 4));
        } else {
            g.setColor(Color.WHITE);
            g.fillRect((int) x + w / 2 - 1, (int) y + 2, 2, Math.max(2, h - 5));
        }
    }
}
