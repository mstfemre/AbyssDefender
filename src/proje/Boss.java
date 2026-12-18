package proje;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class Boss {

    public static final int MOTHERSHIP = 0; // King Claw
    public static final int QUEEN = 1;      // Jelly Queen
    public static final int FORTRESS = 2;   // Iron Jaw
    public static final int EYE = 3;        // The Kraken

    static final int SCREEN_W = GalaxyDefender.W;
    static final int SCREEN_H = GalaxyDefender.H;

    int type;
    int difficulty;
    String name;
    double x, y, baseX;
    int w, h;
    int hp, maxHp;
    int tick = 0;
    int phase = 1; // 1 -> 2 (<=66%) -> 3 (<=33%)
    int flash = 0;
    boolean entering = true;
    double spiralAngle = 0;
    double speedMult;
    int extraBullets;
    double fireRateScale;
    float alpha = 1f;
    BufferedImage spriteImg;
    BufferedImage whiteFlashImg;

    public Boss(int type, int difficulty, int playerCount) {
        this.type = type;
        this.difficulty = difficulty;
        spriteImg = Sprites.getBoss(type);
        whiteFlashImg = Sprites.getBossWhite(type);
        w = spriteImg.getWidth();
        h = spriteImg.getHeight();

        speedMult = difficulty == 3 ? 1.28 : 1.0;
        extraBullets = difficulty == 0 ? 0 : (difficulty == 1 ? 1 : (difficulty == 2 ? 3 : 4));
        fireRateScale = difficulty == 0 ? 1.22 : (difficulty == 1 ? 1.0 : (difficulty == 2 ? 0.82 : 0.68));

        double hpDiffScale = difficulty == 0 ? 0.80 : (difficulty == 1 ? 1.15 : (difficulty == 2 ? 1.55 : 2.10));
        int baseHp;
        if (type == MOTHERSHIP) {
            name = "KING CLAW";
            baseHp = 1900;
        } else if (type == QUEEN) {
            name = "JELLY QUEEN";
            baseHp = 2700;
        } else if (type == FORTRESS) {
            name = "IRON JAW";
            baseHp = 3650;
        } else {
            name = "THE KRAKEN";
            baseHp = 4800;
            tick = 30;
        }
        double coopScale = playerCount > 1 ? 1.55 : 1.0;
        maxHp = (int) (baseHp * hpDiffScale * coopScale);
        hp = maxHp;
        x = SCREEN_W / 2 - w / 2;
        baseX = x;
        y = -h - 10;
    }

    int scaledRate(int baseFrames) {
        return Math.max(5, (int) Math.round(baseFrames * fireRateScale));
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x + 10, (int) y + 8, w - 20, h - 16);
    }

    public boolean solid() {
        return !entering && alpha > 0.3f;
    }

    public boolean hit(int damage) {
        if (!solid()) {
            return false;
        }
        hp -= damage;
        flash = 4;
        if (hp < 0) {
            hp = 0;
        }
        return hp <= 0;
    }

    void fire(GamePanel gamePanel, double fireX, double fireY, double angle, double bulletSpeed, int style) {
        gamePanel.enemyBullets.add(new Bullet(fireX, fireY, Math.cos(angle) * bulletSpeed, Math.sin(angle) * bulletSpeed, style));
        Sound.play("bshoot");
    }

    double aimAtPlayer(GamePanel gamePanel, double fireX, double fireY) {
        Player target = gamePanel.nearestTargetPlayer(fireX, fireY);
        if (target == null) {
            return Math.PI / 2;
        }
        double playerCenterX = target.x + Player.WIDTH / 2.0;
        double playerCenterY = target.y + Player.HEIGHT / 2.0;
        return Math.atan2(playerCenterY - fireY, playerCenterX - fireX);
    }

    public void update(GamePanel gamePanel) {
        if (flash > 0) {
            flash--;
        }
        if (entering) {
            y += 1.4 * speedMult;
            if (y >= 114) {
                y = 114;
                entering = false;
            }
            return;
        }
        tick++;
        if (phase == 1 && hp <= maxHp * 2 / 3) {
            phase = 2;
            gamePanel.bossPhaseChange(2);
        } else if (phase == 2 && hp <= maxHp / 3) {
            phase = 3;
            gamePanel.bossPhaseChange(3);
        }

        if (type == MOTHERSHIP) {
            updateMothership(gamePanel);
        } else if (type == QUEEN) {
            updateQueen(gamePanel);
        } else if (type == FORTRESS) {
            updateFortress(gamePanel);
        } else {
            updateEye(gamePanel);
        }
    }

    void updateMothership(GamePanel gamePanel) {
        double swingPeriod = (phase == 1 ? 88 : (phase == 2 ? 68 : 54)) / speedMult;
        x = baseX + Math.sin(tick / swingPeriod) * 205;
        if (phase >= 2) {
            y = 114 + Math.max(0, Math.sin(tick / 28.0) * (phase == 3 ? 34 : 20));
        }
        double centerX = x + w / 2.0;
        double bottomY = y + h - 8;

        int fanRate = scaledRate(phase == 1 ? 78 : (phase == 2 ? 60 : 48));
        int bulletCount = (phase == 1 ? 5 : (phase == 2 ? 7 : 9)) + extraBullets;
        if (tick % fanRate == 0) {
            for (int i = 0; i < bulletCount; i++) {
                double shotAngle = Math.PI / 2 - 0.85 + 1.7 * i / Math.max(1, bulletCount - 1);
                fire(gamePanel, centerX, bottomY, shotAngle, 3.1 * speedMult, -2);
            }
        }

        int aimRate = scaledRate(phase >= 2 ? 90 : 115);
        if (tick % aimRate == 45) {
            int burstCount = difficulty >= 2 ? 2 : 1;
            for (int burst = 0; burst < burstCount; burst++) {
                double spread = (burst - (burstCount - 1) / 2.0) * 0.14;
                fire(gamePanel, x + 18, bottomY - 6, aimAtPlayer(gamePanel, x + 18, bottomY - 6) + spread, 4.1 * speedMult, -1);
                fire(gamePanel, x + w - 18, bottomY - 6, aimAtPlayer(gamePanel, x + w - 18, bottomY - 6) + spread, 4.1 * speedMult, -1);
            }
        }

        if (phase >= 2 && tick % 280 == 140) {
            gamePanel.spawnMinion(centerX - 55, y + h / 2, 3);
            gamePanel.spawnMinion(centerX + 25, y + h / 2, 3);
        }

        if (phase == 3 && tick % 210 == 70) {
            gamePanel.bossThrowMine(centerX - 30, bottomY, -1.3, 2.3 * speedMult, false);
            gamePanel.bossThrowMine(centerX + 10, bottomY, 1.3, 2.3 * speedMult, false);
        }
        int laserInterval = difficulty == 3 ? 200 : 300;
        if ((phase == 3 || (difficulty == 3 && phase >= 2)) && tick % laserInterval == 120) {
            Player target = gamePanel.nearestTargetPlayer(centerX, bottomY);
            double laserX = target != null ? (target.x + Player.WIDTH / 2.0) : centerX;
            gamePanel.spawnBossLaser(true, laserX, 62, 95, 45);
            if (difficulty == 3 && phase == 3) {
                double secondLaserX = laserX < SCREEN_W / 2.0 ? Math.min(SCREEN_W - 60, laserX + 160) : Math.max(60, laserX - 160);
                gamePanel.spawnBossLaser(true, secondLaserX, 56, 95, 45);
            }
        }
    }

    void updateQueen(GamePanel gamePanel) {
        x = baseX + Math.sin(tick * speedMult / 68.0) * 185;
        y = 114 + Math.sin(tick * speedMult / 34.0) * 20;
        double centerX = x + w / 2.0;
        double centerY = y + h * 0.6;

        int fireRate = scaledRate(phase == 1 ? 54 : (phase == 2 ? 42 : 34));
        if (tick % fireRate == 0) {
            double aimAngle = aimAtPlayer(gamePanel, centerX, centerY);
            int halfSpread = 1 + (difficulty >= 2 ? 1 : 0);
            for (int i = -halfSpread; i <= halfSpread; i++) {
                fire(gamePanel, centerX, centerY, aimAngle + i * 0.17, 3.6 * speedMult, -2);
            }
        }

        if (tick % 240 == 120) {
            int minionType = phase == 3 ? 6 : 0;
            gamePanel.spawnMinion(centerX - 64, centerY, minionType);
            gamePanel.spawnMinion(centerX - 16, centerY, 3);
            gamePanel.spawnMinion(centerX + 32, centerY, minionType);
        }

        if (phase >= 2 && tick % scaledRate(115) == 0) {
            int ringCount = 12 + phase * 2 + extraBullets * 2;
            for (int i = 0; i < ringCount; i++) {
                fire(gamePanel, centerX, centerY, i * Math.PI * 2 / ringCount + tick * 0.08, 2.6 * speedMult, -1);
            }
        }

        int horizLaserInterval = difficulty == 3 ? 185 : 280;
        if ((phase == 2 || (difficulty == 3 && phase >= 2)) && tick % horizLaserInterval == 110) {
            Player target = gamePanel.nearestTargetPlayer(centerX, centerY);
            double laserY = target != null ? (target.y + Player.HEIGHT / 2.0) : (SCREEN_H - 140);
            laserY = Math.max(SCREEN_H / 2.0, Math.min(SCREEN_H - 65, laserY));
            gamePanel.spawnBossLaser(false, laserY, 54, 95, 42);
        }

        int vertLaserInterval = difficulty == 3 ? 180 : 270;
        if (phase == 3 && tick % vertLaserInterval == 135) {
            Player target = gamePanel.nearestTargetPlayer(centerX, centerY);
            double laserX = target != null ? (target.x + Player.WIDTH / 2.0) : (SCREEN_W / 2.0);
            gamePanel.spawnBossLaser(true, Math.max(60, laserX - 110), 58, 95, 45);
            gamePanel.spawnBossLaser(true, Math.min(SCREEN_W - 60, laserX + 110), 58, 95, 45);
        }
    }

    void updateFortress(GamePanel gamePanel) {
        double sweepRange = phase == 3 ? 195 : 155;
        x = baseX + Math.sin(tick * speedMult / 92.0) * sweepRange;
        y = 114 + Math.sin(tick * speedMult / 24.0) * (phase >= 2 ? 22 : 10);
        double centerX = x + w / 2.0;

        int fireRate = scaledRate(phase == 1 ? 46 : (phase == 2 ? 34 : 26));
        if (tick % fireRate == 0) {
            double turretX = ((tick / fireRate) % 2 == 0) ? x + 16 : x + w - 16;
            double aimAngle = aimAtPlayer(gamePanel, turretX, y + 14);
            fire(gamePanel, turretX, y + 14, aimAngle, 4.3 * speedMult, -1);
            if (difficulty >= 2) {
                fire(gamePanel, turretX, y + 14, aimAngle + 0.14, 4.0 * speedMult, -1);
                fire(gamePanel, turretX, y + 14, aimAngle - 0.14, 4.0 * speedMult, -1);
            }
        }

        if (tick % scaledRate(155) == 75) {
            int colCount = 6 + extraBullets;
            for (int i = 0; i < colCount; i++) {
                fire(gamePanel, x + 8 + i * (w - 16) / (double) Math.max(1, colCount - 1), y + h - 6, Math.PI / 2, 3.0 * speedMult, -2);
            }
        }

        if (phase >= 2) {
            if (tick % scaledRate(8) == 0) {
                spiralAngle += 0.31;
                fire(gamePanel, centerX, y + h / 2.0, spiralAngle, 2.6 * speedMult, -2);
                fire(gamePanel, centerX, y + h / 2.0, spiralAngle + Math.PI, 2.6 * speedMult, -2);
            }
            if (tick % 200 == 100) {
                gamePanel.bossThrowMine(x + 15, y + h, -1.0, 2.4 * speedMult, true);
                gamePanel.bossThrowMine(x + w - 35, y + h, 1.0, 2.4 * speedMult, false);
            }
        }

        if (difficulty == 3 && phase == 2 && tick % 230 == 115) {
            gamePanel.spawnBossLaser(true, 160, 54, 96, 46);
            gamePanel.spawnBossLaser(true, 480, 54, 96, 46);
        }

        if (phase == 3) {
            int laserInterval = difficulty == 3 ? 210 : 330;
            if (tick % laserInterval == 140) {
                int laneOffset = ((tick / laserInterval) % 2 == 0) ? 0 : 75;
                gamePanel.spawnBossLaser(true, 100 + laneOffset, 56, 96, 46);
                gamePanel.spawnBossLaser(true, 310 + (laneOffset == 0 ? 0 : -50), 56, 96, 46);
                gamePanel.spawnBossLaser(true, 520 - laneOffset, 56, 96, 46);
            }
            if (tick % 380 == 220) {
                gamePanel.spawnMinion(centerX - 60, y + h / 2, 4);
                gamePanel.spawnMinion(centerX + 30, y + h / 2, 6);
            }
        }
    }

    void updateEye(GamePanel gamePanel) {
        int cycleLength = (phase == 1 ? 360 : (phase == 2 ? 290 : 235));
        int cycleTick = tick % cycleLength;
        if (cycleTick == cycleLength - 30) {
            gamePanel.explosions.add(new Explosion(x + w / 2.0, y + h / 2.0, 22, new Color(35, 18, 55)));
        }
        if (cycleTick == 0) {
            baseX = 24 + gamePanel.rnd.nextInt(SCREEN_W - w - 48);
            x = baseX;
            gamePanel.explosions.add(new Explosion(x + w / 2.0, y + h / 2.0, 22, new Color(45, 22, 70)));
        }
        if (cycleTick < 30) {
            alpha = cycleTick / 30f;
        } else if (cycleTick > cycleLength - 30) {
            alpha = (cycleLength - cycleTick) / 30f;
        } else {
            alpha = 1f;
        }
        y = 114 + Math.sin(tick * speedMult / 38.0) * 12;
        double centerX = x + w / 2.0;
        double centerY = y + h / 2.0;

        if (alpha >= 1f) {
            int spiralRate = scaledRate(phase == 1 ? 10 : (phase == 2 ? 8 : 7));
            int armCount = (phase == 1 ? 2 : (phase == 2 ? 3 : 4)) + (difficulty >= 3 ? 1 : 0);
            if (tick % spiralRate == 0) {
                spiralAngle += 0.21;
                for (int i = 0; i < armCount; i++) {
                    fire(gamePanel, centerX, centerY, spiralAngle + i * Math.PI * 2 / armCount, 2.55 * speedMult, -3);
                }
            }
            if (tick % scaledRate(105) == 50) {
                double aimAngle = aimAtPlayer(gamePanel, centerX, centerY);
                int spreadHalf = 2 + (difficulty >= 2 ? 1 : 0);
                for (int i = -spreadHalf; i <= spreadHalf; i++) {
                    fire(gamePanel, centerX, centerY, aimAngle + i * 0.14, 3.9 * speedMult, -1);
                }
            }
            if (phase >= 2 && tick % 230 == 115) {
                gamePanel.triggerInkSplat();
            }
            if (difficulty == 3 && phase == 1 && tick % 240 == 120) {
                Player target = gamePanel.nearestTargetPlayer(centerX, centerY);
                double laserX = target != null ? (target.x + Player.WIDTH / 2.0) : (SCREEN_W / 2.0);
                gamePanel.spawnBossLaser(true, laserX, 54, 95, 45);
            }
            int crossLaserInterval = difficulty == 3 ? 165 : 250;
            if (phase >= 2 && tick % crossLaserInterval == 90) {
                Player target = gamePanel.nearestTargetPlayer(centerX, centerY);
                double laserX = target != null ? (target.x + Player.WIDTH / 2.0) : (SCREEN_W / 2.0);
                double laserY = target != null ? (target.y + Player.HEIGHT / 2.0) : (SCREEN_H - 130);
                laserY = Math.max(SCREEN_H / 2.0 + 10, Math.min(SCREEN_H - 65, laserY));
                gamePanel.spawnBossLaser(true, laserX, 58, 95, 45);
                gamePanel.spawnBossLaser(false, laserY, 52, 95, 45);
            }
            if (phase == 3 && tick % 190 == 60) {
                gamePanel.bossThrowMine(centerX - 45, centerY + 20, -1.5, 2.4 * speedMult, true);
                gamePanel.bossThrowMine(centerX + 15, centerY + 20, 1.5, 2.4 * speedMult, true);
            }
        }

        if (phase >= 2 && tick % 290 == 145) {
            gamePanel.spawnMinion(centerX - 55, centerY, 3);
            gamePanel.spawnMinion(centerX + 25, centerY, phase == 3 ? 6 : 3);
        }
    }

    public void draw(Graphics2D graphics, double playerX, double playerY) {
        spriteImg = Sprites.getBoss(type);
        whiteFlashImg = Sprites.getBossWhite(type);
        Composite oldComposite = graphics.getComposite();
        if (alpha < 1f) {
            graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, alpha)));
        }
        if (phase >= 2) {
            int auraAlpha = 30 + (tick % 20) * 3;
            Color auraColor = phase == 3 ? new Color(255, 20, 140, auraAlpha + 20) : new Color(255, 50, 60, auraAlpha);
            graphics.setColor(auraColor);
            graphics.fillOval((int) x - 14, (int) y - 14, w + 28, h + 28);
        }
        if (type == EYE) {
            drawTentacles(graphics);
        }
        graphics.drawImage(spriteImg, (int) x, (int) y, null);
        if (type == EYE) {
            drawIris(graphics, playerX, playerY);
        }
        if (flash > 0) {
            graphics.drawImage(whiteFlashImg, (int) x, (int) y, null);
        }
        graphics.setComposite(oldComposite);
    }

    void drawTentacles(Graphics2D graphics) {
        int tentacleCount = 6;
        int spacing = 18;
        int startOffset = 15;
        for (int i = 0; i < tentacleCount; i++) {
            double baseTentacleX = x + startOffset + i * spacing;
            int segmentCount = 9;
            for (int seg = 0; seg < segmentCount; seg++) {
                double waveOffsetX = Math.sin(tick / 9.0 + i * 1.4 + seg * 0.55) * seg * 2.0;
                int segWidth = Math.max(4, 11 - seg);
                int segX = (int) (baseTentacleX + waveOffsetX);
                int segY = (int) (y + h - 10 + seg * 6);
                graphics.setColor(new Color(135, 38, 120));
                graphics.fillRect(segX, segY, segWidth, 6);
                if (seg % 2 == 1) {
                    graphics.setColor(new Color(235, 165, 215));
                    graphics.fillRect(segX + segWidth - 2, segY + 2, 2, 2);
                }
            }
        }
    }

    void drawIris(Graphics2D graphics, double playerX, double playerY) {
        double centerX = x + w / 2.0;
        double centerY = y + h / 2.0 + 4;
        double deltaX = playerX - centerX;
        double deltaY = playerY - centerY;
        double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY) + 0.01;
        double lookOffsetX = deltaX / distance * 12;
        double lookOffsetY = deltaY / distance * 7;
        Color irisColor = phase == 1 ? new Color(255, 195, 45) : (phase == 2 ? new Color(255, 100, 40) : new Color(255, 30, 75));
        pixelCircle(graphics, centerX + lookOffsetX, centerY + lookOffsetY, 3, irisColor);
        graphics.setColor(new Color(15, 5, 20));
        graphics.fillRect((int) (centerX + lookOffsetX) - 2, (int) (centerY + lookOffsetY) - 11, 5, 22);
        graphics.setColor(Color.WHITE);
        graphics.fillRect((int) (centerX + lookOffsetX) - 9, (int) (centerY + lookOffsetY) - 9, 5, 5);
    }

    void pixelCircle(Graphics2D graphics, double centerX, double centerY, int gridRadius, Color circleColor) {
        graphics.setColor(circleColor);
        for (int i = -gridRadius; i <= gridRadius; i++) {
            for (int j = -gridRadius; j <= gridRadius; j++) {
                if (i * i + j * j <= gridRadius * gridRadius + gridRadius) {
                    graphics.fillRect((int) centerX + i * 5 - 2, (int) centerY + j * 5 - 2, 5, 5);
                }
            }
        }
    }
}
