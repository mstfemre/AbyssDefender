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
    Starfield stars = new Starfield();

    Timer gameTimer = new Timer(16, this);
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

    // {x, y, vx, vy, val}
    ArrayList<double[]> xpOrbs = new ArrayList<double[]>();
    // {x, y, r, maxR, life}
    ArrayList<double[]> shockRings = new ArrayList<double[]>();
    // {x, y, r, life}
    ArrayList<double[]> inkSplats = new ArrayList<double[]>();
    // {vertical(1/0), pos, thickness, warnLeft, activeLeft, maxActive}
    ArrayList<double[]> bossLasers = new ArrayList<double[]>();

    int mode;
    int difficulty; // 0=EASY, 1=NORMAL, 2=HARD, 3=INSANE
    double enemyHpMult = 1.0;
    double enemyDmgMult = 1.0;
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
            enemyHpMult = 0.80;
            enemyDmgMult = 0.65;
            speedMult = 1.0;
        } else if (difficulty == 1) { // NORMAL
            enemyHpMult = 1.15;
            enemyDmgMult = 1.00;
            speedMult = 1.0;
        } else if (difficulty == 2) { // HARD
            enemyHpMult = 1.65;
            enemyDmgMult = 1.35;
            speedMult = 1.0;
        } else { // INSANE
            enemyHpMult = 2.30;
            enemyDmgMult = 1.65;
            speedMult = 1.30;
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
            showBanner(Theme.pick("CHAPTER ", "ZONE ") + (chapter + 1), chap.getTitle(), 170);
            Sound.music("battle" + chapter);
        } else {
            stars.setTheme(null);
            distance = 0;
            rockSpeed = (2.6 + difficulty * 0.45) * speedMult;
            spawnInterval = Math.max(7, 19 - difficulty * 4);
            spawnCounter = 0;
            bonus = 0;
            speedTimer.start();
            showBanner(Theme.pick("SURVIVE!", "DIVE DEEP!"), "", 100);
            Sound.music("endless");
        }
        lastStep = 0;
        stepAcc = 0;
        gameTimer.start();
    }

    int computeSubWavesTotal() {
        // Easy Ch 1 has 1 subwave. Higher chapters and higher difficulties add 2 or 3 subwaves per wave!
        if (difficulty == 0 && chapter == 0) {
            return 1;
        }
        if (difficulty == 0) {
            return chapter >= 3 ? 3 : 2;
        }
        if (difficulty == 1) {
            return chapter == 0 ? 1 : (chapter >= 3 ? 3 : 2);
        }
        if (difficulty == 2) {
            return chapter >= 2 ? 3 : 2;
        }
        return chapter == 0 ? 2 : 3; // INSANE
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
        double chapterHpScale = enemyHpMult * (1.0 + chapter * 0.24 + (subWave - 1) * 0.12);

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

    long lastStep = 0;
    double stepAcc = 0;

    void runSteps() {
        long now = System.nanoTime();
        if (lastStep == 0 || now - lastStep > 250000000L) {
            lastStep = now - 16666667L;
        }
        stepAcc += (now - lastStep) / 16666667.0;
        lastStep = now;
        int steps = 0;
        while (stepAcc >= 1 && steps < 4) {
            update();
            stepAcc -= 1;
            steps++;
        }
        if (stepAcc > 1) {
            stepAcc = 0;
        }
        if (steps > 0) {
            repaint();
        }
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == gameTimer) {
            runSteps();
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
        int dmg = Math.max(1, (int) Math.round(ship.baseDamage * p.getDamageMult()));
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
            Sound.play(Theme.isOcean() ? "sonar" : "ab1");
        } else if (ship.id == ShipType.SHIP_SIEGE) {
            // Ship 5 Q: Radial Shockwave clearing bullets + 6s full-screen Magnet
            Sound.play(Theme.isOcean() ? "sonar" : "ab3");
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
        double cx = b.x + b.w / 2.0;
        double cy = b.y + b.h / 2.0;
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
        bossLasers.add(new double[]{vertical ? 1 : 0, pos, thickness, warnFrames, activeFrames, activeFrames});
        Sound.play(Theme.isOcean() ? "sonar" : "siren");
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
                        // One-shot lethal on Normal/Hard/Insane (999), heavy 65 dmg on Easy!
                        int laserDmg = difficulty == 0 ? 65 : 999;
                        playerHit(p, laserDmg, true);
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
        showBanner(Theme.pick("ASTEROID BELT!", "MINEFIELD!"),
                MINEFIELD_SECONDS + "s - " + Theme.pick("CLEAR ROCKS & AVOID MINES", "SHATTER ROCKS & DODGE MINES"), 115);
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
        Sound.play(Theme.isOcean() ? "sonar" : "siren");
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
                                playerHit(p, 28, false);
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
                endGame(Theme.pick("THE ALIENS BREACHED THE PERIMETER", "THE SWARM OVERRAN THE REEF"));
                return;
            }
        }

        if (bossWarning > 0) {
            bossWarning--;
            if (bossWarning == 85) {
                Sound.play(Theme.isOcean() ? "sonar" : "siren");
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
            Upgrade u = Upgrade.ALL[upgId];
            popups.add(new Popup(p.x + Player.WIDTH / 2, p.y - 14, u.getTitle() + " LV" + p.upg[upgId], u.color));
            if (p.isAlive()) {
                p.invincible = Math.max(p.invincible, 50);
            }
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
                pu.t++;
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
        Alien a = new Alien(x, y, type, enemyHpMult * (1.0 + chapter * 0.18));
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
        // Difficulty scales shot count & spread!
        int shots = 1 + (difficulty >= 1 && stage() >= 4 ? 1 : 0) + (difficulty >= 2 ? 1 : 0) + (difficulty == 3 ? 1 : 0);
        for (int s = 0; s < shots; s++) {
            Alien a = aliens.get(rnd.nextInt(aliens.size()));
            if (a.state != 0 && rnd.nextBoolean()) {
                continue;
            }
            double speed = (3.4 + chapter * 0.35) * speedMult;
            double ax = a.x + Alien.WIDTH / 2;
            double ay = a.y + Alien.HEIGHT;
            Player target = nearestTargetPlayer(ax, ay);
            double vx = 0;
            if (target != null) {
                double dy = target.y - ay;
                if ((a.type == 5 || difficulty >= 2 || rnd.nextInt(3) == 0) && dy > 60) {
                    vx = (target.x + Player.WIDTH / 2 - ax) / dy * speed;
                    vx = Math.max(-2.6, Math.min(2.6, vx));
                }
            }
            enemyBullets.add(new Bullet(ax, ay, vx, speed, -1));
            if (a.type == 5 || difficulty >= 2) {
                double spread = difficulty >= 3 ? 1.15 : 0.85;
                if (a.type == 5) {
                    enemyBullets.add(new Bullet(ax, ay, vx - spread, speed * 0.92, -1));
                    if (difficulty >= 2) {
                        enemyBullets.add(new Bullet(ax, ay, vx + spread, speed * 0.92, -1));
                    }
                }
            }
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
        String dmgLabel = dmg >= 900 ? Theme.pick("LASER LETHAL!", "TORPEDO HIT!") : ("-" + dmg + " HP");
        popups.add(new Popup(p.x + Player.WIDTH / 2, p.y - 10, dmgLabel, red));
        explosions.add(new Explosion(p.x + Player.WIDTH / 2, p.y + Player.HEIGHT / 2, 24, null));
        p.invincible = 68;
        shake = 15;
        flash = 11;

        if (p.hp <= 0) {
            p.fire = false;
            if (playerCount == 1) {
                endGame(Theme.pick("HULL INTEGRITY LOST", "SUBMARINE CRUSHED BY THE DEEP"));
            } else {
                p.downed = true;
                p.reviveProgress = 0;
                Player ally = getPartner(p);
                if (ally == null || !ally.isAlive()) {
                    endGame(Theme.pick("BOTH SHIPS DESTROYED", "BOTH SUBMARINES LOST AT SEA"));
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

        w.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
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
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.fillRect(0, 0, W, H);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        }
        if (whiteFlash > 0) {
            g2.setColor(new Color(255, 255, 255, Math.min(200, whiteFlash * 10)));
            g2.fillRect(0, 0, W, H);
        }

        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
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
        Toolkit.getDefaultToolkit().sync();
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
                    text(g, Theme.pick("! LASER !", "! SONAR BEAM !"), pos - 28, H - 150, new Color(255, 110, 110));
                } else {
                    g.fillRect(0, pos - thick / 2, W, thick);
                    g.setStroke(new BasicStroke(2));
                    g.setColor(new Color(255, 70, 80, blink ? 230 : 120));
                    g.drawLine(0, pos - thick / 2, W, pos - thick / 2);
                    g.drawLine(0, pos + thick / 2, W, pos + thick / 2);
                    g.setStroke(new BasicStroke(1));
                    g.setFont(tinyFont);
                    center(g, Theme.pick("!!! DANGER: GIANT LASER !!!", "!!! DANGER: SONAR BEAM !!!"), pos + 4, new Color(255, 120, 120));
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

    final Font scoreFont = new Font(Font.MONOSPACED, Font.BOLD, 24);
    final Font stageFont = new Font(Font.MONOSPACED, Font.BOLD, 13);
    final Font resultFont = new Font(Font.MONOSPACED, Font.BOLD, 34);
    final Color danger = new Color(255, 83, 94);
    final Color lowHp = new Color(214, 49, 68);
    final Color healthy = new Color(85, 236, 157);
    final Color rage = new Color(255, 91, 168);
    final Color amber = new Color(255, 189, 65);
    final Color uiShine = new Color(255, 255, 255, 105);
    final Color[] hpColors = {healthy, amber, danger, lowHp, PixelButton.MUTED};
    final BufferedImage[] hpBars = new BufferedImage[5];
    final BufferedImage[] owned = new BufferedImage[2];
    final int[][] ownedLevels = new int[2][];
    BufferedImage hudPanel;
    BufferedImage bossPanel;
    BufferedImage warningPanel;
    BufferedImage hintPanel;
    BufferedImage resultPanel;
    BufferedImage levelPanel;
    Color resultEdge;
    int uiTheme = -1;
    int uiPlayers;
    int warningChapter;
    String lastScore;
    String lastBest;
    int shownScore = -1;
    int shownBest = -1;

    void checkPanels() {
        if (uiTheme == Theme.current && uiPlayers == playerCount) {
            return;
        }
        uiTheme = Theme.current;
        uiPlayers = playerCount;
        hudPanel = bossPanel = warningPanel = hintPanel = resultPanel = levelPanel = null;
        for (int i = 0; i < 2; i++) {
            owned[i] = null;
        }
        for (int i = 0; i < skills.length; i++) {
            skills[i].base = null;
        }
        for (int i = 0; i < upgradeCards.length; i++) {
            upgradeCards[i].image = null;
        }
        java.util.Arrays.fill(buffIcons, null);
    }

    void drawControlHintStrip(Graphics2D g, int alpha) {
        checkPanels();
        if (hintPanel == null) {
            hintPanel = PixelButton.layer(W - 24, 26);
            Graphics2D h = PixelButton.painter(hintPanel);
            PixelButton.panel(h, 0, 0, W - 24, 26, PixelButton.highlight(), 0);
            h.setFont(PixelButton.LABEL);
            String hint = playerCount == 2
                    ? "P1  WASD  SPACE/F  E/Q    |    P2  ARROWS  ENTER/J  K/L    |    [B] Auto-fire"
                    : "WASD/Arrows  Move    SPACE/F  Fire    E/Q  Skills    [B] Auto-fire    ESC  Pause";
            PixelButton.label(h, hint, W / 2 - 12, 17, PixelButton.LIGHT);
            h.dispose();
        }
        java.awt.Composite old = g.getComposite();
        g.setComposite(java.awt.AlphaComposite.SrcOver.derive(Math.max(0, Math.min(255, alpha)) / 255f));
        g.drawImage(hintPanel, 12, H - 88, null);
        g.setComposite(old);
    }

    void drawWarning(Graphics2D g) {
        checkPanels();
        if (warningPanel == null || warningChapter != chapter) {
            warningChapter = chapter;
            warningPanel = PixelButton.layer(W - 64, 102);
            Graphics2D b = PixelButton.painter(warningPanel);
            PixelButton.panel(b, 0, 0, W - 64, 102, danger, 60);
            for (int x = 18; x < W - 90; x += 24) {
                b.setColor(danger);
                b.fillPolygon(PixelButton.chamfer(x, 93, 16, 5, 4));
            }
            b.setFont(PixelButton.BODY);
            PixelButton.label(b, Theme.pick("3-PHASE BOSS   ", "3-PHASE LEVIATHAN   ") + chap.getBossName(),
                    W / 2 - 32, 84, Color.WHITE);
            b.dispose();
        }
        g.drawImage(warningPanel, 32, H / 2 - 68, null);
        g.setFont(resultFont);
        PixelButton.label(g, "WARNING", W / 2, H / 2 - 24, (bossWarning / 8) % 2 == 0 ? danger : Color.WHITE);
    }

    void buildHudPanel() {
        int height = playerCount == 2 ? 86 : 68;
        hudPanel = PixelButton.layer(W, height);
        Graphics2D b = PixelButton.painter(hudPanel);
        PixelButton.panel(b, 5, 2, W - 10, height - 3, PixelButton.highlight(), 0);
        b.setColor(PixelButton.band());
        b.fillRect(214, 11, 2, 48);
        b.fillRect(W - 216, 11, 2, 48);
        if (playerCount == 2) {
            b.fillRect(20, 64, W - 40, 1);
        }
        b.setColor(PixelButton.INK);
        b.fillRect(W / 2 - 88, 34, 176, 8);
        b.fillRect(17, 24, 120, 10);
        if (playerCount == 2) {
            b.fillRect(W - 207, 24, 120, 10);
        }
        b.drawImage(Sprites.getCurrency(), W / 2 - 67, 9, null);
        b.dispose();
        for (int i = 0; i < hpBars.length; i++) {
            hpBars[i] = PixelButton.layer(120, 10);
            b = PixelButton.painter(hpBars[i]);
            for (int x = 0; x < 120; x += 12) {
                b.setColor(hpColors[i]);
                b.fillRect(x, 0, 10, 10);
                b.setColor(uiShine);
                b.fillRect(x, 0, 10, 2);
            }
            b.dispose();
        }
    }

    String scoreDigits(int value) {
        String digits = Integer.toString(value);
        return digits.length() >= 6 ? digits : "000000".substring(digits.length()) + digits;
    }

    void drawHud(Graphics2D g) {
        checkPanels();
        if (hudPanel == null) {
            buildHudPanel();
        }
        g.drawImage(hudPanel, 0, 0, null);
        drawPlayerHpAndCards(g, players[0], 17, 5);
        boolean coop = playerCount == 2;
        if (coop) {
            drawPlayerHpAndCards(g, players[1], W - 207, 5);
        }
        if (shownScore != score || lastScore == null) {
            shownScore = score;
            lastScore = scoreDigits(score);
        }
        int best = Math.max(score, highScore);
        if (shownBest != best || lastBest == null) {
            shownBest = best;
            lastBest = "BEST  " + scoreDigits(best);
        }
        g.setFont(scoreFont);
        PixelButton.label(g, lastScore, W / 2 + 10, 29, Color.WHITE);
        PixelButton.bar(g, W / 2 - 88, 34, 176, 8, (double) teamXp / Math.max(1, xpToNext), PixelButton.highlight());
        g.setFont(PixelButton.LABEL);
        PixelButton.label(g, "LV " + teamLevel + "   XP " + teamXp + "/" + xpToNext, W / 2, 57, PixelButton.LIGHT);
        int right = W - 112;
        g.setFont(coop ? PixelButton.LABEL : PixelButton.BODY);
        PixelButton.label(g, lastBest, coop ? 106 : right, coop ? 79 : 22, healthy);
        g.setFont(stageFont);
        PixelButton.label(g, hudStage(), right, coop ? 79 : 42, gold);
        if (autoFire) {
            g.setFont(PixelButton.LABEL);
            PixelButton.label(g, "[B] AUTO-FIRE ON", coop ? W / 2 : right, coop ? 79 : 59, PixelButton.highlight());
        }
        if (inMinefieldTransition) {
            PixelButton.bar(g, W / 2 - 120, coop ? 88 : 70, 240, 5,
                    minefieldTimer / (MINEFIELD_SECONDS * 60.0), amber);
        }
        if (boss != null && bossDying == 0) {
            drawBossBar(g);
        }
        drawBottomSkillBars(g);
    }

    String hudStage() {
        if (mode != CLASSIC || inMinefieldTransition) {
            return formatStageLabel();
        }
        String zone = Theme.pick("CH ", "ZONE ") + (chapter + 1) + " · ";
        if (boss != null || bossWarning > 0) {
            return zone + "BOSS";
        }
        if (subWavesTotal > 1) {
            return zone + "W" + wave + "  " + subWave + "/" + subWavesTotal;
        }
        return zone + "WAVE " + wave + "/3";
    }

    String formatStageLabel() {
        if (mode == CLASSIC) {
            if (boss != null || bossWarning > 0) {
                return "CH " + (chapter + 1) + " BOSS";
            } else if (inMinefieldTransition) {
                return Theme.pick("BELT ", "MINES ") + (minefieldTimer / 60 + 1) + "s";
            } else if (subWavesTotal > 1) {
                return "CH" + (chapter + 1) + " W" + wave + " (" + subWave + "/" + subWavesTotal + ")";
            } else {
                return "CH " + (chapter + 1) + " WAVE " + wave + "/3";
            }
        }
        return Theme.pick("DIST ", "DEPTH -") + (int) distance + "m";
    }

    void drawHpFill(Graphics2D g, int x, int y, double ratio, int color) {
        int w = Math.min(120, (int) Math.ceil(120 * ratio));
        if (w > 0) {
            g.drawImage(hpBars[color], x, y, x + w, y + 10, 0, 0, w, 10, null);
        }
    }

    void drawPlayerHpAndCards(Graphics2D g, Player p, int x, int y) {
        int armor = p.getArmorPct();
        String tag = playerCount == 2 ? "P" + (p.index + 1) + " " : "";
        String name = tag + p.type.getName();
        if (armor > 0) {
            name += " " + armor + "% ARM";
        }
        if (p.hitShieldCharges > 0) {
            name += " [+" + p.hitShieldCharges + "]";
        }
        g.setFont(PixelButton.LABEL);
        if (g.getFontMetrics().stringWidth(name) > 190) {
            g.setFont(tinyFont);
        }
        text(g, name, x, y + 14, p.index == 0 ? PixelButton.highlight() : gold);
        int by = y + 19;
        if (p.displayHp > p.hp) {
            drawHpFill(g, x, by, (double) p.displayHp / p.maxHp, 4);
        }
        double hp = (double) p.hp / p.maxHp;
        int color = hp > 0.5 ? 0 : hp > 0.25 ? 1 : (frames / 14) % 2 == 0 ? 2 : 3;
        drawHpFill(g, x, by, hp, color);
        if (p.hitShieldCharges > 0) {
            g.setColor(PixelButton.highlight());
            g.drawRect(x - 1, by - 1, 120, 11);
        }
        g.setFont(PixelButton.LABEL);
        text(g, p.downed ? "REVIVE!" : p.hp + "/" + p.maxHp, x + 125, by + 9, p.downed ? danger : Color.WHITE);
        drawOwnedCardsStrip(g, p, x, by + 14);
    }

    void drawOwnedCardsStrip(Graphics2D g, Player p, int x, int y) {
        int id = p.index;
        if (owned[id] == null || !java.util.Arrays.equals(ownedLevels[id], p.upg)) {
            ownedLevels[id] = p.upg.clone();
            owned[id] = PixelButton.layer(190, 23);
            Graphics2D b = PixelButton.painter(owned[id]);
            b.setFont(tinyFont);
            int ox = 0;
            for (int i = 0; i < Upgrade.COUNT && ox < 190; i++) {
                if (p.upg[i] <= 0) {
                    continue;
                }
                Upgrade u = Upgrade.ALL[i];
                b.setColor(PixelButton.INK);
                b.fillRect(ox, 0, 22, 22);
                b.setColor(u.color);
                b.drawRect(ox, 0, 21, 22);
                b.drawImage(u.hudIcon, ox + 2, 2, null);
                b.setColor(PixelButton.INK);
                b.fillRect(ox + 13, 12, 8, 10);
                b.setColor(gold);
                b.drawString(String.valueOf(p.upg[i]), ox + 14, 21);
                ox += 24;
            }
            b.dispose();
        }
        g.drawImage(owned[id], x, y, null);
    }

    void centerInBox(Graphics2D g, String s, int bx, int bw, int y, Color c) {
        FontMetrics fm = g.getFontMetrics();
        text(g, s, bx + (bw - fm.stringWidth(s)) / 2, y, c);
    }

    void drawBossBar(Graphics2D g) {
        int x = W / 2 - 220;
        int y = playerCount == 2 ? 88 : 72;
        if (bossPanel == null) {
            bossPanel = PixelButton.layer(440, 42);
            Graphics2D b = PixelButton.painter(bossPanel);
            PixelButton.panel(b, 0, 0, 440, 42, danger, 17);
            b.setColor(PixelButton.INK);
            b.fillRect(10, 24, 420, 11);
            b.setColor(PixelButton.MUTED);
            b.drawRect(9, 23, 421, 12);
            b.dispose();
        }
        g.drawImage(bossPanel, x, y, null);
        Color c = boss.phase == 1 ? amber : boss.phase == 2 ? danger : rage;
        String phase = boss.phase == 1 ? "PHASE 1/3" : boss.phase == 2 ? "PHASE 2/3  ENRAGED" : "PHASE 3/3  BERSERK";
        g.setFont(stageFont);
        text(g, boss.name, x + 14, y + 16, Color.WHITE);
        text(g, phase, x + 426 - g.getFontMetrics().stringWidth(phase), y + 16, c);
        PixelButton.bar(g, x + 10, y + 24, 420, 11, (double) boss.hp / boss.maxHp, c);
        for (int i = 1; i <= 2; i++) {
            int tx = x + 10 + i * 140;
            g.setColor(PixelButton.INK);
            g.fillRect(tx - 2, y + 23, 5, 13);
            g.setColor(Color.WHITE);
            g.fillRect(tx - 1, y + 21, 3, 8);
        }
    }

    void drawBottomSkillBars(Graphics2D g) {
        int y = H - 40;
        if (playerCount == 1) {
            drawSkillBox(g, players[0], true, 12, y, 155, "E");
            drawSkillBox(g, players[0], false, 173, y, 155, "Q");
            drawTempBuffIcons(g, players[0], 336, y + 4);
        } else {
            drawSkillBox(g, players[0], true, 10, y, 108, "E");
            drawSkillBox(g, players[0], false, 122, y, 108, "Q");
            drawTempBuffIcons(g, players[0], 236, H - 56);
            drawSkillBox(g, players[1], true, W - 230, y, 108, "K");
            drawSkillBox(g, players[1], false, W - 118, y, 108, "L");
            drawTempBuffIcons(g, players[1], W - 312, H - 56);
        }
    }

    static class SkillFace {
        BufferedImage base;
        BufferedImage ready;
        Player owner;
        ShipType ship;
        Color tint;
        boolean waiting;
        int shine = -1;
    }

    final SkillFace[] skills = {new SkillFace(), new SkillFace(), new SkillFace(), new SkillFace()};

    void buildSkill(SkillFace face, Player pl, boolean isE, int w, String key, Color color) {
        face.owner = pl;
        face.ship = pl.type;
        face.waiting = false;
        face.shine = -1;
        face.tint = new Color(color.getRed(), color.getGreen(), color.getBlue(), 80);
        face.base = PixelButton.layer(w, 32);
        Graphics2D b = PixelButton.painter(face.base);
        PixelButton.panel(b, 0, 0, w, 32, color, 0);
        b.setColor(color.darker());
        b.fillRect(7, 7, 21, 20);
        b.setColor(color);
        b.fillRect(7, 5, 21, 19);
        b.setFont(PixelButton.BODY);
        b.setColor(PixelButton.INK);
        b.drawString(key, 17 - b.getFontMetrics().stringWidth(key) / 2, 20);
        b.dispose();
        face.ready = PixelButton.layer(w, 32);
        b = PixelButton.painter(face.ready);
        b.drawImage(face.base, 0, 0, null);
        b.setColor(face.tint);
        b.fillRect(32, 4, w - 42, 24);
        String name = isE ? pl.type.getEName() : pl.type.getQName();
        b.setFont(PixelButton.LABEL);
        int mid = w / 2 + 11;
        if (b.getFontMetrics().stringWidth(name) <= w - 42) {
            PixelButton.label(b, name, mid, 20, Color.WHITE);
        } else {
            int split = name.indexOf(' ');
            b.setFont(tinyFont);
            if (split < 0 && b.getFontMetrics().stringWidth(name) > w - 42) {
                split = name.length() / 2;
            }
            if (split > 0) {
                PixelButton.label(b, name.substring(0, split), mid, 13, Color.WHITE);
                PixelButton.label(b, name.substring(split).trim(), mid, 25, Color.WHITE);
            } else {
                PixelButton.label(b, name, mid, 20, Color.WHITE);
            }
        }
        b.dispose();
    }

    void drawSkillBox(Graphics2D g, Player pl, boolean isE, int x, int y, int w, String keyLabel) {
        SkillFace face = skills[pl.index * 2 + (isE ? 0 : 1)];
        ShipType ship = pl.type;
        Color c = isE ? ship.color : PixelButton.highlight();
        if (face.base == null || face.owner != pl || face.ship != ship) {
            buildSkill(face, pl, isE, w, keyLabel, c);
        }
        int active = isE ? pl.eTimer : pl.qTimer;
        int cd = isE ? pl.eCooldown : pl.qCooldown;
        if (active > 1) {
            face.waiting = true;
            g.drawImage(face.ready, x, y, null);
            int duration = Math.max(1, isE ? ship.eDuration : ship.qDuration);
            PixelButton.bar(g, x + 32, y + 27, w - 42, 2, (double) active / duration, c);
        } else if (cd > 0) {
            face.waiting = true;
            g.drawImage(face.base, x, y, null);
            int height = Math.max(0, 24 - 24 * cd / Math.max(1, pl.getSkillMaxCooldown()));
            g.setColor(face.tint);
            g.fillRect(x + 32, y + 28 - height, w - 42, height);
            g.setFont(PixelButton.LABEL);
            PixelButton.label(g, (cd + 59) / 60 + "s", x + w / 2 + 11, y + 20, Color.WHITE);
        } else {
            g.drawImage(face.ready, x, y, null);
            if (face.waiting) {
                face.waiting = false;
                face.shine = frames;
            }
            int age = frames - face.shine;
            if (face.shine >= 0 && age >= 0 && age < 16) {
                g.setColor(uiShine);
                g.fillRect(x + 32 + age * (w - 54) / 15, y + 4, 12, 24);
            }
        }
    }

    final int[] buffTimes = new int[7];
    final int[] buffLengths = {540, 540, 600, 600, 540, 1, 600};
    final BufferedImage[] buffIcons = new BufferedImage[7];

    void drawTempBuffIcons(Graphics2D g, Player pl, int x, int y) {
        buffTimes[0] = pl.multiShotTime;
        buffTimes[1] = pl.speedBootTime;
        buffTimes[2] = pl.halfShieldTime;
        buffTimes[3] = pl.hitShieldCharges * 200;
        buffTimes[4] = pl.fastBulletTime;
        buffTimes[6] = pl.magnetTime;
        int count = 0;
        for (int t = 0; t < PowerUp.COUNT; t++) {
            if (buffTimes[t] <= 0) {
                continue;
            }
            Color c = PowerUp.COLORS[t];
            if (buffIcons[t] == null) {
                buffIcons[t] = PixelButton.layer(25, 25);
                Graphics2D b = PixelButton.painter(buffIcons[t]);
                b.setColor(PixelButton.INK);
                b.fillRect(0, 0, 25, 25);
                b.setColor(c);
                b.drawRect(0, 0, 24, 24);
                b.drawImage(PowerUp.MINI_ICONS[t], 3, 2, null);
                b.dispose();
            }
            int cols = playerCount == 2 ? 3 : 6;
            int bx = x + count % cols * 26;
            int by = y + count / cols * 26;
            g.drawImage(buffIcons[t], bx, by, null);
            PixelButton.bar(g, bx + 2, by + 20, 20, 3, (double) buffTimes[t] / buffLengths[t], c);
            count++;
        }
    }

    BufferedImage levelFooter;
    BufferedImage coopHeading;

    void buildLevelPanel() {
        int width = W - 42;
        boolean solo = playerCount == 1;
        levelPanel = PixelButton.layer(solo ? width : W - 10, solo ? 116 : 106);
        Graphics2D b = PixelButton.painter(levelPanel);
        if (solo) {
            PixelButton.panel(b, 0, 0, width, 116, PixelButton.highlight(), 52);
            b.setFont(PixelButton.BODY);
            PixelButton.label(b, "CHOOSE A PERMANENT UPGRADE   /   MAX LV 3", width / 2, 76, PixelButton.LIGHT);
            levelFooter = PixelButton.layer(width, 36);
            Graphics2D f = PixelButton.painter(levelFooter);
            PixelButton.panel(f, 0, 0, width, 36, PixelButton.highlight(), 0);
            f.setFont(PixelButton.LABEL);
            PixelButton.label(f, "A/D or LEFT/RIGHT   Select      SPACE / ENTER / CLICK / 1-3   Confirm",
                    width / 2, 22, Color.WHITE);
            f.dispose();
        } else {
            b.setColor(PixelButton.INK);
            b.fillPolygon(PixelButton.chamfer(0, 0, W - 11, 105, 9));
            PixelButton.panel(b, 0, 0, W - 10, 106, PixelButton.highlight(), 34);
            b.setFont(PixelButton.LABEL);
            PixelButton.label(b, "BOTH PLAYERS CONFIRM", W / 2 - 5, 50, PixelButton.MUTED);
            coopHeading = PixelButton.layer(width, 52);
            Graphics2D h = PixelButton.painter(coopHeading);
            PixelButton.panel(h, 0, 0, width, 52, PixelButton.highlight(), 19);
            h.dispose();
        }
        b.dispose();
    }

    void drawLevelUpOverlay(Graphics2D g) {
        checkPanels();
        if (levelPanel == null) {
            buildLevelPanel();
        }
        Color accent = PixelButton.highlight();
        if (playerCount == 1) {
            g.drawImage(levelPanel, 21, 76, null);
            g.setFont(resultFont);
            PixelButton.label(g, "LEVEL UP!   LV " + teamLevel, W / 2, 116, gold);
            int count = 0;
            for (int level : players[0].upg) {
                if (level > 0) {
                    count++;
                }
            }
            drawOwnedCardsStrip(g, players[0], W / 2 - Math.min(count, 8) * 12, 161);
            for (int i = 0; i < 3; i++) {
                boolean selected = i == playerCardCursor[0];
                drawUpgradeCard(g, soloCardRects[i], players[0], playerCardChoices[0][i], selected,
                        selected && playerCardConfirmed[0], accent);
            }
            g.drawImage(levelFooter, 21, 485, null);
        } else {
            g.drawImage(levelPanel, 5, 2, null);
            g.setFont(hudFont);
            PixelButton.label(g, "TEAM LEVEL UP!   LV " + teamLevel, W / 2, 29, gold);
            g.drawImage(coopHeading, 21, 56, null);
            g.drawImage(coopHeading, 21, 362, null);
            drawCoopUpgradeSection(g, 0, 56, "P1 " + players[0].type.getName() + "   A/D Select   SPACE Confirm   Q Undo", accent);
            drawCoopUpgradeSection(g, 1, 362, "P2 " + players[1].type.getName() + "   ARROWS Select   ENTER/K Confirm   L Undo", gold);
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

    static class UpgradeFace {
        BufferedImage image;
        int id;
        int level;
        boolean selected;
        boolean confirmed;
    }

    final UpgradeFace[] upgradeCards = {new UpgradeFace(), new UpgradeFace(), new UpgradeFace(),
            new UpgradeFace(), new UpgradeFace(), new UpgradeFace()};

    void drawUpgradeCard(Graphics2D g, Rectangle r, Player p, int upgId, boolean selected, boolean confirmed, Color playerAccent) {
        Rectangle[] row = playerCount == 1 ? soloCardRects : coopCardRects[p.index];
        int slot = r == row[0] ? 0 : r == row[1] ? 1 : 2;
        UpgradeFace face = upgradeCards[p.index * 3 + slot];
        int level = p.upg[upgId];
        if (face.image == null || face.image.getWidth() != r.width || face.image.getHeight() != r.height) {
            face.image = PixelButton.layer(r.width, r.height);
            face.id = -1;
        }
        if (face.id != upgId || face.level != level || face.selected != selected || face.confirmed != confirmed) {
            face.id = upgId;
            face.level = level;
            face.selected = selected;
            face.confirmed = confirmed;
            drawUpgradeFace(face, playerAccent);
        }
        g.drawImage(face.image, r.x, r.y, null);
    }

    void drawCardText(Graphics2D g, String value, int w, int y, Font font, Color color) {
        g.setFont(font);
        if (g.getFontMetrics().stringWidth(value) > w - 12) {
            g.setFont(PixelButton.LABEL);
        }
        if (g.getFontMetrics().stringWidth(value) > w - 12) {
            g.setFont(tinyFont);
        }
        PixelButton.label(g, value, w / 2, y, color);
    }

    void drawUpgradeFace(UpgradeFace face, Color accent) {
        Upgrade u = Upgrade.ALL[face.id];
        int next = Math.min(u.maxLevel, face.level + 1);
        int w = face.image.getWidth();
        int h = face.image.getHeight();
        Graphics2D b = PixelButton.painter(face.image);
        b.setBackground(new Color(0, true));
        b.clearRect(0, 0, w, h);
        Color edge = face.confirmed ? healthy : face.selected ? accent : u.rare ? gold : PixelButton.MUTED;
        PixelButton.panel(b, 0, 0, w, h, edge, 24);
        if (face.selected) {
            b.setColor(edge);
            b.drawPolygon(PixelButton.chamfer(2, 2, w - 5, h - 5, 8));
            b.fillRect(6, h - 28, w - 16, 22);
        }
        drawCardText(b, u.getTitle(), w, 20, PixelButton.BODY, Color.WHITE);
        int cx = w / 2;
        int cy = h > 250 ? 76 : 60;
        b.setColor(PixelButton.INK);
        b.fillOval(cx - 26, cy - 26, 52, 52);
        b.setColor(u.color);
        b.drawOval(cx - 26, cy - 26, 52, 52);
        b.drawImage(u.cardIcon, cx - u.cardIcon.getWidth() / 2, cy - u.cardIcon.getHeight() / 2, null);
        String level = face.level >= u.maxLevel ? "MAX LV " + u.maxLevel : "LV " + face.level + " > " + next;
        drawCardText(b, (u.rare ? "RARE   " : "") + level, w, cy + 42, PixelButton.LABEL, gold);
        for (int i = 0; i < u.maxLevel; i++) {
            b.setColor(i < next ? gold : PixelButton.band());
            b.fillRect(cx - u.maxLevel * 13 + i * 26, cy + 50, 22, 5);
        }
        int desc = cy + (h > 250 ? 88 : 76);
        drawCardText(b, u.getDesc1(next), w, desc, PixelButton.BODY, Color.WHITE);
        drawCardText(b, u.getDesc2(next), w, desc + 19, PixelButton.LABEL, PixelButton.LIGHT);
        if (face.selected) {
            String action = face.confirmed ? "READY [OK]" : "> CONFIRM <";
            b.setFont(PixelButton.LABEL);
            b.setColor(PixelButton.INK);
            b.drawString(action, (w - b.getFontMetrics().stringWidth(action)) / 2, h - 13);
        }
        b.dispose();
    }

    void drawCard(Graphics2D g, Color border) {
        checkPanels();
        if (resultPanel == null || !border.equals(resultEdge)) {
            resultEdge = border;
            resultPanel = PixelButton.layer(478, 390);
            Graphics2D b = PixelButton.painter(resultPanel);
            PixelButton.panel(b, 0, 0, 478, 390, PixelButton.highlight(), 72);
            b.setColor(border);
            b.fillRect(143, 74, 192, 3);
            b.setColor(PixelButton.band());
            b.fillRect(24, 342, 430, 2);
            b.dispose();
        }
        g.drawImage(resultPanel, W / 2 - 239, 165, null);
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
        drawCard(g, danger);
        g.setFont(resultFont);
        PixelButton.label(g, Theme.pick("GAME OVER", "SUB LOST"), W / 2, 215, danger);
        drawCardText(g, overReason, W, 262, PixelButton.BODY, PixelButton.LIGHT);
        g.setFont(scoreFont);
        PixelButton.label(g, "FINAL SCORE  " + scoreDigits(score), W / 2, 310, Color.WHITE);
        g.setFont(hudFont);
        PixelButton.label(g, "PERSONAL BEST  " + scoreDigits(highScore), W / 2, 342, healthy);
        if (playerCount == 2) {
            drawCoopMvp(g, 382);
        } else if (newRecord) {
            g.setFont(PixelButton.BODY);
            PixelButton.label(g, "NEW RECORD!", W / 2, 388, (stars.tick / 20) % 2 == 0 ? gold : Color.WHITE);
        }
        if (mode == CLASSIC) {
            g.setFont(stageFont);
            PixelButton.label(g, Theme.pick("CHAPTER ", "ZONE ") + (chapter + 1) + " · " + chap.getTitle()
                    + "   LV " + teamLevel, W / 2, 453, PixelButton.highlight());
        }
        g.setFont(PixelButton.BODY);
        PixelButton.label(g, "R / ENTER   Retry      ESC   Menu", W / 2, 537, PixelButton.LIGHT);
    }

    void drawChapterClear(Graphics2D g) {
        if (victory) {
            drawCard(g, gold);
            g.setFont(resultFont);
            PixelButton.label(g, Theme.pick("VICTORY!", "ABYSS SECURED!"), W / 2, 215, gold);
            g.setFont(PixelButton.BODY);
            PixelButton.label(g, Theme.pick("GALAXY SAFE! DREADNOUGHT UNLOCKED!", "OCEAN SAFE! LEVIATHAN UNLOCKED!"), W / 2, 259, Color.WHITE);
        } else {
            drawCard(g, chap.getColor());
            g.setFont(resultFont);
            PixelButton.label(g, Theme.pick("CHAPTER ", "ZONE ") + (chapter + 1) + " CLEAR", W / 2, 215, PixelButton.highlight());
            g.setFont(PixelButton.BODY);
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
            center(g, Theme.pick("NEXT: CHAPTER ", "NEXT: ZONE ") + (chapter + 2) + " - " + next.getTitle(), 436, next.getColor());
            center(g, "ENTER: NEXT CHAPTER   ESC: MENU", 538, new Color(150, 150, 190));
        } else {
            center(g, "ALL CHAPTERS COMPLETE", 436, gold);
            center(g, "ESC: MENU", 538, new Color(150, 150, 190));
        }
    }
}
