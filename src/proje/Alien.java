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

    public Alien(double x, double y, int type, double hpMultiplier) {
        this.x = x;
        this.y = y;
        homeX = x;
        homeY = y;
        this.type = type;
        int baseHp;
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
            baseHp = 56; // Full Tank
        } else if (type == 5) {
            points = 50;
            baseHp = 22; // 3-Shot
        } else if (type == 6) {
            points = 60;
            baseHp = 32; // Half-Tank Spiker
        } else {
            points = 55;
            baseHp = 24; // Homing Shooter
        }
        hp = Math.max(6, (int) Math.round(baseHp * hpMultiplier));
        maxHp = hp;
    }

    public boolean hit(int damage) {
        hp -= damage;
        flash = 5;
        return hp <= 0;
    }

    public void update(double targetX, double timeScale) {
        if (flash > 0) {
            flash--;
        }
        if (state == 0) {
            x = homeX;
            y = homeY;
        } else if (state == 1) {
            y += diveSpeed * timeScale;
            double horizontalVel = (targetX - x - WIDTH / 2) * 0.03;
            horizontalVel = Math.max(-3, Math.min(3, horizontalVel));
            x += (horizontalVel + Math.sin(y / 25.0) * 1.5) * timeScale;
            if (y > GalaxyDefender.H + 30) {
                if (minion) {
                    dead = true;
                } else {
                    state = 2;
                    y = -30;
                    x = homeX;
                }
            }
        } else {
            x += (homeX - x) * 0.1 * timeScale;
            y += (homeY - y) * 0.08 * timeScale;
            if (Math.abs(homeX - x) < 2 && Math.abs(homeY - y) < 2) {
                state = 0;
            }
        }
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, WIDTH, HEIGHT);
    }

    public void draw(Graphics2D graphics, int frame) {
        int bobOffset = (state == 0 && (frame / 20) % 2 == 0) ? 2 : 0;
        graphics.drawImage(Sprites.getEnemy(type, (frame / 15) % 2), (int) x, (int) y + bobOffset, null);
        if (flash > 0) {
            graphics.drawImage(Sprites.getEnemyWhite(type), (int) x, (int) y + bobOffset, null);
        }
        if (hp < maxHp) {
            int barWidth = 24;
            int barX = (int) x + (WIDTH - barWidth) / 2;
            int barY = (int) y + bobOffset - 6;
            graphics.setColor(new Color(20, 20, 40, 180));
            graphics.fillRect(barX, barY, barWidth, 3);
            graphics.setColor(new Color(255, 90, 90));
            graphics.fillRect(barX, barY, Math.max(2, barWidth * hp / maxHp), 3);
        }
    }
}
