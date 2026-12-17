package proje;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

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

    void drawOcean(Graphics2D g) {
        int cx = (int) x + w / 2;
        int top = (int) y;
        BufferedImage shot;
        if (enemy) {
            shot = style == -1 ? Sprites.poisonBubble : (style == -2 ? Sprites.coralUrchin : Sprites.inkUrchin);
            g.drawImage(shot, cx - shot.getWidth() / 2, top + (h - shot.getHeight()) / 2, null);
            return;
        }

        if (skillBomb) {
            shot = Sprites.depthCharge;
        } else if (style == ShipType.TORPEDO) {
            shot = Sprites.torpedo;
        } else if (style == ShipType.HEAVY_CANNON) {
            shot = Sprites.heavyShot;
        } else if (style == ShipType.NEEDLE) {
            shot = Sprites.needle;
        } else if (style == ShipType.TWIN) {
            shot = Sprites.twinSpear;
        } else if (style == 4) {
            shot = Sprites.powerSpear;
        } else {
            shot = Sprites.spear;
        }

        int left = cx - shot.getWidth() / 2;
        if (vy > 0) {
            g.drawImage(shot, left, top + h, shot.getWidth(), -h, null);
        } else {
            g.drawImage(shot, left, top, null);
        }
        if (skillBomb && tick % 10 < 5) {
            g.setColor(Color.WHITE);
            g.fillRect(cx - 1, top + 8, 2, 2);
        }
        int tail = vy > 0 ? top : top + h;
        int drift = (tick / 3) % 2 == 0 ? 1 : -1;
        for (int i = 0; i < 2; i++) {
            int distance = 3 + (tick / 2 + i * 4) % 8;
            int bx = cx + drift - (int) (vx * distance / Math.max(1, Math.abs(vy)));
            int by = tail + (vy > 0 ? -distance : distance);
            g.drawImage(Sprites.wakeBubble, bx - 1, by - 1, null);
            drift = -drift;
        }
    }

    public void draw(Graphics2D g) {
        if (Theme.isOcean()) {
            drawOcean(g);
            return;
        }
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawSpace(g);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
    }

    void drawSpace(Graphics2D g) {
        if (skillBomb) {
            int pulse = (tick % 10) < 5 ? 3 : 0;
            Color c = new Color(235, 90, 255);
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 130));
            g.fillOval((int) x - 5 - pulse, (int) y - 5 - pulse, w + 10 + pulse * 2, h + 10 + pulse * 2);
            g.setColor(c);
            g.fillOval((int) x, (int) y, w, h);
            g.setColor(Color.WHITE);
            g.fillOval((int) x + 4, (int) y + 4, w - 8, h - 8);
            return;
        }

        if (style <= -2) {
            g.setColor(style == -2 ? new Color(255, 140, 40, 110) : new Color(200, 80, 255, 110));
            g.fillOval((int) x - 3, (int) y - 3, w + 6, h + 6);
            g.setColor(style == -2 ? new Color(255, 225, 150) : new Color(240, 200, 255));
            g.fillOval((int) x, (int) y, w, h);
            return;
        }

        if (!enemy && style == 5) {
            Color body = new Color(255, 110, 60);
            g.setColor(new Color(body.getRed(), body.getGreen(), body.getBlue(), 125));
            g.fillOval((int) x - 4, (int) y - 3, w + 8, h + 6);
            g.setColor(body);
            g.fillRoundRect((int) x, (int) y, w, h, 6, 6);
            g.setColor(Color.WHITE);
            g.fillRect((int) x + 3, (int) y + 3, w - 6, 6);
            return;
        }

        Color glow;
        Color core;
        if (enemy) {
            glow = new Color(255, 60, 120, 110);
            core = new Color(255, 150, 190);
        } else if (style == 1) {
            glow = new Color(255, 60, 80, 130);
            core = new Color(255, 195, 195);
        } else if (style == 2) {
            glow = new Color(90, 255, 120, 125);
            core = new Color(210, 255, 190);
        } else if (style == 3) {
            glow = new Color(190, 90, 255, 120);
            core = new Color(240, 200, 255);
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
