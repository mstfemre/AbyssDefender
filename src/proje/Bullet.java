package proje;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

/** Mermi: konumu, hizi, hasari ve cizimi. */
public class Bullet {

    double positionX, positionY, velocityX, velocityY;
    int style;
    boolean enemy;
    int width, height;
    int damage = 10;
    boolean explosive = false;
    boolean skillBomb = false;
    double blastRadius = 70;
    int ownerIndex = 0;
    int tick = 0;

    public Bullet(double centerX, double positionY, double velocityX, double velocityY, int style) {
        this.style = style;
        enemy = style < 0;
        if (style == 6) {
            // Ship 4 E-skill forward AoE bomb
            width = 18;
            height = 18;
            damage = 95;
            explosive = true;
            skillBomb = true;
            blastRadius = 140;
        } else if (style == -4) {
            width = 10;
            height = 10;
            damage = 9;
        } else if (style <= -2) {
            width = 10;
            height = 10;
            damage = style == -3 ? 7 : 8;
        } else if (enemy) {
            width = 6;
            height = 12;
            damage = 9;
        } else if (style == 1) {
            width = 4;
            height = 16;
            damage = 8;
        } else if (style == 2) {
            width = 7;
            height = 14;
            damage = 17;
        } else if (style == 5) {
            width = 11;
            height = 19;
            damage = 30;
            explosive = true;
            blastRadius = 75;
        } else {
            width = 5;
            height = 15;
            damage = 12;
        }
        this.positionX = centerX - width / 2.0;
        this.positionY = positionY;
        this.velocityX = velocityX;
        this.velocityY = velocityY;
    }

    // Her karede cagrilir: durumu bir adim ilerletir.
    public void update() {
        tick++;
        positionX += velocityX;
        positionY += velocityY;
    }

    // Her karede cagrilir: durumu bir adim ilerletir.
    public void update(double slowFactor) {
        tick++;
        positionX += velocityX * slowFactor;
        positionY += velocityY * slowFactor;
    }

    public void steerEnemyToward(Player target, double timeScale) {
        if (style != -4 || target == null || !target.isAlive() || tick > 130) {
            return;
        }
        double deltaX = target.positionX + Player.WIDTH / 2.0 - (positionX + width / 2.0);
        double deltaY = target.positionY + Player.HEIGHT / 2.0 - (positionY + height / 2.0);
        double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
        if (distance > 10 && distance < 360) {
            double homingSpeed = 2.25;
            double turnRate = 0.045 * timeScale;
            velocityX += (deltaX / distance * homingSpeed - velocityX) * turnRate;
            velocityY += (deltaY / distance * homingSpeed - velocityY) * turnRate;
        }
    }

    public boolean isOut() {
        return positionY < -28 || positionY > AbyssDefender.SCREEN_HEIGHT + 28 || positionX < -28 || positionX > AbyssDefender.SCREEN_WIDTH + 28;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) positionX, (int) positionY, width, height);
    }

    // Bu nesneyi ekrana cizer.
    public void draw(Graphics2D graphics) {
        int centerX = (int) positionX + width / 2;
        int topY = (int) positionY;
        BufferedImage shot;
        if (enemy) {
            if (style == -4) {
                shot = Sprites.electricOrb[tick % 8 < 4 ? 0 : 1];
            } else {
                shot = style == -1 ? Sprites.poisonBubble : (style == -2 ? Sprites.coralUrchin : Sprites.inkUrchin);
            }
            graphics.drawImage(shot, centerX - shot.getWidth() / 2, topY + (height - shot.getHeight()) / 2, null);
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

        int left = centerX - shot.getWidth() / 2;
        if (velocityY > 0) {
            graphics.drawImage(shot, left, topY + height, shot.getWidth(), -height, null);
        } else {
            graphics.drawImage(shot, left, topY, null);
        }
        if (skillBomb && tick % 10 < 5) {
            graphics.setColor(Color.WHITE);
            graphics.fillRect(centerX - 1, topY + 8, 2, 2);
        }
        int tail = velocityY > 0 ? topY : topY + height;
        int drift = (tick / 3) % 2 == 0 ? 1 : -1;
        for (int i = 0; i < 2; i++) {
            int distance = 3 + (tick / 2 + i * 4) % 8;
            int trailX = centerX + drift - (int) (velocityX * distance / Math.max(1, Math.abs(velocityY)));
            int trailY = tail + (velocityY > 0 ? -distance : distance);
            graphics.drawImage(Sprites.wakeBubble, trailX - 1, trailY - 1, null);
            drift = -drift;
        }
    }
}
