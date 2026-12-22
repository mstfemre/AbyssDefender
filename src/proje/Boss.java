package proje;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

/** Bolum sonu dev dusmanlari, hareketleri ve saldirilari. */
public class Boss {

    public static final int MOTHERSHIP = 0; // King Claw
    public static final int QUEEN = 1;      // Sea Serpent
    public static final int FORTRESS = 2;   // Iron Jaw
    public static final int EYE_TYPE = 3;        // The Kraken
    public static final int VOLT = 4;

    static final int BOSS_WIDTH = AbyssDefender.SCREEN_WIDTH;
    static final int BOSS_HEIGHT = AbyssDefender.SCREEN_HEIGHT;

    int type;
    int difficulty;
    String name;
    double positionX, positionY, baseX;
    int width, height;
    int health, maxHp;
    int ticks = 0;
    int phase = 1; // 1 -> 2 (<=66%) -> 3 (<=33%)
    int flash = 0;
    boolean entering = true;
    double angle = 0;
    double speedK;
    int extraBullets;
    double rateScale;
    float alpha = 1f;
    BufferedImage image;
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
        image = Sprites.getBoss(type);
        white = Sprites.getBossWhite(type);
        width = image.getWidth();
        height = image.getHeight();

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
            ticks = 30;
        }
        double coopScale = playerCount > 1 ? 1.55 : 1.0;
        maxHp = (int) (base * hpDiff * coopScale);
        health = maxHp;
        positionX = BOSS_WIDTH / 2 - width / 2;
        baseX = positionX;
        positionY = -height - 10;
        if (type == QUEEN) {
            for (int i = 0; i < trailX.length; i++) {
                trailX[i] = positionX + width / 2.0;
                trailY[i] = positionY + height * 0.35 - (trailX.length - 1 - i) * 2;
            }
            trailHead = trailX.length - 1;
            layoutBody();
        }
    }

    void recordTrail() {
        trailHead = (trailHead + 1) % trailX.length;
        trailX[trailHead] = positionX + width / 2.0;
        trailY[trailHead] = positionY + height * 0.35;
        layoutBody();
    }

    void layoutBody() {
        double need = 30;
        double accumulated = 0;
        int segment = 0;
        double previousX = trailX[trailHead];
        double previousY = trailY[trailHead];
        double dirX = 0;
        double dirY = -1;
        for (int pathIndex = 1; pathIndex < trailX.length && segment < SEGS; pathIndex++) {
            int nextIndex = (trailHead - pathIndex + trailX.length) % trailX.length;
            double deltaX = trailX[nextIndex] - previousX;
            double deltaY = trailY[nextIndex] - previousY;
            double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
            previousX = trailX[nextIndex];
            previousY = trailY[nextIndex];
            if (distance < 0.0001) {
                continue;
            }
            dirX = deltaX / distance;
            dirY = deltaY / distance;
            accumulated += distance;
            if (accumulated >= need) {
                placeSegment(segment, previousX, previousY, dirX, dirY);
                segment++;
                accumulated = 0;
                need = segment < 5 ? 24 : (segment < 10 ? 18 : 13);
            }
        }
        for (; segment < SEGS; segment++) {
            placeSegment(segment, previousX, previousY, dirX, dirY);
        }
    }

    void placeSegment(int segment, double targetX, double targetY, double dirX, double dirY) {
        int kind = segment < 5 ? 0 : (segment < 10 ? 1 : 2);
        int size = SEG_SIZE[kind];
        double wave = Math.sin(ticks * 0.12 - segment * 0.75) * (3 + segment * 0.7);
        segS[segment] = kind;
        segX[segment] = (int) Math.round(targetX - dirY * wave) - size / 2;
        segY[segment] = (int) Math.round(targetY + dirX * wave) - size / 2;
    }

    public boolean hitTest(Rectangle bounds) {
        if (bounds.intersects(getBounds())) {
            return true;
        }
        if (type != QUEEN) {
            return false;
        }
        for (int i = 0; i < SEGS; i++) {
            int size = SEG_SIZE[segS[i]];
            int segmentX = segX[i] + 3;
            int segmentY = segY[i] + 3;
            int segmentSize = size - 6;
            if (bounds.x < segmentX + segmentSize && bounds.x + bounds.width > segmentX && bounds.y < segmentY + segmentSize && bounds.y + bounds.height > segmentY) {
                return true;
            }
        }
        return false;
    }

    int scaledRate(int base) {
        return Math.max(5, (int) Math.round(base * rateScale));
    }

    public Rectangle getBounds() {
        return new Rectangle((int) positionX + 10, (int) positionY + 8, width - 20, height - 16);
    }

    public boolean solid() {
        return !entering && alpha > 0.3f;
    }

    public boolean hit(int damage) {
        if (!solid()) {
            return false;
        }
        health -= damage;
        flash = 4;
        if (health < 0) {
            health = 0;
        }
        return health <= 0;
    }

    void fire(GamePanel game, double fromX, double fromY, double angle, double speed, int style) {
        game.enemyBullets.add(new Bullet(fromX, fromY, Math.cos(angle) * speed, Math.sin(angle) * speed, style));
        Sound.play(style == -4 ? "zap" : (type == QUEEN ? "hiss" : "bshoot"));
    }

    double aim(GamePanel game, double fromX, double fromY) {
        Player player = game.nearestTargetPlayer(fromX, fromY);
        if (player == null) {
            return Math.PI / 2;
        }
        double targetX = player.positionX + Player.WIDTH / 2.0;
        double targetY = player.positionY + Player.HEIGHT / 2.0;
        return Math.atan2(targetY - fromY, targetX - fromX);
    }

    // Her karede cagrilir: durumu bir adim ilerletir.
    public void update(GamePanel game) {
        if (flash > 0) {
            flash--;
        }
        if (entering) {
            positionY += 1.4 * speedK;
            if (positionY >= 114) {
                positionY = 114;
                entering = false;
            }
            if (type == QUEEN) {
                recordTrail();
            }
            return;
        }
        ticks++;
        if (phase == 1 && health <= maxHp * 2 / 3) {
            phase = 2;
            game.bossPhaseChange(2);
        } else if (phase == 2 && health <= maxHp / 3) {
            phase = 3;
            game.bossPhaseChange(3);
        }

        if (type == MOTHERSHIP) {
            updateMothership(game);
        } else if (type == QUEEN) {
            updateQueen(game);
        } else if (type == FORTRESS) {
            updateFortress(game);
        } else if (type == VOLT) {
            updateVolt(game);
        } else {
            updateEye(game);
        }
    }

    // Boss 1: KING CLAW / MOTHERSHIP
    // P1: Fan volleys + twin claw shots
    // P2: Summons crab/diver minions + denser crisscrossing fans
    // P3: Throws mines onto arena + telegraphed vertical Giant Claw-Laser!
    void updateMothership(GamePanel game) {
        double period = (phase == 1 ? 88 : (phase == 2 ? 68 : 54)) / speedK;
        positionX = baseX + Math.sin(ticks / period) * 205;
        if (phase >= 2) {
            positionY = 114 + Math.max(0, Math.sin(ticks / 28.0) * (phase == 3 ? 34 : 20));
        }
        double centerX = positionX + width / 2.0;
        double bottomY = positionY + height - 8;

        int fanRate = scaledRate(phase == 1 ? 78 : (phase == 2 ? 60 : 48));
        int count = (phase == 1 ? 5 : (phase == 2 ? 7 : 9)) + extraBullets;
        if (ticks % fanRate == 0) {
            for (int i = 0; i < count; i++) {
                double angle = Math.PI / 2 - 0.85 + 1.7 * i / Math.max(1, count - 1);
                fire(game, centerX, bottomY, angle, 3.1 * speedK, -2);
            }
        }

        int aimRate = scaledRate(phase >= 2 ? 90 : 115);
        if (ticks % aimRate == 45) {
            int burst = difficulty >= 2 ? 2 : 1;
            for (int burstIndex = 0; burstIndex < burst; burstIndex++) {
                double spread = (burstIndex - (burst - 1) / 2.0) * 0.14;
                fire(game, positionX + 18, bottomY - 6, aim(game, positionX + 18, bottomY - 6) + spread, 4.1 * speedK, -1);
                fire(game, positionX + width - 18, bottomY - 6, aim(game, positionX + width - 18, bottomY - 6) + spread, 4.1 * speedK, -1);
            }
        }

        if (phase >= 2 && ticks % 280 == 140) {
            game.spawnMinion(centerX - 55, positionY + height / 2, 3);
            game.spawnMinion(centerX + 25, positionY + height / 2, 3);
        }

        if (phase == 3 && ticks % 210 == 70) {
            game.bossThrowMine(centerX - 30, bottomY, -1.3, 2.3 * speedK, false);
            game.bossThrowMine(centerX + 10, bottomY, 1.3, 2.3 * speedK, false);
        }
        if ((phase == 3 || (difficulty == 3 && phase >= 2)) && ticks % (difficulty == 3 ? 200 : 300) == 120) {
            Player target = game.nearestTargetPlayer(centerX, bottomY);
            double laserX = target != null ? (target.positionX + Player.WIDTH / 2.0) : centerX;
            game.spawnBossLaser(true, laserX, 62, 95, 45);
            if (difficulty == 3 && phase == 3) {
                double secondLaserX = laserX < BOSS_WIDTH / 2.0 ? Math.min(BOSS_WIDTH - 60, laserX + 160) : Math.max(60, laserX - 160);
                game.spawnBossLaser(true, secondLaserX, 56, 95, 45);
            }
        }
    }

    // Boss 4: SEA SERPENT
    // P1: Aimed venom spread + minion jellyfish/crabs
    // P2: Radial spore ring + Horizontal side-to-side telegraphed Giant Laser!
    // P3: Double spiral spores + Twin vertical telegraphed Giant Lasers + Puffer minions!
    void updateQueen(GamePanel game) {
        positionX = baseX + Math.sin(ticks * speedK / 70.0) * 190 + Math.sin(ticks * speedK / 23.0) * 22;
        positionY = 114 + Math.sin(ticks * speedK / 47.0) * 64;
        recordTrail();
        double centerX = positionX + width / 2.0;
        double centerY = positionY + height * 0.6;

        int rate = scaledRate(phase == 1 ? 54 : (phase == 2 ? 42 : 34));
        if (ticks % rate == 0) {
            double angle = aim(game, centerX, centerY);
            int half = 1 + (difficulty >= 2 ? 1 : 0);
            for (int i = -half; i <= half; i++) {
                fire(game, centerX, centerY, angle + i * 0.17, 3.6 * speedK, -2);
            }
        }

        if (ticks % 240 == 120) {
            int mType = phase == 3 ? 6 : 0;
            game.spawnMinion(centerX - 64, centerY, mType);
            game.spawnMinion(centerX - 16, centerY, 3);
            game.spawnMinion(centerX + 32, centerY, mType);
        }

        if (phase >= 2 && ticks % scaledRate(115) == 0) {
            int ringCount = 12 + phase * 2 + extraBullets * 2;
            for (int i = 0; i < ringCount; i++) {
                fire(game, centerX, centerY, i * Math.PI * 2 / ringCount + ticks * 0.08, 2.6 * speedK, -1);
            }
        }

        if ((phase == 2 || (difficulty == 3 && phase >= 2)) && ticks % (difficulty == 3 ? 185 : 280) == 110) {
            // Horizontal side laser across player zone
            Player target = game.nearestTargetPlayer(centerX, centerY);
            double laserY = target != null ? (target.positionY + Player.HEIGHT / 2.0) : (BOSS_HEIGHT - 140);
            laserY = Math.max(BOSS_HEIGHT / 2.0, Math.min(BOSS_HEIGHT - 65, laserY));
            game.spawnBossLaser(false, laserY, 54, 95, 42);
        }

        if (phase == 3 && ticks % (difficulty == 3 ? 180 : 270) == 135) {
            Player target = game.nearestTargetPlayer(centerX, centerY);
            double laserX = target != null ? (target.positionX + Player.WIDTH / 2.0) : (BOSS_WIDTH / 2.0);
            game.spawnBossLaser(true, Math.max(60, laserX - 110), 58, 95, 45);
            game.spawnBossLaser(true, Math.min(BOSS_WIDTH - 60, laserX + 110), 58, 95, 45);
        }
    }

    // Boss 3: IRON JAW / WAR FORTRESS
    // P1: Heavy alternating jaws/turrets + curtain wall
    // P2: Throws magnetic & normal mines + dual rotating tooth spiral
    // P3: 3-column Giant Laser cage + Horizontal side laser + Armored Turtle/Puffer minions!
    void updateFortress(GamePanel game) {
        double sweep = phase == 3 ? 195 : 155;
        positionX = baseX + Math.sin(ticks * speedK / 92.0) * sweep;
        positionY = 114 + Math.sin(ticks * speedK / 24.0) * (phase >= 2 ? 22 : 10);
        double centerX = positionX + width / 2.0;

        int rate = scaledRate(phase == 1 ? 46 : (phase == 2 ? 34 : 26));
        if (ticks % rate == 0) {
            double targetX = ((ticks / rate) % 2 == 0) ? positionX + 16 : positionX + width - 16;
            double angle = aim(game, targetX, positionY + 14);
            fire(game, targetX, positionY + 14, angle, 4.3 * speedK, -1);
            if (difficulty >= 2) {
                fire(game, targetX, positionY + 14, angle + 0.14, 4.0 * speedK, -1);
                fire(game, targetX, positionY + 14, angle - 0.14, 4.0 * speedK, -1);
            }
        }

        if (ticks % scaledRate(155) == 75) {
            int cols = 6 + extraBullets;
            for (int i = 0; i < cols; i++) {
                fire(game, positionX + 8 + i * (width - 16) / (double) Math.max(1, cols - 1), positionY + height - 6, Math.PI / 2, 3.0 * speedK, -2);
            }
        }

        if (phase >= 2) {
            if (ticks % scaledRate(8) == 0) {
                angle += 0.31;
                fire(game, centerX, positionY + height / 2.0, angle, 2.6 * speedK, -2);
                fire(game, centerX, positionY + height / 2.0, angle + Math.PI, 2.6 * speedK, -2);
            }
            if (ticks % 200 == 100) {
                game.bossThrowMine(positionX + 15, positionY + height, -1.0, 2.4 * speedK, true);
                game.bossThrowMine(positionX + width - 35, positionY + height, 1.0, 2.4 * speedK, false);
            }
        }

        if (difficulty == 3 && phase == 2 && ticks % 230 == 115) {
            game.spawnBossLaser(true, 160, 54, 96, 46);
            game.spawnBossLaser(true, 480, 54, 96, 46);
        }
        if (phase == 3) {
            if (ticks % (difficulty == 3 ? 210 : 330) == 140) {
                // 3-lane vertical laser barrage with wide safe gaps
                int offset = ((ticks / (difficulty == 3 ? 210 : 330)) % 2 == 0) ? 0 : 75;
                game.spawnBossLaser(true, 100 + offset, 56, 96, 46);
                game.spawnBossLaser(true, 310 + (offset == 0 ? 0 : -50), 56, 96, 46);
                game.spawnBossLaser(true, 520 - offset, 56, 96, 46);
            }
            if (ticks % 380 == 220) {
                game.spawnMinion(centerX - 60, positionY + height / 2, 4);
                game.spawnMinion(centerX + 30, positionY + height / 2, 6);
            }
        }
    }

    // Boss 4: THE KRAKEN / VOID EYE
    // P1: Vanish/teleport + 2-3 arm spiral + aimed 5-way burst
    // P2: Ink splats + Cross-grid Giant Lasers (1 vertical + 1 horizontal!) + minions
    // P3: Fast teleports + 4-arm bullet-hell spiral + magnetic mines + double cross-lasers!
    void updateEye(GamePanel game) {
        int cycle = (phase == 1 ? 360 : (phase == 2 ? 290 : 235));
        int phaseTick = ticks % cycle;
        if (phaseTick == cycle - 30) {
            game.explosions.add(new Explosion(positionX + width / 2.0, positionY + height / 2.0, 22, new Color(35, 18, 55)));
        }
        if (phaseTick == 0) {
            baseX = 24 + game.random.nextInt(BOSS_WIDTH - width - 48);
            positionX = baseX;
            game.explosions.add(new Explosion(positionX + width / 2.0, positionY + height / 2.0, 22, new Color(45, 22, 70)));
        }
        if (phaseTick < 30) {
            alpha = phaseTick / 30f;
        } else if (phaseTick > cycle - 30) {
            alpha = (cycle - phaseTick) / 30f;
        } else {
            alpha = 1f;
        }
        positionY = 114 + Math.sin(ticks * speedK / 38.0) * 12;
        double centerX = positionX + width / 2.0;
        double centerY = positionY + height / 2.0;

        if (alpha >= 1f) {
            int rate = scaledRate(phase == 1 ? 10 : (phase == 2 ? 8 : 7));
            int arms = (phase == 1 ? 2 : (phase == 2 ? 3 : 4)) + (difficulty >= 3 ? 1 : 0);
            if (ticks % rate == 0) {
                angle += 0.21;
                for (int i = 0; i < arms; i++) {
                    fire(game, centerX, centerY, angle + i * Math.PI * 2 / arms, 2.55 * speedK, -3);
                }
            }
            if (ticks % scaledRate(105) == 50) {
                double angle = aim(game, centerX, centerY);
                int spreadN = 2 + (difficulty >= 2 ? 1 : 0);
                for (int i = -spreadN; i <= spreadN; i++) {
                    fire(game, centerX, centerY, angle + i * 0.14, 3.9 * speedK, -1);
                }
            }
            if (phase >= 2 && ticks % 230 == 115) {
                game.triggerInkSplat();
            }
            if (difficulty == 3 && phase == 1 && ticks % 240 == 120) {
                Player target = game.nearestTargetPlayer(centerX, centerY);
                double laserX = target != null ? target.positionX + Player.WIDTH / 2.0 : BOSS_WIDTH / 2.0;
                game.spawnBossLaser(true, laserX, 54, 95, 45);
            }
            if (phase >= 2 && ticks % (difficulty == 3 ? 165 : 250) == 90) {
                Player target = game.nearestTargetPlayer(centerX, centerY);
                double laserX = target != null ? (target.positionX + Player.WIDTH / 2.0) : (BOSS_WIDTH / 2.0);
                double laserY = target != null ? (target.positionY + Player.HEIGHT / 2.0) : (BOSS_HEIGHT - 130);
                laserY = Math.max(BOSS_HEIGHT / 2.0 + 10, Math.min(BOSS_HEIGHT - 65, laserY));
                game.spawnBossLaser(true, laserX, 58, 95, 45);
                game.spawnBossLaser(false, laserY, 52, 95, 45);
            }
            if (phase == 3 && ticks % 190 == 60) {
                game.bossThrowMine(centerX - 45, centerY + 20, -1.5, 2.4 * speedK, true);
                game.bossThrowMine(centerX + 15, centerY + 20, 1.5, 2.4 * speedK, true);
            }
        }

        if (phase >= 2 && ticks % 290 == 145) {
            game.spawnMinion(centerX - 55, centerY, 3);
            game.spawnMinion(centerX + 25, centerY, phase == 3 ? 6 : 3);
        }
    }

    void updateVolt(GamePanel game) {
        positionX = baseX + Math.sin(ticks * speedK / 80.0) * 200;
        positionY = 110 + Math.abs(Math.sin(ticks * speedK / 55.0)) * 70;
        double centerX = positionX + width / 2.0;
        double centerY = positionY + height / 2.0;

        int orbRate = scaledRate(phase == 1 ? 98 : (phase == 2 ? 85 : 68));
        if (ticks % orbRate == 0) {
            double angle = aim(game, centerX, centerY);
            for (int i = -1; i <= 1; i++) {
                fire(game, centerX, centerY, angle + i * 0.23, 3.1 * speedK, -4);
            }
        }
        if (ticks % 260 == 130) {
            game.spawnMinion(centerX - 55, centerY, 7);
            game.spawnMinion(centerX + 25, centerY, 7);
        }
        if (phase >= 2 && ticks % scaledRate(148) == 62) {
            for (int i = 0; i < 10; i++) {
                fire(game, centerX, centerY, ticks * 0.013 + i * Math.PI / 5, 2.6 * speedK, -2);
            }
        }
        if (phase >= 2 && ticks % (difficulty == 3 ? 210 : 300) == 100) {
            Player target = game.nearestTargetPlayer(centerX, centerY);
            double laserX = target != null ? target.positionX + Player.WIDTH / 2.0 : BOSS_WIDTH / 2.0;
            if (phase == 2) {
                game.spawnBossLaser(true, laserX, 58, 95, 42);
            } else {
                game.spawnBossLaser(true, Math.max(0, laserX - 110), 52, 95, 40);
                game.spawnBossLaser(true, Math.min(BOSS_WIDTH, laserX + 110), 52, 95, 40);
            }
        }
    }

    // Bu nesneyi ekrana cizer.
    public void draw(Graphics2D graphics, double targetX, double targetY) {
        image = Sprites.getBoss(type);
        white = Sprites.getBossWhite(type);
        Composite previousComposite = graphics.getComposite();
        if (alpha < 1f) {
            graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, alpha)));
        }
        if (type == QUEEN) {
            for (int i = SEGS - 1; i >= 0; i--) {
                graphics.drawImage(Sprites.serpentSeg[segS[i]], segX[i], segY[i], null);
                if (flash > 0) {
                    graphics.drawImage(Sprites.serpentSegWhite[segS[i]], segX[i], segY[i], null);
                }
            }
        }
        if (phase >= 2 && type != VOLT) {
            int alpha = 30 + (ticks % 20) * 3;
            Color aura = phase == 3 ? new Color(255, 20, 140, alpha + 20) : new Color(255, 50, 60, alpha);
            graphics.setColor(aura);
            graphics.fillOval((int) positionX - 14, (int) positionY - 14, width + 28, height + 28);
        }
        if (type == EYE_TYPE) {
            drawTentacles(graphics);
        }
        graphics.drawImage(image, (int) positionX, (int) positionY, null);
        if (type == EYE_TYPE) {
            drawIris(graphics, targetX, targetY);
        }
        if (flash > 0) {
            graphics.drawImage(white, (int) positionX, (int) positionY, null);
        }
        graphics.setComposite(previousComposite);
    }

    void drawTentacles(Graphics2D graphics) {
        int count = 6;
        int spacing = 18;
        int startOff = 15;
        for (int i = 0; i < count; i++) {
            double baseX = positionX + startOff + i * spacing;
            int segs = 9;
            for (int segmentIndex = 0; segmentIndex < segs; segmentIndex++) {
                double offsetX = Math.sin(ticks / 9.0 + i * 1.4 + segmentIndex * 0.55) * segmentIndex * 2.0;
                int segmentWidth = Math.max(4, 11 - segmentIndex);
                int segmentX = (int) (baseX + offsetX);
                int segmentY = (int) (positionY + height - 10 + segmentIndex * 6);
                graphics.setColor(new Color(135, 38, 120));
                graphics.fillRect(segmentX, segmentY, segmentWidth, 6);
                if (segmentIndex % 2 == 1) {
                    graphics.setColor(new Color(235, 165, 215));
                    graphics.fillRect(segmentX + segmentWidth - 2, segmentY + 2, 2, 2);
                }
            }
        }
    }

    void drawIris(Graphics2D graphics, double targetX, double targetY) {
        double centerX = positionX + width / 2.0;
        double centerY = positionY + height / 2.0 + 4;
        double deltaX = targetX - centerX;
        double deltaY = targetY - centerY;
        double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY) + 0.01;
        double offsetX = deltaX / distance * 12;
        double offsetY = deltaY / distance * 7;
        Color iris = phase == 1 ? new Color(255, 195, 45) : (phase == 2 ? new Color(255, 100, 40) : new Color(255, 30, 75));
        pixelCircle(graphics, centerX + offsetX, centerY + offsetY, 3, iris);
        graphics.setColor(new Color(15, 5, 20));
        graphics.fillRect((int) (centerX + offsetX) - 2, (int) (centerY + offsetY) - 11, 5, 22);
        graphics.setColor(Color.WHITE);
        graphics.fillRect((int) (centerX + offsetX) - 9, (int) (centerY + offsetY) - 9, 5, 5);
    }

    void pixelCircle(Graphics2D graphics, double centerX, double centerY, int pixelCount, Color color) {
        graphics.setColor(color);
        for (int column = -pixelCount; column <= pixelCount; column++) {
            for (int row = -pixelCount; row <= pixelCount; row++) {
                if (column * column + row * row <= pixelCount * pixelCount + pixelCount) {
                    graphics.fillRect((int) centerX + column * 5 - 2, (int) centerY + row * 5 - 2, 5, 5);
                }
            }
        }
    }
}
