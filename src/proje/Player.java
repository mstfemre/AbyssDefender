package proje;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Stroke;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

public class Player {

    public static final int WIDTH = 45;
    public static final int HEIGHT = 36;
    public static final int DASH_TIME = 16;
    public static final int REVIVE_NEEDED = 140;

    int index;
    double x, y;
    int moveY;
    ShipType type;

    int hp, maxHp;
    double displayHp;
    int score = 0;

    boolean left, right, up, down, fire;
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
    int multiShotTime = 0;
    int speedBootTime = 0;
    int halfShieldTime = 0;
    int hitShieldCharges = 0;
    int fastBulletTime = 0;
    int magnetTime = 0;

    boolean downed = false;
    int reviveProgress = 0;

    int[] upg = new int[Upgrade.COUNT];
    int regenTick = 0;

    double[] trailX = new double[8];
    double[] trailY = new double[8];
    double[] trailAngle = new double[8];
    int[] trailLife = new int[8];

    static Font tagFont = new Font(Font.MONOSPACED, Font.BOLD, 11);

    public Player(int index, ShipType type, double x, double y) {
        this.index = index;
        this.type = type;
        this.x = x;
        this.y = y;
        this.maxHp = type.maxHp;
        this.hp = maxHp;
        this.displayHp = maxHp;
    }

    public void resetForChapter(double startX, double startY) {
        this.x = startX;
        this.y = startY;
        left = right = up = down = fire = false;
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
            hp = Math.max(1, maxHp * 45 / 100);
        } else {
            heal(maxHp * 30 / 100);
        }
        displayHp = hp;
    }

    public boolean isAlive() {
        return !downed && hp > 0;
    }

    public void heal(int amount) {
        if (downed || amount <= 0) {
            return;
        }
        hp = Math.min(maxHp, hp + amount);
    }

    public void applyUpgrade(int upgradeId) {
        if (upg[upgradeId] < Upgrade.ALL[upgradeId].maxLevel) {
            upg[upgradeId]++;
        }
        if (upgradeId == Upgrade.MAX_HP) {
            maxHp += 10;
            if (downed) {
                downed = false;
                hp = 25;
            } else {
                heal(10);
            }
        }
    }

    public int getSkillMaxCooldown() {
        double cooldown = ShipType.BASE_SKILL_COOLDOWN;
        if (type.id == ShipType.SHIP_STEALTH) {
            cooldown *= 0.50;
        }
        cooldown *= (1.0 - upg[Upgrade.COOLDOWN] * 0.10);
        return Math.max(150, (int) Math.round(cooldown));
    }

    public int getArmorPct() {
        int armorPct = type.passiveArmorPct + upg[Upgrade.ARMOR] * 10;
        return Math.min(60, armorPct);
    }

    public boolean hasHalfDamageShield() {
        return halfShieldTime > 0 || (type.id == ShipType.SHIP_TANK && eTimer > 0);
    }

    public int computeIncomingDamage(int rawDamage, boolean isExplosionOrBlast) {
        double finalDamage = rawDamage;
        int armorPct = getArmorPct();
        if (armorPct > 0) {
            finalDamage *= (100 - armorPct) / 100.0;
        }
        if (hasHalfDamageShield()) {
            finalDamage *= 0.50;
        }
        if (isExplosionOrBlast && type.id == ShipType.SHIP_TANK) {
            finalDamage *= 0.50;
        }
        return Math.max(1, (int) Math.round(finalDamage));
    }

    public double getDamageMult() {
        double multiplier = 1.0 + upg[Upgrade.DAMAGE] * 0.10;
        if (type.id == ShipType.SHIP_SIEGE && eTimer > 0) {
            multiplier *= 1.65;
        }
        return multiplier;
    }

    public double getFireRateMult() {
        double multiplier = 1.0 + upg[Upgrade.FIRERATE] * 0.10;
        if (type.id == ShipType.SHIP_BALANCED && eTimer > 0) {
            multiplier *= 1.55;
        }
        if (type.id == ShipType.SHIP_BALANCED && qTimer > 0) {
            multiplier *= 1.25;
        }
        if (type.id == ShipType.SHIP_STEALTH && eTimer > 0) {
            multiplier *= 1.45;
        }
        if (fastBulletTime > 0) {
            multiplier *= 1.20;
        }
        return multiplier;
    }

    public double getBulletSpeed() {
        double bulletSpeed = type.bulletSpeed;
        if (fastBulletTime > 0) {
            bulletSpeed *= 2.0;
        }
        return bulletSpeed;
    }

    public int getExtraBullets() {
        int extra = upg[Upgrade.EXTRA_BULLET];
        if (multiShotTime > 0) {
            extra += 2;
        }
        if (type.id == ShipType.SHIP_BALANCED && eTimer > 0) {
            extra += 2;
        }
        return extra;
    }

    public double getSpeed() {
        double moveSpeed = type.speed * (1.0 + upg[Upgrade.MOVE_SPEED] * 0.10);
        if (speedBootTime > 0) {
            moveSpeed *= 2.0;
        }
        if (type.id == ShipType.SHIP_STEALTH && eTimer > 0) {
            moveSpeed *= 1.75;
        }
        if (type.id == ShipType.SHIP_BALANCED && qTimer > 0) {
            moveSpeed *= 1.35;
        }
        return Math.min(15.5, moveSpeed);
    }

    public double getMagnetBonusMult() {
        int level = upg[Upgrade.MAGNET];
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
        return magnetTime > 0 || (type.id == ShipType.SHIP_SIEGE && qTimer > 0);
    }

    public double getMagnetRadius() {
        if (isFullMagnetActive()) {
            return 900;
        }
        return 62 * getMagnetBonusMult();
    }

    public double getMagnetPullSpeed() {
        double baseSpeed = isFullMagnetActive() ? 4.4 : 3.2;
        return baseSpeed * getMagnetBonusMult();
    }

    public double getXpMult() {
        return type.id == ShipType.SHIP_BALANCED ? 1.30 : 1.0;
    }

    public int getRegenIntervalFrames() {
        int level = upg[Upgrade.REGEN];
        if (level <= 0) {
            return 0;
        }
        if (level == 1) {
            return 180;
        }
        if (level == 2) {
            return 132;
        }
        return 90;
    }

    public boolean stealthOn() {
        return isAlive() && type.id == ShipType.SHIP_STEALTH && qTimer > 0;
    }

    public boolean canBeHit() {
        return isAlive() && invincible == 0 && !stealthOn() && dashTime == 0 && !KeyCombo.guard;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x + 7, (int) y + 6, WIDTH - 14, HEIGHT - 10);
    }

    public Rectangle hitBox() {
        return getBounds();
    }

    double spinAngle() {
        if (dashTime <= 0) {
            return 0;
        }
        double direction = dashDX < 0 ? -1 : 1;
        return (1.0 - (double) dashTime / DASH_TIME) * Math.PI * 2 * direction;
    }

    public void pushTrail() {
        if (displayHp > hp) {
            displayHp = Math.max(hp, displayHp - 0.9);
        } else {
            displayHp = hp;
        }
        for (int i = 0; i < 8; i++) {
            if (trailLife[i] > 0) {
                trailLife[i]--;
            }
        }
        if (dashTime > 0 || speedBootTime > 0 || (type.id == ShipType.SHIP_STEALTH && eTimer > 0)) {
            for (int i = 7; i > 0; i--) {
                trailX[i] = trailX[i - 1];
                trailY[i] = trailY[i - 1];
                trailAngle[i] = trailAngle[i - 1];
                trailLife[i] = trailLife[i - 1];
            }
            trailX[0] = x;
            trailY[0] = y;
            trailAngle[0] = spinAngle();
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

    public void draw(Graphics2D graphics, int frame, boolean showCoopTag, boolean darkAbyss) {
        if (downed) {
            drawDownedPod(graphics, frame);
            return;
        }

        if (darkAbyss) {
            int centerX = (int) (x + WIDTH / 2.0);
            int topY = (int) y;
            Polygon lightBeam = new Polygon(
                    new int[]{centerX - 8, centerX + 8, centerX + 62, centerX - 62},
                    new int[]{topY + 4, topY + 4, topY - 175, topY - 175}, 4);
            graphics.setColor(new Color(170, 245, 255, 26));
            graphics.fillPolygon(lightBeam);
        }

        drawTrail(graphics);
        AffineTransform startTransform = graphics.getTransform();
        if (dashTime > 0) {
            graphics.rotate(spinAngle(), x + WIDTH / 2.0, y + HEIGHT / 2.0);
        }
        int engineBoost = moveY < 0 ? 6 : (moveY > 0 ? -3 : 0);

        BufferedImage shipSprite = type.getSprite();
        if (stealthOn()) {
            Composite oldComposite = graphics.getComposite();
            graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.28f));
            drawShip(graphics, type, shipSprite, (int) x, (int) y, 1, frame, engineBoost + 3);
            graphics.setComposite(oldComposite);
            graphics.setColor(new Color(120, 235, 255, 90));
            graphics.drawOval((int) x - 3, (int) y - 3, WIDTH + 6, HEIGHT + 6);
        } else {
            drawShip(graphics, type, shipSprite, (int) x, (int) y, 1, frame, engineBoost);
        }

        if ((type.id == ShipType.SHIP_BALANCED || type.id == ShipType.SHIP_SIEGE) && eTimer > 0) {
            graphics.setColor(new Color(255, 200, 55, 70 + (frame % 10) * 8));
            graphics.drawOval((int) x - 5, (int) y - 5, WIDTH + 10, HEIGHT + 10);
        }

        if (hasHalfDamageShield()) {
            int alpha = 60 + (frame % 20) * 3;
            Color shieldColor = PowerUp.COLORS[PowerUp.HALF_SHIELD];
            graphics.setColor(new Color(shieldColor.getRed(), shieldColor.getGreen(), shieldColor.getBlue(), alpha / 2));
            graphics.fillOval((int) x - 9, (int) y - 10, WIDTH + 18, HEIGHT + 20);
            Stroke oldStroke = graphics.getStroke();
            graphics.setStroke(new BasicStroke(2));
            graphics.setColor(new Color(shieldColor.getRed(), shieldColor.getGreen(), shieldColor.getBlue(), Math.min(255, alpha + 70)));
            graphics.drawOval((int) x - 9, (int) y - 10, WIDTH + 18, HEIGHT + 20);
            graphics.setStroke(oldStroke);
        }

        graphics.setTransform(startTransform);

        if (hitShieldCharges > 0) {
            double centerX = x + WIDTH / 2.0;
            double centerY = y + HEIGHT / 2.0;
            Color shieldColor = PowerUp.COLORS[PowerUp.HIT_SHIELD];
            Stroke oldStroke = graphics.getStroke();
            graphics.setStroke(new BasicStroke(2));
            graphics.setColor(new Color(shieldColor.getRed(), shieldColor.getGreen(), shieldColor.getBlue(), 150));
            graphics.drawOval((int) centerX - 30, (int) centerY - 28, 60, 56);
            graphics.setStroke(oldStroke);
            for (int i = 0; i < hitShieldCharges; i++) {
                double orbitAngle = frame * 0.07 + i * (Math.PI * 2.0 / hitShieldCharges);
                int orbX = (int) (centerX + Math.cos(orbitAngle) * 30);
                int orbY = (int) (centerY + Math.sin(orbitAngle) * 28);
                graphics.setColor(Color.WHITE);
                graphics.fillOval(orbX - 4, orbY - 4, 8, 8);
                graphics.setColor(shieldColor);
                graphics.drawOval(orbX - 5, orbY - 5, 10, 10);
            }
        }

        if (isFullMagnetActive()) {
            int ringRadius = 24 + (frame * 2) % 24;
            graphics.setColor(new Color(215, 115, 255, 140 - ringRadius * 3));
            graphics.drawOval((int) (x + WIDTH / 2.0 - ringRadius), (int) (y + HEIGHT / 2.0 - ringRadius), ringRadius * 2, ringRadius * 2);
        }

        if (showCoopTag) {
            graphics.setFont(tagFont);
            Color tagColor = index == 0 ? new Color(90, 235, 255) : new Color(255, 200, 75);
            graphics.setColor(tagColor);
            graphics.drawString("P" + (index + 1), (int) x + WIDTH / 2 - 6, (int) y + HEIGHT + 16);
        }
    }

    void drawDownedPod(Graphics2D graphics, int frame) {
        int centerX = (int) (x + WIDTH / 2.0);
        int centerY = (int) (y + HEIGHT / 2.0 + Math.sin(frame / 10.0) * 3);
        Composite oldComposite = graphics.getComposite();
        graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
        graphics.drawImage(type.getSprite(), (int) x, centerY - HEIGHT / 2, null);
        graphics.setComposite(oldComposite);

        Color podColor = index == 0 ? new Color(90, 235, 255) : new Color(255, 200, 75);
        graphics.setColor(new Color(podColor.getRed(), podColor.getGreen(), podColor.getBlue(), 45));
        graphics.fillOval(centerX - 28, centerY - 28, 56, 56);
        graphics.setStroke(new BasicStroke(2));
        graphics.setColor(podColor);
        graphics.drawOval(centerX - 28, centerY - 28, 56, 56);
        if (reviveProgress > 0) {
            graphics.setStroke(new BasicStroke(4));
            graphics.setColor(new Color(120, 255, 140));
            int progressArc = (int) (360.0 * reviveProgress / REVIVE_NEEDED);
            graphics.drawArc(centerX - 32, centerY - 32, 64, 64, 90, -progressArc);
        }
        graphics.setStroke(new BasicStroke(1));
        graphics.setFont(tagFont);
        graphics.setColor(Color.WHITE);
        graphics.drawString("P" + (index + 1) + " SOS", centerX - 19, centerY - 33);
    }

    public static void drawShip(Graphics2D graphics, ShipType shipType, BufferedImage spriteImg, int drawX, int drawY, int scale, int frame, int boost) {
        int flameLength = Math.max(2, (6 + (frame % 4) * 2 + boost) * scale);
        int exhaustY = drawY + shipType.engineY * scale;
        for (int i = 0; i < shipType.engines.length; i++) {
            int engineX = drawX + shipType.engines[i] * scale;
            int bladeWidth = ((frame % 4 < 2) ? 5 : 2) * scale;
            graphics.setColor(new Color(180, 205, 225));
            graphics.fillRect(engineX - bladeWidth, exhaustY, bladeWidth * 2, 2 * scale);
            for (int bubbleIdx = 0; bubbleIdx < 3; bubbleIdx++) {
                int bubbleY = exhaustY + ((frame * 2 + bubbleIdx * 5 + i * 3) % Math.max(4, flameLength + 6 * scale));
                int bubbleX = engineX + ((bubbleIdx % 2 == 0) ? -2 * scale : scale);
                int bubbleSize = (2 + (2 - bubbleIdx)) * scale;
                graphics.setColor(new Color(170, 245, 255, 165 - bubbleIdx * 40));
                graphics.drawOval(bubbleX - bubbleSize / 2, bubbleY, bubbleSize, bubbleSize);
            }
        }
        graphics.drawImage(spriteImg, drawX, drawY, null);
    }
}
