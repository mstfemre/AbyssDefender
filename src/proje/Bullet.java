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
        } else if (style == -4) {
            w = 10;
            h = 10;
            damage = 9;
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

    public void steerEnemyToward(Player target, double timeScale) {
        if (style != -4 || target == null || !target.isAlive() || tick > 130) {
            return;
        }
        double dx = target.x + Player.WIDTH / 2.0 - (x + w / 2.0);
        double dy = target.y + Player.HEIGHT / 2.0 - (y + h / 2.0);
        double distance = Math.sqrt(dx * dx + dy * dy);
        if (distance > 10 && distance < 360) {
            double homingSpeed = 2.25;
            double turnRate = 0.045 * timeScale;
            vx += (dx / distance * homingSpeed - vx) * turnRate;
            vy += (dy / distance * homingSpeed - vy) * turnRate;
        }
    }

    public boolean isOut() {
        return y < -28 || y > AbyssDefender.H + 28 || x < -28 || x > AbyssDefender.W + 28;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, w, h);
    }

    public void draw(Graphics2D g) {
        int cx = (int) x + w / 2;
        int top = (int) y;
        BufferedImage shot;
        if (enemy) {
            if (style == -4) {
                shot = Sprites.electricOrb[tick % 8 < 4 ? 0 : 1];
            } else {
                shot = style == -1 ? Sprites.poisonBubble : (style == -2 ? Sprites.coralUrchin : Sprites.inkUrchin);
            }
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
}
