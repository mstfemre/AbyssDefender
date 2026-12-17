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
    int multiShotTime = 0;   // +2 bullets
    int speedBootTime = 0;   // 2x move speed
    int halfShieldTime = 0;  // 50% damage reduction
    int hitShieldCharges = 0;// 0-dmg hit blocks (up to 6)
    int fastBulletTime = 0;  // 2x bullet speed
    int magnetTime = 0;      // 10s full-screen pull

    boolean downed = false;
    int reviveProgress = 0;

    int[] upg = new int[Upgrade.COUNT];
    int regenTick = 0;

    double[] tx = new double[8];
    double[] ty = new double[8];
    double[] ta = new double[8];
    int[] tl = new int[8];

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

    public void applyUpgrade(int id) {
        if (upg[id] < Upgrade.ALL[id].maxLevel) {
            upg[id]++;
        }
        if (id == Upgrade.MAX_HP) {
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
        double cd = ShipType.BASE_SKILL_COOLDOWN; // 15 sec = 900 frames
        if (type.id == ShipType.SHIP_STEALTH) {
            cd *= 0.50; // Passive: -50% E & Q cooldown (7.5 sec)
        }
        cd *= (1.0 - upg[Upgrade.COOLDOWN] * 0.10); // -10% / -20% / -30%
        return Math.max(150, (int) Math.round(cd));
    }

    public int getArmorPct() {
        int pct = type.passiveArmorPct + upg[Upgrade.ARMOR] * 10;
        return Math.min(60, pct);
    }

    public boolean hasHalfDamageShield() {
        return halfShieldTime > 0 || (type.id == ShipType.SHIP_TANK && eTimer > 0);
    }

    public int computeIncomingDamage(int rawDmg, boolean isExplosionOrBlast) {
        double d = rawDmg;
        int arm = getArmorPct();
        if (arm > 0) {
            d *= (100 - arm) / 100.0;
        }
        if (hasHalfDamageShield()) {
            d *= 0.50;
        }
        if (isExplosionOrBlast && type.id == ShipType.SHIP_TANK) {
            d *= 0.50; // Tank passive: -50% explosion/blast damage
        }
        return Math.max(1, (int) Math.round(d));
    }

    public double getDamageMult() {
        double m = 1.0 + upg[Upgrade.DAMAGE] * 0.10;
        if (type.id == ShipType.SHIP_SIEGE && eTimer > 0) {
            m *= 1.65;
        }
        return m;
    }

    public double getFireRateMult() {
        double m = 1.0 + upg[Upgrade.FIRERATE] * 0.10;
        if (type.id == ShipType.SHIP_BALANCED && eTimer > 0) {
            m *= 1.55;
        }
        if (type.id == ShipType.SHIP_BALANCED && qTimer > 0) {
            m *= 1.25;
        }
        if (type.id == ShipType.SHIP_STEALTH && eTimer > 0) {
            m *= 1.45;
        }
        if (fastBulletTime > 0) {
            m *= 1.20;
        }
        return m;
    }

    public double getBulletSpeed() {
        double bs = type.bulletSpeed;
        if (fastBulletTime > 0) {
            bs *= 2.0;
        }
        return bs;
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
        double sp = type.speed * (1.0 + upg[Upgrade.MOVE_SPEED] * 0.10);
        if (speedBootTime > 0) {
            sp *= 2.0;
        }
        if (type.id == ShipType.SHIP_STEALTH && eTimer > 0) {
            sp *= 1.75;
        }
        if (type.id == ShipType.SHIP_BALANCED && qTimer > 0) {
            sp *= 1.35;
        }
        return Math.min(15.5, sp);
    }

    public double getMagnetBonusMult() {
        int lv = upg[Upgrade.MAGNET];
        if (lv == 1) {
            return 1.30;
        } else if (lv == 2) {
            return 1.50;
        } else if (lv >= 3) {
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
        double base = isFullMagnetActive() ? 4.4 : 3.2;
        return base * getMagnetBonusMult();
    }

    public double getXpMult() {
        return type.id == ShipType.SHIP_BALANCED ? 1.30 : 1.0;
    }

    public int getRegenIntervalFrames() {
        int lv = upg[Upgrade.REGEN];
        if (lv <= 0) {
            return 0;
        }
        if (lv == 1) {
            return 180; // 3.0s
        }
        if (lv == 2) {
            return 132; // 2.2s
        }
        return 90;      // 1.5s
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
        double s = dashDX < 0 ? -1 : 1;
        return (1.0 - (double) dashTime / DASH_TIME) * Math.PI * 2 * s;
    }

    public void pushTrail() {
        if (displayHp > hp) {
            displayHp = Math.max(hp, displayHp - 0.9);
        } else {
            displayHp = hp;
        }
        for (int i = 0; i < 8; i++) {
            if (tl[i] > 0) {
                tl[i]--;
            }
        }
        if (dashTime > 0 || speedBootTime > 0 || (type.id == ShipType.SHIP_STEALTH && eTimer > 0)) {
            for (int i = 7; i > 0; i--) {
                tx[i] = tx[i - 1];
                ty[i] = ty[i - 1];
                ta[i] = ta[i - 1];
                tl[i] = tl[i - 1];
            }
            tx[0] = x;
            ty[0] = y;
            ta[0] = spinAngle();
            tl[0] = dashTime > 0 ? 10 : 5;
        }
    }

    void drawTrail(Graphics2D g) {
        Composite old = g.getComposite();
        AffineTransform ot = g.getTransform();
        BufferedImage spr = type.getSprite();
        for (int i = 7; i >= 0; i--) {
            if (tl[i] > 0) {
                if (Theme.isOcean()) {
                    int a = tl[i] * 14;
                    g.setColor(new Color(180, 245, 255, Math.min(180, a)));
                    int bx = (int) tx[i] + WIDTH / 2 - tl[i];
                    int by = (int) ty[i] + HEIGHT / 2 - tl[i] / 2;
                    g.drawOval(bx, by, tl[i] * 2, tl[i] * 2);
                } else {
                    g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, tl[i] / 10f * 0.32f));
                    g.rotate(ta[i], tx[i] + WIDTH / 2.0, ty[i] + HEIGHT / 2.0);
                    g.drawImage(spr, (int) tx[i], (int) ty[i], null);
                    g.setTransform(ot);
                }
            }
        }
        g.setComposite(old);
    }

    public void draw(Graphics2D g, int frame, boolean showCoopTag, boolean darkAbyss) {
        if (downed) {
            drawDownedPod(g, frame);
            return;
        }

        if (darkAbyss && Theme.isOcean()) {
            int cx = (int) (x + WIDTH / 2.0);
            int topY = (int) y;
            Polygon beam = new Polygon(
                    new int[]{cx - 8, cx + 8, cx + 62, cx - 62},
                    new int[]{topY + 4, topY + 4, topY - 175, topY - 175}, 4);
            g.setColor(new Color(170, 245, 255, 26));
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.fillPolygon(beam);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        }

        drawTrail(g);
        AffineTransform startTransform = g.getTransform();
        if (dashTime > 0) {
            g.rotate(spinAngle(), x + WIDTH / 2.0, y + HEIGHT / 2.0);
        }
        int boost = moveY < 0 ? 6 : (moveY > 0 ? -3 : 0);

        BufferedImage spr = type.getSprite();
        if (stealthOn()) {
            Composite old = g.getComposite();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.28f));
            drawShip(g, type, spr, (int) x, (int) y, 1, frame, boost + 3);
            g.setComposite(old);
            g.setColor(new Color(120, 235, 255, 90));
            g.drawOval((int) x - 3, (int) y - 3, WIDTH + 6, HEIGHT + 6);
        } else {
            drawShip(g, type, spr, (int) x, (int) y, 1, frame, boost);
        }

        // Visual aura for active E damage/barrage buffs
        if ((type.id == ShipType.SHIP_BALANCED || type.id == ShipType.SHIP_SIEGE) && eTimer > 0) {
            g.setColor(new Color(255, 200, 55, 70 + (frame % 10) * 8));
            g.drawOval((int) x - 5, (int) y - 5, WIDTH + 10, HEIGHT + 10);
        }

        // 50% Damage Reduction Shield visual (Blue/Green dome)
        if (hasHalfDamageShield()) {
            int a = 60 + (frame % 20) * 3;
            Color c = PowerUp.COLORS[PowerUp.HALF_SHIELD];
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), a / 2));
            g.fillOval((int) x - 9, (int) y - 10, WIDTH + 18, HEIGHT + 20);
            Stroke old = g.getStroke();
            g.setStroke(new BasicStroke(2));
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.min(255, a + 70)));
            g.drawOval((int) x - 9, (int) y - 10, WIDTH + 18, HEIGHT + 20);
            g.setStroke(old);
        }

        g.setTransform(startTransform);

        // 3-Hit Zero-Damage Shield orbiting charges visual
        if (hitShieldCharges > 0) {
            double cx = x + WIDTH / 2.0;
            double cy = y + HEIGHT / 2.0;
            Color c = PowerUp.COLORS[PowerUp.HIT_SHIELD];
            Stroke old = g.getStroke();
            g.setStroke(new BasicStroke(2));
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 150));
            g.drawOval((int) cx - 30, (int) cy - 28, 60, 56);
            g.setStroke(old);
            for (int i = 0; i < hitShieldCharges; i++) {
                double ang = frame * 0.07 + i * (Math.PI * 2.0 / hitShieldCharges);
                int ox = (int) (cx + Math.cos(ang) * 30);
                int oy = (int) (cy + Math.sin(ang) * 28);
                g.setColor(Color.WHITE);
                g.fillOval(ox - 4, oy - 4, 8, 8);
                g.setColor(c);
                g.drawOval(ox - 5, oy - 5, 10, 10);
            }
        }

        // Magnet pulse ring visual
        if (isFullMagnetActive()) {
            int mr = 24 + (frame * 2) % 24;
            g.setColor(new Color(215, 115, 255, 140 - mr * 3));
            g.drawOval((int) (x + WIDTH / 2.0 - mr), (int) (y + HEIGHT / 2.0 - mr), mr * 2, mr * 2);
        }

        if (showCoopTag) {
            g.setFont(tagFont);
            Color tc = index == 0 ? new Color(90, 235, 255) : new Color(255, 200, 75);
            g.setColor(tc);
            g.drawString("P" + (index + 1), (int) x + WIDTH / 2 - 6, (int) y + HEIGHT + 16);
        }
    }

    void drawDownedPod(Graphics2D g, int frame) {
        int cx = (int) (x + WIDTH / 2.0);
        int cy = (int) (y + HEIGHT / 2.0 + Math.sin(frame / 10.0) * 3);
        Composite old = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
        g.drawImage(type.getSprite(), (int) x, cy - HEIGHT / 2, null);
        g.setComposite(old);

        Color c = index == 0 ? new Color(90, 235, 255) : new Color(255, 200, 75);
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 45));
        g.fillOval(cx - 28, cy - 28, 56, 56);
        g.setStroke(new BasicStroke(2));
        g.setColor(c);
        g.drawOval(cx - 28, cy - 28, 56, 56);
        if (reviveProgress > 0) {
            g.setStroke(new BasicStroke(4));
            g.setColor(new Color(120, 255, 140));
            int arc = (int) (360.0 * reviveProgress / REVIVE_NEEDED);
            g.drawArc(cx - 32, cy - 32, 64, 64, 90, -arc);
        }
        g.setStroke(new BasicStroke(1));
        g.setFont(tagFont);
        g.setColor(Color.WHITE);
        g.drawString("P" + (index + 1) + " SOS", cx - 19, cy - 33);
    }

    public static void drawShip(Graphics2D g, ShipType t, BufferedImage img, int x, int y, int k, int frame, int boost) {
        int len = Math.max(2, (6 + (frame % 4) * 2 + boost) * k);
        int fy = y + t.engineY * k;
        if (Theme.isOcean()) {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            for (int i = 0; i < t.engines.length; i++) {
                int ex = x + t.engines[i] * k;
                int blade = ((frame % 4 < 2) ? 5 : 2) * k;
                g.setColor(new Color(180, 205, 225));
                g.fillRect(ex - blade, fy, blade * 2, 2 * k);
                for (int b = 0; b < 3; b++) {
                    int by = fy + ((frame * 2 + b * 5 + i * 3) % Math.max(4, len + 6 * k));
                    int bx = ex + ((b % 2 == 0) ? -2 * k : k);
                    int bs = (2 + (2 - b)) * k;
                    g.setColor(new Color(170, 245, 255, 165 - b * 40));
                    g.drawOval(bx - bs / 2, by, bs, bs);
                }
            }
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        } else {
            for (int i = 0; i < t.engines.length; i++) {
                int ex = x + t.engines[i] * k;
                g.setColor(new Color(255, 110, 30));
                g.fillRect(ex - 3 * k, fy, 6 * k, len);
                g.setColor(new Color(255, 230, 120));
                g.fillRect(ex - k, fy, 2 * k, Math.max(1, len - 3 * k));
            }
        }
        g.drawImage(img, x, y, null);
    }
}
