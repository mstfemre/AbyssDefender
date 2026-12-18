package proje;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class Bullet {

    // Mermi 'style' kodlari:
    //  0..5 = Oyuncu silahlari (0:Tekli, 1:Hizli Igne, 2:Agir Top, 3:Ikiz, 4:Turbo Sari, 5:Alan Hasarli Torpido)
    //  6    = 4. Geminin [E] yetenegi (Ileriye giden buyuk alan hasarli bomba)
    // -1    = Normal dusman mermisi
    // -2    = Boss yelpaze / halka mermisi (coklu atis, dusuk hasar)
    // -3    = Kraken spiral kuresi (cok yogun atis, en dusuk hasar)
    // -4    = Tip 7 (Vatoz) dusmaninin yavas gudumlu mermisi

    double x, y, vx, vy;
    int style;
    boolean enemy;
    int width, height;
    int damage = 10;
    boolean explosive = false;
    boolean skillBomb = false;
    double blastRadius = 70;
    int ownerIndex = 0;
    int tick = 0;

    public Bullet(double centerX, double y, double vx, double vy, int style) {
        this.style = style;
        enemy = style < 0;
        if (style == 6) {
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
        } else if (style == -3) {
            width = 10;
            height = 10;
            damage = 7;
        } else if (style <= -2) {
            width = 10;
            height = 10;
            damage = 8;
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
        this.x = centerX - width / 2.0;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
    }

    public void update() {
        tick++;
        x += vx;
        y += vy;
    }

    public void update(double timeScale) {
        tick++;
        x += vx * timeScale;
        y += vy * timeScale;
    }

    public void steerEnemyToward(Player targetPlayer, double timeScale) {
        if (style != -4 || targetPlayer == null || !targetPlayer.isAlive() || tick > 130) {
            return;
        }
        double centerX = x + width / 2.0;
        double centerY = y + height / 2.0;
        double targetX = targetPlayer.x + Player.WIDTH / 2.0;
        double targetY = targetPlayer.y + Player.HEIGHT / 2.0;
        double deltaX = targetX - centerX;
        double deltaY = targetY - centerY;
        double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
        if (distance > 10 && distance < 360) {
            double homingSpeed = 2.25;
            double desiredVx = (deltaX / distance) * homingSpeed;
            double desiredVy = (deltaY / distance) * homingSpeed;
            double turnRate = 0.045 * timeScale;
            vx += (desiredVx - vx) * turnRate;
            vy += (desiredVy - vy) * turnRate;
        }
    }

    public boolean isOut() {
        return y < -28 || y > GalaxyDefender.H + 28 || x < -28 || x > GalaxyDefender.W + 28;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, width, height);
    }

    public void draw(Graphics2D graphics) {
        if (skillBomb) {
            int pulse = (tick % 10) < 5 ? 3 : 0;
            Color bombColor = new Color(180, 95, 255);
            graphics.setColor(new Color(bombColor.getRed(), bombColor.getGreen(), bombColor.getBlue(), 130));
            graphics.fillOval((int) x - 5 - pulse, (int) y - 5 - pulse, width + 10 + pulse * 2, height + 10 + pulse * 2);
            graphics.setColor(bombColor);
            graphics.fillOval((int) x, (int) y, width, height);
            graphics.setColor(Color.WHITE);
            graphics.fillOval((int) x + 4, (int) y + 4, width - 8, height - 8);
            return;
        }

        if (style == -4) {
            int pulse = (tick % 8) < 4 ? 2 : 0;
            graphics.setColor(new Color(80, 235, 255, 130));
            graphics.fillOval((int) x - 4 - pulse, (int) y - 4 - pulse, width + 8 + pulse * 2, height + 8 + pulse * 2);
            graphics.setColor(new Color(200, 250, 255));
            graphics.fillOval((int) x, (int) y, width, height);
            graphics.setColor(new Color(255, 95, 210));
            graphics.fillOval((int) x + 3, (int) y + 3, width - 6, height - 6);
            return;
        }

        if (style <= -2) {
            Color outerGlow = style == -2 ? new Color(255, 130, 50, 135) : new Color(205, 80, 255, 145);
            Color innerCore = style == -2 ? new Color(255, 225, 140) : new Color(245, 200, 255);
            graphics.setColor(outerGlow);
            graphics.fillOval((int) x - 4, (int) y - 4, width + 8, height + 8);
            graphics.setColor(innerCore);
            graphics.fillOval((int) x, (int) y, width, height);
            graphics.setColor(Color.WHITE);
            graphics.fillOval((int) x + 2, (int) y + 2, width - 5, height - 5);
            return;
        }

        if (!enemy && style == 5) {
            Color torpedoColor = new Color(255, 165, 55);
            graphics.setColor(new Color(torpedoColor.getRed(), torpedoColor.getGreen(), torpedoColor.getBlue(), 125));
            graphics.fillOval((int) x - 4, (int) y - 3, width + 8, height + 6);
            graphics.setColor(torpedoColor);
            graphics.fillRoundRect((int) x, (int) y, width, height, 6, 6);
            graphics.setColor(Color.WHITE);
            graphics.fillRect((int) x + 3, (int) y + 3, width - 6, 6);
            return;
        }

        if (!enemy && style == 0) {
            int centerX = (int) (x + width / 2.0);
            int tipY = vy >= 0 ? (int) (y + height + 3) : (int) y - 3;
            int baseY = vy >= 0 ? (int) (y + height - 5) : (int) y + 5;
            graphics.setColor(new Color(65, 205, 255, 130));
            graphics.fillRect((int) x - 3, (int) y - 2, width + 6, height + 6);
            graphics.setColor(new Color(180, 245, 255));
            graphics.fillRect((int) x, (int) y, width, height);
            graphics.setColor(Color.WHITE);
            graphics.fillRect((int) x + width / 2 - 1, (int) y + 1, 2, height - 3);
            graphics.fillPolygon(new int[]{centerX, centerX - 5, centerX + 5}, new int[]{tipY, baseY, baseY}, 3);
            return;
        }

        Color glowColor;
        Color coreColor;
        if (enemy) {
            glowColor = new Color(255, 65, 110, 135);
            coreColor = new Color(255, 175, 200);
        } else if (style == 1) {
            glowColor = new Color(255, 60, 80, 130);
            coreColor = new Color(255, 195, 195);
        } else if (style == 2) {
            glowColor = new Color(90, 255, 120, 125);
            coreColor = new Color(210, 255, 190);
        } else if (style == 3) {
            glowColor = new Color(160, 110, 255, 145);
            coreColor = new Color(235, 215, 255);
        } else if (style == 4) {
            glowColor = new Color(255, 200, 40, 135);
            coreColor = new Color(255, 250, 200);
        } else {
            glowColor = new Color(60, 150, 255, 125);
            coreColor = new Color(170, 240, 255);
        }
        graphics.setColor(glowColor);
        graphics.fillRect((int) x - 3, (int) y - 2, width + 6, height + 6);
        graphics.setColor(coreColor);
        graphics.fillRect((int) x, (int) y, width, height);
        graphics.setColor(Color.WHITE);
        graphics.fillRect((int) x + width / 2 - 1, (int) y + (enemy ? 2 : 1), 2, Math.max(2, height - (enemy ? 5 : 4)));
    }
}
