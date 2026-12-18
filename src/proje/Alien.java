package proje;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class Alien {

    public static final int WIDTH = 33;
    public static final int HEIGHT = 18;

    double x, y, homeX, homeY;
    double diveSpeed = 4;
    int type, points, hp, maxHp, flash, state;
    boolean minion = false;
    boolean dead = false;

    public Alien(double x, double y, int type) {
        this(x, y, type, 1.0);
    }

    public Alien(double x, double y, int type, double hpMult) {
        this.x = x;
        this.y = y;
        homeX = x;
        homeY = y;
        this.type = type;
        int baseHp = 14;
        if (type == 0) {
            points = 30;
            baseHp = 16;
        } else if (type == 1) {
            points = 20;
            baseHp = 14;
        } else if (type == 2) {
            points = 12;
            baseHp = 12;
        } else if (type == 3) {
            points = 40;
            baseHp = 18;
        } else if (type == 4) {
            points = 70;
            baseHp = 56;
        } else if (type == 5) {
            points = 50;
            baseHp = 22;
        } else if (type == 7) {
            points = 55;
            baseHp = 24;
        } else {
            points = 60;
            baseHp = 32;
        }
        hp = Math.max(6, (int) Math.round(baseHp * hpMult));
        maxHp = hp;
    }

    public boolean hit(int dmg) {
        hp -= dmg;
        flash = 5;
        return hp <= 0;
    }

    public void update(double targetX, double f) {
        if (flash > 0) {
            flash--;
        }
        if (state == 0) {
            x = homeX;
            y = homeY;
        } else if (state == 1) {
            y += diveSpeed * f;
            double vx = (targetX - x - WIDTH / 2) * 0.03;
            vx = Math.max(-3, Math.min(3, vx));
            x += (vx + Math.sin(y / 25.0) * 1.5) * f;
            if (y > AbyssDefender.H + 30) {
                if (minion) {
                    dead = true;
                } else {
                    state = 2;
                    y = -30;
                    x = homeX;
                }
            }
        } else {
            x += (homeX - x) * 0.1 * f;
            y += (homeY - y) * 0.08 * f;
            if (Math.abs(homeX - x) < 2 && Math.abs(homeY - y) < 2) {
                state = 0;
            }
        }
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, WIDTH, HEIGHT);
    }

    public void draw(Graphics2D g, int frame) {
        int bob = (state == 0 && (frame / 20) % 2 == 0) ? 2 : 0;
        g.drawImage(Sprites.getEnemy(type, (frame / 15) % 2), (int) x, (int) y + bob, null);
        if (flash > 0) {
            g.drawImage(Sprites.getEnemyWhite(type), (int) x, (int) y + bob, null);
        }
        if (hp < maxHp) {
            int bw = 24;
            int bx = (int) x + (WIDTH - bw) / 2;
            int by = (int) y + bob - 6;
            g.setColor(new Color(20, 20, 40, 180));
            g.fillRect(bx, by, bw, 3);
            g.setColor(new Color(255, 90, 90));
            g.fillRect(bx, by, Math.max(2, bw * hp / maxHp), 3);
        }
    }
}
