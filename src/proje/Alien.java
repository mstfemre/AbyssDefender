package proje;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/** Dusman yaratik. */
public class Alien {

    public static final int WIDTH = 33;
    public static final int HEIGHT = 18;

    double positionX, positionY, homeX, homeY;
    double diveSpeed = 4;
    int type, points, health, maxHp, flash, state;
    boolean minion = false;
    boolean dead = false;

    public Alien(double positionX, double positionY, int type) {
        this(positionX, positionY, type, 1.0);
    }

    public Alien(double positionX, double positionY, int type, double hpMult) {
        this.positionX = positionX;
        this.positionY = positionY;
        homeX = positionX;
        homeY = positionY;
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
        health = Math.max(6, (int) Math.round(baseHp * hpMult));
        maxHp = health;
    }

    public boolean hit(int damage) {
        health -= damage;
        flash = 5;
        return health <= 0;
    }

    // Her karede cagrilir: durumu bir adim ilerletir.
    public void update(double targetX, double f) {
        if (flash > 0) {
            flash--;
        }
        if (state == 0) {
            positionX = homeX;
            positionY = homeY;
        } else if (state == 1) {
            positionY += diveSpeed * f;
            double velocityX = (targetX - positionX - WIDTH / 2) * 0.03;
            velocityX = Math.max(-3, Math.min(3, velocityX));
            positionX += (velocityX + Math.sin(positionY / 25.0) * 1.5) * f;
            if (positionY > AbyssDefender.SCREEN_HEIGHT + 30) {
                if (minion) {
                    dead = true;
                } else {
                    state = 2;
                    positionY = -30;
                    positionX = homeX;
                }
            }
        } else {
            positionX += (homeX - positionX) * 0.1 * f;
            positionY += (homeY - positionY) * 0.08 * f;
            if (Math.abs(homeX - positionX) < 2 && Math.abs(homeY - positionY) < 2) {
                state = 0;
            }
        }
    }

    public Rectangle getBounds() {
        return new Rectangle((int) positionX, (int) positionY, WIDTH, HEIGHT);
    }

    // Bu nesneyi ekrana cizer.
    public void draw(Graphics2D graphics, int frame) {
        int bobOffset = (state == 0 && (frame / 20) % 2 == 0) ? 2 : 0;
        graphics.drawImage(Sprites.getEnemy(type, (frame / 15) % 2), (int) positionX, (int) positionY + bobOffset, null);
        if (flash > 0) {
            graphics.drawImage(Sprites.getEnemyWhite(type), (int) positionX, (int) positionY + bobOffset, null);
        }
        if (health < maxHp) {
            int barWidth = 24;
            int barX = (int) positionX + (WIDTH - barWidth) / 2;
            int barY = (int) positionY + bobOffset - 6;
            graphics.setColor(new Color(20, 20, 40, 180));
            graphics.fillRect(barX, barY, barWidth, 3);
            graphics.setColor(new Color(255, 90, 90));
            graphics.fillRect(barX, barY, Math.max(2, barWidth * health / maxHp), 3);
        }
    }
}
