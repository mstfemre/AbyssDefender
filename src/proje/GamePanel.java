package proje;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.Timer;

public class GamePanel extends JPanel implements ActionListener, KeyListener, MouseListener, MouseMotionListener, FocusListener {

    public static final int CLASSIC = 1;
    public static final int ENDLESS = 2;

    public static final int MINEFIELD_SECONDS = 20;
    public static final boolean MINEFIELD_AFTER_EVERY_WAVE = true;

    public static boolean autoFire = false;

    static final int W = GalaxyDefender.W;
    static final int H = GalaxyDefender.H;

    GalaxyDefender frame;
    Random rnd = new Random();
    Ocean stars = new Ocean();

    Timer gameTimer = new Timer(GalaxyDefender.webMode ? 32 : 16, this);
    Timer alienShootTimer = new Timer(1000, this);
    Timer speedTimer = new Timer(15000, this);

    boolean[] rawKeys = new boolean[1024];

    int playerCount = 1;
    int ship1Index = 0;
    int ship2Index = 1;
    Player[] players = new Player[0];

    ArrayList<Bullet> bullets = new ArrayList<Bullet>();
    ArrayList<Bullet> enemyBullets = new ArrayList<Bullet>();
    ArrayList<Alien> aliens = new ArrayList<Alien>();
    ArrayList<Asteroid> asteroids = new ArrayList<Asteroid>();
    ArrayList<Mine> mines = new ArrayList<Mine>();
    ArrayList<Explosion> explosions = new ArrayList<Explosion>();
    ArrayList<Popup> popups = new ArrayList<Popup>();
    ArrayList<PowerUp> powerUps = new ArrayList<PowerUp>();

    // xpOrbs elemanlari:     {x, y, vx, vy, xpDegeri}
    ArrayList<double[]> xpOrbs = new ArrayList<double[]>();
    // shockRings elemanlari: {merkezX, merkezY, suAnkiYaricap, hedefYaricap, kalanOmur}
    ArrayList<double[]> shockRings = new ArrayList<double[]>();
    // inkSplats elemanlari:  {merkezX, merkezY, yaricap, kalanOmur}
    ArrayList<double[]> inkSplats = new ArrayList<double[]>();
    // bossLasers elemanlari: {dikeyMi(1=dikey,0=yatay), konum, kalinlik, uyariSuresi, aktifSure, maxAktifSure}
    ArrayList<double[]> bossLasers = new ArrayList<double[]>();

    int mode;
    int difficulty; // 0=EASY, 1=NORMAL, 2=HARD, 3=INSANE
    double enemyHpMult = 1.0;
    double enemyDmgMult = 1.0;
    double playerDmgMult = 1.0;
    double speedMult = 1.0; // >1 only on INSANE

    int score, highScore, level, frames;
    int bannerTime;
    int controlHintTimer = 0;
    int shake, flash, whiteFlash, fade, novaTime;
    double novaX, novaY;
    Color novaColor = new Color(190, 120, 255);
    String banner = "";
    String subBanner = "";
    String overReason = "";
    boolean paused, gameOver, newRecord;

    int chapter, wave;
    int subWave = 1;
    int subWavesTotal = 1;
    Chapter chap;
    Boss boss;
    int bossWarning, bossDying, diveTimer;
    boolean chapterClear, victory;

    boolean inMinefieldTransition = false;
    int minefieldTimer = 0;

    int slowTime;
    boolean bombing;

    double alienDir, alienSpeed;
    double distance, rockSpeed;
    int spawnInterval, spawnCounter, bonus;

    // Shared Team XP & Level-Up State
    int teamLevel = 1;
    int teamXp = 0;
    int xpToNext = 135;
    boolean levelUpActive = false;
    int levelUpLockTimer = 0;
    int levelUpFinishTimer = 0;

    int[][] playerCardChoices = new int[2][3];
    int[] playerCardCursor = new int[]{1, 1};
    boolean[] playerCardConfirmed = new boolean[]{false, false};
    Rectangle[] soloCardRects = new Rectangle[3];
    Rectangle[][] coopCardRects = new Rectangle[2][3];

    PixelButton restartButton;
    PixelButton nextButton;
    PixelButton menuButton;
    PixelButton resumeButton;
    PixelButton quitButton;

    Font tinyFont = new Font(Font.MONOSPACED, Font.BOLD, 11);
    Font smallFont = new Font(Font.MONOSPACED, Font.BOLD, 14);
    Font hudFont = new Font(Font.MONOSPACED, Font.BOLD, 22);
    Font clearFont = new Font(Font.MONOSPACED, Font.BOLD, 34);
    Font bigFont = new Font(Font.MONOSPACED, Font.BOLD, 46);
    Color cyan = new Color(90, 230, 255);
    Color green = new Color(140, 255, 120);
    Color gold = new Color(255, 210, 70);
    Color red = new Color(255, 70, 70);

    public GamePanel(GalaxyDefender frame) {
        this.frame = frame;
        setPreferredSize(new Dimension(W, H));
        setBackground(Color.BLACK);
        setLayout(null);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);
        addFocusListener(this);

        for (int i = 0; i < 3; i++) {
            soloCardRects[i] = new Rectangle(32 + i * 196, 205, 184, 265);
            coopCardRects[0][i] = new Rectangle(32 + i * 196, 108, 184, 232);
            coopCardRects[1][i] = new Rectangle(32 + i * 196, 414, 184, 232);
        }

        restartButton = addButton("RETRY", W / 2 - 170, 468);
        nextButton = addButton("NEXT CHAPTER", W / 2 - 170, 468);
        menuButton = addButton("MENU", W / 2 + 10, 468);
        resumeButton = addButton("RESUME", W / 2 - 170, 380);
        quitButton = addButton("MENU", W / 2 + 10, 380);
    }

    PixelButton addButton(String text, int x, int y) {
        PixelButton b = new PixelButton(text, 17, cyan);
        b.setBounds(x, y, 160, 46);
        b.addActionListener(this);
        b.setVisible(false);
        add(b);
        return b;
    }

    public boolean hasPlayers() {
        return players != null && players.length > 0 && players[0] != null;
    }

    public Player nearestPlayer(double fx, double fy) {
        Player best = null;
        double bestDist = Double.MAX_VALUE;
        for (Player p : players) {
            if (p != null && p.isAlive()) {
                double px = p.x + Player.WIDTH / 2.0;
                double py = p.y + Player.HEIGHT / 2.0;
                double d = (px - fx) * (px - fx) + (py - fy) * (py - fy);
                if (d < bestDist) {
                    bestDist = d;
                    best = p;
                }
            }
        }
        if (best == null && hasPlayers()) {
            return players[0];
        }
        return best;
    }

    public Player nearestTargetPlayer(double fx, double fy) {
        Player best = null;
        double bestDist = Double.MAX_VALUE;
        for (Player p : players) {
            if (p != null && p.isAlive() && !p.stealthOn()) {
                double px = p.x + Player.WIDTH / 2.0;
                double py = p.y + Player.HEIGHT / 2.0;
                double d = (px - fx) * (px - fx) + (py - fy) * (py - fy);
                if (d < bestDist) {
                    bestDist = d;
                    best = p;
                }
            }
        }
        return best != null ? best : nearestPlayer(fx, fy);
    }

    Player getPartner(Player p) {
        if (playerCount < 2) {
            return null;
        }
        return p.index == 0 ? players[1] : players[0];
    }

    void setupDifficultyMultipliers() {
        if (difficulty == 0) { // EASY
            enemyHpMult = 0.70;
            enemyDmgMult = 0.50;
            playerDmgMult = 1.15;
            speedMult = 1.0;
        } else if (difficulty == 1) { // NORMAL
            enemyHpMult = 0.90;
            enemyDmgMult = 0.78;
            playerDmgMult = 1.00;
            speedMult = 1.0;
        } else if (difficulty == 2) { // HARD
            enemyHpMult = 1.28;
            enemyDmgMult = 1.12;
            playerDmgMult = 0.95;
            speedMult = 1.0;
        } else { // INSANE
            enemyHpMult = 1.75;
            enemyDmgMult = 1.38;
            playerDmgMult = 0.90;
            speedMult = 1.28;
        }
    }

    public void start(int m, int d, int s1, int ch) {
        start(m, d, s1, (s1 + 1) % 4, 1, ch);
    }

    public void start(int m, int d, int s1, int s2, int pCount, int ch) {
        mode = m;
        difficulty = d;
        ship1Index = s1;
        ship2Index = s2;
        playerCount = pCount;
        chapter = ch;
        setupDifficultyMultipliers();

        score = 0;
        teamLevel = 1;
        teamXp = 0;
        xpToNext = playerCount == 2 ? 185 : 135;

        players = new Player[playerCount];
        if (playerCount == 1) {
            players[0] = new Player(0, ShipType.ALL[s1], W / 2.0 - Player.WIDTH / 2.0, H - 110);
        } else {
            players[0] = new Player(0, ShipType.ALL[s1], W / 2.0 - 95, H - 110);
            players[1] = new Player(1, ShipType.ALL[s2], W / 2.0 + 50, H - 110);
        }
        highScore = HighScore.get(mode);
        newRecord = false;
        KeyCombo.used = KeyCombo.guard;
        begin(false);
    }

    void nextChapter() {
        chapter++;
        begin(true);
    }

    void begin(boolean keepPlayers) {
        Arrays.fill(rawKeys, false);
        if (keepPlayers) {
            if (playerCount == 1) {
                players[0].resetForChapter(W / 2.0 - Player.WIDTH / 2.0, H - 110);
            } else {
                players[0].resetForChapter(W / 2.0 - 95, H - 110);
                players[1].resetForChapter(W / 2.0 + 50, H - 110);
            }
        }
        bullets.clear();
        enemyBullets.clear();
        aliens.clear();
        asteroids.clear();
        mines.clear();
        explosions.clear();
        popups.clear();
        powerUps.clear();
        xpOrbs.clear();
        shockRings.clear();
        inkSplats.clear();
        bossLasers.clear();

        slowTime = 0;
        bombing = false;
        levelUpActive = false;
        levelUpLockTimer = 0;
        levelUpFinishTimer = 0;
        inMinefieldTransition = false;
        minefieldTimer = 0;

        level = 1;
        wave = 1;
        subWave = 1;
        frames = 0;
        shake = 0;
        flash = 0;
        whiteFlash = 0;
        novaTime = 0;
        fade = 255;
        boss = null;
        bossWarning = 0;
        bossDying = 0;
        diveTimer = 0;
        chapterClear = false;
        victory = false;
        paused = false;
        gameOver = false;
        controlHintTimer = playerCount == 2 ? 480 : 240;

        restartButton.setVisible(false);
        nextButton.setVisible(false);
        menuButton.setVisible(false);
        resumeButton.setVisible(false);
        quitButton.setVisible(false);

        alienShootTimer.stop();
        speedTimer.stop();

        if (mode == CLASSIC) {
            chap = Chapter.ALL[chapter];
            stars.setTheme(chap.getColor());
            distance = chapter * 600;
            subWave = 1;
            subWavesTotal = computeSubWavesTotal();
            createWave();
            alienShootTimer.setDelay(shootDelay());
            alienShootTimer.start();
            showBanner("CHAPTER " + (chapter + 1), chap.getTitle(), 170);
            Sound.music("battle" + chapter);
        } else {
            stars.setTheme(null);
            distance = 0;
            rockSpeed = (2.6 + difficulty * 0.45) * speedMult;
            spawnInterval = Math.max(7, 19 - difficulty * 4);
            spawnCounter = 0;
            bonus = 0;
            speedTimer.start();
            showBanner("DIVE DEEP!", "", 100);
            Sound.music("endless");
        }
        gameTimer.start();
    }

    int computeSubWavesTotal() {
        // Wave sub-parts grow directly by Chapter: Ch1=1, Ch2=2, Ch3=2-3, Ch4=3!
        if (chapter == 0) {
            return 1;
        }
        if (chapter == 1) {
            return 2;
        }
        if (chapter == 2) {
            return difficulty >= 2 ? 3 : 2;
        }
        return 3;
    }

    public void stop() {
        Arrays.fill(rawKeys, false);
        Sound.setDuck(false);
        gameTimer.stop();
        alienShootTimer.stop();
        speedTimer.stop();
    }

    void showBanner(String text, String sub, int time) {
        banner = text;
        subBanner = sub;
        bannerTime = time;
    }

    int stage() {
        return chapter * 3 + wave;
    }

    void createWave() {
        aliens.clear();
        String[] baseRows = chap.waves[wave - 1];
        double chapterHpScale = enemyHpMult;

        // Increase columns in later chapters / subwaves so creature counts grow!
        int extraCols = Math.min(2, (chapter >= 2 ? 1 : 0) + (subWave >= 2 && difficulty >= 2 ? 1 : 0));
        int totalCols = baseRows[0].length() + extraCols;
        int colStep = totalCols >= 10 ? 54 : (totalCols == 9 ? 58 : 60);
        int startX = (W - (totalCols - 1) * colStep - Alien.WIDTH) / 2;

        for (int r = 0; r < baseRows.length; r++) {
            String row = baseRows[r];
            for (int c = 0; c < totalCols; c++) {
                char k;
                if (c < row.length()) {
                    k = row.charAt(c);
                } else {
                    k = row.charAt(c % row.length());
                }
                if (k != '.') {
                    int type = k - '0';
                    if (subWave >= 2 && type <= 2 && (r + c + subWave) % 5 == 0) {
                        type = chapter >= 2 ? 6 : 3;
                    }
                    aliens.add(new Alien(startX + c * colStep, 92 + r * 42, type, chapterHpScale));
                }
            }
        }
        // Add an extra reinforcement vanguard row on part 3
        if (subWave == 3 && baseRows.length < 5) {
            int r = baseRows.length;
            int vanguardType = chapter >= 2 ? 5 : 3;
            for (int c = 1; c < totalCols - 1; c += 2) {
                aliens.add(new Alien(startX + c * colStep, 92 + r * 42, vanguardType, chapterHpScale));
            }
        }

        alienDir = 1;
        alienSpeed = (chap.speed + 0.10 * (wave - 1) + 0.06 * (subWave - 1)) * speedMult;
        diveTimer = 0;
    }

    int shootDelay() {
        int base = difficulty == 0 ? 1350 : (difficulty == 1 ? 1100 : (difficulty == 2 ? 860 : 660));
        int d = base - (stage() - 1) * 45;
        return Math.max(260, d);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == gameTimer) {
            update();
            if (GalaxyDefender.webMode) {
                update();
            }
            repaint();
        } else if (e.getSource() == alienShootTimer) {
            alienShoot();
        } else if (e.getSource() == speedTimer) {
            speedUp();
        } else if (e.getSource() == restartButton) {
            start(mode, difficulty, ship1Index, ship2Index, playerCount, mode == CLASSIC ? chapter : 0);
        } else if (e.getSource() == nextButton) {
            nextChapter();
        } else if (e.getSource() == menuButton || e.getSource() == quitButton) {
            frame.showMenu();
        } else if (e.getSource() == resumeButton) {
            togglePause();
        }
        requestFocusInWindow();
    }

    boolean isKeyDown(int code) {
        return code >= 0 && code < rawKeys.length && rawKeys[code];
    }

    void syncPlayerInputs() {
        if (!hasPlayers()) {
            return;
        }
        if (playerCount == 1) {
            Player p1 = players[0];
            p1.left = isKeyDown(KeyEvent.VK_A) || isKeyDown(KeyEvent.VK_LEFT);
            p1.right = isKeyDown(KeyEvent.VK_D) || isKeyDown(KeyEvent.VK_RIGHT);
            p1.up = isKeyDown(KeyEvent.VK_W) || isKeyDown(KeyEvent.VK_UP);
            p1.down = isKeyDown(KeyEvent.VK_S) || isKeyDown(KeyEvent.VK_DOWN);
            p1.fire = autoFire || isKeyDown(KeyEvent.VK_SPACE) || isKeyDown(KeyEvent.VK_F) || isKeyDown(KeyEvent.VK_ENTER);
        } else {
            Player p1 = players[0];
            Player p2 = players[1];
            p1.left = isKeyDown(KeyEvent.VK_A);
            p1.right = isKeyDown(KeyEvent.VK_D);
            p1.up = isKeyDown(KeyEvent.VK_W);
            p1.down = isKeyDown(KeyEvent.VK_S);
            p1.fire = autoFire || isKeyDown(KeyEvent.VK_SPACE) || isKeyDown(KeyEvent.VK_F);

            p2.left = isKeyDown(KeyEvent.VK_LEFT);
            p2.right = isKeyDown(KeyEvent.VK_RIGHT);
            p2.up = isKeyDown(KeyEvent.VK_UP);
            p2.down = isKeyDown(KeyEvent.VK_DOWN);
            p2.fire = autoFire || isKeyDown(KeyEvent.VK_ENTER) || isKeyDown(KeyEvent.VK_NUMPAD0) || isKeyDown(KeyEvent.VK_J);
        }
    }

    void update() {
        if (paused) {
            return;
        }
        if (levelUpActive) {
            stars.update(0.3);
            if (levelUpLockTimer > 0) {
                levelUpLockTimer--;
            }
            if (levelUpFinishTimer > 0) {
                levelUpFinishTimer--;
                if (levelUpFinishTimer == 0) {
                    finalizeLevelUp();
                }
            }
            return;
        }

        syncPlayerInputs();

        if (fade > 0) {
            fade = Math.max(0, fade - 12);
        }
        if (controlHintTimer > 0) {
            controlHintTimer--;
        }
        if ((mode == ENDLESS || inMinefieldTransition) && !gameOver) {
            stars.update(1 + Math.max(1.2, rockSpeed) / 2);
        } else {
            stars.update(1);
        }
        for (int i = explosions.size() - 1; i >= 0; i--) {
            if (!explosions.get(i).update()) {
                explosions.remove(i);
            }
        }
        for (int i = popups.size() - 1; i >= 0; i--) {
            if (!popups.get(i).update()) {
                popups.remove(i);
            }
        }
        for (int i = shockRings.size() - 1; i >= 0; i--) {
            double[] sr = shockRings.get(i);
            sr[2] += (sr[3] - sr[2]) * 0.22;
            sr[4]--;
            if (sr[4] <= 0) {
                shockRings.remove(i);
            }
        }
        for (int i = inkSplats.size() - 1; i >= 0; i--) {
            inkSplats.get(i)[3]--;
            if (inkSplats.get(i)[3] <= 0) {
                inkSplats.remove(i);
            }
        }
        if (bannerTime > 0) {
            bannerTime--;
        }
        if (shake > 0) {
            shake--;
        }
        if (flash > 0) {
            flash--;
        }
        if (whiteFlash > 0) {
            whiteFlash--;
        }
        if (novaTime > 0) {
            novaTime--;
        }
        if (gameOver || chapterClear) {
            return;
        }

        frames++;
        if (slowTime > 0) {
            slowTime--;
        }

        for (Player p : players) {
            updateSinglePlayer(p);
        }
        updateCoopRevive();
        updatePowerUps();
        updateXpOrbs();
        updateBossLasers();

        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet b = bullets.get(i);
            b.update();
            if (b.skillBomb && b.tick >= 34) {
                bullets.remove(i);
                explodePlayerBomb(b);
                continue;
            }
            if (b.isOut()) {
                bullets.remove(i);
            }
        }

        if (mode == CLASSIC) {
            updateClassic();
        } else {
            updateEndless();
        }

        checkLevelUpTrigger();
    }

    void updateSinglePlayer(Player p) {
        if (p.downed) {
            p.pushTrail();
            return;
        }
        movePlayer(p);

        if (p.eTimer > 0) {
            p.eTimer--;
        }
        if (p.qTimer > 0) {
            p.qTimer--;
        }
        if (p.eCooldown > 0) {
            p.eCooldown--;
            if (p.eCooldown == 0) {
                popups.add(new Popup(p.x + Player.WIDTH / 2, p.y - 8, "E READY", p.type.color));
                Sound.play("ready");
            }
        }
        if (p.qCooldown > 0) {
            p.qCooldown--;
            if (p.qCooldown == 0) {
                popups.add(new Popup(p.x + Player.WIDTH / 2, p.y - 8, "Q READY", p.type.color));
                Sound.play("ready");
            }
        }
        if (p.fireCooldown > 0) {
            p.fireCooldown--;
        }
        if (p.fire && p.fireCooldown == 0) {
            shoot(p);
        }
        if (p.invincible > 0) {
            p.invincible--;
        }

        if (p.multiShotTime > 0) {
            p.multiShotTime--;
        }
        if (p.speedBootTime > 0) {
            p.speedBootTime--;
        }
        if (p.halfShieldTime > 0) {
            p.halfShieldTime--;
        }
        if (p.fastBulletTime > 0) {
            p.fastBulletTime--;
        }
        if (p.magnetTime > 0) {
            p.magnetTime--;
        }

        int regInt = p.getRegenIntervalFrames();
        if (regInt > 0) {
            p.regenTick++;
            if (p.regenTick >= regInt) {
                p.regenTick = 0;
                if (p.hp < p.maxHp) {
                    p.heal(5);
                    popups.add(new Popup(p.x + Player.WIDTH / 2, p.y - 6, "+5 HP", green));
                }
            }
        }
    }

    void updateCoopRevive() {
        if (playerCount < 2) {
            return;
        }
        for (Player p : players) {
            if (p.downed) {
                Player ally = getPartner(p);
                if (ally != null && ally.isAlive()) {
                    double dx = (p.x + Player.WIDTH / 2.0) - (ally.x + Player.WIDTH / 2.0);
                    double dy = (p.y + Player.HEIGHT / 2.0) - (ally.y + Player.HEIGHT / 2.0);
                    if (dx * dx + dy * dy <= 75 * 75) {
                        p.reviveProgress += 2;
                        if (p.reviveProgress >= Player.REVIVE_NEEDED) {
                            p.downed = false;
                            p.reviveProgress = 0;
                            p.hp = Math.max(25, p.maxHp * 35 / 100);
                            p.displayHp = p.hp;
                            p.invincible = 120;
                            popups.add(new Popup(p.x + Player.WIDTH / 2, p.y - 12, "P" + (p.index + 1) + " REVIVED!", green));
                            Sound.play("revive");
                        }
                    } else if (p.reviveProgress > 0) {
                        p.reviveProgress--;
                    }
                }
            }
        }
    }

    void movePlayer(Player p) {
        double dx = 0;
        double dy = 0;
        if (p.left) {
            dx -= 1;
        }
        if (p.right) {
            dx += 1;
        }
        if (p.up) {
            dy -= 1;
        }
        if (p.down) {
            dy += 1;
        }
        if (dx != 0 && dy != 0) {
            dx *= 0.7071;
            dy *= 0.7071;
        }
        double sp = p.getSpeed();
        if (p.dashTime > 0) {
            double k = p.dashTime / (double) Player.DASH_TIME;
            p.x += p.dashDX * 15 * k + dx * sp * 0.3;
            p.y += p.dashDY * 15 * k + dy * sp * 0.3;
            p.dashTime--;
        } else {
            p.x += dx * sp;
            p.y += dy * sp;
        }
        p.pushTrail();
        if (dx > 0) {
            p.lastDirX = 1;
        } else if (dx < 0) {
            p.lastDirX = -1;
        }
        p.moveY = dy < 0 ? -1 : (dy > 0 ? 1 : 0);

        int minY = (mode == CLASSIC && !inMinefieldTransition && boss == null) ? H / 2 - 40 : 125;
        p.x = Math.max(5, Math.min(W - Player.WIDTH - 5, p.x));
        p.y = Math.max(minY, Math.min(H - Player.HEIGHT - 34, p.y));
    }

    void shoot(Player p) {
        ShipType ship = p.type;
        double delayD = ship.fireDelay / p.getFireRateMult();
        int delay = Math.max(3, (int) Math.round(delayD));

        int style = ship.weapon;
        if (ship.id == ShipType.SHIP_BALANCED && p.eTimer > 0) {
            style = 4;
        }

        double bSpeed = p.getBulletSpeed();
        int dmg = Math.max(1, (int) Math.round(ship.baseDamage * p.getDamageMult() * playerDmgMult));
        int baseCount = ship.weapon == ShipType.TWIN ? 2 : 1;
        int totalBullets = baseCount + p.getExtraBullets();

        double cx = p.x + Player.WIDTH / 2.0;
        double top = p.y - 8;

        if (totalBullets == 1) {
            spawnPlayerShot(p, cx, top, 0, -bSpeed, style, dmg);
        } else if (totalBullets == 2) {
            spawnPlayerShot(p, p.x + 10, top + 4, 0, -bSpeed, style, dmg);
            spawnPlayerShot(p, p.x + Player.WIDTH - 10, top + 4, 0, -bSpeed, style, dmg);
        } else {
            // Fan out 3+ stacked projectiles cleanly!
            double maxSpread = Math.min(0.44, 0.11 * (totalBullets - 1));
            for (int i = 0; i < totalBullets; i++) {
                double frac = (double) i / (totalBullets - 1) - 0.5; // -0.5 .. +0.5
                double ang = -Math.PI / 2.0 + frac * maxSpread * 2.0;
                double ox = frac * Math.min(26, totalBullets * 6);
                spawnPlayerShot(p, cx + ox, top + Math.abs(frac) * 8, Math.cos(ang) * bSpeed, Math.sin(ang) * bSpeed, style, dmg);
            }
        }

        p.fireCooldown = delay;
        if (style == 4) {
            Sound.play("shoot4");
        } else if (style == 5) {
            Sound.play("shoot2");
        } else {
            Sound.play("shoot" + Math.min(3, ship.weapon));
        }
    }

    void spawnPlayerShot(Player p, double cx, double y, double vx, double vy, int style, int dmg) {
        Bullet b = new Bullet(cx, y, vx, vy, style);
        b.ownerIndex = p.index;
        b.damage = dmg;
        if (style == ShipType.TORPEDO) {
            b.explosive = true;
            b.blastRadius = (p.type.id == ShipType.SHIP_SIEGE && p.eTimer > 0) ? 105 : 75;
        }
        bullets.add(b);
    }

    // E Skill for each of the 5 ships (all base 15s CD)
    void useESkill(Player p) {
        if (gameOver || paused || chapterClear || levelUpActive || !p.isAlive() || p.eCooldown > 0) {
            return;
        }
        ShipType ship = p.type;
        p.eCooldown = p.getSkillMaxCooldown();
        p.eTimer = ship.eDuration;
        popups.add(new Popup(p.x + Player.WIDTH / 2, p.y - 10, ship.getEName() + "!", ship.color));

        if (ship.id == ShipType.SHIP_SIPHON) {
            // Ship 4 E: Launch forward AoE bomb!
            Bullet bomb = new Bullet(p.x + Player.WIDTH / 2.0, p.y - 10, 0, -7.5, 6);
            bomb.ownerIndex = p.index;
            bomb.damage = (int) Math.round(95 * p.getDamageMult());
            bullets.add(bomb);
            Sound.play("shoot2");
        } else if (ship.id == ShipType.SHIP_TANK) {
            // Ship 3 E: 50% Armor active for 6s (handled via p.eTimer > 0 in hasHalfDamageShield)
            Sound.play("ab2");
        } else if (ship.id == ShipType.SHIP_STEALTH) {
            // Ship 2 E: Speed + Fire boost
            Sound.play("ab0");
        } else if (ship.id == ShipType.SHIP_SIEGE) {
            // Ship 5 E: +65% Damage & Blast Surge
            Sound.play("ab0");
        } else {
            // Ship 1 E: Multishot Volley Burst
            Sound.play("ab0");
        }
    }

    // Q Skill for each of the 5 ships (all base 15s CD)
    void useQSkill(Player p) {
        if (gameOver || paused || chapterClear || levelUpActive || !p.isAlive() || p.qCooldown > 0) {
            return;
        }
        ShipType ship = p.type;
        p.qCooldown = p.getSkillMaxCooldown();
        p.qTimer = ship.qDuration;
        popups.add(new Popup(p.x + Player.WIDTH / 2, p.y - 10, ship.getQName() + "!", ship.color));

        if (ship.id == ShipType.SHIP_BALANCED) {
            // Ship 1 Q: Directional Dash + 2.5s agility boost
            double dx = (p.right ? 1 : 0) - (p.left ? 1 : 0);
            double dy = (p.down ? 1 : 0) - (p.up ? 1 : 0);
            if (dx == 0 && dy == 0) {
                dx = p.lastDirX;
            }
            double l = Math.sqrt(dx * dx + dy * dy);
            p.dashDX = dx / l;
            p.dashDY = dy / l;
            p.dashTime = Player.DASH_TIME;
            Sound.play("dash");
        } else if (ship.id == ShipType.SHIP_STEALTH) {
            // Ship 2 Q: 3s Invisible Stealth
            Sound.play("ab1");
        } else if (ship.id == ShipType.SHIP_TANK) {
            // Ship 3 Q: 3 Zero-Damage Hit Shield charges
            p.hitShieldCharges = Math.min(6, Math.max(3, p.hitShieldCharges + 3));
            Sound.play("ab2");
        } else if (ship.id == ShipType.SHIP_SIPHON) {
            // Ship 4 Q: Time Dilation (4.5s slow)
            slowTime = Math.max(slowTime, ship.qDuration);
            Sound.play("sonar");
        } else if (ship.id == ShipType.SHIP_SIEGE) {
            // Ship 5 Q: Radial Shockwave clearing bullets + 6s full-screen Magnet
            Sound.play("sonar");
            radialPulseBlast(p, 210, 55, true);
        }
    }

    void radialPulseBlast(Player p, double rad, int dmg, boolean clearShots) {
        double cx = p.x + Player.WIDTH / 2.0;
        double cy = p.y + Player.HEIGHT / 2.0;
        novaX = cx;
        novaY = cy;
        novaColor = p.type.color;
        novaTime = 36;
        shake = 11;

        if (clearShots) {
            for (int i = enemyBullets.size() - 1; i >= 0; i--) {
                Bullet eb = enemyBullets.get(i);
                double dx = eb.x - cx;
                double dy = eb.y - cy;
                if (dx * dx + dy * dy <= rad * rad) {
                    explosions.add(new Explosion(eb.x, eb.y, 4, p.type.color));
                    enemyBullets.remove(i);
                }
            }
        }
        for (int j = aliens.size() - 1; j >= 0; j--) {
            Alien a = aliens.get(j);
            double dx = (a.x + Alien.WIDTH / 2.0) - cx;
            double dy = (a.y + Alien.HEIGHT / 2.0) - cy;
            if (dx * dx + dy * dy <= rad * rad && a.hit(dmg)) {
                killAlien(j, p.index);
            }
        }
        for (int j = asteroids.size() - 1; j >= 0; j--) {
            Asteroid a = asteroids.get(j);
            double dx = (a.x + a.px / 2.0) - cx;
            double dy = (a.y + a.px / 2.0) - cy;
            if (dx * dx + dy * dy <= rad * rad && a.hit(dmg)) {
                breakAsteroid(j, p.index);
            }
        }
        for (int j = mines.size() - 1; j >= 0; j--) {
            Mine m = mines.get(j);
            double dx = (m.x + Mine.SIZE / 2.0) - cx;
            double dy = (m.y + Mine.SIZE / 2.0) - cy;
            if (dx * dx + dy * dy <= rad * rad) {
                detonateMine(j, p.index, 0);
            }
        }
        if (boss != null && bossDying == 0) {
            double dx = (boss.x + boss.w / 2.0) - cx;
            double dy = (boss.y + boss.h / 2.0) - cy;
            if (dx * dx + dy * dy <= (rad + 50) * (rad + 50) && boss.hit(dmg + 25)) {
                bossDefeated();
            }
        }
    }

    void explodePlayerBomb(Bullet b) {
        double cx = b.x + b.width / 2.0;
        double cy = b.y + b.height / 2.0;
        double rad = b.blastRadius;
        shockRings.add(new double[]{cx, cy, 8, rad, 18});
        explosions.add(new Explosion(cx, cy, b.skillBomb ? 24 : 14, null));
        Sound.play(b.skillBomb ? "mineboom" : "explode");
        if (b.skillBomb) {
            shake = Math.max(shake, 10);
        }
        int splash = b.skillBomb ? b.damage : Math.max(10, b.damage * 2 / 3);
        for (int j = aliens.size() - 1; j >= 0; j--) {
            Alien a = aliens.get(j);
            double dx = (a.x + Alien.WIDTH / 2.0) - cx;
            double dy = (a.y + Alien.HEIGHT / 2.0) - cy;
            if (dx * dx + dy * dy <= rad * rad && a.hit(splash)) {
                killAlien(j, b.ownerIndex);
            }
        }
        for (int j = asteroids.size() - 1; j >= 0; j--) {
            Asteroid a = asteroids.get(j);
            double dx = (a.x + a.px / 2.0) - cx;
            double dy = (a.y + a.px / 2.0) - cy;
            if (dx * dx + dy * dy <= rad * rad && a.hit(splash)) {
                breakAsteroid(j, b.ownerIndex);
            }
        }
        if (b.skillBomb && boss != null && bossDying == 0) {
            double dx = (boss.x + boss.w / 2.0) - cx;
            double dy = (boss.y + boss.h / 2.0) - cy;
            if (dx * dx + dy * dy <= (rad + 40) * (rad + 40) && boss.hit(splash)) {
                bossDefeated();
            }
        }
    }

    public void spawnBossLaser(boolean vertical, double pos, double thickness, int warnFrames, int activeFrames) {
        int adjWarn = difficulty == 0 ? warnFrames + 20 : (difficulty == 1 ? warnFrames : (difficulty == 2 ? Math.max(48, warnFrames - 24) : Math.max(38, warnFrames - 36)));
        double adjThick = difficulty == 0 ? thickness * 0.85 : (difficulty == 1 ? thickness : (difficulty == 2 ? thickness * 1.18 : thickness * 1.32));
        bossLasers.add(new double[]{vertical ? 1 : 0, pos, adjThick, adjWarn, activeFrames, activeFrames});
        Sound.play("sonar");
    }

    public void bossThrowMine(double x, double y, double vx, double vy, boolean mag) {
        mines.add(new Mine(Math.max(12, Math.min(W - Mine.SIZE - 12, x)), y, vx, vy, mag));
    }

    void updateBossLasers() {
        for (int i = bossLasers.size() - 1; i >= 0; i--) {
            double[] ls = bossLasers.get(i);
            if (ls[3] > 0) {
                ls[3]--;
                if (ls[3] == 0) {
                    shake = Math.max(shake, 14);
                    Sound.play("ab3");
                }
            } else if (ls[4] > 0) {
                ls[4]--;
                boolean vert = ls[0] == 1;
                int thick = (int) ls[2];
                Rectangle beamRect = vert
                        ? new Rectangle((int) (ls[1] - thick / 2.0), 0, thick, H)
                        : new Rectangle(0, (int) (ls[1] - thick / 2.0), W, thick);
                for (Player p : players) {
                    if (p.isAlive() && p.canBeHit() && beamRect.intersects(p.hitBox())) {
                        // Fixed moderate damage (no one-shot); difficulty scales dodge difficulty + damage
                        playerHit(p, 22, true);
                    }
                }
                if (ls[4] <= 0) {
                    bossLasers.remove(i);
                }
            }
        }
    }

    void startMinefieldTransition() {
        inMinefieldTransition = true;
        minefieldTimer = MINEFIELD_SECONDS * 60;
        alienShootTimer.stop();
        enemyBullets.clear();
        bossLasers.clear();
        asteroids.clear();
        mines.clear();
        // Faster and MUCH denser rocks & mines scaling by chapter & difficulty!
        rockSpeed = (2.7 + chapter * 0.42 + difficulty * 0.38) * speedMult;
        int baseInt = difficulty == 0 ? 18 : (difficulty == 1 ? 13 : (difficulty == 2 ? 10 : 7));
        spawnInterval = Math.max(6, baseInt - chapter);
        spawnCounter = 0;
        showBanner("MINEFIELD!",
                MINEFIELD_SECONDS + "s - SHATTER ROCKS & DODGE MINES", 115);
        Sound.play("wave");
    }

    void finishMinefieldTransition() {
        inMinefieldTransition = false;
        for (Asteroid a : asteroids) {
            explosions.add(new Explosion(a.x + a.px / 2, a.y + a.px / 2, 7, a.getColor()));
        }
        for (Mine m : mines) {
            explosions.add(new Explosion(m.x + Mine.SIZE / 2, m.y + Mine.SIZE / 2, 7, null));
        }
        asteroids.clear();
        mines.clear();
        reviveDownedAfterWave();
        if (wave < 3) {
            wave++;
            subWave = 1;
            subWavesTotal = computeSubWavesTotal();
            createWave();
            alienShootTimer.setDelay(shootDelay());
            alienShootTimer.start();
            String sub = subWavesTotal > 1 ? ("PART 1 / " + subWavesTotal) : "";
            showBanner("WAVE " + wave, sub, 100);
        } else {
            triggerBossWarning();
        }
    }

    void triggerBossWarning() {
        bossWarning = 170;
        Sound.music(null);
        Sound.play("sonar");
    }

    void reviveDownedAfterWave() {
        if (playerCount < 2) {
            return;
        }
        for (Player p : players) {
            if (p.downed) {
                p.downed = false;
                p.reviveProgress = 0;
                p.hp = Math.max(20, p.maxHp * 30 / 100);
                p.displayHp = p.hp;
                p.invincible = 90;
                popups.add(new Popup(p.x + Player.WIDTH / 2, p.y - 12, "P" + (p.index + 1) + " BACK!", green));
            }
        }
    }

    void updateClassic() {
        if (inMinefieldTransition) {
            distance += rockSpeed * 0.18;
            updateRocksAndMines();
            minefieldTimer--;
            if (minefieldTimer <= 0 && !gameOver) {
                finishMinefieldTransition();
            }
            return;
        }

        double sf = slowFactor();

        boolean hitEdge = false;
        for (Alien a : aliens) {
            if (!a.minion) {
                a.homeX += alienSpeed * alienDir * sf;
                if (a.homeX < 10 || a.homeX + Alien.WIDTH > W - 10) {
                    hitEdge = true;
                }
            }
        }
        if (hitEdge) {
            alienDir = -alienDir;
            for (Alien a : aliens) {
                if (!a.minion) {
                    a.homeX += alienSpeed * alienDir;
                    a.homeY += 14;
                }
            }
        }
        for (int j = aliens.size() - 1; j >= 0; j--) {
            Alien al = aliens.get(j);
            Player target = nearestTargetPlayer(al.x + Alien.WIDTH / 2.0, al.y);
            double tx = target != null ? target.x + Player.WIDTH / 2.0 : W / 2.0;
            al.update(tx, sf);
            if (al.dead) {
                aliens.remove(j);
            }
        }

        if (slowTime == 0 || frames % 2 == 0) {
            diveTimer++;
        }
        int diveRate = Math.max(55, 165 - chapter * 22 - difficulty * 18);
        if (diveTimer >= diveRate) {
            diveTimer = 0;
            startDive();
        }

        // Boss thrown mines can exist during boss fights too!
        if (!mines.isEmpty() || !asteroids.isEmpty()) {
            updateActiveArenaMinesAndRocks(sf);
        }

        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet b = bullets.get(i);
            for (int j = aliens.size() - 1; j >= 0; j--) {
                Alien al = aliens.get(j);
                if (b.getBounds().intersects(al.getBounds())) {
                    bullets.remove(i);
                    if (b.explosive) {
                        explodePlayerBomb(b);
                        break;
                    }
                    if (al.hit(b.damage)) {
                        killAlien(j, b.ownerIndex);
                    } else {
                        explosions.add(new Explosion(b.x, b.y, 5, new Color(210, 220, 235)));
                        Sound.play("clank");
                    }
                    break;
                }
            }
        }

        if (boss != null) {
            if (bossDying > 0) {
                updateBossDeath();
                if (chapterClear) {
                    return;
                }
            } else {
                if (slowTime == 0 || frames % 2 == 0) {
                    boss.update(this);
                }
                if (boss.solid()) {
                    for (int i = bullets.size() - 1; i >= 0; i--) {
                        Bullet b = bullets.get(i);
                        if (b.getBounds().intersects(boss.getBounds())) {
                            bullets.remove(i);
                            if (b.explosive) {
                                explodePlayerBomb(b);
                            }
                            explosions.add(new Explosion(b.x, b.y, 4, gold));
                            Sound.play("tick");
                            addScore(b.ownerIndex, 2);
                            if (boss.hit(b.damage)) {
                                bossDefeated();
                                break;
                            }
                        }
                    }
                    if (bossDying == 0) {
                        for (Player p : players) {
                            if (p.isAlive() && boss.getBounds().intersects(p.hitBox()) && p.canBeHit()) {
                                playerHit(p, 18, false);
                                if (gameOver) {
                                    return;
                                }
                            }
                        }
                    }
                }
            }
        }

        updateEnemyBulletsCollision(sf);
        if (gameOver) {
            return;
        }

        for (int j = aliens.size() - 1; j >= 0; j--) {
            Alien al = aliens.get(j);
            for (Player p : players) {
                if (p.isAlive() && al.getBounds().intersects(p.hitBox()) && p.canBeHit()) {
                    killAlien(j, p.index);
                    playerHit(p, 22, false);
                    if (gameOver) {
                        return;
                    }
                    break;
                }
            }
        }

        for (Alien a : aliens) {
            if (!a.minion && a.state == 0 && a.homeY + Alien.HEIGHT >= H - 20) {
                shake = 20;
                flash = 20;
                endGame("THE SWARM OVERRAN THE REEF");
                return;
            }
        }

        if (bossWarning > 0) {
            bossWarning--;
            if (bossWarning == 85) {
                Sound.play("sonar");
            }
            if (bossWarning == 0) {
                boss = new Boss(chap.bossType, difficulty, playerCount);
                Sound.music("boss");
            }
        }

        if (aliens.isEmpty() && boss == null && bossWarning == 0 && !inMinefieldTransition) {
            if (subWave < subWavesTotal) {
                subWave++;
                createWave();
                showBanner("WAVE " + wave, "REINFORCEMENTS (" + subWave + "/" + subWavesTotal + ")", 85);
                Sound.play("wave");
                return;
            }
            int waveBonus = 100 * stage();
            score += waveBonus;
            popups.add(new Popup(W / 2, H / 2 + 40, "WAVE BONUS +" + waveBonus, gold));
            spawnXp(W / 2.0, H / 2.0 - 20, 14);
            Sound.play("wave");
            enemyBullets.clear();
            reviveDownedAfterWave();
            if (MINEFIELD_AFTER_EVERY_WAVE) {
                startMinefieldTransition();
            } else if (wave < 3) {
                wave++;
                subWave = 1;
                subWavesTotal = computeSubWavesTotal();
                createWave();
                alienShootTimer.setDelay(shootDelay());
                showBanner("WAVE " + wave, "", 100);
            } else {
                triggerBossWarning();
            }
        }
    }

    void updateActiveArenaMinesAndRocks(double sf) {
        for (int i = mines.size() - 1; i >= 0; i--) {
            Mine m = mines.get(i);
            m.update(sf, nearestTargetPlayer(m.x + Mine.SIZE / 2.0, m.y + Mine.SIZE / 2.0));
            if (m.isOut()) {
                mines.remove(i);
            }
        }
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet b = bullets.get(i);
            for (int j = mines.size() - 1; j >= 0; j--) {
                if (b.getBounds().intersects(mines.get(j).getBounds())) {
                    bullets.remove(i);
                    detonateMine(j, b.ownerIndex, 0);
                    break;
                }
            }
        }
        for (int j = mines.size() - 1; j >= 0; j--) {
            Mine m = mines.get(j);
            for (Player p : players) {
                if (p.isAlive() && m.getBounds().intersects(p.hitBox()) && p.canBeHit()) {
                    detonateMine(j, p.index, 0);
                    break;
                }
            }
        }
    }

    void updateEnemyBulletsCollision(double sf) {
        for (int i = enemyBullets.size() - 1; i >= 0; i--) {
            Bullet b = enemyBullets.get(i);
            if (b.style == -4) {
                b.steerEnemyToward(nearestTargetPlayer(b.x, b.y), sf);
            }
            b.update(sf);
            if (b.isOut()) {
                enemyBullets.remove(i);
                continue;
            }
            for (Player p : players) {
                if (p.isAlive() && b.getBounds().intersects(p.hitBox()) && p.canBeHit()) {
                    enemyBullets.remove(i);
                    playerHit(p, b.damage, false);
                    break;
                }
            }
        }
    }

    boolean skipToBoss() {
        if (boss != null || bossWarning > 0) {
            return false;
        }
        for (Alien a : aliens) {
            explosions.add(new Explosion(a.x + Alien.WIDTH / 2, a.y + Alien.HEIGHT / 2, 10, null));
        }
        aliens.clear();
        asteroids.clear();
        mines.clear();
        enemyBullets.clear();
        bossLasers.clear();
        inMinefieldTransition = false;
        alienShootTimer.stop();
        wave = 3;
        subWave = subWavesTotal;
        bannerTime = 0;
        triggerBossWarning();
        return true;
    }

    double slowFactor() {
        return slowTime > 0 ? 0.45 : 1.0;
    }

    void spawnXp(double x, double y, int val) {
        double vx = (rnd.nextDouble() - 0.5) * 1.4;
        double vy = 0.75 + rnd.nextDouble() * 0.75;
        xpOrbs.add(new double[]{x, y, vx, vy, val});
    }

    void updateXpOrbs() {
        for (int i = xpOrbs.size() - 1; i >= 0; i--) {
            double[] o = xpOrbs.get(i);
            Player magnetP = null;
            double bestD = Double.MAX_VALUE;
            for (Player p : players) {
                if (!p.isAlive()) {
                    continue;
                }
                double px = p.x + Player.WIDTH / 2.0;
                double py = p.y + Player.HEIGHT / 2.0;
                double dx = px - o[0];
                double dy = py - o[1];
                double d = Math.sqrt(dx * dx + dy * dy);
                if (d < 22) {
                    int gained = (int) Math.max(1, Math.round(o[4] * p.getXpMult()));
                    teamXp += gained;
                    xpOrbs.remove(i);
                    bestD = -1;
                    break;
                }
                if (d < p.getMagnetRadius() && d < bestD) {
                    bestD = d;
                    magnetP = p;
                }
            }
            if (bestD < 0) {
                continue;
            }
            if (magnetP != null) {
                double px = magnetP.x + Player.WIDTH / 2.0;
                double py = magnetP.y + Player.HEIGHT / 2.0;
                double ang = Math.atan2(py - o[1], px - o[0]);
                double pull = magnetP.getMagnetPullSpeed();
                o[0] += Math.cos(ang) * pull;
                o[1] += Math.sin(ang) * pull;
            } else {
                o[0] += o[2];
                o[1] += o[3];
                o[2] *= 0.96;
                if (o[1] > H + 20) {
                    xpOrbs.remove(i);
                }
            }
        }
    }

    void checkLevelUpTrigger() {
        if (gameOver || chapterClear || bossDying > 0 || levelUpActive) {
            return;
        }
        if (teamXp >= xpToNext) {
            teamXp -= xpToNext;
            teamLevel++;
            int stepBase = playerCount == 2 ? 75 : 55;
            xpToNext = (int) (xpToNext * 1.44 + stepBase);
            openLevelUpScreen();
        }
    }

    void openLevelUpScreen() {
        alienShootTimer.stop();
        speedTimer.stop();
        Arrays.fill(rawKeys, false);
        for (Player p : players) {
            p.left = p.right = p.up = p.down = p.fire = false;
        }
        levelUpActive = true;
        levelUpLockTimer = 26; // Grace period prevents accidental instant pick!
        levelUpFinishTimer = 0;

        for (int idx = 0; idx < playerCount; idx++) {
            playerCardChoices[idx] = Upgrade.rollThree(players[idx], rnd);
            playerCardCursor[idx] = 1;
            playerCardConfirmed[idx] = false;
        }
        if (playerCount == 1) {
            playerCardConfirmed[1] = true;
        }
        Sound.play("levelup");
    }

    void confirmPlayerCard(int pIdx, int slot) {
        if (!levelUpActive || levelUpLockTimer > 0 || levelUpFinishTimer > 0) {
            return;
        }
        if (pIdx < 0 || pIdx >= playerCount || slot < 0 || slot > 2) {
            return;
        }
        playerCardCursor[pIdx] = slot;
        playerCardConfirmed[pIdx] = true;
        Sound.play("click");

        boolean allReady = playerCardConfirmed[0] && (playerCount == 1 || playerCardConfirmed[1]);
        if (allReady) {
            levelUpFinishTimer = playerCount == 2 ? 22 : 8;
        }
    }

    void finalizeLevelUp() {
        for (int idx = 0; idx < playerCount; idx++) {
            int slot = playerCardCursor[idx];
            int upgId = playerCardChoices[idx][slot];
            Player p = players[idx];
            p.applyUpgrade(upgId);
            p.downed = false;
            p.reviveProgress = 0;
            p.hp = p.maxHp;
            p.displayHp = p.maxHp;
            Upgrade u = Upgrade.ALL[upgId];
            popups.add(new Popup(p.x + Player.WIDTH / 2, p.y - 14, u.getTitle() + " + FULL HP!", u.color));
            p.invincible = Math.max(p.invincible, 50);
        }
        Sound.play("powerup");
        levelUpActive = false;
        Arrays.fill(rawKeys, false);
        if (mode == CLASSIC && !inMinefieldTransition && boss == null) {
            alienShootTimer.start();
        } else if (mode == ENDLESS) {
            speedTimer.start();
        }
    }

    void updatePowerUps() {
        for (int i = powerUps.size() - 1; i >= 0; i--) {
            PowerUp pu = powerUps.get(i);
            Player magnetP = null;
            double bestD = Double.MAX_VALUE;
            for (Player p : players) {
                if (!p.isAlive()) {
                    continue;
                }
                double rad = p.isFullMagnetActive() ? 900 : (p.upg[Upgrade.MAGNET] > 0 ? p.getMagnetRadius() * 1.25 : 0);
                if (rad > 0) {
                    double dx = (p.x + Player.WIDTH / 2.0) - pu.x;
                    double dy = (p.y + Player.HEIGHT / 2.0) - pu.y;
                    double d = Math.sqrt(dx * dx + dy * dy);
                    if (d < rad && d < bestD) {
                        bestD = d;
                        magnetP = p;
                    }
                }
            }
            if (magnetP != null) {
                double tx = magnetP.x + Player.WIDTH / 2.0;
                double ty = magnetP.y + Player.HEIGHT / 2.0;
                double ang = Math.atan2(ty - pu.y, tx - pu.x);
                double pull = magnetP.isFullMagnetActive() ? 3.2 * magnetP.getMagnetBonusMult() : 2.2 * magnetP.getMagnetBonusMult();
                pu.x += Math.cos(ang) * pull;
                pu.y += Math.sin(ang) * pull;
                pu.tick++;
            } else if (!pu.update(1)) {
                powerUps.remove(i);
                continue;
            }
            for (Player p : players) {
                if (!p.isAlive()) {
                    continue;
                }
                Rectangle pb = new Rectangle((int) p.x, (int) p.y, Player.WIDTH, Player.HEIGHT);
                if (pu.getBounds().intersects(pb)) {
                    powerUps.remove(i);
                    collect(p, pu);
                    break;
                }
            }
        }
    }

    void collect(Player p, PowerUp pu) {
        Color c = PowerUp.COLORS[pu.type];
        popups.add(new Popup(p.x + Player.WIDTH / 2, p.y - 12, PowerUp.getName(pu.type), c));
        explosions.add(new Explosion(pu.x, pu.y, 12, c));
        Sound.play("powerup");

        if (pu.type == PowerUp.MULTISHOT) {
            p.multiShotTime = Math.max(p.multiShotTime, 540); // 9s +2 bullets
        } else if (pu.type == PowerUp.SPEED) {
            p.speedBootTime = Math.max(p.speedBootTime, 540); // 9s 2x move speed
        } else if (pu.type == PowerUp.HALF_SHIELD) {
            p.halfShieldTime = Math.max(p.halfShieldTime, 600); // 10s 50% shield
        } else if (pu.type == PowerUp.HIT_SHIELD) {
            p.hitShieldCharges = Math.min(6, Math.max(3, p.hitShieldCharges + 3)); // 3 zero-dmg hits
        } else if (pu.type == PowerUp.FAST_BULLET) {
            p.fastBulletTime = Math.max(p.fastBulletTime, 540); // 9s 2x bullet speed
        } else if (pu.type == PowerUp.BOMB) {
            nerfedBombPickup(p);
        } else if (pu.type == PowerUp.MAGNET) {
            p.magnetTime = Math.max(p.magnetTime, 600); // 10s slowly pulls all items/XP!
        }
    }

    // Nerfed Bomb Power-Up: localized 200px blast around player instead of wiping entire screen!
    void nerfedBombPickup(Player p) {
        shake = 14;
        Sound.play("mineboom");
        radialPulseBlast(p, 200, 52, true);
    }

    int randomType() {
        int[] weights = {18, 16, 15, 13, 18, 10, 14};
        int total = 0;
        for (int w : weights) {
            total += w;
        }
        int r = rnd.nextInt(total);
        for (int i = 0; i < weights.length; i++) {
            r -= weights[i];
            if (r < 0) {
                return i;
            }
        }
        return 0;
    }

    void maybeDrop(double x, double y, double chance) {
        if (rnd.nextDouble() < chance) {
            dropPowerUp(x, y, randomType());
        }
    }

    void dropPowerUp(double x, double y, int type) {
        x = Math.max(22, Math.min(W - 22, x));
        powerUps.add(new PowerUp(x, y, type));
    }

    public void megaBomb() {
        if (hasPlayers()) {
            radialPulseBlast(players[0], 500, 120, true);
        }
    }

    void addScore(int ownerIdx, int pts) {
        score += pts;
        if (ownerIdx >= 0 && ownerIdx < players.length) {
            players[ownerIdx].score += pts;
        }
    }

    void startDive() {
        ArrayList<Alien> list = new ArrayList<Alien>();
        for (Alien a : aliens) {
            if (a.state == 0 && !a.minion) {
                if (a.type == 3 || (chapter >= 2 && rnd.nextInt(3) == 0)) {
                    list.add(a);
                }
            }
        }
        if (!list.isEmpty()) {
            Alien a = list.get(rnd.nextInt(list.size()));
            a.state = 1;
            a.diveSpeed = (3.2 + chapter * 0.32) * speedMult;
        }
    }

    public void spawnMinion(double x, double y, int type) {
        Alien a = new Alien(x, y, type, enemyHpMult);
        a.minion = true;
        a.state = 1;
        a.diveSpeed = 3.1 * speedMult;
        aliens.add(a);
    }

    public void triggerInkSplat() {
        for (int i = 0; i < 3; i++) {
            double ix = 70 + rnd.nextInt(W - 140);
            double iy = 180 + rnd.nextInt(H - 290);
            double ir = 65 + rnd.nextInt(45);
            inkSplats.add(new double[]{ix, iy, ir, 210});
        }
        popups.add(new Popup(W / 2.0, 200, "KRAKEN INK!", new Color(185, 110, 245)));
    }

    public void bossPhaseChange(int newPhase) {
        String msg = newPhase == 2 ? "PHASE 2 - ENRAGED!" : "PHASE 3 - BERSERK!";
        popups.add(new Popup(boss.x + boss.w / 2, boss.y + boss.h + 24, msg, red));
        shake = 20;
        whiteFlash = 8;
        Sound.play("roar");
        dropPowerUp(boss.x + boss.w / 2 - 30, boss.y + boss.h, newPhase == 3 ? PowerUp.HIT_SHIELD : PowerUp.HALF_SHIELD);
        dropPowerUp(boss.x + boss.w / 2 + 30, boss.y + boss.h, randomType());
        spawnXp(boss.x + boss.w / 2.0, boss.y + boss.h, 22);
    }

    void bossDefeated() {
        bossDying = 150;
        Sound.play("bigboom");
        Sound.music(null);
        enemyBullets.clear();
        bossLasers.clear();
        mines.clear();
        inkSplats.clear();
        alienShootTimer.stop();
        for (Alien a : aliens) {
            explosions.add(new Explosion(a.x + Alien.WIDTH / 2, a.y + Alien.HEIGHT / 2, 20, null));
        }
        aliens.clear();
        int bonusScore = 1000 * (chapter + 1);
        score += bonusScore;
        teamXp += 40;
        popups.add(new Popup(boss.x + boss.w / 2, boss.y + boss.h + 30, "BOSS BONUS +" + bonusScore, gold));
    }

    void updateBossDeath() {
        bossDying--;
        shake = 6;
        if (bossDying % 6 == 0) {
            explosions.add(new Explosion(boss.x + rnd.nextInt(boss.w), boss.y + rnd.nextInt(boss.h), 18, null));
        }
        if (bossDying == 0) {
            double cx = boss.x + boss.w / 2;
            double cy = boss.y + boss.h / 2;
            for (int i = 0; i < 6; i++) {
                explosions.add(new Explosion(cx + rnd.nextInt(60) - 30, cy + rnd.nextInt(40) - 20, 50, null));
            }
            whiteFlash = 20;
            shake = 25;
            Sound.play("bigboom");
            boss = null;
            chapterComplete();
        }
    }

    void chapterComplete() {
        chapterClear = true;
        Arrays.fill(rawKeys, false);
        for (Player p : players) {
            p.fire = false;
        }
        alienShootTimer.stop();
        Progress.unlock(chapter + 2);
        if (chapter == Chapter.ALL.length - 1) {
            victory = true;
            Progress.unlockFifthShip();
        }
        if (score > highScore && !KeyCombo.used) {
            highScore = score;
            HighScore.save(mode, score);
            newRecord = true;
        }
        if (victory) {
            menuButton.setLocation(W / 2 - 80, 468);
        } else {
            menuButton.setLocation(W / 2 + 10, 468);
            nextButton.setVisible(true);
        }
        menuButton.setVisible(true);
        powerUps.clear();
        Sound.music(victory ? "victory" : "clear");
    }

    void killAlien(int j, int ownerIdx) {
        Alien a = aliens.remove(j);
        double cx = a.x + Alien.WIDTH / 2.0;
        double cy = a.y + Alien.HEIGHT / 2.0;
        explosions.add(new Explosion(cx, cy, 22, null));
        addScore(ownerIdx, a.points);

        // Ship 4 (Nova / Medusa) Passive: Steal 25% of killed enemy's Max HP (and display exact stolen HP!)
        if (ownerIdx >= 0 && ownerIdx < players.length) {
            Player killer = players[ownerIdx];
            if (killer.isAlive() && killer.type.id == ShipType.SHIP_SIPHON) {
                int stolen = Math.max(1, Math.min(20, (int) Math.round(a.maxHp * 0.25)));
                killer.heal(stolen);
                popups.add(new Popup(killer.x + Player.WIDTH / 2, killer.y - 10, "+" + stolen + " HP DRAIN", green));
            }
        }

        spawnXp(cx, cy, 4 + a.type);
        popups.add(new Popup(cx, a.y, "+" + a.points, gold));
        Sound.play("explode");

        if (a.type == 6 && !bombing) {
            int spikes = difficulty >= 2 ? 8 : 6;
            for (int k = 0; k < spikes; k++) {
                double ang = k * Math.PI * 2.0 / spikes;
                enemyBullets.add(new Bullet(cx, cy, Math.cos(ang) * 3.0 * speedMult, Math.sin(ang) * 3.0 * speedMult, -1));
            }
        }
        if (!bombing) {
            double ch = a.minion ? 0.08 : ((a.type >= 4) ? 0.11 : 0.055);
            maybeDrop(cx, cy, ch);
        }
        if (!a.minion) {
            alienSpeed += 0.022 * speedMult;
        }
    }

    void alienShoot() {
        if (paused || gameOver || chapterClear || levelUpActive || inMinefieldTransition || aliens.isEmpty()) {
            return;
        }
        if (slowTime > 0 && rnd.nextBoolean()) {
            return;
        }
        int shots = 1 + (difficulty >= 1 && stage() >= 4 ? 1 : 0) + (difficulty >= 2 ? 1 : 0) + (difficulty == 3 ? 1 : 0);
        for (int s = 0; s < shots; s++) {
            Alien a = aliens.get(rnd.nextInt(aliens.size()));
            if (a.state != 0 && rnd.nextBoolean()) {
                continue;
            }
            // Tank (4) shoots less frequently so it feels heavy, not spammy
            if (a.type == 4 && rnd.nextInt(2) == 0) {
                continue;
            }
            double speed = (3.3 + chapter * 0.28) * speedMult;
            double ax = a.x + Alien.WIDTH / 2;
            double ay = a.y + Alien.HEIGHT;
            Player target = nearestTargetPlayer(ax, ay);
            double vx = 0;

            if (a.type == 7) {
                // Type 7: Slow Homing Orb
                enemyBullets.add(new Bullet(ax, ay, 0, 2.25 * speedMult, -4));
                Sound.play("eshoot");
                continue;
            }

            if (a.type == 5) {
                // Type 5: 3-Way Spread Shooter
                if (target != null && target.y - ay > 60) {
                    vx = Math.max(-2.0, Math.min(2.0, (target.x + Player.WIDTH / 2 - ax) / (target.y - ay) * speed));
                }
                enemyBullets.add(new Bullet(ax, ay, vx, speed, -1));
                enemyBullets.add(new Bullet(ax, ay, vx - 1.15, speed * 0.92, -1));
                enemyBullets.add(new Bullet(ax, ay, vx + 1.15, speed * 0.92, -1));
                Sound.play("eshoot");
                continue;
            }

            if ((a.type == 0 || a.type == 4) && target != null && target.y - ay > 60) {
                // Type 0 (some basic) & Type 4 (Tank) aim toward player's current position
                if (a.type == 4 || rnd.nextBoolean()) {
                    vx = (target.x + Player.WIDTH / 2 - ax) / (target.y - ay) * speed;
                    vx = Math.max(-2.5, Math.min(2.5, vx));
                }
            }
            // Type 1, 2 (basic) and Type 6 (spiker) fire straight down (vx = 0)
            enemyBullets.add(new Bullet(ax, ay, vx, speed, -1));
            Sound.play("eshoot");
        }
    }

    void updateEndless() {
        distance += rockSpeed * 0.25;
        updateRocksAndMines();
        if (!gameOver) {
            score = (int) distance + (frames / 60) * 5 + bonus;
        }
    }

    void updateRocksAndMines() {
        double sf = slowFactor();
        if (slowTime == 0 || frames % 2 == 0) {
            spawnCounter++;
        }
        if (spawnCounter >= spawnInterval) {
            spawnCounter = 0;
            int batch = (difficulty >= 2 && rnd.nextInt(3) == 0) ? 2 : 1;
            for (int b = 0; b < batch; b++) {
                double mineChance = mode == CLASSIC ? (0.24 + chapter * 0.05) : Math.min(0.38, 0.22 + level * 0.03);
                if (rnd.nextDouble() < mineChance) {
                    spawnMine();
                } else {
                    spawnAsteroid();
                }
            }
        }

        for (int i = asteroids.size() - 1; i >= 0; i--) {
            asteroids.get(i).update(sf);
            if (asteroids.get(i).isOut()) {
                asteroids.remove(i);
            }
        }
        for (int i = mines.size() - 1; i >= 0; i--) {
            Mine m = mines.get(i);
            m.update(sf, nearestTargetPlayer(m.x + Mine.SIZE / 2.0, m.y + Mine.SIZE / 2.0));
            if (m.isOut()) {
                mines.remove(i);
            }
        }

        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet b = bullets.get(i);
            boolean removed = false;
            for (int j = mines.size() - 1; j >= 0; j--) {
                if (b.getBounds().intersects(mines.get(j).getBounds())) {
                    bullets.remove(i);
                    detonateMine(j, b.ownerIndex, 0);
                    removed = true;
                    break;
                }
            }
            if (removed) {
                continue;
            }
            for (int j = asteroids.size() - 1; j >= 0; j--) {
                Asteroid a = asteroids.get(j);
                if (b.getBounds().intersects(a.getBounds())) {
                    bullets.remove(i);
                    if (b.explosive) {
                        explodePlayerBomb(b);
                        break;
                    }
                    if (a.hit(b.damage)) {
                        breakAsteroid(j, b.ownerIndex);
                    } else {
                        explosions.add(new Explosion(b.x, b.y, 4, a.getColor()));
                        Sound.play("tick");
                    }
                    break;
                }
            }
        }

        for (int j = mines.size() - 1; j >= 0; j--) {
            Mine m = mines.get(j);
            for (Player p : players) {
                if (p.isAlive() && m.getBounds().intersects(p.hitBox()) && p.canBeHit()) {
                    detonateMine(j, p.index, 0);
                    break;
                }
            }
        }

        for (int j = asteroids.size() - 1; j >= 0; j--) {
            Asteroid a = asteroids.get(j);
            for (Player p : players) {
                if (p.isAlive() && a.getBounds().intersects(p.hitBox()) && p.canBeHit()) {
                    int dmg = a.contactDamage();
                    asteroids.remove(j);
                    explosions.add(new Explosion(a.x + a.px / 2, a.y + a.px / 2, 20, a.getColor()));
                    playerHit(p, dmg, true);
                    break;
                }
            }
        }
    }

    void spawnMine() {
        boolean mag = (mode == CLASSIC && chapter >= 2 && rnd.nextInt(3) == 0)
                || (mode == ENDLESS && level >= 3 && rnd.nextInt(3) == 0);
        double mx = 16 + rnd.nextInt(W - Mine.SIZE - 32);
        double vx = (rnd.nextDouble() - 0.5) * 1.5;
        double vy = rockSpeed * (0.72 + rnd.nextDouble() * 0.45);
        mines.add(new Mine(mx, -Mine.SIZE, vx, vy, mag));
    }

    void detonateMine(int index, int ownerIdx, int chainDepth) {
        if (index < 0 || index >= mines.size()) {
            return;
        }
        Mine m = mines.remove(index);
        double cx = m.x + Mine.SIZE / 2.0;
        double cy = m.y + Mine.SIZE / 2.0;
        double rad = Mine.BLAST_RADIUS;

        explosions.add(new Explosion(cx, cy, 26, null));
        shockRings.add(new double[]{cx, cy, 10, rad, 20});
        shake = Math.max(shake, 13);
        Sound.play("mineboom");

        int pts = 35 * (chainDepth + 1);
        if (mode == ENDLESS) {
            bonus += pts;
            if (ownerIdx >= 0 && ownerIdx < players.length) {
                players[ownerIdx].score += pts;
            }
        } else {
            addScore(ownerIdx, pts);
        }
        spawnXp(cx, cy, 7 + chainDepth * 4);
        if (chainDepth > 0) {
            popups.add(new Popup(cx, cy - 10, "CHAIN x" + (chainDepth + 1) + " +" + pts, new Color(255, 130, 60)));
        } else {
            popups.add(new Popup(cx, cy, "+" + pts, gold));
        }

        for (int j = asteroids.size() - 1; j >= 0; j--) {
            Asteroid a = asteroids.get(j);
            double dx = (a.x + a.px / 2.0) - cx;
            double dy = (a.y + a.px / 2.0) - cy;
            if (dx * dx + dy * dy <= rad * rad) {
                breakAsteroid(j, ownerIdx);
            }
        }

        for (Player p : players) {
            if (!p.isAlive() || !p.canBeHit()) {
                continue;
            }
            double dx = (p.x + Player.WIDTH / 2.0) - cx;
            double dy = (p.y + Player.HEIGHT / 2.0) - cy;
            double d = Math.sqrt(dx * dx + dy * dy);
            if (d <= rad) {
                int blastDmg = (int) (36 - (d / rad) * 16);
                playerHit(p, Math.max(14, blastDmg), true);
            }
        }

        if (chainDepth < 5) {
            for (int j = mines.size() - 1; j >= 0; j--) {
                Mine other = mines.get(j);
                double dx = (other.x + Mine.SIZE / 2.0) - cx;
                double dy = (other.y + Mine.SIZE / 2.0) - cy;
                if (dx * dx + dy * dy <= rad * rad) {
                    detonateMine(j, ownerIdx, chainDepth + 1);
                    break;
                }
            }
        }
    }

    void spawnAsteroid() {
        int r = rnd.nextInt(10);
        int size = r < 3 ? 0 : (r < 7 ? 1 : 2);
        Asteroid a = new Asteroid(size, 0, 0, (rnd.nextDouble() - 0.5) * 2.2, rockSpeed * (0.75 + rnd.nextDouble() * 0.55));
        a.hp = (int) Math.max(8, Math.round(a.hp * enemyHpMult * 0.85));
        a.x = rnd.nextInt(W - a.px);
        a.y = -a.px;
        asteroids.add(a);
    }

    void breakAsteroid(int index, int ownerIdx) {
        if (index < 0 || index >= asteroids.size()) {
            return;
        }
        Asteroid a = asteroids.remove(index);
        double cx = a.x + a.px / 2;
        double cy = a.y + a.px / 2;
        explosions.add(new Explosion(cx, cy, 10 + a.size * 7, a.getColor()));
        int points = 12 * (a.size + 1);
        if (mode == ENDLESS) {
            bonus += points;
            if (ownerIdx >= 0 && ownerIdx < players.length) {
                players[ownerIdx].score += points;
            }
        } else {
            addScore(ownerIdx, points);
        }
        spawnXp(cx, cy, 2 + a.size * 2);
        popups.add(new Popup(cx, cy, "+" + points, gold));
        Sound.play("rock");
        if (!bombing && a.size == 2) {
            maybeDrop(cx, cy, 0.08);
        } else if (!bombing && a.size == 1) {
            maybeDrop(cx, cy, 0.03);
        }
        if (a.size > 0) {
            for (int k = -1; k <= 1; k += 2) {
                Asteroid piece = new Asteroid(a.size - 1, 0, 0, k * 1.6, a.vy);
                piece.hp = (int) Math.max(6, Math.round(piece.hp * enemyHpMult * 0.85));
                piece.x = Math.max(4, Math.min(W - piece.px - 4, cx - piece.px / 2 + k * piece.px / 2));
                piece.y = cy - piece.px / 2;
                asteroids.add(piece);
            }
        }
    }

    void speedUp() {
        if (paused || gameOver || levelUpActive) {
            return;
        }
        level++;
        rockSpeed *= 1.13;
        spawnInterval = Math.max(5, (int) (spawnInterval * 0.86));
        showBanner("SPEED UP!", "", 100);
        Sound.play("wave");
    }

    void playerHit(Player p, int baseRawDmg, boolean isExplosionOrBlast) {
        // 1) 3-Hit Zero-Damage Shield takes priority and absorbs hit with 0 damage!
        if (p.hitShieldCharges > 0) {
            p.hitShieldCharges--;
            p.invincible = 45;
            explosions.add(new Explosion(p.x + Player.WIDTH / 2, p.y + Player.HEIGHT / 2, 14, PowerUp.COLORS[PowerUp.HIT_SHIELD]));
            String msg = p.hitShieldCharges > 0 ? ("SHIELD (" + p.hitShieldCharges + " LEFT)") : "SHIELD BROKEN!";
            popups.add(new Popup(p.x + Player.WIDTH / 2, p.y - 10, msg, PowerUp.COLORS[PowerUp.HIT_SHIELD]));
            Sound.play("shieldbreak");
            return;
        }

        int scaledRaw = baseRawDmg >= 900 ? 999 : Math.max(2, (int) Math.round(baseRawDmg * enemyDmgMult));
        int dmg = scaledRaw >= 999 ? 999 : p.computeIncomingDamage(scaledRaw, isExplosionOrBlast);

        Sound.play("hurt");
        p.hp = Math.max(0, p.hp - dmg);
        String dmgLabel = dmg >= 900 ? "LASER LETHAL!" : ("-" + dmg + " HP");
        popups.add(new Popup(p.x + Player.WIDTH / 2, p.y - 10, dmgLabel, red));
        explosions.add(new Explosion(p.x + Player.WIDTH / 2, p.y + Player.HEIGHT / 2, 24, null));
        p.invincible = 68;
        shake = 15;
        flash = 11;

        if (p.hp <= 0) {
            p.fire = false;
            if (playerCount == 1) {
                endGame("SUBMARINE CRUSHED BY THE DEEP");
            } else {
                p.downed = true;
                p.reviveProgress = 0;
                Player ally = getPartner(p);
                if (ally == null || !ally.isAlive()) {
                    endGame("BOTH SUBMARINES LOST AT SEA");
                } else {
                    popups.add(new Popup(p.x + Player.WIDTH / 2, p.y - 18, "P" + (p.index + 1) + " DOWN! ALLY REVIVE!", gold));
                }
            }
        }
    }

    void endGame(String reason) {
        gameOver = true;
        paused = false;
        levelUpActive = false;
        Arrays.fill(rawKeys, false);
        overReason = reason;
        Sound.setDuck(false);
        Sound.play("bigboom");
        Sound.music("gameover");
        alienShootTimer.stop();
        speedTimer.stop();
        for (Player p : players) {
            p.fire = false;
        }
        if (score > highScore && !KeyCombo.used) {
            highScore = score;
            HighScore.save(mode, score);
            newRecord = true;
        }
        restartButton.setText(mode == CLASSIC ? "RETRY" : "RESTART");
        resumeButton.setVisible(false);
        quitButton.setVisible(false);
        menuButton.setLocation(W / 2 + 10, 468);
        restartButton.setVisible(true);
        menuButton.setVisible(true);
    }

    void togglePause() {
        if (levelUpActive) {
            return;
        }
        paused = !paused;
        Arrays.fill(rawKeys, false);
        Sound.play("pause");
        Sound.setDuck(paused);
        resumeButton.setVisible(paused);
        quitButton.setVisible(paused);
        if (paused) {
            alienShootTimer.stop();
            speedTimer.stop();
        } else if (mode == CLASSIC && !inMinefieldTransition && boss == null) {
            alienShootTimer.start();
        } else if (mode == ENDLESS) {
            speedTimer.start();
        }
        repaint();
    }

    public void focusGained(FocusEvent e) {
    }

    public void focusLost(FocusEvent e) {
        Arrays.fill(rawKeys, false);
    }

    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        boolean alreadyDown = k >= 0 && k < rawKeys.length && rawKeys[k];
        if (k >= 0 && k < rawKeys.length) {
            rawKeys[k] = true;
        }

        // Ignore OS key-repeat for one-shot actions so holding Space never causes missed inputs!
        if (alreadyDown) {
            return;
        }

        if (levelUpActive) {
            handleLevelUpKey(k);
            repaint();
            return;
        }

        if (k == KeyEvent.VK_F1) {
            KeyCombo.guard = !KeyCombo.guard;
            if (KeyCombo.guard) {
                KeyCombo.used = true;
            }
            KeyCombo.show(KeyCombo.guard ? "GOD MODE ON [F1]" : "GOD MODE OFF [F1]");
            return;
        }
        if (k == KeyEvent.VK_F2 && hasPlayers() && !gameOver && !chapterClear && !levelUpActive) {
            KeyCombo.used = true;
            teamXp = xpToNext;
            checkLevelUpTrigger();
            return;
        }
        if (k == KeyEvent.VK_F3 && mode == CLASSIC && hasPlayers() && !gameOver && !chapterClear) {
            KeyCombo.used = true;
            if (skipToBoss()) {
                KeyCombo.show("SKIP TO BOSS [F3]");
            }
            return;
        }
        if (k == KeyEvent.VK_M) {
            Sound.toggleMute();
            return;
        }
        if (k == KeyEvent.VK_B) {
            autoFire = !autoFire;
            KeyCombo.show("AUTO-FIRE: " + (autoFire ? "ON" : "OFF"));
            return;
        }
        if (k == KeyEvent.VK_ESCAPE && (gameOver || chapterClear)) {
            frame.showMenu();
            return;
        }
        if ((k == KeyEvent.VK_P || k == KeyEvent.VK_ESCAPE) && !gameOver && !chapterClear) {
            togglePause();
            return;
        }
        if (k == KeyEvent.VK_ENTER && chapterClear && !victory) {
            nextChapter();
            return;
        }
        if ((k == KeyEvent.VK_R || k == KeyEvent.VK_ENTER) && gameOver) {
            start(mode, difficulty, ship1Index, ship2Index, playerCount, mode == CLASSIC ? chapter : 0);
            return;
        }
        if (!hasPlayers() || paused) {
            return;
        }

        if (playerCount == 1) {
            Player p1 = players[0];
            if (k == KeyEvent.VK_E || k == KeyEvent.VK_K) {
                useESkill(p1);
            } else if (k == KeyEvent.VK_Q || k == KeyEvent.VK_L) {
                useQSkill(p1);
            }
        } else {
            Player p1 = players[0];
            Player p2 = players[1];
            if (k == KeyEvent.VK_E || k == KeyEvent.VK_G) {
                useESkill(p1);
            } else if (k == KeyEvent.VK_Q || k == KeyEvent.VK_C) {
                useQSkill(p1);
            } else if (k == KeyEvent.VK_K || k == KeyEvent.VK_O || k == KeyEvent.VK_NUMPAD1 || k == KeyEvent.VK_PERIOD) {
                useESkill(p2);
            } else if (k == KeyEvent.VK_L || k == KeyEvent.VK_I || k == KeyEvent.VK_NUMPAD2 || k == KeyEvent.VK_SLASH) {
                useQSkill(p2);
            }
        }
    }

    void handleLevelUpKey(int k) {
        if (levelUpLockTimer > 0 || levelUpFinishTimer > 0) {
            return;
        }
        if (playerCount == 1) {
            if (k == KeyEvent.VK_A || k == KeyEvent.VK_LEFT) {
                playerCardCursor[0] = (playerCardCursor[0] + 2) % 3;
                Sound.play("move");
            } else if (k == KeyEvent.VK_D || k == KeyEvent.VK_RIGHT) {
                playerCardCursor[0] = (playerCardCursor[0] + 1) % 3;
                Sound.play("move");
            } else if (k == KeyEvent.VK_1) {
                confirmPlayerCard(0, 0);
            } else if (k == KeyEvent.VK_2) {
                confirmPlayerCard(0, 1);
            } else if (k == KeyEvent.VK_3) {
                confirmPlayerCard(0, 2);
            } else if (k == KeyEvent.VK_SPACE || k == KeyEvent.VK_ENTER || k == KeyEvent.VK_E || k == KeyEvent.VK_F) {
                confirmPlayerCard(0, playerCardCursor[0]);
            }
        } else {
            // Simultaneous 2P selection: P1 on top row (A/D + Space/E/F), P2 on bottom row (Left/Right + Enter/Num0/K/O)
            if (!playerCardConfirmed[0]) {
                if (k == KeyEvent.VK_A) {
                    playerCardCursor[0] = (playerCardCursor[0] + 2) % 3;
                    Sound.play("move");
                } else if (k == KeyEvent.VK_D) {
                    playerCardCursor[0] = (playerCardCursor[0] + 1) % 3;
                    Sound.play("move");
                } else if (k == KeyEvent.VK_SPACE || k == KeyEvent.VK_E || k == KeyEvent.VK_F) {
                    confirmPlayerCard(0, playerCardCursor[0]);
                }
            } else if (k == KeyEvent.VK_Q) {
                playerCardConfirmed[0] = false;
                Sound.play("move");
            }

            if (!playerCardConfirmed[1]) {
                if (k == KeyEvent.VK_LEFT) {
                    playerCardCursor[1] = (playerCardCursor[1] + 2) % 3;
                    Sound.play("move");
                } else if (k == KeyEvent.VK_RIGHT) {
                    playerCardCursor[1] = (playerCardCursor[1] + 1) % 3;
                    Sound.play("move");
                } else if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_NUMPAD0 || k == KeyEvent.VK_K || k == KeyEvent.VK_O || k == KeyEvent.VK_J) {
                    confirmPlayerCard(1, playerCardCursor[1]);
                }
            } else if (k == KeyEvent.VK_L || k == KeyEvent.VK_NUMPAD2) {
                playerCardConfirmed[1] = false;
                Sound.play("move");
            }
        }
    }

    public void keyReleased(KeyEvent e) {
        int k = e.getKeyCode();
        if (k >= 0 && k < rawKeys.length) {
            rawKeys[k] = false;
        }
    }

    public void keyTyped(KeyEvent e) {
    }

    public void mousePressed(MouseEvent e) {
        if (levelUpActive && levelUpLockTimer == 0 && levelUpFinishTimer == 0) {
            if (playerCount == 1) {
                for (int i = 0; i < 3; i++) {
                    if (soloCardRects[i].contains(e.getPoint())) {
                        confirmPlayerCard(0, i);
                    }
                }
            } else {
                for (int pIdx = 0; pIdx < 2; pIdx++) {
                    for (int i = 0; i < 3; i++) {
                        if (coopCardRects[pIdx][i].contains(e.getPoint())) {
                            confirmPlayerCard(pIdx, i);
                        }
                    }
                }
            }
            repaint();
        }
        requestFocusInWindow();
    }

    public void mouseMoved(MouseEvent e) {
        if (levelUpActive && levelUpFinishTimer == 0) {
            if (playerCount == 1) {
                for (int i = 0; i < 3; i++) {
                    if (soloCardRects[i].contains(e.getPoint()) && playerCardCursor[0] != i) {
                        playerCardCursor[0] = i;
                        repaint();
                    }
                }
            } else {
                for (int pIdx = 0; pIdx < 2; pIdx++) {
                    if (!playerCardConfirmed[pIdx]) {
                        for (int i = 0; i < 3; i++) {
                            if (coopCardRects[pIdx][i].contains(e.getPoint()) && playerCardCursor[pIdx] != i) {
                                playerCardCursor[pIdx] = i;
                                repaint();
                            }
                        }
                    }
                }
            }
        }
    }

    public void mouseClicked(MouseEvent e) {
    }

    public void mouseReleased(MouseEvent e) {
    }

    public void mouseEntered(MouseEvent e) {
    }

    public void mouseExited(MouseEvent e) {
    }

    public void mouseDragged(MouseEvent e) {
    }

    void text(Graphics2D g, String s, int x, int y, Color c) {
        g.setColor(new Color(0, 0, 0, Math.min(180, c.getAlpha())));
        g.drawString(s, x + 2, y + 2);
        g.setColor(c);
        g.drawString(s, x, y);
    }

    void center(Graphics2D g, String s, int y, Color c) {
        FontMetrics fm = g.getFontMetrics();
        text(g, s, (W - fm.stringWidth(s)) / 2, y, c);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        Graphics2D w = (Graphics2D) g2.create();
        if (shake > 0) {
            w.translate(rnd.nextInt(7) - 3, rnd.nextInt(7) - 3);
        }
        stars.draw(w);

        // Draw Boss Giant Lasers (Warning red lanes & Blazing active beams)
        drawBossLasers(w);

        if (boss != null && hasPlayers() && (bossDying == 0 || (bossDying / 3) % 2 == 0)) {
            Player look = nearestTargetPlayer(boss.x + boss.w / 2.0, boss.y + boss.h / 2.0);
            boss.draw(w, look.x + Player.WIDTH / 2.0, look.y + Player.HEIGHT / 2.0);
        }
        for (Alien a : aliens) {
            a.draw(w, frames);
        }
        for (Asteroid a : asteroids) {
            a.draw(w);
        }
        for (Mine m : mines) {
            m.draw(w);
        }

        // Tiny Upward-Arrow XP Pickups (Distinct from round bullets!)
        for (double[] o : xpOrbs) {
            drawXpArrow(w, (int) o[0], (int) o[1]);
        }

        for (Bullet b : bullets) {
            b.draw(w);
        }
        for (Bullet b : enemyBullets) {
            b.draw(w);
        }
        for (PowerUp p : powerUps) {
            p.draw(w);
        }

        boolean darkAbyss = mode == CLASSIC && chapter == 3;
        for (Player p : players) {
            if (p == null) {
                continue;
            }
            if (p.downed || (p.hp > 0 && (p.invincible == 0 || (p.invincible / 5) % 2 == 0))) {
                p.draw(w, frames, playerCount > 1, darkAbyss);
            }
            if (p.isAlive() && KeyCombo.guard) {
                int ga = 90 + (frames % 30) * 5;
                w.setStroke(new BasicStroke(2));
                w.setColor(new Color(255, 210, 70, ga));
                w.drawRect((int) p.x - 6, (int) p.y - 6, Player.WIDTH + 12, Player.HEIGHT + 14);
                w.setStroke(new BasicStroke(1));
            }
        }

        for (double[] sr : shockRings) {
            int rad = (int) sr[2];
            int alpha = Math.min(220, (int) (sr[4] * 11));
            w.setStroke(new BasicStroke(3));
            w.setColor(new Color(255, 160, 70, alpha));
            w.drawOval((int) sr[0] - rad, (int) sr[1] - rad, rad * 2, rad * 2);
            w.setStroke(new BasicStroke(1));
        }

        for (Explosion ex : explosions) {
            ex.draw(w);
        }

        if (novaTime > 0) {
            int r = (36 - novaTime) * 6 + 20;
            Color c = novaColor;
            w.setStroke(new BasicStroke(5));
            w.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.min(240, novaTime * 6)));
            w.drawOval((int) novaX - r, (int) novaY - r, r * 2, r * 2);
            w.setStroke(new BasicStroke(1));
        }

        for (double[] ink : inkSplats) {
            int alpha = Math.min(185, (int) (ink[3] * 1.3));
            int ir = (int) ink[2];
            w.setColor(new Color(14, 6, 26, alpha));
            w.fillOval((int) ink[0] - ir, (int) ink[1] - ir, ir * 2, ir * 2);
            w.fillOval((int) ink[0] - ir / 2 + 24, (int) ink[1] - ir + 12, ir, ir);
        }

        if (!GalaxyDefender.webMode) {
            w.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        }
        for (Popup p : popups) {
            p.draw(w);
        }
        w.dispose();

        if (slowTime > 0) {
            g2.setColor(new Color(60, 100, 255, 28));
            g2.fillRect(0, 0, W, H);
            g2.setColor(new Color(90, 140, 255, 120));
            g2.setStroke(new BasicStroke(4));
            g2.drawRect(2, 2, W - 5, H - 5);
            g2.setStroke(new BasicStroke(1));
        }
        if (flash > 0) {
            g2.setColor(new Color(255, 40, 40, flash * 6));
            g2.fillRect(0, 0, W, H);
        }
        if (whiteFlash > 0) {
            g2.setColor(new Color(255, 255, 255, Math.min(200, whiteFlash * 10)));
            g2.fillRect(0, 0, W, H);
        }

        if (!GalaxyDefender.webMode) {
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        }
        if (hasPlayers()) {
            drawHud(g2);
        }

        if (controlHintTimer > 0 && !levelUpActive && !gameOver && !chapterClear) {
            drawControlHintStrip(g2, Math.min(220, controlHintTimer * 4));
        }

        if (bossWarning > 0) {
            drawWarning(g2);
        }

        if (bannerTime > 0 && !gameOver && !chapterClear && !levelUpActive) {
            int alpha = Math.min(255, bannerTime * 6);
            g2.setFont(bigFont);
            center(g2, banner, H / 2 - 20, new Color(255, 220, 80, alpha));
            if (subBanner.length() > 0) {
                g2.setFont(smallFont);
                center(g2, subBanner, H / 2 + 16, new Color(cyan.getRed(), cyan.getGreen(), cyan.getBlue(), alpha));
            }
        }

        if (levelUpActive) {
            drawLevelUpOverlay(g2);
        }

        if (paused) {
            g2.setColor(new Color(0, 0, 0, 175));
            g2.fillRect(0, 0, W, H);
            g2.setFont(bigFont);
            center(g2, "PAUSED", 290, Color.WHITE);
            g2.setFont(smallFont);
            center(g2, "ESC: RESUME   [B]: AUTO-FIRE (" + (autoFire ? "ON" : "OFF") + ")   [M]: MUTE", 328, new Color(170, 185, 225));
            drawControlHintStrip(g2, 235);
        }

        if (gameOver) {
            drawGameOver(g2);
        }
        if (chapterClear) {
            drawChapterClear(g2);
        }

        if (fade > 0) {
            g2.setColor(new Color(0, 0, 0, fade));
            g2.fillRect(0, 0, W, H);
        }

        KeyCombo.drawToast(g2);
        if (!GalaxyDefender.webMode) {
            Toolkit.getDefaultToolkit().sync();
        }
    }

    // Tiny upward arrow / double-chevron power-up mote for XP!
    void drawXpArrow(Graphics2D g, int x, int y) {
        int bob = (frames / 10 + x) % 2;
        int cy = y - bob;
        // Soft lime-gold glow behind tiny arrow
        g.setColor(new Color(120, 255, 130, 55));
        g.fillRect(x - 4, cy - 4, 9, 9);
        // Upward arrow chevron
        Polygon arrow = new Polygon(
                new int[]{x, x - 4, x - 2, x - 2, x + 2, x + 2, x + 4},
                new int[]{cy - 5, cy, cy, cy + 4, cy + 4, cy, cy}, 7);
        g.setColor(new Color(120, 255, 120));
        g.fillPolygon(arrow);
        // Bright white arrow tip
        g.setColor(Color.WHITE);
        g.fillRect(x - 1, cy - 4, 2, 3);
    }

    void drawBossLasers(Graphics2D g) {
        for (double[] ls : bossLasers) {
            boolean vert = ls[0] == 1;
            int pos = (int) ls[1];
            int thick = (int) ls[2];
            int warn = (int) ls[3];
            int act = (int) ls[4];

            if (warn > 0) {
                boolean blink = (warn / 5) % 2 == 0;
                int fillA = blink ? 85 : 35;
                g.setColor(new Color(255, 25, 45, fillA));
                if (vert) {
                    g.fillRect(pos - thick / 2, 0, thick, H);
                    g.setStroke(new BasicStroke(2));
                    g.setColor(new Color(255, 70, 80, blink ? 230 : 120));
                    g.drawLine(pos - thick / 2, 0, pos - thick / 2, H);
                    g.drawLine(pos + thick / 2, 0, pos + thick / 2, H);
                    g.setStroke(new BasicStroke(1));
                    g.setFont(tinyFont);
                    text(g, "! LASER !", pos - 28, H - 150, new Color(255, 110, 110));
                } else {
                    g.fillRect(0, pos - thick / 2, W, thick);
                    g.setStroke(new BasicStroke(2));
                    g.setColor(new Color(255, 70, 80, blink ? 230 : 120));
                    g.drawLine(0, pos - thick / 2, W, pos - thick / 2);
                    g.drawLine(0, pos + thick / 2, W, pos + thick / 2);
                    g.setStroke(new BasicStroke(1));
                    g.setFont(tinyFont);
                    center(g, "!!! DANGER: GIANT LASER !!!", pos + 4, new Color(255, 120, 120));
                }
            } else if (act > 0) {
                if (vert) {
                    g.setColor(new Color(255, 30, 70, 130));
                    g.fillRect(pos - thick / 2 - 10, 0, thick + 20, H);
                    g.setColor(new Color(255, 85, 110, 225));
                    g.fillRect(pos - thick / 2, 0, thick, H);
                    g.setColor(Color.WHITE);
                    g.fillRect(pos - thick / 4, 0, thick / 2, H);
                } else {
                    g.setColor(new Color(255, 30, 70, 130));
                    g.fillRect(0, pos - thick / 2 - 10, W, thick + 20);
                    g.setColor(new Color(255, 85, 110, 225));
                    g.fillRect(0, pos - thick / 2, W, thick);
                    g.setColor(Color.WHITE);
                    g.fillRect(0, pos - thick / 4, W, thick / 2);
                }
            }
        }
    }

    void drawControlHintStrip(Graphics2D g, int alpha) {
        int y = H - 72;
        g.setColor(new Color(6, 12, 32, Math.min(210, alpha)));
        g.fillRoundRect(12, y - 14, W - 24, 22, 8, 8);
        g.setFont(tinyFont);
        String msg;
        if (playerCount == 2) {
            msg = "P1: WASD + SPACE/F + E/Q   |   P2: ARROWS + ENTER/J + K/L   |   [B] AutoFire";
        } else {
            msg = "MOVE: WASD/Arrows  FIRE: SPACE/F  SKILLS: E & Q (15s)  [B] AutoFire  [ESC] Pause";
        }
        center(g, msg, y + 1, new Color(205, 225, 255, Math.min(255, alpha + 30)));
    }

    void drawWarning(Graphics2D g) {
        int a = ((bossWarning / 8) % 2 == 0) ? 200 : 90;
        g.setColor(new Color(255, 30, 30, 45));
        g.fillRect(0, H / 2 - 80, W, 120);
        g.setColor(new Color(255, 40, 40, a));
        for (int x = -40 + (bossWarning * 2) % 40; x < W; x += 40) {
            g.fillPolygon(new int[]{x, x + 20, x + 30, x + 10}, new int[]{H / 2 - 80, H / 2 - 80, H / 2 - 70, H / 2 - 70}, 4);
            g.fillPolygon(new int[]{x, x + 20, x + 30, x + 30}, new int[]{H / 2 + 30, H / 2 + 30, H / 2 + 40, H / 2 + 40}, 4);
        }
        g.setFont(bigFont);
        center(g, "WARNING", H / 2 - 20, new Color(255, 60, 60, a + 55));
        g.setFont(smallFont);
        center(g, "3-PHASE LEVIATHAN: " + chap.getBossName(), H / 2 + 16, Color.WHITE);
    }

    void drawHud(Graphics2D g) {
        if (GalaxyDefender.webMode) {
            g.setColor(new Color(0, 0, 0, 175));
            g.fillRect(0, 0, W, 76);
        } else {
            g.setPaint(new GradientPaint(0, 0, new Color(0, 0, 0, 205), 0, 96, new Color(0, 0, 0, 0)));
            g.fillRect(0, 0, W, 96);
        }

        drawPlayerHpAndCards(g, players[0], 12, 10);

        if (playerCount == 2) {
            drawPlayerHpAndCards(g, players[1], W - 196, 10);
        } else {
            g.setFont(tinyFont);
            String hs = "BEST " + String.format("%06d", Math.max(score, highScore));
            FontMetrics fm = g.getFontMetrics();
            text(g, hs, W - 14 - fm.stringWidth(hs), 20, green);
            String stg = formatStageLabel();
            g.setFont(smallFont);
            fm = g.getFontMetrics();
            text(g, stg, W - 14 - fm.stringWidth(stg), 40, gold);
            if (autoFire) {
                g.setFont(tinyFont);
                text(g, "AUTO-FIRE ON [B]", W - 130, 58, cyan);
            }
        }

        g.drawImage(Sprites.getCurrency(), W / 2 - 66, 8, null);
        g.setFont(hudFont);
        text(g, String.format("%06d", score), W / 2 - 38, 28, green);

        int xw = 180;
        int xx = (W - xw) / 2;
        int xy = 35;
        g.setColor(new Color(12, 18, 42, 210));
        g.fillRect(xx, xy, xw, 10);
        g.setColor(new Color(115, 245, 130));
        int fill = Math.min(xw - 2, (int) ((xw - 2) * (double) teamXp / Math.max(1, xpToNext)));
        g.fillRect(xx + 1, xy + 1, fill, 8);
        g.setColor(new Color(180, 215, 240));
        g.drawRect(xx, xy, xw, 10);
        g.setFont(tinyFont);
        center(g, "LV " + teamLevel + " (" + teamXp + "/" + xpToNext + ")", xy + 21, cyan);

        if (playerCount == 2) {
            g.setFont(tinyFont);
            center(g, formatStageLabel(), 70, gold);
        }

        if (inMinefieldTransition) {
            int mw = 240;
            int mx = (W - mw) / 2;
            int my = 76;
            double mp = (double) minefieldTimer / (MINEFIELD_SECONDS * 60.0);
            g.setColor(new Color(15, 20, 45, 200));
            g.fillRect(mx, my, mw, 7);
            g.setColor(new Color(255, 185, 65));
            g.fillRect(mx + 1, my + 1, (int) ((mw - 2) * mp), 5);
            g.setColor(gold);
            g.drawRect(mx, my, mw, 7);
        }

        if (boss != null && bossDying == 0) {
            drawBossBar(g);
        }

        drawBottomSkillBars(g);
    }

    String formatStageLabel() {
        if (mode == CLASSIC) {
            if (boss != null || bossWarning > 0) {
                return "CH " + (chapter + 1) + " BOSS";
            } else if (inMinefieldTransition) {
                return "MINES " + (minefieldTimer / 60 + 1) + "s";
            } else if (subWavesTotal > 1) {
                return "CH" + (chapter + 1) + " W" + wave + " (" + subWave + "/" + subWavesTotal + ")";
            } else {
                return "CH " + (chapter + 1) + " WAVE " + wave + "/3";
            }
        }
        return "DEPTH -" + (int) distance + "m";
    }

    void drawPlayerHpAndCards(Graphics2D g, Player p, int x, int y) {
        int bw = 184;
        int bh = 13;
        int armor = p.getArmorPct();
        g.setFont(tinyFont);
        Color tagC = p.index == 0 ? cyan : gold;
        String armStr = armor > 0 ? (" [" + armor + "% ARM]") : "";
        String title = (playerCount > 1 ? "P" + (p.index + 1) + " " : "") + p.type.getName() + armStr;
        text(g, title, x, y + 10, tagC);

        int by = y + 14;
        g.setColor(new Color(12, 15, 36, 220));
        g.fillRect(x, by, bw, bh);

        if (p.displayHp > p.hp) {
            g.setColor(new Color(255, 255, 255, 175));
            g.fillRect(x + 2, by + 2, (int) ((bw - 4) * (p.displayHp / p.maxHp)), bh - 4);
        }

        double ratio = Math.max(0, (double) p.hp / p.maxHp);
        Color hc = p.downed ? new Color(140, 60, 70)
                : (ratio > 0.5 ? new Color(85, 235, 125)
                : (ratio > 0.25 ? new Color(255, 195, 55)
                : (((frames / 8) % 2 == 0) ? new Color(255, 60, 65) : new Color(180, 30, 40))));
        g.setColor(hc);
        g.fillRect(x + 2, by + 2, (int) ((bw - 4) * ratio), bh - 4);
        g.setColor(p.hitShieldCharges > 0 ? cyan : new Color(200, 215, 235));
        g.drawRect(x, by, bw, bh);

        String hpTxt = p.downed ? "SOS REVIVE!" : (p.hp + "/" + p.maxHp + (p.hitShieldCharges > 0 ? " [+" + p.hitShieldCharges + "]" : ""));
        centerInBox(g, hpTxt, x, bw, by + 10, Color.WHITE);

        // Owned Permanent Level-Up Cards Strip (shows mini pixel icon + level 1..3!)
        drawOwnedCardsStrip(g, p, x, by + 16);
    }

    void drawOwnedCardsStrip(Graphics2D g, Player p, int x, int y) {
        int ox = x;
        g.setFont(tinyFont);
        for (int i = 0; i < Upgrade.COUNT; i++) {
            int lv = p.upg[i];
            if (lv <= 0) {
                continue;
            }
            Upgrade u = Upgrade.ALL[i];
            g.setColor(new Color(10, 14, 38, 210));
            g.fillRect(ox, y, 22, 22);
            g.setColor(u.color);
            g.drawRect(ox, y, 22, 22);
            g.drawImage(u.hudIcon, ox + 2, y + 2, null);
            g.setColor(Color.BLACK);
            g.fillRect(ox + 14, y + 13, 8, 9);
            g.setColor(gold);
            g.drawString(String.valueOf(lv), ox + 15, y + 21);
            ox += 24;
            if (ox > x + 172) {
                break;
            }
        }
    }

    void centerInBox(Graphics2D g, String s, int bx, int bw, int y, Color c) {
        FontMetrics fm = g.getFontMetrics();
        text(g, s, bx + (bw - fm.stringWidth(s)) / 2, y, c);
    }

    void drawBossBar(Graphics2D g) {
        int bx = 110;
        int by = 96;
        int bw = 420;
        int bh = 13;
        String pTag = boss.phase == 1 ? " [PHASE 1/3]" : (boss.phase == 2 ? " [PHASE 2/3 - ENRAGED]" : " [PHASE 3/3 - BERSERK]");
        g.setFont(tinyFont);
        center(g, boss.name + pTag, by - 4, Color.WHITE);
        g.setColor(new Color(10, 12, 35, 220));
        g.fillRect(bx, by, bw, bh);
        Color bc = boss.phase == 1 ? new Color(255, 165, 45) : (boss.phase == 2 ? new Color(255, 75, 65) : new Color(245, 40, 145));
        g.setColor(bc);
        g.fillRect(bx + 2, by + 2, (int) ((bw - 4) * (double) boss.hp / boss.maxHp), bh - 4);

        // Phase threshold markers at 33% and 66%
        g.setColor(Color.WHITE);
        int t1 = bx + bw / 3;
        int t2 = bx + bw * 2 / 3;
        g.drawLine(t1, by, t1, by + bh);
        g.drawLine(t2, by, t2, by + bh);

        g.setColor(new Color(230, 230, 245));
        g.drawRect(bx, by, bw, bh);
    }

    void drawBottomSkillBars(Graphics2D g) {
        if (playerCount == 1) {
            Player p1 = players[0];
            drawSkillBox(g, p1, true, 12, H - 36, 155, "[E]");
            drawSkillBox(g, p1, false, 173, H - 36, 155, "[Q]");
            drawTempBuffIcons(g, p1, 336, H - 36);
        } else {
            Player p1 = players[0];
            Player p2 = players[1];
            drawSkillBox(g, p1, true, 10, H - 34, 108, "E");
            drawSkillBox(g, p1, false, 122, H - 34, 108, "Q");
            drawTempBuffIcons(g, p1, 234, H - 34);

            drawSkillBox(g, p2, true, W - 230, H - 34, 108, "K");
            drawSkillBox(g, p2, false, W - 118, H - 34, 108, "L");
            drawTempBuffIcons(g, p2, W - 318, H - 34);
        }
    }

    void drawSkillBox(Graphics2D g, Player pl, boolean isE, int x, int y, int w, String keyLabel) {
        int h = 24;
        ShipType ship = pl.type;
        Color c = isE ? ship.color : new Color(130, 225, 255);
        int activeT = isE ? pl.eTimer : pl.qTimer;
        int dur = Math.max(1, isE ? ship.eDuration : ship.qDuration);
        int cd = isE ? pl.eCooldown : pl.qCooldown;
        int maxCd = pl.getSkillMaxCooldown();
        String skillName = isE ? ship.getEName() : ship.getQName();
        if (w < 120 && skillName.length() > 9) {
            skillName = skillName.substring(0, 9);
        }

        double prog;
        String label;
        boolean ready = false;
        if (activeT > 1) {
            prog = (double) activeT / dur;
            label = keyLabel + ":" + skillName;
        } else if (cd > 0) {
            prog = 1.0 - (double) cd / maxCd;
            label = keyLabel + " " + (cd / 60 + 1) + "s";
        } else {
            prog = 1.0;
            label = keyLabel + ":" + skillName;
            ready = true;
        }

        Polygon box = PixelButton.chamfer(x, y, w, h, 6);
        g.setColor(new Color(10, 12, 35, 205));
        g.fillPolygon(box);
        int a = ready ? (135 + (int) (Math.sin(frames / 8.0) * 50)) : (activeT > 1 ? 150 : 55);
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(30, Math.min(235, a))));
        g.fillRect(x + 2, y + 2, (int) ((w - 4) * Math.max(0, Math.min(1, prog))), h - 4);
        g.setColor(c);
        g.drawPolygon(box);
        g.setFont(tinyFont);
        text(g, label, x + 6, y + 16, Color.WHITE);
    }

    void drawTempBuffIcons(Graphics2D g, Player pl, int x, int y) {
        int[] times = {pl.multiShotTime, pl.speedBootTime, pl.halfShieldTime, pl.hitShieldCharges * 200, pl.fastBulletTime, 0, pl.magnetTime};
        int[] maxes = {540, 540, 600, 600, 540, 1, 600};
        for (int t = 0; t < PowerUp.COUNT; t++) {
            if (times[t] <= 0) {
                continue;
            }
            Color c = PowerUp.COLORS[t];
            g.setColor(new Color(10, 14, 36, 215));
            g.fillRect(x, y, 24, 24);
            g.setColor(c);
            g.drawRect(x, y, 24, 24);
            BufferedImage ic = PowerUp.MINI_ICONS[t];
            g.drawImage(ic, x + 3, y + 2, null);
            double p = Math.min(1.0, (double) times[t] / maxes[t]);
            g.fillRect(x + 2, y + 20, (int) (20 * p), 3);
            x += 26;
        }
    }

    void drawLevelUpOverlay(Graphics2D g) {
        g.setColor(new Color(3, 8, 24, 215));
        g.fillRect(0, 0, W, H);

        if (playerCount == 1) {
            g.setFont(clearFont);
            center(g, "LEVEL UP!  LV " + teamLevel, 115, gold);
            g.setFont(smallFont);
            center(g, "CHOOSE PERMANENT UPGRADE (MAX LV 3)", 148, cyan);
            drawOwnedCardsStrip(g, players[0], W / 2 - 90, 162);

            for (int i = 0; i < 3; i++) {
                drawUpgradeCard(g, soloCardRects[i], players[0], playerCardChoices[0][i], i == playerCardCursor[0], playerCardConfirmed[0] && i == playerCardCursor[0], cyan);
            }
            g.setFont(tinyFont);
            center(g, "A/D or LEFT/RIGHT: select   SPACE / ENTER / CLICK / 1-3: confirm", 505, new Color(180, 195, 230));
        } else {
            // Simultaneous Dual Screen: Top 3 Cards for P1, Bottom 3 Cards for P2!
            g.setFont(hudFont);
            center(g, "TEAM LEVEL UP!  LV " + teamLevel + "  (BOTH PLAYERS CONFIRM)", 34, gold);

            drawCoopUpgradeSection(g, 0, 56, "P1 (" + players[0].type.getName() + ") - A/D Select, SPACE Confirm, Q Undo", cyan);
            g.setColor(new Color(90, 120, 180, 120));
            g.drawLine(24, 362, W - 24, 362);
            drawCoopUpgradeSection(g, 1, 362, "P2 (" + players[1].type.getName() + ") - ARROWS Select, ENTER/K Confirm, L Undo", gold);
        }
    }

    void drawCoopUpgradeSection(Graphics2D g, int pIdx, int topY, String header, Color accent) {
        Player p = players[pIdx];
        g.setFont(tinyFont);
        text(g, header, 32, topY + 18, accent);
        drawOwnedCardsStrip(g, p, 32, topY + 24);

        for (int i = 0; i < 3; i++) {
            boolean sel = i == playerCardCursor[pIdx];
            boolean conf = playerCardConfirmed[pIdx] && sel;
            drawUpgradeCard(g, coopCardRects[pIdx][i], p, playerCardChoices[pIdx][i], sel, conf, accent);
        }
    }

    void drawUpgradeCard(Graphics2D g, Rectangle r, Player p, int upgId, boolean selected, boolean confirmed, Color playerAccent) {
        Upgrade u = Upgrade.ALL[upgId];
        int curLv = p.upg[upgId];
        int nextLv = Math.min(u.maxLevel, curLv + 1);
        boolean maxed = curLv >= u.maxLevel;

        Polygon card = PixelButton.chamfer(r.x, r.y, r.width, r.height, 12);
        if (confirmed) {
            g.setColor(new Color(22, 68, 48, 240));
        } else if (selected) {
            g.setColor(new Color(24, 38, 78, 240));
        } else {
            g.setColor(new Color(10, 15, 38, 225));
        }
        g.fillPolygon(card);

        g.setStroke(new BasicStroke(selected ? 3 : 2));
        g.setColor(confirmed ? green : (selected ? playerAccent : (u.rare ? gold.darker() : new Color(65, 80, 125))));
        g.drawPolygon(card);
        g.setStroke(new BasicStroke(1));

        if (u.rare) {
            g.setFont(tinyFont);
            centerInBox(g, "* RARE *", r.x, r.width, r.y + 18, gold);
        }

        int icx = r.x + r.width / 2;
        int icy = r.y + (r.height > 250 ? 60 : 52);
        g.setColor(new Color(u.color.getRed(), u.color.getGreen(), u.color.getBlue(), 45));
        g.fillOval(icx - 24, icy - 24, 48, 48);
        g.setColor(u.color);
        g.drawOval(icx - 24, icy - 24, 48, 48);
        g.drawImage(u.cardIcon, icx - u.cardIcon.getWidth() / 2, icy - u.cardIcon.getHeight() / 2, null);

        int ty = icy + 38;
        g.setFont(smallFont);
        centerInBox(g, u.getTitle(), r.x, r.width, ty, u.color);

        StringBuilder pips = new StringBuilder();
        for (int s = 1; s <= u.maxLevel; s++) {
            pips.append(s <= nextLv ? "[*] " : "[ ] ");
        }
        g.setFont(tinyFont);
        String lvText = maxed ? "MAXED (LV 3)" : ("LV " + curLv + " -> LV " + nextLv + " / 3");
        centerInBox(g, lvText, r.x, r.width, ty + 20, gold);
        centerInBox(g, pips.toString().trim(), r.x, r.width, ty + 36, gold);

        g.setFont(smallFont);
        centerInBox(g, u.getDesc1(nextLv), r.x, r.width, ty + 62, Color.WHITE);
        g.setFont(tinyFont);
        centerInBox(g, u.getDesc2(nextLv), r.x, r.width, ty + 80, new Color(175, 190, 225));

        if (confirmed) {
            g.setFont(smallFont);
            centerInBox(g, "READY [OK]", r.x, r.width, r.y + r.height - 14, green);
        } else if (selected) {
            g.setFont(tinyFont);
            centerInBox(g, "> CONFIRM <", r.x, r.width, r.y + r.height - 14, playerAccent);
        }
    }

    void drawCard(Graphics2D g, Color border) {
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(0, 0, W, H);
        Polygon card = PixelButton.chamfer(W / 2 - 215, 165, 430, 390, 18);
        g.setColor(new Color(12, 14, 40, 235));
        g.fillPolygon(card);
        g.setStroke(new BasicStroke(2));
        g.setColor(border);
        g.drawPolygon(card);
        g.setStroke(new BasicStroke(1));
    }

    void drawCoopMvp(Graphics2D g, int y) {
        if (playerCount < 2) {
            return;
        }
        g.setFont(smallFont);
        int s1 = players[0].score;
        int s2 = players[1].score;
        center(g, "P1: " + s1 + " PTS   |   P2: " + s2 + " PTS", y, cyan);
        String mvp = s1 > s2 ? "MVP: PLAYER 1 (" + players[0].type.getName() + ")"
                : (s2 > s1 ? "MVP: PLAYER 2 (" + players[1].type.getName() + ")" : "MVP: TIED TEAMWORK!");
        center(g, mvp, y + 22, gold);
    }

    void drawGameOver(Graphics2D g) {
        drawCard(g, red);
        g.setFont(bigFont);
        center(g, "GAME OVER", 226, red);
        g.setFont(smallFont);
        center(g, overReason, 256, new Color(200, 200, 230));
        g.setFont(hudFont);
        center(g, "FINAL SCORE: " + score, 304, Color.WHITE);
        center(g, "PERSONAL BEST: " + highScore, 336, green);
        if (playerCount == 2) {
            drawCoopMvp(g, 370);
        } else if (newRecord && (stars.tick / 20) % 2 == 0) {
            g.setFont(smallFont);
            center(g, "NEW RECORD!", 382, gold);
        }
        if (mode == CLASSIC) {
            g.setFont(tinyFont);
            center(g, "CHAPTER " + (chapter + 1) + ": " + chap.getTitle() + "  (LV " + teamLevel + ")", 436, chap.getColor());
        }
        g.setFont(tinyFont);
        center(g, "R / ENTER: RETRY   ESC: MENU", 538, new Color(150, 150, 190));
    }

    void drawChapterClear(Graphics2D g) {
        if (victory) {
            drawCard(g, gold);
            g.setFont(bigFont);
            center(g, "VICTORY!", 226, gold);
            g.setFont(smallFont);
            center(g, "OCEAN SAFE! LEVIATHAN UNLOCKED!", 256, Color.WHITE);
        } else {
            drawCard(g, chap.getColor());
            g.setFont(clearFont);
            center(g, "CHAPTER " + (chapter + 1) + " CLEAR", 224, chap.getColor());
            g.setFont(smallFont);
            center(g, chap.getBossName() + " DEFEATED", 256, Color.WHITE);
        }
        g.setFont(hudFont);
        center(g, "TEAM SCORE: " + score, 300, Color.WHITE);
        g.setFont(smallFont);
        center(g, "TEAM LEVEL: LV " + teamLevel + "  (CARDS KEPT)", 330, green);
        if (playerCount == 2) {
            drawCoopMvp(g, 364);
        } else if (newRecord && (stars.tick / 20) % 2 == 0) {
            g.setFont(smallFont);
            center(g, "NEW RECORD!", 374, gold);
        }
        g.setFont(tinyFont);
        if (!victory) {
            Chapter next = Chapter.ALL[chapter + 1];
            center(g, "NEXT: CHAPTER " + (chapter + 2) + " - " + next.getTitle(), 436, next.getColor());
            center(g, "ENTER: NEXT CHAPTER   ESC: MENU", 538, new Color(150, 150, 190));
        } else {
            center(g, "ALL CHAPTERS COMPLETE", 436, gold);
            center(g, "ESC: MENU", 538, new Color(150, 150, 190));
        }
    }
}
