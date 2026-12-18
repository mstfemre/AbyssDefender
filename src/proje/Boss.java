package proje;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class Boss {

    public static final int MOTHERSHIP = 0; // King Claw
    public static final int QUEEN = 1;      // Sea Serpent
    public static final int FORTRESS = 2;   // Iron Jaw
    public static final int EYE = 3;        // The Kraken
    public static final int VOLT = 4;

    static final int W = AbyssDefender.W;
    static final int H = AbyssDefender.H;

    int type;
    int difficulty;
    String name;
    double x, y, baseX;
    int w, h;
    int hp, maxHp;
    int t = 0;
    int phase = 1; // 1 -> 2 (<=66%) -> 3 (<=33%)
    int flash = 0;
    boolean entering = true;
    double angle = 0;
    double speedK;
    int extraBullets;
    double rateScale;
    float alpha = 1f;
    BufferedImage img;
    BufferedImage white;
    static final int SEGS = 12;
    static final int[] SEG_SIZE = {45, 35, 25};
    double[] trailX = new double[600];
    double[] trailY = new double[600];
    int trailHead = 0;
    int[] segX = new int[SEGS];
    int[] segY = new int[SEGS];
    int[] segS = new int[SEGS];

    public Boss(int type, int difficulty, int playerCount) {
        this.type = type;
        this.difficulty = difficulty;
        img = Sprites.getBoss(type);
        white = Sprites.getBossWhite(type);
        w = img.getWidth();
        h = img.getHeight();

        // Speed only increases in INSANE (difficulty == 3)
        speedK = difficulty == 3 ? 1.28 : 1.0;
        extraBullets = difficulty == 0 ? 0 : (difficulty == 1 ? 1 : (difficulty == 2 ? 3 : 4));
        rateScale = difficulty == 0 ? 1.22 : (difficulty == 1 ? 1.0 : (difficulty == 2 ? 0.82 : 0.68));

        double hpDiff = difficulty == 0 ? 0.80 : (difficulty == 1 ? 1.15 : (difficulty == 2 ? 1.55 : 2.10));
        int base;
        if (type == MOTHERSHIP) {
            name = "KING CLAW";
            base = 1900;
        } else if (type == QUEEN) {
            name = "SEA SERPENT";
            base = 4800;
        } else if (type == FORTRESS) {
            name = "IRON JAW";
            base = 2700;
        } else if (type == VOLT) {
            name = "VOLT RAY";
            base = 4200;
        } else {
            name = "THE KRAKEN";
            base = 3650;
            t = 30;
        }
        double coopScale = playerCount > 1 ? 1.55 : 1.0;
        maxHp = (int) (base * hpDiff * coopScale);
        hp = maxHp;
        x = W / 2 - w / 2;
        baseX = x;
        y = -h - 10;
        if (type == QUEEN) {
            for (int i = 0; i < trailX.length; i++) {
                trailX[i] = x + w / 2.0;
                trailY[i] = y + h * 0.35 - (trailX.length - 1 - i) * 2;
            }
            trailHead = trailX.length - 1;
            layoutBody();
        }
    }

    void recordTrail() {
        trailHead = (trailHead + 1) % trailX.length;
        trailX[trailHead] = x + w / 2.0;
        trailY[trailHead] = y + h * 0.35;
        layoutBody();
    }

    void layoutBody() {
        double need = 30;
        double acc = 0;
        int seg = 0;
        double px = trailX[trailHead];
        double py = trailY[trailHead];
        double dirX = 0;
        double dirY = -1;
        for (int k = 1; k < trailX.length && seg < SEGS; k++) {
            int j = (trailHead - k + trailX.length) % trailX.length;
            double dx = trailX[j] - px;
            double dy = trailY[j] - py;
            double d = Math.sqrt(dx * dx + dy * dy);
            px = trailX[j];
            py = trailY[j];
            if (d < 0.0001) {
                continue;
            }
            dirX = dx / d;
            dirY = dy / d;
            acc += d;
            if (acc >= need) {
                placeSegment(seg, px, py, dirX, dirY);
                seg++;
                acc = 0;
                need = seg < 5 ? 24 : (seg < 10 ? 18 : 13);
            }
        }
        for (; seg < SEGS; seg++) {
            placeSegment(seg, px, py, dirX, dirY);
        }
    }

    void placeSegment(int seg, double px, double py, double dirX, double dirY) {
        int kind = seg < 5 ? 0 : (seg < 10 ? 1 : 2);
        int size = SEG_SIZE[kind];
        double wave = Math.sin(t * 0.12 - seg * 0.75) * (3 + seg * 0.7);
        segS[seg] = kind;
        segX[seg] = (int) Math.round(px - dirY * wave) - size / 2;
        segY[seg] = (int) Math.round(py + dirX * wave) - size / 2;
    }

    public boolean hitTest(Rectangle r) {
        if (r.intersects(getBounds())) {
            return true;
        }
        if (type != QUEEN) {
            return false;
        }
        for (int i = 0; i < SEGS; i++) {
            int size = SEG_SIZE[segS[i]];
            int sx = segX[i] + 3;
            int sy = segY[i] + 3;
            int ss = size - 6;
            if (r.x < sx + ss && r.x + r.width > sx && r.y < sy + ss && r.y + r.height > sy) {
                return true;
            }
        }
        return false;
    }

    int scaledRate(int base) {
        return Math.max(5, (int) Math.round(base * rateScale));
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x + 10, (int) y + 8, w - 20, h - 16);
    }

    public boolean solid() {
        return !entering && alpha > 0.3f;
    }

    public boolean hit(int dmg) {
        if (!solid()) {
            return false;
        }
        hp -= dmg;
        flash = 4;
        if (hp < 0) {
            hp = 0;
        }
        return hp <= 0;
    }

    void fire(GamePanel g, double fx, double fy, double ang, double speed, int style) {
        g.enemyBullets.add(new Bullet(fx, fy, Math.cos(ang) * speed, Math.sin(ang) * speed, style));
        Sound.play(style == -4 ? "zap" : (type == QUEEN ? "hiss" : "bshoot"));
    }

    double aim(GamePanel g, double fx, double fy) {
        Player p = g.nearestTargetPlayer(fx, fy);
        if (p == null) {
            return Math.PI / 2;
        }
        double px = p.x + Player.WIDTH / 2.0;
        double py = p.y + Player.HEIGHT / 2.0;
        return Math.atan2(py - fy, px - fx);
    }

    public void update(GamePanel g) {
        if (flash > 0) {
            flash--;
        }
        if (entering) {
            y += 1.4 * speedK;
            if (y >= 114) {
                y = 114;
                entering = false;
            }
            if (type == QUEEN) {
                recordTrail();
            }
            return;
        }
        t++;
        if (phase == 1 && hp <= maxHp * 2 / 3) {
            phase = 2;
            g.bossPhaseChange(2);
        } else if (phase == 2 && hp <= maxHp / 3) {
            phase = 3;
            g.bossPhaseChange(3);
        }

        if (type == MOTHERSHIP) {
            updateMothership(g);
        } else if (type == QUEEN) {
            updateQueen(g);
        } else if (type == FORTRESS) {
            updateFortress(g);
        } else if (type == VOLT) {
            updateVolt(g);
        } else {
            updateEye(g);
        }
    }

    // Boss 1: KING CLAW / MOTHERSHIP
    // P1: Fan volleys + twin claw shots
    // P2: Summons crab/diver minions + denser crisscrossing fans
    // P3: Throws mines onto arena + telegraphed vertical Giant Claw-Laser!
    void updateMothership(GamePanel g) {
        double period = (phase == 1 ? 88 : (phase == 2 ? 68 : 54)) / speedK;
        x = baseX + Math.sin(t / period) * 205;
        if (phase >= 2) {
            y = 114 + Math.max(0, Math.sin(t / 28.0) * (phase == 3 ? 34 : 20));
        }
        double cx = x + w / 2.0;
        double by = y + h - 8;

        int fanRate = scaledRate(phase == 1 ? 78 : (phase == 2 ? 60 : 48));
        int n = (phase == 1 ? 5 : (phase == 2 ? 7 : 9)) + extraBullets;
        if (t % fanRate == 0) {
            for (int i = 0; i < n; i++) {
                double a = Math.PI / 2 - 0.85 + 1.7 * i / Math.max(1, n - 1);
                fire(g, cx, by, a, 3.1 * speedK, -2);
            }
        }

        int aimRate = scaledRate(phase >= 2 ? 90 : 115);
        if (t % aimRate == 45) {
            int burst = difficulty >= 2 ? 2 : 1;
            for (int b = 0; b < burst; b++) {
                double spread = (b - (burst - 1) / 2.0) * 0.14;
                fire(g, x + 18, by - 6, aim(g, x + 18, by - 6) + spread, 4.1 * speedK, -1);
                fire(g, x + w - 18, by - 6, aim(g, x + w - 18, by - 6) + spread, 4.1 * speedK, -1);
            }
        }

        if (phase >= 2 && t % 280 == 140) {
            g.spawnMinion(cx - 55, y + h / 2, 3);
            g.spawnMinion(cx + 25, y + h / 2, 3);
        }

        if (phase == 3 && t % 210 == 70) {
            g.bossThrowMine(cx - 30, by, -1.3, 2.3 * speedK, false);
            g.bossThrowMine(cx + 10, by, 1.3, 2.3 * speedK, false);
        }
        if ((phase == 3 || (difficulty == 3 && phase >= 2)) && t % (difficulty == 3 ? 200 : 300) == 120) {
            Player target = g.nearestTargetPlayer(cx, by);
            double lx = target != null ? (target.x + Player.WIDTH / 2.0) : cx;
            g.spawnBossLaser(true, lx, 62, 95, 45);
            if (difficulty == 3 && phase == 3) {
                double lx2 = lx < W / 2.0 ? Math.min(W - 60, lx + 160) : Math.max(60, lx - 160);
                g.spawnBossLaser(true, lx2, 56, 95, 45);
            }
        }
    }

    // Boss 4: SEA SERPENT
    // P1: Aimed venom spread + minion jellyfish/crabs
    // P2: Radial spore ring + Horizontal side-to-side telegraphed Giant Laser!
    // P3: Double spiral spores + Twin vertical telegraphed Giant Lasers + Puffer minions!
    void updateQueen(GamePanel g) {
        x = baseX + Math.sin(t * speedK / 70.0) * 190 + Math.sin(t * speedK / 23.0) * 22;
        y = 114 + Math.sin(t * speedK / 47.0) * 64;
        recordTrail();
        double cx = x + w / 2.0;
        double cy = y + h * 0.6;

        int rate = scaledRate(phase == 1 ? 54 : (phase == 2 ? 42 : 34));
        if (t % rate == 0) {
            double a = aim(g, cx, cy);
            int half = 1 + (difficulty >= 2 ? 1 : 0);
            for (int i = -half; i <= half; i++) {
                fire(g, cx, cy, a + i * 0.17, 3.6 * speedK, -2);
            }
        }

        if (t % 240 == 120) {
            int mType = phase == 3 ? 6 : 0;
            g.spawnMinion(cx - 64, cy, mType);
            g.spawnMinion(cx - 16, cy, 3);
            g.spawnMinion(cx + 32, cy, mType);
        }

        if (phase >= 2 && t % scaledRate(115) == 0) {
            int ringCount = 12 + phase * 2 + extraBullets * 2;
            for (int i = 0; i < ringCount; i++) {
                fire(g, cx, cy, i * Math.PI * 2 / ringCount + t * 0.08, 2.6 * speedK, -1);
            }
        }

        if ((phase == 2 || (difficulty == 3 && phase >= 2)) && t % (difficulty == 3 ? 185 : 280) == 110) {
            // Horizontal side laser across player zone
            Player target = g.nearestTargetPlayer(cx, cy);
            double ly = target != null ? (target.y + Player.HEIGHT / 2.0) : (H - 140);
            ly = Math.max(H / 2.0, Math.min(H - 65, ly));
            g.spawnBossLaser(false, ly, 54, 95, 42);
        }

        if (phase == 3 && t % (difficulty == 3 ? 180 : 270) == 135) {
            Player target = g.nearestTargetPlayer(cx, cy);
            double lx = target != null ? (target.x + Player.WIDTH / 2.0) : (W / 2.0);
            g.spawnBossLaser(true, Math.max(60, lx - 110), 58, 95, 45);
            g.spawnBossLaser(true, Math.min(W - 60, lx + 110), 58, 95, 45);
        }
    }

    // Boss 3: IRON JAW / WAR FORTRESS
    // P1: Heavy alternating jaws/turrets + curtain wall
    // P2: Throws magnetic & normal mines + dual rotating tooth spiral
    // P3: 3-column Giant Laser cage + Horizontal side laser + Armored Turtle/Puffer minions!
    void updateFortress(GamePanel g) {
        double sweep = phase == 3 ? 195 : 155;
        x = baseX + Math.sin(t * speedK / 92.0) * sweep;
        y = 114 + Math.sin(t * speedK / 24.0) * (phase >= 2 ? 22 : 10);
        double cx = x + w / 2.0;

        int rate = scaledRate(phase == 1 ? 46 : (phase == 2 ? 34 : 26));
        if (t % rate == 0) {
            double tx = ((t / rate) % 2 == 0) ? x + 16 : x + w - 16;
            double a = aim(g, tx, y + 14);
            fire(g, tx, y + 14, a, 4.3 * speedK, -1);
            if (difficulty >= 2) {
                fire(g, tx, y + 14, a + 0.14, 4.0 * speedK, -1);
                fire(g, tx, y + 14, a - 0.14, 4.0 * speedK, -1);
            }
        }

        if (t % scaledRate(155) == 75) {
            int cols = 6 + extraBullets;
            for (int i = 0; i < cols; i++) {
                fire(g, x + 8 + i * (w - 16) / (double) Math.max(1, cols - 1), y + h - 6, Math.PI / 2, 3.0 * speedK, -2);
            }
        }

        if (phase >= 2) {
            if (t % scaledRate(8) == 0) {
                angle += 0.31;
                fire(g, cx, y + h / 2.0, angle, 2.6 * speedK, -2);
                fire(g, cx, y + h / 2.0, angle + Math.PI, 2.6 * speedK, -2);
            }
            if (t % 200 == 100) {
                g.bossThrowMine(x + 15, y + h, -1.0, 2.4 * speedK, true);
                g.bossThrowMine(x + w - 35, y + h, 1.0, 2.4 * speedK, false);
            }
        }

        if (difficulty == 3 && phase == 2 && t % 230 == 115) {
            g.spawnBossLaser(true, 160, 54, 96, 46);
            g.spawnBossLaser(true, 480, 54, 96, 46);
        }
        if (phase == 3) {
            if (t % (difficulty == 3 ? 210 : 330) == 140) {
                // 3-lane vertical laser barrage with wide safe gaps
                int offset = ((t / (difficulty == 3 ? 210 : 330)) % 2 == 0) ? 0 : 75;
                g.spawnBossLaser(true, 100 + offset, 56, 96, 46);
                g.spawnBossLaser(true, 310 + (offset == 0 ? 0 : -50), 56, 96, 46);
                g.spawnBossLaser(true, 520 - offset, 56, 96, 46);
            }
            if (t % 380 == 220) {
                g.spawnMinion(cx - 60, y + h / 2, 4);
                g.spawnMinion(cx + 30, y + h / 2, 6);
            }
        }
    }

    // Boss 4: THE KRAKEN / VOID EYE
    // P1: Vanish/teleport + 2-3 arm spiral + aimed 5-way burst
    // P2: Ink splats + Cross-grid Giant Lasers (1 vertical + 1 horizontal!) + minions
    // P3: Fast teleports + 4-arm bullet-hell spiral + magnetic mines + double cross-lasers!
    void updateEye(GamePanel g) {
        int cycle = (phase == 1 ? 360 : (phase == 2 ? 290 : 235));
        int tt = t % cycle;
        if (tt == cycle - 30) {
            g.explosions.add(new Explosion(x + w / 2.0, y + h / 2.0, 22, new Color(35, 18, 55)));
        }
        if (tt == 0) {
            baseX = 24 + g.rnd.nextInt(W - w - 48);
            x = baseX;
            g.explosions.add(new Explosion(x + w / 2.0, y + h / 2.0, 22, new Color(45, 22, 70)));
        }
        if (tt < 30) {
            alpha = tt / 30f;
        } else if (tt > cycle - 30) {
            alpha = (cycle - tt) / 30f;
        } else {
            alpha = 1f;
        }
        y = 114 + Math.sin(t * speedK / 38.0) * 12;
        double cx = x + w / 2.0;
        double cy = y + h / 2.0;

        if (alpha >= 1f) {
            int rate = scaledRate(phase == 1 ? 10 : (phase == 2 ? 8 : 7));
            int arms = (phase == 1 ? 2 : (phase == 2 ? 3 : 4)) + (difficulty >= 3 ? 1 : 0);
            if (t % rate == 0) {
                angle += 0.21;
                for (int i = 0; i < arms; i++) {
                    fire(g, cx, cy, angle + i * Math.PI * 2 / arms, 2.55 * speedK, -3);
                }
            }
            if (t % scaledRate(105) == 50) {
                double a = aim(g, cx, cy);
                int spreadN = 2 + (difficulty >= 2 ? 1 : 0);
                for (int i = -spreadN; i <= spreadN; i++) {
                    fire(g, cx, cy, a + i * 0.14, 3.9 * speedK, -1);
                }
            }
            if (phase >= 2 && t % 230 == 115) {
                g.triggerInkSplat();
            }
            if (difficulty == 3 && phase == 1 && t % 240 == 120) {
                Player target = g.nearestTargetPlayer(cx, cy);
                double lx = target != null ? target.x + Player.WIDTH / 2.0 : W / 2.0;
                g.spawnBossLaser(true, lx, 54, 95, 45);
            }
            if (phase >= 2 && t % (difficulty == 3 ? 165 : 250) == 90) {
                Player target = g.nearestTargetPlayer(cx, cy);
                double lx = target != null ? (target.x + Player.WIDTH / 2.0) : (W / 2.0);
                double ly = target != null ? (target.y + Player.HEIGHT / 2.0) : (H - 130);
                ly = Math.max(H / 2.0 + 10, Math.min(H - 65, ly));
                g.spawnBossLaser(true, lx, 58, 95, 45);
                g.spawnBossLaser(false, ly, 52, 95, 45);
            }
            if (phase == 3 && t % 190 == 60) {
                g.bossThrowMine(cx - 45, cy + 20, -1.5, 2.4 * speedK, true);
                g.bossThrowMine(cx + 15, cy + 20, 1.5, 2.4 * speedK, true);
            }
        }

        if (phase >= 2 && t % 290 == 145) {
            g.spawnMinion(cx - 55, cy, 3);
            g.spawnMinion(cx + 25, cy, phase == 3 ? 6 : 3);
        }
    }

    void updateVolt(GamePanel g) {
        x = baseX + Math.sin(t * speedK / 80.0) * 200;
        y = 110 + Math.abs(Math.sin(t * speedK / 55.0)) * 70;
        double cx = x + w / 2.0;
        double cy = y + h / 2.0;

        int orbRate = scaledRate(phase == 1 ? 98 : (phase == 2 ? 85 : 68));
        if (t % orbRate == 0) {
            double a = aim(g, cx, cy);
            for (int i = -1; i <= 1; i++) {
                fire(g, cx, cy, a + i * 0.23, 3.1 * speedK, -4);
            }
        }
        if (t % 260 == 130) {
            g.spawnMinion(cx - 55, cy, 7);
            g.spawnMinion(cx + 25, cy, 7);
        }
        if (phase >= 2 && t % scaledRate(148) == 62) {
            for (int i = 0; i < 10; i++) {
                fire(g, cx, cy, t * 0.013 + i * Math.PI / 5, 2.6 * speedK, -2);
            }
        }
        if (phase >= 2 && t % (difficulty == 3 ? 210 : 300) == 100) {
            Player target = g.nearestTargetPlayer(cx, cy);
            double lx = target != null ? target.x + Player.WIDTH / 2.0 : W / 2.0;
            if (phase == 2) {
                g.spawnBossLaser(true, lx, 58, 95, 42);
            } else {
                g.spawnBossLaser(true, Math.max(0, lx - 110), 52, 95, 40);
                g.spawnBossLaser(true, Math.min(W, lx + 110), 52, 95, 40);
            }
        }
    }

    public void draw(Graphics2D g, double px, double py) {
        img = Sprites.getBoss(type);
        white = Sprites.getBossWhite(type);
        Composite old = g.getComposite();
        if (alpha < 1f) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, alpha)));
        }
        if (type == QUEEN) {
            for (int i = SEGS - 1; i >= 0; i--) {
                g.drawImage(Sprites.serpentSeg[segS[i]], segX[i], segY[i], null);
                if (flash > 0) {
                    g.drawImage(Sprites.serpentSegWhite[segS[i]], segX[i], segY[i], null);
                }
            }
        }
        if (phase >= 2 && type != VOLT) {
            int a = 30 + (t % 20) * 3;
            Color aura = phase == 3 ? new Color(255, 20, 140, a + 20) : new Color(255, 50, 60, a);
            g.setColor(aura);
            g.fillOval((int) x - 14, (int) y - 14, w + 28, h + 28);
        }
        if (type == EYE) {
            drawTentacles(g);
        }
        g.drawImage(img, (int) x, (int) y, null);
        if (type == EYE) {
            drawIris(g, px, py);
        }
        if (flash > 0) {
            g.drawImage(white, (int) x, (int) y, null);
        }
        g.setComposite(old);
    }

    void drawTentacles(Graphics2D g) {
        int count = 6;
        int spacing = 18;
        int startOff = 15;
        for (int i = 0; i < count; i++) {
            double bx = x + startOff + i * spacing;
            int segs = 9;
            for (int s = 0; s < segs; s++) {
                double ox = Math.sin(t / 9.0 + i * 1.4 + s * 0.55) * s * 2.0;
                int sw = Math.max(4, 11 - s);
                int sx = (int) (bx + ox);
                int sy = (int) (y + h - 10 + s * 6);
                g.setColor(new Color(135, 38, 120));
                g.fillRect(sx, sy, sw, 6);
                if (s % 2 == 1) {
                    g.setColor(new Color(235, 165, 215));
                    g.fillRect(sx + sw - 2, sy + 2, 2, 2);
                }
            }
        }
    }

    void drawIris(Graphics2D g, double px, double py) {
        double cx = x + w / 2.0;
        double cy = y + h / 2.0 + 4;
        double dx = px - cx;
        double dy = py - cy;
        double d = Math.sqrt(dx * dx + dy * dy) + 0.01;
        double ox = dx / d * 12;
        double oy = dy / d * 7;
        Color iris = phase == 1 ? new Color(255, 195, 45) : (phase == 2 ? new Color(255, 100, 40) : new Color(255, 30, 75));
        pixelCircle(g, cx + ox, cy + oy, 3, iris);
        g.setColor(new Color(15, 5, 20));
        g.fillRect((int) (cx + ox) - 2, (int) (cy + oy) - 11, 5, 22);
        g.setColor(Color.WHITE);
        g.fillRect((int) (cx + ox) - 9, (int) (cy + oy) - 9, 5, 5);
    }

    void pixelCircle(Graphics2D g, double cx, double cy, int n, Color c) {
        g.setColor(c);
        for (int i = -n; i <= n; i++) {
            for (int j = -n; j <= n; j++) {
                if (i * i + j * j <= n * n + n) {
                    g.fillRect((int) cx + i * 5 - 2, (int) cy + j * 5 - 2, 5, 5);
                }
            }
        }
    }
}
