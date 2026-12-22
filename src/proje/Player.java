package proje;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Stroke;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

/** Oyuncunun denizaltisi: konum, can, yetenek sureleri ve guclendirmeler. */
public class Player {

    public static final int WIDTH = 45;
    public static final int HEIGHT = 36;
    public static final int DASH_TIME = 16;
    public static final int REVIVE_NEEDED = 140;

    int index;
    double positionX, positionY;
    int moveY;
    ShipType type;

    int health, maxHp;
    double displayHp;
    int score = 0;

    boolean left, right, movingUp, down, fire;
    int fireCooldown = 0;
    int invincible = 0;

    // E and Q Skills (both base 15s = 900 frames)
    int eTimer = 0;
    int eCooldown = 0;
    int qTimer = 0;
    int qCooldown = 0;

    int dashTime = 0;
    int lastDirX = 1;
    double dashDX, dashDY;

    // Stackable temporary Power-Ups
    int multiShotTime = 0;   // +2 bullets
    int speedBootTime = 0;   // 2x move speed
    int halfShieldTime = 0;  // 50% damage reduction
    int hitShieldCharges = 0;// 0-dmg hit blocks (up to 6)
    int fastBulletTime = 0;  // 2x bullet speed
    int magnetTime = 0;      // 10s full-screen pull

    boolean downed = false;
    int reviveProgress = 0;

    int[] upgradeLevels = new int[Upgrade.COUNT];
    int regenTick = 0;

    double[] trailX = new double[8];
    double[] trailY = new double[8];
    double[] trailAlpha = new double[8];
    int[] trailLife = new int[8];

    static Font tagFont = new Font(Font.MONOSPACED, Font.BOLD, 11);

    public Player(int index, ShipType type, double positionX, double positionY) {
        this.index = index;
        this.type = type;
        this.positionX = positionX;
        this.positionY = positionY;
        this.maxHp = type.maxHp;
        this.health = maxHp;
        this.displayHp = maxHp;
    }

    public void resetForChapter(double startX, double startY) {
        this.positionX = startX;
        this.positionY = startY;
        left = right = movingUp = down = fire = false;
        fireCooldown = 0;
        invincible = 60;
        dashTime = 0;
        eTimer = 0;
        eCooldown = 0;
        qTimer = 0;
        qCooldown = 0;
        multiShotTime = 0;
        speedBootTime = 0;
        halfShieldTime = 0;
        fastBulletTime = 0;
        magnetTime = 0;
        reviveProgress = 0;
        if (downed) {
            downed = false;
            health = Math.max(1, maxHp * 45 / 100);
        } else {
            heal(maxHp * 30 / 100);
        }
        displayHp = health;
    }

    public boolean isAlive() {
        return !downed && health > 0;
    }

    public void heal(int amount) {
        if (downed || amount <= 0) {
            return;
        }
        health = Math.min(maxHp, health + amount);
    }

    public void applyUpgrade(int upgradeId) {
        if (upgradeLevels[upgradeId] < Upgrade.ALL[upgradeId].maxLevel) {
            upgradeLevels[upgradeId]++;
        }
        if (upgradeId == Upgrade.MAX_HP) {
            maxHp += 10;
            if (downed) {
                downed = false;
                health = 25;
            } else {
                heal(10);
            }
        }
    }

    public int getSkillMaxCooldown() {
        double cooldown = ShipType.BASE_SKILL_COOLDOWN; // 15 sec = 900 frames
        if (type.shipId == ShipType.SHIP_STEALTH) {
            cooldown *= 0.50; // Passive: -50% E & Q cooldown (7.5 sec)
        }
        cooldown *= (1.0 - upgradeLevels[Upgrade.COOLDOWN] * 0.10); // -10% / -20% / -30%
        return Math.max(150, (int) Math.round(cooldown));
    }

    public int getArmorPct() {
        int percent = type.passiveArmorPct + upgradeLevels[Upgrade.ARMOR] * 10;
        return Math.min(60, percent);
    }

    public boolean hasHalfDamageShield() {
        return halfShieldTime > 0 || (type.shipId == ShipType.SHIP_TANK && eTimer > 0);
    }

    public int computeIncomingDamage(int rawDmg, boolean isExplosionOrBlast) {
        double damage = rawDmg;
        int armorPercent = getArmorPct();
        if (armorPercent > 0) {
            damage *= (100 - armorPercent) / 100.0;
        }
        if (hasHalfDamageShield()) {
            damage *= 0.50;
        }
        if (isExplosionOrBlast && type.shipId == ShipType.SHIP_TANK) {
            damage *= 0.50; // Tank passive: -50% explosion/blast damage
        }
        return Math.max(1, (int) Math.round(damage));
    }

    public double getDamageMult() {
        double multiplier = 1.0 + upgradeLevels[Upgrade.DAMAGE] * 0.10;
        if (type.shipId == ShipType.SHIP_SIEGE && eTimer > 0) {
            multiplier *= 1.65;
        }
        return multiplier;
    }

    public double getFireRateMult() {
        double multiplier = 1.0 + upgradeLevels[Upgrade.FIRERATE] * 0.10;
        if (type.shipId == ShipType.SHIP_BALANCED && eTimer > 0) {
            multiplier *= 1.55;
        }
        if (type.shipId == ShipType.SHIP_BALANCED && qTimer > 0) {
            multiplier *= 1.25;
        }
        if (type.shipId == ShipType.SHIP_STEALTH && eTimer > 0) {
            multiplier *= 1.45;
        }
        if (fastBulletTime > 0) {
            multiplier *= 1.20;
        }
        return multiplier;
    }

    public double getBulletSpeed() {
        double speed = type.bulletSpeed;
        if (fastBulletTime > 0) {
            speed *= 2.0;
        }
        return speed;
    }

    public int getExtraBullets() {
        int extra = upgradeLevels[Upgrade.EXTRA_BULLET];
        if (multiShotTime > 0) {
            extra += 2;
        }
        if (type.shipId == ShipType.SHIP_BALANCED && eTimer > 0) {
            extra += 2;
        }
        return extra;
    }

    public double getSpeed() {
        double speed = type.speed * (1.0 + upgradeLevels[Upgrade.MOVE_SPEED] * 0.10);
        if (speedBootTime > 0) {
            speed *= 2.0;
        }
        if (type.shipId == ShipType.SHIP_STEALTH && eTimer > 0) {
            speed *= 1.75;
        }
        if (type.shipId == ShipType.SHIP_BALANCED && qTimer > 0) {
            speed *= 1.35;
        }
        return Math.min(15.5, speed);
    }

    public double getMagnetBonusMult() {
        int level = upgradeLevels[Upgrade.MAGNET];
        if (level == 1) {
            return 1.30;
        } else if (level == 2) {
            return 1.50;
        } else if (level >= 3) {
            return 1.80;
        }
        return 1.0;
    }

    public boolean isFullMagnetActive() {
        return magnetTime > 0 || (type.shipId == ShipType.SHIP_SIEGE && qTimer > 0);
    }

    public double getMagnetRadius() {
        if (isFullMagnetActive()) {
            return 900;
        }
        return 62 * getMagnetBonusMult();
    }

    public double getMagnetPullSpeed() {
        double base = isFullMagnetActive() ? 4.4 : 3.2;
        return base * getMagnetBonusMult();
    }

    public double getXpMult() {
        return type.shipId == ShipType.SHIP_BALANCED ? 1.30 : 1.0;
    }

    public int getRegenIntervalFrames() {
        int level = upgradeLevels[Upgrade.REGEN];
        if (level <= 0) {
            return 0;
        }
        if (level == 1) {
            return 180; // 3.0s
        }
        if (level == 2) {
            return 132; // 2.2s
        }
        return 90;      // 1.5s
    }

    public boolean stealthOn() {
        return isAlive() && type.shipId == ShipType.SHIP_STEALTH && qTimer > 0;
    }

    public boolean canBeHit() {
        return isAlive() && invincible == 0 && !stealthOn() && dashTime == 0 && !KeyCombo.guard;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) positionX + 7, (int) positionY + 6, WIDTH - 14, HEIGHT - 10);
    }

    public Rectangle hitBox() {
        return getBounds();
    }

    double spinAngle() {
        if (dashTime <= 0) {
            return 0;
        }
        double progress = dashDX < 0 ? -1 : 1;
        return (1.0 - (double) dashTime / DASH_TIME) * Math.PI * 2 * progress;
    }

    public void pushTrail() {
        if (displayHp > health) {
            displayHp = Math.max(health, displayHp - 0.9);
        } else {
            displayHp = health;
        }
        for (int i = 0; i < 8; i++) {
            if (trailLife[i] > 0) {
                trailLife[i]--;
            }
        }
        if (dashTime > 0 || speedBootTime > 0 || (type.shipId == ShipType.SHIP_STEALTH && eTimer > 0)) {
            for (int i = 7; i > 0; i--) {
                trailX[i] = trailX[i - 1];
                trailY[i] = trailY[i - 1];
                trailAlpha[i] = trailAlpha[i - 1];
                trailLife[i] = trailLife[i - 1];
            }
            trailX[0] = positionX;
            trailY[0] = positionY;
            trailAlpha[0] = spinAngle();
            trailLife[0] = dashTime > 0 ? 10 : 5;
        }
    }

    void drawTrail(Graphics2D graphics) {
        for (int i = 7; i >= 0; i--) {
            if (trailLife[i] > 0) {
                int alpha = trailLife[i] * 14;
                graphics.setColor(new Color(180, 245, 255, Math.min(180, alpha)));
                int bubbleX = (int) trailX[i] + WIDTH / 2 - trailLife[i];
                int bubbleY = (int) trailY[i] + HEIGHT / 2 - trailLife[i] / 2;
                graphics.drawOval(bubbleX, bubbleY, trailLife[i] * 2, trailLife[i] * 2);
            }
        }
    }

    // Bu nesneyi ekrana cizer.
    public void draw(Graphics2D graphics, int frame, boolean showCoopTag, boolean darkAbyss) {
        if (downed) {
            drawDownedPod(graphics, frame);
            return;
        }

        if (darkAbyss) {
            int centerX = (int) (positionX + WIDTH / 2.0);
            int topY = (int) positionY;
            Polygon beam = new Polygon(
                    new int[]{centerX - 8, centerX + 8, centerX + 62, centerX - 62},
                    new int[]{topY + 4, topY + 4, topY - 175, topY - 175}, 4);
            graphics.setColor(new Color(170, 245, 255, 26));
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.fillPolygon(beam);
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        }

        drawTrail(graphics);
        AffineTransform startTransform = graphics.getTransform();
        if (dashTime > 0) {
            graphics.rotate(spinAngle(), positionX + WIDTH / 2.0, positionY + HEIGHT / 2.0);
        }
        int boost = moveY < 0 ? 6 : (moveY > 0 ? -3 : 0);

        BufferedImage sprite = type.getSprite();
        if (stealthOn()) {
            Composite previousComposite = graphics.getComposite();
            graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.28f));
            drawShip(graphics, type, sprite, (int) positionX, (int) positionY, 1, frame, boost + 3);
            graphics.setComposite(previousComposite);
            graphics.setColor(new Color(120, 235, 255, 90));
            graphics.drawOval((int) positionX - 3, (int) positionY - 3, WIDTH + 6, HEIGHT + 6);
        } else {
            drawShip(graphics, type, sprite, (int) positionX, (int) positionY, 1, frame, boost);
        }

        // Visual aura for active E damage/barrage buffs
        if ((type.shipId == ShipType.SHIP_BALANCED || type.shipId == ShipType.SHIP_SIEGE) && eTimer > 0) {
            graphics.setColor(new Color(255, 200, 55, 70 + (frame % 10) * 8));
            graphics.drawOval((int) positionX - 5, (int) positionY - 5, WIDTH + 10, HEIGHT + 10);
        }

        // 50% Damage Reduction Shield visual (Blue/Green dome)
        if (hasHalfDamageShield()) {
            int alpha = 60 + (frame % 20) * 3;
            Color color = PowerUp.COLORS[PowerUp.HALF_SHIELD];
            graphics.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha / 2));
            graphics.fillOval((int) positionX - 9, (int) positionY - 10, WIDTH + 18, HEIGHT + 20);
            Stroke old = graphics.getStroke();
            graphics.setStroke(new BasicStroke(2));
            graphics.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.min(255, alpha + 70)));
            graphics.drawOval((int) positionX - 9, (int) positionY - 10, WIDTH + 18, HEIGHT + 20);
            graphics.setStroke(old);
        }

        graphics.setTransform(startTransform);

        // 3-Hit Zero-Damage Shield orbiting charges visual
        if (hitShieldCharges > 0) {
            double centerX = positionX + WIDTH / 2.0;
            double centerY = positionY + HEIGHT / 2.0;
            Color color = PowerUp.COLORS[PowerUp.HIT_SHIELD];
            Stroke old = graphics.getStroke();
            graphics.setStroke(new BasicStroke(2));
            graphics.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 150));
            graphics.drawOval((int) centerX - 30, (int) centerY - 28, 60, 56);
            graphics.setStroke(old);
            for (int i = 0; i < hitShieldCharges; i++) {
                double angle = frame * 0.07 + i * (Math.PI * 2.0 / hitShieldCharges);
                int offsetX = (int) (centerX + Math.cos(angle) * 30);
                int offsetY = (int) (centerY + Math.sin(angle) * 28);
                graphics.setColor(Color.WHITE);
                graphics.fillOval(offsetX - 4, offsetY - 4, 8, 8);
                graphics.setColor(color);
                graphics.drawOval(offsetX - 5, offsetY - 5, 10, 10);
            }
        }

        // Magnet pulse ring visual
        if (isFullMagnetActive()) {
            int magnetRadius = 24 + (frame * 2) % 24;
            graphics.setColor(new Color(215, 115, 255, 140 - magnetRadius * 3));
            graphics.drawOval((int) (positionX + WIDTH / 2.0 - magnetRadius), (int) (positionY + HEIGHT / 2.0 - magnetRadius), magnetRadius * 2, magnetRadius * 2);
        }

        if (showCoopTag) {
            graphics.setFont(tagFont);
            Color trailColor = index == 0 ? new Color(90, 235, 255) : new Color(255, 200, 75);
            graphics.setColor(trailColor);
            graphics.drawString("P" + (index + 1), (int) positionX + WIDTH / 2 - 6, (int) positionY + HEIGHT + 16);
        }
    }

    void drawDownedPod(Graphics2D graphics, int frame) {
        int centerX = (int) (positionX + WIDTH / 2.0);
        int centerY = (int) (positionY + HEIGHT / 2.0 + Math.sin(frame / 10.0) * 3);
        Composite previousComposite = graphics.getComposite();
        graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
        graphics.drawImage(type.getSprite(), (int) positionX, centerY - HEIGHT / 2, null);
        graphics.setComposite(previousComposite);

        Color color = index == 0 ? new Color(90, 235, 255) : new Color(255, 200, 75);
        graphics.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 45));
        graphics.fillOval(centerX - 28, centerY - 28, 56, 56);
        graphics.setStroke(new BasicStroke(2));
        graphics.setColor(color);
        graphics.drawOval(centerX - 28, centerY - 28, 56, 56);
        if (reviveProgress > 0) {
            graphics.setStroke(new BasicStroke(4));
            graphics.setColor(new Color(120, 255, 140));
            int arcAngle = (int) (360.0 * reviveProgress / REVIVE_NEEDED);
            graphics.drawArc(centerX - 32, centerY - 32, 64, 64, 90, -arcAngle);
        }
        graphics.setStroke(new BasicStroke(1));
        graphics.setFont(tagFont);
        graphics.setColor(Color.WHITE);
        graphics.drawString("P" + (index + 1) + " SOS", centerX - 19, centerY - 33);
    }

    public static void drawShip(Graphics2D graphics, ShipType ship, BufferedImage image, int drawX, int drawY, int scale, int frame, int boost) {
        int flameLength = Math.max(2, (6 + (frame % 4) * 2 + boost) * scale);
        int flameY = drawY + ship.engineY * scale;
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int i = 0; i < ship.engines.length; i++) {
            int exhaustX = drawX + ship.engines[i] * scale;
            int blade = ((frame % 4 < 2) ? 5 : 2) * scale;
            graphics.setColor(new Color(180, 205, 225));
            graphics.fillRect(exhaustX - blade, flameY, blade * 2, 2 * scale);
            for (int flame = 0; flame < 3; flame++) {
                int bubbleY = flameY + ((frame * 2 + flame * 5 + i * 3) % Math.max(4, flameLength + 6 * scale));
                int bubbleX = exhaustX + ((flame % 2 == 0) ? -2 * scale : scale);
                int bubbleSize = (2 + (2 - flame)) * scale;
                graphics.setColor(new Color(170, 245, 255, 165 - flame * 40));
                graphics.drawOval(bubbleX - bubbleSize / 2, bubbleY, bubbleSize, bubbleSize);
            }
        }
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        graphics.drawImage(image, drawX, drawY, null);
    }
}
