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

/** Tek ve iki kisilik ana oyun: oyun dongusu, carpismalar, dalgalar ve ekrana cizim. */
public class GamePanel extends JPanel implements ActionListener, KeyListener, MouseListener, MouseMotionListener, FocusListener {

    public static final int CLASSIC = 1;
    public static final int ENDLESS = 2;

    public static final int MINEFIELD_SECONDS = 20;
    public static final boolean MINEFIELD_AFTER_EVERY_WAVE = true;

    public static boolean autoFire = false;

    static final int SCREEN_WIDTH = AbyssDefender.SCREEN_WIDTH;
    static final int SCREEN_HEIGHT = AbyssDefender.SCREEN_HEIGHT;

    AbyssDefender frame;
    Random random = new Random();
    Ocean stars = new Ocean();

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
    ButtonCursor cursor;

    Font tinyFont = new Font(Font.MONOSPACED, Font.BOLD, 11);
    Font smallFont = new Font(Font.MONOSPACED, Font.BOLD, 14);
    Font hudFont = new Font(Font.MONOSPACED, Font.BOLD, 22);
    Font clearFont = new Font(Font.MONOSPACED, Font.BOLD, 34);
    Font bigFont = new Font(Font.MONOSPACED, Font.BOLD, 46);
    Color cyan = new Color(90, 230, 255);
    Color green = new Color(140, 255, 120);
    Color gold = new Color(255, 210, 70);
    Color red = new Color(255, 70, 70);

    public GamePanel(AbyssDefender frame) {
        this.frame = frame;
        setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        setBackground(Color.BLACK);
        setLayout(null);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);
        addFocusListener(this);

        for (int buttonIndex = 0; buttonIndex < 3; buttonIndex++) {
            soloCardRects[buttonIndex] = new Rectangle(32 + buttonIndex * 196, 205, 184, 265);
            coopCardRects[0][buttonIndex] = new Rectangle(32 + buttonIndex * 196, 108, 184, 232);
            coopCardRects[1][buttonIndex] = new Rectangle(32 + buttonIndex * 196, 414, 184, 232);
        }

        restartButton = addButton("RETRY", SCREEN_WIDTH / 2 - 170, 468);
        nextButton = addButton("NEXT CHAPTER", SCREEN_WIDTH / 2 - 170, 468);
        menuButton = addButton("MENU", SCREEN_WIDTH / 2 + 10, 468);
        resumeButton = addButton("RESUME", SCREEN_WIDTH / 2 - 170, 380);
        quitButton = addButton("MENU", SCREEN_WIDTH / 2 + 10, 380);
        cursor = new ButtonCursor(new PixelButton[][] {{resumeButton, quitButton, restartButton, nextButton, menuButton}});
    }

    PixelButton addButton(String text, int drawX, int drawY) {
        PixelButton button = new PixelButton(text, 17, cyan);
        button.setBounds(drawX, drawY, 160, 46);
        button.addActionListener(this);
        button.setVisible(false);
        add(button);
        return button;
    }

    public boolean hasPlayers() {
        return players != null && players.length > 0 && players[0] != null;
    }

    public Player nearestPlayer(double fromX, double fromY) {
        Player best = null;
        double bestDist = Double.MAX_VALUE;
        for (Player player : players) {
            if (player != null && player.isAlive()) {
                double targetX = player.positionX + Player.WIDTH / 2.0;
                double targetY = player.positionY + Player.HEIGHT / 2.0;
                double distance = (targetX - fromX) * (targetX - fromX) + (targetY - fromY) * (targetY - fromY);
                if (distance < bestDist) {
                    bestDist = distance;
                    best = player;
                }
            }
        }
        if (best == null && hasPlayers()) {
            return players[0];
        }
        return best;
    }

    public Player nearestTargetPlayer(double fromX, double fromY) {
        Player best = null;
        double bestDist = Double.MAX_VALUE;
        for (Player player : players) {
            if (player != null && player.isAlive() && !player.stealthOn()) {
                double targetX = player.positionX + Player.WIDTH / 2.0;
                double targetY = player.positionY + Player.HEIGHT / 2.0;
                double distance = (targetX - fromX) * (targetX - fromX) + (targetY - fromY) * (targetY - fromY);
                if (distance < bestDist) {
                    bestDist = distance;
                    best = player;
                }
            }
        }
        return best != null ? best : nearestPlayer(fromX, fromY);
    }

    Player getPartner(Player player) {
        if (playerCount < 2) {
            return null;
        }
        return player.index == 0 ? players[1] : players[0];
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

    public void start(int gameMode, int difficultyLevel, int shipOne, int chapterNumber) {
        start(gameMode, difficultyLevel, shipOne, (shipOne + 1) % 4, 1, chapterNumber);
    }

    public void start(int gameMode, int difficultyLevel, int shipOne, int shipTwo, int pCount, int chapterNumber) {
        mode = gameMode;
        difficulty = difficultyLevel;
        ship1Index = shipOne;
        ship2Index = shipTwo;
        playerCount = pCount;
        chapter = chapterNumber;
        setupDifficultyMultipliers();

        score = 0;
        teamLevel = 1;
        teamXp = 0;
        xpToNext = playerCount == 2 ? 185 : 135;

        players = new Player[playerCount];
        if (playerCount == 1) {
            players[0] = new Player(0, ShipType.ALL[shipOne], SCREEN_WIDTH / 2.0 - Player.WIDTH / 2.0, SCREEN_HEIGHT - 110);
        } else {
            players[0] = new Player(0, ShipType.ALL[shipOne], SCREEN_WIDTH / 2.0 - 95, SCREEN_HEIGHT - 110);
            players[1] = new Player(1, ShipType.ALL[shipTwo], SCREEN_WIDTH / 2.0 + 50, SCREEN_HEIGHT - 110);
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
                players[0].resetForChapter(SCREEN_WIDTH / 2.0 - Player.WIDTH / 2.0, SCREEN_HEIGHT - 110);
            } else {
                players[0].resetForChapter(SCREEN_WIDTH / 2.0 - 95, SCREEN_HEIGHT - 110);
                players[1].resetForChapter(SCREEN_WIDTH / 2.0 + 50, SCREEN_HEIGHT - 110);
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
            showBanner("ZONE " + (chapter + 1), chap.getTitle(), 170);
            Sound.music(chap.bossType == Boss.VOLT ? "battle4" : (chap.bossType == Boss.QUEEN ? "battle3" : "battle" + chapter));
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
        lastStep = 0;
        stepAcc = 0;
        gameTimer.start();
    }

    int computeSubWavesTotal() {
        if (chapter == 0) return 1;
        if (chapter == 1) return 2;
        if (chapter == 2) return difficulty >= 2 ? 3 : 2;
        return 3;
    }

    public void stop() {
        Arrays.fill(rawKeys, false);
        Sound.setDuck(false);
        gameTimer.stop();
        alienShootTimer.stop();
        speedTimer.stop();
    }

    void showBanner(String text, String subtitle, int time) {
        banner = text;
        subBanner = subtitle;
        bannerTime = time;
    }

    int stage() {
        return chapter * 3 + wave;
    }

    // Yeni dusman dalgasini olusturur.
    void createWave() {
        aliens.clear();
        String[] baseRows = chap.waves[wave - 1];
        double chapterHpScale = enemyHpMult;

        // Increase columns in later chapters / subwaves so creature counts grow!
        int extraCols = Math.min(2, (chapter >= 2 ? 1 : 0) + (subWave >= 2 && difficulty >= 2 ? 1 : 0));
        int totalCols = baseRows[0].length() + extraCols;
        int colStep = totalCols >= 10 ? 54 : (totalCols == 9 ? 58 : 60);
        int startX = (SCREEN_WIDTH - (totalCols - 1) * colStep - Alien.WIDTH) / 2;

        for (int rowIndex = 0; rowIndex < baseRows.length; rowIndex++) {
            String rowPattern = baseRows[rowIndex];
            for (int column = 0; column < totalCols; column++) {
                char symbol;
                if (column < rowPattern.length()) {
                    symbol = rowPattern.charAt(column);
                } else {
                    symbol = rowPattern.charAt(column % rowPattern.length());
                }
                if (symbol != '.') {
                    int type = symbol - '0';
                    if (subWave >= 2 && type <= 2 && (rowIndex + column + subWave) % 5 == 0) {
                        type = chapter >= 2 ? 6 : 3;
                    }
                    aliens.add(new Alien(startX + column * colStep, 92 + rowIndex * 42, type, chapterHpScale));
                }
            }
        }
        // Add an extra reinforcement vanguard row on part 3
        if (subWave == 3 && baseRows.length < 5) {
            int rowIndex = baseRows.length;
            int vanguardType = chapter >= 2 ? 5 : 3;
            for (int column = 1; column < totalCols - 1; column += 2) {
                aliens.add(new Alien(startX + column * colStep, 92 + rowIndex * 42, vanguardType, chapterHpScale));
            }
        }

        alienDir = 1;
        alienSpeed = (chap.speed + 0.10 * (wave - 1) + 0.06 * (subWave - 1)) * speedMult;
        diveTimer = 0;
    }

    int shootDelay() {
        int base = difficulty == 0 ? 1350 : (difficulty == 1 ? 1100 : (difficulty == 2 ? 860 : 660));
        int delay = base - (stage() - 1) * 45;
        return Math.max(260, delay);
    }

    long lastStep = 0;
    double stepAcc = 0;

    // Zamanlayicidan gelen sureye gore oyunu sabit hizda (saniyede 60 adim) ilerletir.
    void runSteps() {
        long currentTime = System.nanoTime();
        if (lastStep == 0 || currentTime - lastStep > 250000000L) {
            lastStep = currentTime - 16666667L;
        }
        stepAcc += (currentTime - lastStep) / 16666667.0;
        lastStep = currentTime;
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

    // Zamanlayici ve dugme olaylarini karsilar.
    public void actionPerformed(ActionEvent event) {
        if (event.getSource() == gameTimer) {
            runSteps();
        } else if (event.getSource() == alienShootTimer) {
            alienShoot();
        } else if (event.getSource() == speedTimer) {
            speedUp();
        } else if (event.getSource() == restartButton) {
            start(mode, difficulty, ship1Index, ship2Index, playerCount, mode == CLASSIC ? chapter : 0);
        } else if (event.getSource() == nextButton) {
            nextChapter();
        } else if (event.getSource() == menuButton || event.getSource() == quitButton) {
            frame.showMenu();
        } else if (event.getSource() == resumeButton) {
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
            Player playerOne = players[0];
            playerOne.left = isKeyDown(KeyEvent.VK_A) || isKeyDown(KeyEvent.VK_LEFT);
            playerOne.right = isKeyDown(KeyEvent.VK_D) || isKeyDown(KeyEvent.VK_RIGHT);
            playerOne.movingUp = isKeyDown(KeyEvent.VK_W) || isKeyDown(KeyEvent.VK_UP);
            playerOne.down = isKeyDown(KeyEvent.VK_S) || isKeyDown(KeyEvent.VK_DOWN);
            playerOne.fire = autoFire || isKeyDown(KeyEvent.VK_SPACE) || isKeyDown(KeyEvent.VK_F) || isKeyDown(KeyEvent.VK_ENTER);
        } else {
            Player playerOne = players[0];
            Player playerTwo = players[1];
            playerOne.left = isKeyDown(KeyEvent.VK_A);
            playerOne.right = isKeyDown(KeyEvent.VK_D);
            playerOne.movingUp = isKeyDown(KeyEvent.VK_W);
            playerOne.down = isKeyDown(KeyEvent.VK_S);
            playerOne.fire = autoFire || isKeyDown(KeyEvent.VK_SPACE) || isKeyDown(KeyEvent.VK_F);

            playerTwo.left = isKeyDown(KeyEvent.VK_LEFT);
            playerTwo.right = isKeyDown(KeyEvent.VK_RIGHT);
            playerTwo.movingUp = isKeyDown(KeyEvent.VK_UP);
            playerTwo.down = isKeyDown(KeyEvent.VK_DOWN);
            playerTwo.fire = autoFire || isKeyDown(KeyEvent.VK_ENTER) || isKeyDown(KeyEvent.VK_NUMPAD0) || isKeyDown(KeyEvent.VK_J);
        }
    }

    // Her karede cagrilir: durumu bir adim ilerletir.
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
            double[] ring = shockRings.get(i);
            ring[2] += (ring[3] - ring[2]) * 0.22;
            ring[4]--;
            if (ring[4] <= 0) {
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

        for (Player player : players) {
            updateSinglePlayer(player);
        }
        updateCoopRevive();
        updatePowerUps();
        updateXpOrbs();
        updateBossLasers();

        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet bullet = bullets.get(i);
            bullet.update();
            if (bullet.skillBomb && bullet.tick >= 34) {
                bullets.remove(i);
                explodePlayerBomb(bullet);
                continue;
            }
            if (bullet.isOut()) {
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

    void updateSinglePlayer(Player player) {
        if (player.downed) {
            player.pushTrail();
            return;
        }
        movePlayer(player);

        if (player.eTimer > 0) {
            player.eTimer--;
        }
        if (player.qTimer > 0) {
            player.qTimer--;
        }
        if (player.eCooldown > 0) {
            player.eCooldown--;
            if (player.eCooldown == 0) {
                popups.add(new Popup(player.positionX + Player.WIDTH / 2, player.positionY - 8, "E READY", player.type.color));
                Sound.play("ready");
            }
        }
        if (player.qCooldown > 0) {
            player.qCooldown--;
            if (player.qCooldown == 0) {
                popups.add(new Popup(player.positionX + Player.WIDTH / 2, player.positionY - 8, "Q READY", player.type.color));
                Sound.play("ready");
            }
        }
        if (player.fireCooldown > 0) {
            player.fireCooldown--;
        }
        if (player.fire && player.fireCooldown == 0) {
            shoot(player);
        }
        if (player.invincible > 0) {
            player.invincible--;
        }

        if (player.multiShotTime > 0) {
            player.multiShotTime--;
        }
        if (player.speedBootTime > 0) {
            player.speedBootTime--;
        }
        if (player.halfShieldTime > 0) {
            player.halfShieldTime--;
        }
        if (player.fastBulletTime > 0) {
            player.fastBulletTime--;
        }
        if (player.magnetTime > 0) {
            player.magnetTime--;
        }

        int regInt = player.getRegenIntervalFrames();
        if (regInt > 0) {
            player.regenTick++;
            if (player.regenTick >= regInt) {
                player.regenTick = 0;
                if (player.health < player.maxHp) {
                    player.heal(5);
                    popups.add(new Popup(player.positionX + Player.WIDTH / 2, player.positionY - 6, "+5 HP", green));
                }
            }
        }
    }

    void updateCoopRevive() {
        if (playerCount < 2) {
            return;
        }
        for (Player player : players) {
            if (player.downed) {
                Player ally = getPartner(player);
                if (ally != null && ally.isAlive()) {
                    double deltaX = (player.positionX + Player.WIDTH / 2.0) - (ally.positionX + Player.WIDTH / 2.0);
                    double deltaY = (player.positionY + Player.HEIGHT / 2.0) - (ally.positionY + Player.HEIGHT / 2.0);
                    if (deltaX * deltaX + deltaY * deltaY <= 75 * 75) {
                        player.reviveProgress += 2;
                        if (player.reviveProgress >= Player.REVIVE_NEEDED) {
                            player.downed = false;
                            player.reviveProgress = 0;
                            player.health = Math.max(25, player.maxHp * 35 / 100);
                            player.displayHp = player.health;
                            player.invincible = 120;
                            popups.add(new Popup(player.positionX + Player.WIDTH / 2, player.positionY - 12, "P" + (player.index + 1) + " REVIVED!", green));
                            Sound.play("revive");
                        }
                    } else if (player.reviveProgress > 0) {
                        player.reviveProgress--;
                    }
                }
            }
        }
    }

    // Oyuncuyu basili tuslara gore hareket ettirir.
    void movePlayer(Player player) {
        double deltaX = 0;
        double deltaY = 0;
        if (player.left) {
            deltaX -= 1;
        }
        if (player.right) {
            deltaX += 1;
        }
        if (player.movingUp) {
            deltaY -= 1;
        }
        if (player.down) {
            deltaY += 1;
        }
        if (deltaX != 0 && deltaY != 0) {
            deltaX *= 0.7071;
            deltaY *= 0.7071;
        }
        double speed = player.getSpeed();
        if (player.dashTime > 0) {
            double dashProgress = player.dashTime / (double) Player.DASH_TIME;
            player.positionX += player.dashDX * 15 * dashProgress + deltaX * speed * 0.3;
            player.positionY += player.dashDY * 15 * dashProgress + deltaY * speed * 0.3;
            player.dashTime--;
        } else {
            player.positionX += deltaX * speed;
            player.positionY += deltaY * speed;
        }
        player.pushTrail();
        if (deltaX > 0) {
            player.lastDirX = 1;
        } else if (deltaX < 0) {
            player.lastDirX = -1;
        }
        player.moveY = deltaY < 0 ? -1 : (deltaY > 0 ? 1 : 0);

        int minY = (mode == CLASSIC && !inMinefieldTransition && boss == null) ? SCREEN_HEIGHT / 2 - 40 : 125;
        player.positionX = Math.max(5, Math.min(SCREEN_WIDTH - Player.WIDTH - 5, player.positionX));
        player.positionY = Math.max(minY, Math.min(SCREEN_HEIGHT - Player.HEIGHT - 34, player.positionY));
    }

    // Oyuncunun ates etmesini saglar.
    void shoot(Player player) {
        ShipType ship = player.type;
        double delayD = ship.fireDelay / player.getFireRateMult();
        int delay = Math.max(3, (int) Math.round(delayD));

        int style = ship.weapon;
        if (ship.shipId == ShipType.SHIP_BALANCED && player.eTimer > 0) {
            style = 4;
        }

        double bSpeed = player.getBulletSpeed();
        int damage = Math.max(1, (int) Math.round(ship.baseDamage * player.getDamageMult() * playerDmgMult));
        int baseCount = ship.weapon == ShipType.TWIN ? 2 : 1;
        int totalBullets = baseCount + player.getExtraBullets();

        double centerX = player.positionX + Player.WIDTH / 2.0;
        double topY = player.positionY - 8;

        if (totalBullets == 1) {
            spawnPlayerShot(player, centerX, topY, 0, -bSpeed, style, damage);
        } else if (totalBullets == 2) {
            spawnPlayerShot(player, player.positionX + 10, topY + 4, 0, -bSpeed, style, damage);
            spawnPlayerShot(player, player.positionX + Player.WIDTH - 10, topY + 4, 0, -bSpeed, style, damage);
        } else {
            // Fan out 3+ stacked projectiles cleanly!
            double maxSpread = Math.min(0.44, 0.11 * (totalBullets - 1));
            for (int i = 0; i < totalBullets; i++) {
                double frac = (double) i / (totalBullets - 1) - 0.5; // -0.5 .. +0.5
                double angle = -Math.PI / 2.0 + frac * maxSpread * 2.0;
                double offsetX = frac * Math.min(26, totalBullets * 6);
                spawnPlayerShot(player, centerX + offsetX, topY + Math.abs(frac) * 8, Math.cos(angle) * bSpeed, Math.sin(angle) * bSpeed, style, damage);
            }
        }

        player.fireCooldown = delay;
        if (style == 4) {
            Sound.play("shoot4");
        } else if (style == 5) {
            Sound.play("shoot2");
        } else {
            Sound.play("shoot" + Math.min(3, ship.weapon));
        }
    }

    void spawnPlayerShot(Player player, double centerX, double positionY, double velocityX, double velocityY, int style, int damage) {
        Bullet bullet = new Bullet(centerX, positionY, velocityX, velocityY, style);
        bullet.ownerIndex = player.index;
        bullet.damage = damage;
        if (style == ShipType.TORPEDO) {
            bullet.explosive = true;
            bullet.blastRadius = (player.type.shipId == ShipType.SHIP_SIEGE && player.eTimer > 0) ? 105 : 75;
        }
        bullets.add(bullet);
    }

    // E Skill for each of the 5 ships (all base 15s CD)
    void useESkill(Player player) {
        if (gameOver || paused || chapterClear || levelUpActive || !player.isAlive() || player.eCooldown > 0) {
            return;
        }
        ShipType ship = player.type;
        player.eCooldown = player.getSkillMaxCooldown();
        player.eTimer = ship.eDuration;
        popups.add(new Popup(player.positionX + Player.WIDTH / 2, player.positionY - 10, ship.getEName() + "!", ship.color));

        if (ship.shipId == ShipType.SHIP_SIPHON) {
            // Ship 4 E: Launch forward AoE bomb!
            Bullet bomb = new Bullet(player.positionX + Player.WIDTH / 2.0, player.positionY - 10, 0, -7.5, 6);
            bomb.ownerIndex = player.index;
            bomb.damage = (int) Math.round(95 * player.getDamageMult());
            bullets.add(bomb);
            Sound.play("shoot2");
        } else if (ship.shipId == ShipType.SHIP_TANK) {
            // Ship 3 E: 50% Armor active for 6s (handled via p.eTimer > 0 in hasHalfDamageShield)
            Sound.play("ab2");
        } else if (ship.shipId == ShipType.SHIP_STEALTH) {
            // Ship 2 E: Speed + Fire boost
            Sound.play("ab0");
        } else if (ship.shipId == ShipType.SHIP_SIEGE) {
            // Ship 5 E: +65% Damage & Blast Surge
            Sound.play("ab0");
        } else {
            // Ship 1 E: Multishot Volley Burst
            Sound.play("ab0");
        }
    }

    // Q Skill for each of the 5 ships (all base 15s CD)
    void useQSkill(Player player) {
        if (gameOver || paused || chapterClear || levelUpActive || !player.isAlive() || player.qCooldown > 0) {
            return;
        }
        ShipType ship = player.type;
        player.qCooldown = player.getSkillMaxCooldown();
        player.qTimer = ship.qDuration;
        popups.add(new Popup(player.positionX + Player.WIDTH / 2, player.positionY - 10, ship.getQName() + "!", ship.color));

        if (ship.shipId == ShipType.SHIP_BALANCED) {
            // Ship 1 Q: Directional Dash + 2.5s agility boost
            double deltaX = (player.right ? 1 : 0) - (player.left ? 1 : 0);
            double deltaY = (player.down ? 1 : 0) - (player.movingUp ? 1 : 0);
            if (deltaX == 0 && deltaY == 0) {
                deltaX = player.lastDirX;
            }
            double length = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
            player.dashDX = deltaX / length;
            player.dashDY = deltaY / length;
            player.dashTime = Player.DASH_TIME;
            Sound.play("dash");
        } else if (ship.shipId == ShipType.SHIP_STEALTH) {
            // Ship 2 Q: 3s Invisible Stealth
            Sound.play("ab1");
        } else if (ship.shipId == ShipType.SHIP_TANK) {
            // Ship 3 Q: 3 Zero-Damage Hit Shield charges
            player.hitShieldCharges = Math.min(6, Math.max(3, player.hitShieldCharges + 3));
            Sound.play("ab2");
        } else if (ship.shipId == ShipType.SHIP_SIPHON) {
            // Ship 4 Q: Time Dilation (4.5s slow)
            slowTime = Math.max(slowTime, ship.qDuration);
            Sound.play("sonar");
        } else if (ship.shipId == ShipType.SHIP_SIEGE) {
            // Ship 5 Q: Radial Shockwave clearing bullets + 6s full-screen Magnet
            Sound.play("sonar");
            radialPulseBlast(player, 210, 55, true);
        }
    }

    void radialPulseBlast(Player player, double radius, int damage, boolean clearShots) {
        double centerX = player.positionX + Player.WIDTH / 2.0;
        double centerY = player.positionY + Player.HEIGHT / 2.0;
        novaX = centerX;
        novaY = centerY;
        novaColor = player.type.color;
        novaTime = 36;
        shake = 11;

        if (clearShots) {
            for (int i = enemyBullets.size() - 1; i >= 0; i--) {
                Bullet enemyBullet = enemyBullets.get(i);
                double deltaX = enemyBullet.positionX - centerX;
                double deltaY = enemyBullet.positionY - centerY;
                if (deltaX * deltaX + deltaY * deltaY <= radius * radius) {
                    explosions.add(new Explosion(enemyBullet.positionX, enemyBullet.positionY, 4, player.type.color));
                    enemyBullets.remove(i);
                }
            }
        }
        for (int innerIndex = aliens.size() - 1; innerIndex >= 0; innerIndex--) {
            Alien alien = aliens.get(innerIndex);
            double deltaX = (alien.positionX + Alien.WIDTH / 2.0) - centerX;
            double deltaY = (alien.positionY + Alien.HEIGHT / 2.0) - centerY;
            if (deltaX * deltaX + deltaY * deltaY <= radius * radius && alien.hit(damage)) {
                killAlien(innerIndex, player.index);
            }
        }
        for (int innerIndex = asteroids.size() - 1; innerIndex >= 0; innerIndex--) {
            Asteroid asteroid = asteroids.get(innerIndex);
            double deltaX = (asteroid.positionX + asteroid.sizePixels / 2.0) - centerX;
            double deltaY = (asteroid.positionY + asteroid.sizePixels / 2.0) - centerY;
            if (deltaX * deltaX + deltaY * deltaY <= radius * radius && asteroid.hit(damage)) {
                breakAsteroid(innerIndex, player.index);
            }
        }
        for (int innerIndex = mines.size() - 1; innerIndex >= 0; innerIndex--) {
            // Zincirleme patlama listeden birden fazla mayin silmis olabilir.
            if (innerIndex >= mines.size()) {
                continue;
            }
            Mine mine = mines.get(innerIndex);
            double deltaX = (mine.positionX + Mine.SIZE / 2.0) - centerX;
            double deltaY = (mine.positionY + Mine.SIZE / 2.0) - centerY;
            if (deltaX * deltaX + deltaY * deltaY <= radius * radius) {
                detonateMine(innerIndex, player.index, 0);
            }
        }
        if (boss != null && bossDying == 0) {
            double deltaX = (boss.positionX + boss.width / 2.0) - centerX;
            double deltaY = (boss.positionY + boss.height / 2.0) - centerY;
            if (deltaX * deltaX + deltaY * deltaY <= (radius + 50) * (radius + 50) && boss.hit(damage + 25)) {
                bossDefeated();
            }
        }
    }

    void explodePlayerBomb(Bullet bullet) {
        double centerX = bullet.positionX + bullet.width / 2.0;
        double centerY = bullet.positionY + bullet.height / 2.0;
        double radius = bullet.blastRadius;
        shockRings.add(new double[]{centerX, centerY, 8, radius, 18});
        explosions.add(new Explosion(centerX, centerY, bullet.skillBomb ? 24 : 14, null));
        Sound.play(bullet.skillBomb ? "mineboom" : "explode");
        if (bullet.skillBomb) {
            shake = Math.max(shake, 10);
        }
        int splash = bullet.skillBomb ? bullet.damage : Math.max(10, bullet.damage * 2 / 3);
        for (int innerIndex = aliens.size() - 1; innerIndex >= 0; innerIndex--) {
            Alien alien = aliens.get(innerIndex);
            double deltaX = (alien.positionX + Alien.WIDTH / 2.0) - centerX;
            double deltaY = (alien.positionY + Alien.HEIGHT / 2.0) - centerY;
            if (deltaX * deltaX + deltaY * deltaY <= radius * radius && alien.hit(splash)) {
                killAlien(innerIndex, bullet.ownerIndex);
            }
        }
        for (int innerIndex = asteroids.size() - 1; innerIndex >= 0; innerIndex--) {
            Asteroid asteroid = asteroids.get(innerIndex);
            double deltaX = (asteroid.positionX + asteroid.sizePixels / 2.0) - centerX;
            double deltaY = (asteroid.positionY + asteroid.sizePixels / 2.0) - centerY;
            if (deltaX * deltaX + deltaY * deltaY <= radius * radius && asteroid.hit(splash)) {
                breakAsteroid(innerIndex, bullet.ownerIndex);
            }
        }
        if (bullet.skillBomb && boss != null && bossDying == 0) {
            double deltaX = (boss.positionX + boss.width / 2.0) - centerX;
            double deltaY = (boss.positionY + boss.height / 2.0) - centerY;
            if (deltaX * deltaX + deltaY * deltaY <= (radius + 40) * (radius + 40) && boss.hit(splash)) {
                bossDefeated();
            }
        }
    }

    public void spawnBossLaser(boolean vertical, double laserPosition, double thickness, int warnFrames, int activeFrames) {
        int adjWarn = difficulty == 0 ? warnFrames + 20 : (difficulty == 1 ? warnFrames : (difficulty == 2 ? Math.max(48, warnFrames - 24) : Math.max(38, warnFrames - 36)));
        double adjThick = difficulty == 0 ? thickness * 0.85 : (difficulty == 1 ? thickness : (difficulty == 2 ? thickness * 1.18 : thickness * 1.32));
        bossLasers.add(new double[]{vertical ? 1 : 0, laserPosition, adjThick, adjWarn, activeFrames, activeFrames});
        Sound.play(boss != null && boss.type == Boss.VOLT ? "thunder" : "sonar");
    }

    public void bossThrowMine(double positionX, double positionY, double velocityX, double velocityY, boolean isMagnetic) {
        mines.add(new Mine(Math.max(12, Math.min(SCREEN_WIDTH - Mine.SIZE - 12, positionX)), positionY, velocityX, velocityY, isMagnetic));
    }

    void updateBossLasers() {
        for (int i = bossLasers.size() - 1; i >= 0; i--) {
            double[] laser = bossLasers.get(i);
            if (laser[3] > 0) {
                laser[3]--;
                if (laser[3] == 0) {
                    shake = Math.max(shake, 14);
                    Sound.play("ab3");
                }
            } else if (laser[4] > 0) {
                laser[4]--;
                boolean vert = laser[0] == 1;
                int thick = (int) laser[2];
                Rectangle beamRect = vert
                        ? new Rectangle((int) (laser[1] - thick / 2.0), 0, thick, SCREEN_HEIGHT)
                        : new Rectangle(0, (int) (laser[1] - thick / 2.0), SCREEN_WIDTH, thick);
                for (Player player : players) {
                    if (player.isAlive() && player.canBeHit() && beamRect.intersects(player.hitBox())) {
                        // One-shot lethal on Normal/Hard/Insane (999), heavy 65 dmg on Easy!
                        int laserDmg = 22;
                        playerHit(player, laserDmg, true);
                    }
                }
                if (laser[4] <= 0) {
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
                MINEFIELD_SECONDS + "s - " + "SHATTER ROCKS & DODGE MINES", 115);
        Sound.play("wave");
    }

    void finishMinefieldTransition() {
        inMinefieldTransition = false;
        for (Asteroid asteroid : asteroids) {
            explosions.add(new Explosion(asteroid.positionX + asteroid.sizePixels / 2, asteroid.positionY + asteroid.sizePixels / 2, 7, asteroid.getColor()));
        }
        for (Mine mine : mines) {
            explosions.add(new Explosion(mine.positionX + Mine.SIZE / 2, mine.positionY + Mine.SIZE / 2, 7, null));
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
            String subtitle = subWavesTotal > 1 ? ("PART 1 / " + subWavesTotal) : "";
            showBanner("WAVE " + wave, subtitle, 100);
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
        for (Player player : players) {
            if (player.downed) {
                player.downed = false;
                player.reviveProgress = 0;
                player.health = Math.max(20, player.maxHp * 30 / 100);
                player.displayHp = player.health;
                player.invincible = 90;
                popups.add(new Popup(player.positionX + Player.WIDTH / 2, player.positionY - 12, "P" + (player.index + 1) + " BACK!", green));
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

        double slowFactor = slowFactor();

        boolean hitEdge = false;
        for (Alien alien : aliens) {
            if (!alien.minion) {
                alien.homeX += alienSpeed * alienDir * slowFactor;
                if (alien.homeX < 10 || alien.homeX + Alien.WIDTH > SCREEN_WIDTH - 10) {
                    hitEdge = true;
                }
            }
        }
        if (hitEdge) {
            alienDir = -alienDir;
            for (Alien alien : aliens) {
                if (!alien.minion) {
                    alien.homeX += alienSpeed * alienDir;
                    alien.homeY += 14;
                }
            }
        }
        for (int innerIndex = aliens.size() - 1; innerIndex >= 0; innerIndex--) {
            Alien otherAlien = aliens.get(innerIndex);
            Player target = nearestTargetPlayer(otherAlien.positionX + Alien.WIDTH / 2.0, otherAlien.positionY);
            double targetX = target != null ? target.positionX + Player.WIDTH / 2.0 : SCREEN_WIDTH / 2.0;
            otherAlien.update(targetX, slowFactor);
            if (otherAlien.dead) {
                aliens.remove(innerIndex);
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
            updateActiveArenaMinesAndRocks(slowFactor);
        }

        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet bullet = bullets.get(i);
            for (int innerIndex = aliens.size() - 1; innerIndex >= 0; innerIndex--) {
                Alien otherAlien = aliens.get(innerIndex);
                if (bullet.getBounds().intersects(otherAlien.getBounds())) {
                    bullets.remove(i);
                    if (bullet.explosive) {
                        explodePlayerBomb(bullet);
                        break;
                    }
                    if (otherAlien.hit(bullet.damage)) {
                        killAlien(innerIndex, bullet.ownerIndex);
                    } else {
                        explosions.add(new Explosion(bullet.positionX, bullet.positionY, 5, new Color(210, 220, 235)));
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
                        Bullet bullet = bullets.get(i);
                        if (boss.hitTest(bullet.getBounds())) {
                            bullets.remove(i);
                            if (bullet.explosive) {
                                explodePlayerBomb(bullet);
                            }
                            explosions.add(new Explosion(bullet.positionX, bullet.positionY, 4, gold));
                            Sound.play("tick");
                            addScore(bullet.ownerIndex, 2);
                            if (boss.hit(bullet.damage)) {
                                bossDefeated();
                                break;
                            }
                        }
                    }
                    if (bossDying == 0) {
                        for (Player player : players) {
                            if (player.isAlive() && boss.getBounds().intersects(player.hitBox()) && player.canBeHit()) {
                                playerHit(player, 18, false);
                                if (gameOver) {
                                    return;
                                }
                            }
                        }
                    }
                }
            }
        }

        updateEnemyBulletsCollision(slowFactor);
        if (gameOver) {
            return;
        }

        for (int innerIndex = aliens.size() - 1; innerIndex >= 0; innerIndex--) {
            Alien otherAlien = aliens.get(innerIndex);
            for (Player player : players) {
                if (player.isAlive() && otherAlien.getBounds().intersects(player.hitBox()) && player.canBeHit()) {
                    killAlien(innerIndex, player.index);
                    playerHit(player, 22, false);
                    if (gameOver) {
                        return;
                    }
                    break;
                }
            }
        }

        for (Alien alien : aliens) {
            if (!alien.minion && alien.state == 0 && alien.homeY + Alien.HEIGHT >= SCREEN_HEIGHT - 20) {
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
            popups.add(new Popup(SCREEN_WIDTH / 2, SCREEN_HEIGHT / 2 + 40, "WAVE BONUS +" + waveBonus, gold));
            spawnXp(SCREEN_WIDTH / 2.0, SCREEN_HEIGHT / 2.0 - 20, 14);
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

    void updateActiveArenaMinesAndRocks(double slowFactor) {
        for (int i = mines.size() - 1; i >= 0; i--) {
            Mine mine = mines.get(i);
            mine.update(slowFactor, nearestTargetPlayer(mine.positionX + Mine.SIZE / 2.0, mine.positionY + Mine.SIZE / 2.0));
            if (mine.isOut()) {
                mines.remove(i);
            }
        }
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet bullet = bullets.get(i);
            for (int innerIndex = mines.size() - 1; innerIndex >= 0; innerIndex--) {
                if (bullet.getBounds().intersects(mines.get(innerIndex).getBounds())) {
                    bullets.remove(i);
                    detonateMine(innerIndex, bullet.ownerIndex, 0);
                    break;
                }
            }
        }
        for (int innerIndex = mines.size() - 1; innerIndex >= 0; innerIndex--) {
            // Zincirleme patlama listeden birden fazla mayin silmis olabilir.
            if (innerIndex >= mines.size()) {
                continue;
            }
            Mine mine = mines.get(innerIndex);
            for (Player player : players) {
                if (player.isAlive() && mine.getBounds().intersects(player.hitBox()) && player.canBeHit()) {
                    detonateMine(innerIndex, player.index, 0);
                    break;
                }
            }
        }
    }

    void updateEnemyBulletsCollision(double slowFactor) {
        for (int i = enemyBullets.size() - 1; i >= 0; i--) {
            Bullet bullet = enemyBullets.get(i);
            if (bullet.style == -4) {
                bullet.steerEnemyToward(nearestTargetPlayer(bullet.positionX, bullet.positionY), slowFactor);
            }
            bullet.update(slowFactor);
            if (bullet.isOut()) {
                enemyBullets.remove(i);
                continue;
            }
            for (Player player : players) {
                if (player.isAlive() && bullet.getBounds().intersects(player.hitBox()) && player.canBeHit()) {
                    enemyBullets.remove(i);
                    playerHit(player, bullet.damage, false);
                    break;
                }
            }
        }
    }

    boolean skipToBoss() {
        if (boss != null || bossWarning > 0) {
            return false;
        }
        for (Alien alien : aliens) {
            explosions.add(new Explosion(alien.positionX + Alien.WIDTH / 2, alien.positionY + Alien.HEIGHT / 2, 10, null));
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

    void spawnXp(double positionX, double positionY, int xpValue) {
        double velocityX = (random.nextDouble() - 0.5) * 1.4;
        double velocityY = 0.75 + random.nextDouble() * 0.75;
        xpOrbs.add(new double[]{positionX, positionY, velocityX, velocityY, xpValue});
    }

    void updateXpOrbs() {
        for (int i = xpOrbs.size() - 1; i >= 0; i--) {
            double[] orb = xpOrbs.get(i);
            Player magnetP = null;
            double bestD = Double.MAX_VALUE;
            for (Player player : players) {
                if (!player.isAlive()) {
                    continue;
                }
                double targetX = player.positionX + Player.WIDTH / 2.0;
                double targetY = player.positionY + Player.HEIGHT / 2.0;
                double deltaX = targetX - orb[0];
                double deltaY = targetY - orb[1];
                double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
                if (distance < 22) {
                    int gained = (int) Math.max(1, Math.round(orb[4] * player.getXpMult()));
                    teamXp += gained;
                    xpOrbs.remove(i);
                    bestD = -1;
                    break;
                }
                if (distance < player.getMagnetRadius() && distance < bestD) {
                    bestD = distance;
                    magnetP = player;
                }
            }
            if (bestD < 0) {
                continue;
            }
            if (magnetP != null) {
                double targetX = magnetP.positionX + Player.WIDTH / 2.0;
                double targetY = magnetP.positionY + Player.HEIGHT / 2.0;
                double angle = Math.atan2(targetY - orb[1], targetX - orb[0]);
                double pull = magnetP.getMagnetPullSpeed();
                orb[0] += Math.cos(angle) * pull;
                orb[1] += Math.sin(angle) * pull;
            } else {
                orb[0] += orb[2];
                orb[1] += orb[3];
                orb[2] *= 0.96;
                if (orb[1] > SCREEN_HEIGHT + 20) {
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
        for (Player player : players) {
            player.left = player.right = player.movingUp = player.down = player.fire = false;
        }
        levelUpActive = true;
        levelUpLockTimer = 26; // Grace period prevents accidental instant pick!
        levelUpFinishTimer = 0;

        for (int index = 0; index < playerCount; index++) {
            playerCardChoices[index] = Upgrade.rollThree(players[index], random);
            playerCardCursor[index] = 1;
            playerCardConfirmed[index] = false;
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
        for (int index = 0; index < playerCount; index++) {
            int slot = playerCardCursor[index];
            int upgId = playerCardChoices[index][slot];
            Player player = players[index];
            player.applyUpgrade(upgId);
            player.downed = false;
            player.reviveProgress = 0;
            player.health = player.maxHp;
            player.displayHp = player.maxHp;
            Upgrade upgrade = Upgrade.ALL[upgId];
            popups.add(new Popup(player.positionX + Player.WIDTH / 2, player.positionY - 14, upgrade.getTitle() + " + FULL HP!", upgrade.color));
            player.invincible = Math.max(player.invincible, 50);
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
            PowerUp powerUp = powerUps.get(i);
            Player magnetP = null;
            double bestD = Double.MAX_VALUE;
            for (Player player : players) {
                if (!player.isAlive()) {
                    continue;
                }
                double radius = player.isFullMagnetActive() ? 900 : (player.upgradeLevels[Upgrade.MAGNET] > 0 ? player.getMagnetRadius() * 1.25 : 0);
                if (radius > 0) {
                    double deltaX = (player.positionX + Player.WIDTH / 2.0) - powerUp.positionX;
                    double deltaY = (player.positionY + Player.HEIGHT / 2.0) - powerUp.positionY;
                    double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
                    if (distance < radius && distance < bestD) {
                        bestD = distance;
                        magnetP = player;
                    }
                }
            }
            if (magnetP != null) {
                double targetX = magnetP.positionX + Player.WIDTH / 2.0;
                double targetY = magnetP.positionY + Player.HEIGHT / 2.0;
                double angle = Math.atan2(targetY - powerUp.positionY, targetX - powerUp.positionX);
                double pull = magnetP.isFullMagnetActive() ? 3.2 * magnetP.getMagnetBonusMult() : 2.2 * magnetP.getMagnetBonusMult();
                powerUp.positionX += Math.cos(angle) * pull;
                powerUp.positionY += Math.sin(angle) * pull;
                powerUp.ticks++;
            } else if (!powerUp.update(1)) {
                powerUps.remove(i);
                continue;
            }
            for (Player player : players) {
                if (!player.isAlive()) {
                    continue;
                }
                Rectangle playerBounds = new Rectangle((int) player.positionX, (int) player.positionY, Player.WIDTH, Player.HEIGHT);
                if (powerUp.getBounds().intersects(playerBounds)) {
                    powerUps.remove(i);
                    collect(player, powerUp);
                    break;
                }
            }
        }
    }

    void collect(Player player, PowerUp powerUp) {
        Color color = PowerUp.COLORS[powerUp.type];
        popups.add(new Popup(player.positionX + Player.WIDTH / 2, player.positionY - 12, PowerUp.getName(powerUp.type), color));
        explosions.add(new Explosion(powerUp.positionX, powerUp.positionY, 12, color));
        Sound.play("powerup");

        if (powerUp.type == PowerUp.MULTISHOT) {
            player.multiShotTime = Math.max(player.multiShotTime, 540); // 9s +2 bullets
        } else if (powerUp.type == PowerUp.SPEED) {
            player.speedBootTime = Math.max(player.speedBootTime, 540); // 9s 2x move speed
        } else if (powerUp.type == PowerUp.HALF_SHIELD) {
            player.halfShieldTime = Math.max(player.halfShieldTime, 600); // 10s 50% shield
        } else if (powerUp.type == PowerUp.HIT_SHIELD) {
            player.hitShieldCharges = Math.min(6, Math.max(3, player.hitShieldCharges + 3)); // 3 zero-dmg hits
        } else if (powerUp.type == PowerUp.FAST_BULLET) {
            player.fastBulletTime = Math.max(player.fastBulletTime, 540); // 9s 2x bullet speed
        } else if (powerUp.type == PowerUp.BOMB) {
            nerfedBombPickup(player);
        } else if (powerUp.type == PowerUp.MAGNET) {
            player.magnetTime = Math.max(player.magnetTime, 600); // 10s slowly pulls all items/XP!
        }
    }

    // Nerfed Bomb Power-Up: localized 200px blast around player instead of wiping entire screen!
    void nerfedBombPickup(Player player) {
        shake = 14;
        Sound.play("mineboom");
        radialPulseBlast(player, 200, 52, true);
    }

    int randomType() {
        int[] weights = {18, 16, 15, 13, 18, 10, 14};
        int total = 0;
        for (int totalWeight : weights) {
            total += totalWeight;
        }
        int roll = random.nextInt(total);
        for (int i = 0; i < weights.length; i++) {
            roll -= weights[i];
            if (roll < 0) {
                return i;
            }
        }
        return 0;
    }

    void maybeDrop(double positionX, double positionY, double chance) {
        if (random.nextDouble() < chance) {
            dropPowerUp(positionX, positionY, randomType());
        }
    }

    void dropPowerUp(double positionX, double positionY, int type) {
        positionX = Math.max(22, Math.min(SCREEN_WIDTH - 22, positionX));
        powerUps.add(new PowerUp(positionX, positionY, type));
    }

    public void megaBomb() {
        if (hasPlayers()) {
            radialPulseBlast(players[0], 500, 120, true);
        }
    }

    void addScore(int ownerIdx, int points) {
        score += points;
        if (ownerIdx >= 0 && ownerIdx < players.length) {
            players[ownerIdx].score += points;
        }
    }

    void startDive() {
        ArrayList<Alien> list = new ArrayList<Alien>();
        for (Alien alien : aliens) {
            if (alien.state == 0 && !alien.minion) {
                if (alien.type == 3 || (chapter >= 2 && random.nextInt(3) == 0)) {
                    list.add(alien);
                }
            }
        }
        if (!list.isEmpty()) {
            Alien alien = list.get(random.nextInt(list.size()));
            alien.state = 1;
            alien.diveSpeed = (3.2 + chapter * 0.32) * speedMult;
        }
    }

    public void spawnMinion(double positionX, double positionY, int type) {
        Alien alien = new Alien(positionX, positionY, type, enemyHpMult);
        alien.minion = true;
        alien.state = 1;
        alien.diveSpeed = 3.1 * speedMult;
        aliens.add(alien);
    }

    public void triggerInkSplat() {
        for (int i = 0; i < 3; i++) {
            double inkX = 70 + random.nextInt(SCREEN_WIDTH - 140);
            double inkY = 180 + random.nextInt(SCREEN_HEIGHT - 290);
            double inkRadius = 65 + random.nextInt(45);
            inkSplats.add(new double[]{inkX, inkY, inkRadius, 210});
        }
        popups.add(new Popup(SCREEN_WIDTH / 2.0, 200, "KRAKEN INK!", new Color(185, 110, 245)));
    }

    public void bossPhaseChange(int newPhase) {
        String message = newPhase == 2 ? "PHASE 2 - ENRAGED!" : "PHASE 3 - BERSERK!";
        popups.add(new Popup(boss.positionX + boss.width / 2, boss.positionY + boss.height + 24, message, red));
        shake = 20;
        whiteFlash = 8;
        Sound.play(boss.type == Boss.QUEEN ? "serpentroar" : (boss.type == Boss.VOLT ? "thunder" : "roar"));
        dropPowerUp(boss.positionX + boss.width / 2 - 30, boss.positionY + boss.height, newPhase == 3 ? PowerUp.HIT_SHIELD : PowerUp.HALF_SHIELD);
        dropPowerUp(boss.positionX + boss.width / 2 + 30, boss.positionY + boss.height, randomType());
        spawnXp(boss.positionX + boss.width / 2.0, boss.positionY + boss.height, 22);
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
        for (Alien alien : aliens) {
            explosions.add(new Explosion(alien.positionX + Alien.WIDTH / 2, alien.positionY + Alien.HEIGHT / 2, 20, null));
        }
        aliens.clear();
        int bonusScore = 1000 * (chapter + 1);
        score += bonusScore;
        teamXp += 40;
        popups.add(new Popup(boss.positionX + boss.width / 2, boss.positionY + boss.height + 30, "BOSS BONUS +" + bonusScore, gold));
    }

    void updateBossDeath() {
        bossDying--;
        shake = 6;
        if (bossDying % 6 == 0) {
            explosions.add(new Explosion(boss.positionX + random.nextInt(boss.width), boss.positionY + random.nextInt(boss.height), 18, null));
        }
        if (bossDying == 0) {
            double centerX = boss.positionX + boss.width / 2;
            double centerY = boss.positionY + boss.height / 2;
            for (int i = 0; i < 6; i++) {
                explosions.add(new Explosion(centerX + random.nextInt(60) - 30, centerY + random.nextInt(40) - 20, 50, null));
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
        for (Player player : players) {
            player.fire = false;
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
            menuButton.setLocation(SCREEN_WIDTH / 2 - 80, 468);
        } else {
            menuButton.setLocation(SCREEN_WIDTH / 2 + 10, 468);
            nextButton.setVisible(true);
        }
        menuButton.setVisible(true);
        cursor.open(700);
        powerUps.clear();
        Sound.music(victory ? "victory" : "clear");
        printWebScore();
    }

    // Dusmani oldurur; puan ve odul verir.
    void killAlien(int alienIndex, int ownerIdx) {
        Alien alien = aliens.remove(alienIndex);
        double centerX = alien.positionX + Alien.WIDTH / 2.0;
        double centerY = alien.positionY + Alien.HEIGHT / 2.0;
        explosions.add(new Explosion(centerX, centerY, 22, null));
        addScore(ownerIdx, alien.points);

        // Ship 4 (Nova / Medusa) Passive: Steal 25% of killed enemy's Max HP (and display exact stolen HP!)
        if (ownerIdx >= 0 && ownerIdx < players.length) {
            Player killer = players[ownerIdx];
            if (killer.isAlive() && killer.type.shipId == ShipType.SHIP_SIPHON) {
                int stolen = Math.max(1, Math.min(20, (int) Math.round(alien.maxHp * 0.25)));
                killer.heal(stolen);
                popups.add(new Popup(killer.positionX + Player.WIDTH / 2, killer.positionY - 10, "+" + stolen + " HP DRAIN", green));
            }
        }

        spawnXp(centerX, centerY, 4 + alien.type);
        popups.add(new Popup(centerX, alien.positionY, "+" + alien.points, gold));
        Sound.play("explode");

        if (alien.type == 6 && !bombing) {
            int spikes = difficulty >= 2 ? 8 : 6;
            for (int keyCode = 0; keyCode < spikes; keyCode++) {
                double angle = keyCode * Math.PI * 2.0 / spikes;
                enemyBullets.add(new Bullet(centerX, centerY, Math.cos(angle) * 3.0 * speedMult, Math.sin(angle) * 3.0 * speedMult, -1));
            }
        }
        if (!bombing) {
            double chance = alien.minion ? 0.08 : ((alien.type >= 4) ? 0.11 : 0.055);
            maybeDrop(centerX, centerY, chance);
        }
        if (!alien.minion) {
            alienSpeed += 0.022 * speedMult;
        }
    }

    void alienShoot() {
        if (paused || gameOver || chapterClear || levelUpActive || inMinefieldTransition || aliens.isEmpty()) {
            return;
        }
        if (slowTime > 0 && random.nextBoolean()) {
            return;
        }
        // Difficulty scales shot count & spread!
        int shots = 1 + (difficulty >= 1 && stage() >= 4 ? 1 : 0) + (difficulty >= 2 ? 1 : 0) + (difficulty == 3 ? 1 : 0);
        for (int style = 0; style < shots; style++) {
            Alien alien = aliens.get(random.nextInt(aliens.size()));
            if (alien.state != 0 && random.nextBoolean()) {
                continue;
            }
            if (alien.type == 4 && random.nextInt(2) == 0) continue;
            double speed = (3.3 + chapter * 0.28) * speedMult;
            double aimX = alien.positionX + Alien.WIDTH / 2;
            double aimY = alien.positionY + Alien.HEIGHT;
            if (alien.type == 7) {
                enemyBullets.add(new Bullet(aimX, aimY, 0, 2.25 * speedMult, -4));
                Sound.play("zap");
                continue;
            }
            Player target = nearestTargetPlayer(aimX, aimY);
            double velocityX = 0;
            if (alien.type == 5) {
                if (target != null && target.positionY - aimY > 60) {
                    velocityX = Math.max(-2.0, Math.min(2.0, (target.positionX + Player.WIDTH / 2 - aimX) / (target.positionY - aimY) * speed));
                }
                enemyBullets.add(new Bullet(aimX, aimY, velocityX, speed, -1));
                enemyBullets.add(new Bullet(aimX, aimY, velocityX - 1.15, speed * 0.92, -1));
                enemyBullets.add(new Bullet(aimX, aimY, velocityX + 1.15, speed * 0.92, -1));
                Sound.play("eshoot");
                continue;
            }
            if ((alien.type == 0 || alien.type == 4) && target != null && target.positionY - aimY > 60 && (alien.type == 4 || random.nextBoolean())) {
                velocityX = (target.positionX + Player.WIDTH / 2 - aimX) / (target.positionY - aimY) * speed;
                velocityX = Math.max(-2.5, Math.min(2.5, velocityX));
            }
            enemyBullets.add(new Bullet(aimX, aimY, velocityX, speed, -1));
            Sound.play("eshoot");
        }
    }

    void updateEndless() {
        distance += rockSpeed * 0.25;
        updateRocksAndMines();
        if (!gameOver) {
            updateEndlessScore();
        }
    }

    void updateEndlessScore() {
        score = (int) distance + (frames / 60) * 5 + bonus;
    }

    void updateRocksAndMines() {
        double slowFactor = slowFactor();
        if (slowTime == 0 || frames % 2 == 0) {
            spawnCounter++;
        }
        if (spawnCounter >= spawnInterval) {
            spawnCounter = 0;
            int batch = (difficulty >= 2 && random.nextInt(3) == 0) ? 2 : 1;
            for (int blastIndex = 0; blastIndex < batch; blastIndex++) {
                double mineChance = mode == CLASSIC ? (0.24 + chapter * 0.05) : Math.min(0.38, 0.22 + level * 0.03);
                if (random.nextDouble() < mineChance) {
                    spawnMine();
                } else {
                    spawnAsteroid();
                }
            }
        }

        for (int i = asteroids.size() - 1; i >= 0; i--) {
            asteroids.get(i).update(slowFactor);
            if (asteroids.get(i).isOut()) {
                asteroids.remove(i);
            }
        }
        for (int i = mines.size() - 1; i >= 0; i--) {
            Mine mine = mines.get(i);
            mine.update(slowFactor, nearestTargetPlayer(mine.positionX + Mine.SIZE / 2.0, mine.positionY + Mine.SIZE / 2.0));
            if (mine.isOut()) {
                mines.remove(i);
            }
        }

        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet blastIndex = bullets.get(i);
            boolean removed = false;
            for (int innerIndex = mines.size() - 1; innerIndex >= 0; innerIndex--) {
                if (blastIndex.getBounds().intersects(mines.get(innerIndex).getBounds())) {
                    bullets.remove(i);
                    detonateMine(innerIndex, blastIndex.ownerIndex, 0);
                    removed = true;
                    break;
                }
            }
            if (removed) {
                continue;
            }
            for (int innerIndex = asteroids.size() - 1; innerIndex >= 0; innerIndex--) {
                Asteroid asteroid = asteroids.get(innerIndex);
                if (blastIndex.getBounds().intersects(asteroid.getBounds())) {
                    bullets.remove(i);
                    if (blastIndex.explosive) {
                        explodePlayerBomb(blastIndex);
                        break;
                    }
                    if (asteroid.hit(blastIndex.damage)) {
                        breakAsteroid(innerIndex, blastIndex.ownerIndex);
                    } else {
                        explosions.add(new Explosion(blastIndex.positionX, blastIndex.positionY, 4, asteroid.getColor()));
                        Sound.play("tick");
                    }
                    break;
                }
            }
        }

        for (int innerIndex = mines.size() - 1; innerIndex >= 0; innerIndex--) {
            // Zincirleme patlama listeden birden fazla mayin silmis olabilir.
            if (innerIndex >= mines.size()) {
                continue;
            }
            Mine mine = mines.get(innerIndex);
            for (Player player : players) {
                if (player.isAlive() && mine.getBounds().intersects(player.hitBox()) && player.canBeHit()) {
                    detonateMine(innerIndex, player.index, 0);
                    break;
                }
            }
        }

        for (int innerIndex = asteroids.size() - 1; innerIndex >= 0; innerIndex--) {
            Asteroid asteroid = asteroids.get(innerIndex);
            for (Player player : players) {
                if (player.isAlive() && asteroid.getBounds().intersects(player.hitBox()) && player.canBeHit()) {
                    int damage = asteroid.contactDamage();
                    asteroids.remove(innerIndex);
                    explosions.add(new Explosion(asteroid.positionX + asteroid.sizePixels / 2, asteroid.positionY + asteroid.sizePixels / 2, 20, asteroid.getColor()));
                    playerHit(player, damage, true);
                    break;
                }
            }
        }
    }

    void spawnMine() {
        boolean isMagnetic = (mode == CLASSIC && chapter >= 2 && random.nextInt(3) == 0)
                || (mode == ENDLESS && level >= 3 && random.nextInt(3) == 0);
        double mineX = 16 + random.nextInt(SCREEN_WIDTH - Mine.SIZE - 32);
        double velocityX = (random.nextDouble() - 0.5) * 1.5;
        double velocityY = rockSpeed * (0.72 + random.nextDouble() * 0.45);
        mines.add(new Mine(mineX, -Mine.SIZE, velocityX, velocityY, isMagnetic));
    }

    void detonateMine(int index, int ownerIdx, int chainDepth) {
        if (index < 0 || index >= mines.size()) {
            return;
        }
        Mine mine = mines.remove(index);
        double centerX = mine.positionX + Mine.SIZE / 2.0;
        double centerY = mine.positionY + Mine.SIZE / 2.0;
        double radius = Mine.BLAST_RADIUS;

        explosions.add(new Explosion(centerX, centerY, 26, null));
        shockRings.add(new double[]{centerX, centerY, 10, radius, 20});
        shake = Math.max(shake, 13);
        Sound.play("mineboom");

        int points = 35 * (chainDepth + 1);
        if (mode == ENDLESS) {
            bonus += points;
            if (ownerIdx >= 0 && ownerIdx < players.length) {
                players[ownerIdx].score += points;
            }
        } else {
            addScore(ownerIdx, points);
        }
        spawnXp(centerX, centerY, 7 + chainDepth * 4);
        if (chainDepth > 0) {
            popups.add(new Popup(centerX, centerY - 10, "CHAIN x" + (chainDepth + 1) + " +" + points, new Color(255, 130, 60)));
        } else {
            popups.add(new Popup(centerX, centerY, "+" + points, gold));
        }

        for (int innerIndex = asteroids.size() - 1; innerIndex >= 0; innerIndex--) {
            Asteroid asteroid = asteroids.get(innerIndex);
            double deltaX = (asteroid.positionX + asteroid.sizePixels / 2.0) - centerX;
            double deltaY = (asteroid.positionY + asteroid.sizePixels / 2.0) - centerY;
            if (deltaX * deltaX + deltaY * deltaY <= radius * radius) {
                breakAsteroid(innerIndex, ownerIdx);
            }
        }

        for (Player player : players) {
            if (!player.isAlive() || !player.canBeHit()) {
                continue;
            }
            double deltaX = (player.positionX + Player.WIDTH / 2.0) - centerX;
            double deltaY = (player.positionY + Player.HEIGHT / 2.0) - centerY;
            double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
            if (distance <= radius) {
                int blastDmg = (int) (36 - (distance / radius) * 16);
                playerHit(player, Math.max(14, blastDmg), true);
            }
        }

        if (chainDepth < 5) {
            for (int innerIndex = mines.size() - 1; innerIndex >= 0; innerIndex--) {
                Mine other = mines.get(innerIndex);
                double deltaX = (other.positionX + Mine.SIZE / 2.0) - centerX;
                double deltaY = (other.positionY + Mine.SIZE / 2.0) - centerY;
                if (deltaX * deltaX + deltaY * deltaY <= radius * radius) {
                    detonateMine(innerIndex, ownerIdx, chainDepth + 1);
                    break;
                }
            }
        }
    }

    void spawnAsteroid() {
        int roll = random.nextInt(10);
        int size = roll < 3 ? 0 : (roll < 7 ? 1 : 2);
        Asteroid asteroid = new Asteroid(size, 0, 0, (random.nextDouble() - 0.5) * 2.2, rockSpeed * (0.75 + random.nextDouble() * 0.55));
        asteroid.health = (int) Math.max(8, Math.round(asteroid.health * enemyHpMult * 0.85));
        asteroid.positionX = random.nextInt(SCREEN_WIDTH - asteroid.sizePixels);
        asteroid.positionY = -asteroid.sizePixels;
        asteroids.add(asteroid);
    }

    void breakAsteroid(int index, int ownerIdx) {
        if (index < 0 || index >= asteroids.size()) {
            return;
        }
        Asteroid asteroid = asteroids.remove(index);
        double centerX = asteroid.positionX + asteroid.sizePixels / 2;
        double centerY = asteroid.positionY + asteroid.sizePixels / 2;
        explosions.add(new Explosion(centerX, centerY, 10 + asteroid.size * 7, asteroid.getColor()));
        int points = 12 * (asteroid.size + 1);
        if (mode == ENDLESS) {
            bonus += points;
            if (ownerIdx >= 0 && ownerIdx < players.length) {
                players[ownerIdx].score += points;
            }
        } else {
            addScore(ownerIdx, points);
        }
        spawnXp(centerX, centerY, 2 + asteroid.size * 2);
        popups.add(new Popup(centerX, centerY, "+" + points, gold));
        Sound.play("rock");
        if (!bombing && asteroid.size == 2) {
            maybeDrop(centerX, centerY, 0.08);
        } else if (!bombing && asteroid.size == 1) {
            maybeDrop(centerX, centerY, 0.03);
        }
        if (asteroid.size > 0) {
            for (int keyCode = -1; keyCode <= 1; keyCode += 2) {
                Asteroid piece = new Asteroid(asteroid.size - 1, 0, 0, keyCode * 1.6, asteroid.velocityY);
                piece.health = (int) Math.max(6, Math.round(piece.health * enemyHpMult * 0.85));
                piece.positionX = Math.max(4, Math.min(SCREEN_WIDTH - piece.sizePixels - 4, centerX - piece.sizePixels / 2 + keyCode * piece.sizePixels / 2));
                piece.positionY = centerY - piece.sizePixels / 2;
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

    // Oyuncu hasar aldiginda calisir.
    void playerHit(Player player, int baseRawDmg, boolean isExplosionOrBlast) {
        // 1) 3-Hit Zero-Damage Shield takes priority and absorbs hit with 0 damage!
        if (player.hitShieldCharges > 0) {
            player.hitShieldCharges--;
            player.invincible = 45;
            explosions.add(new Explosion(player.positionX + Player.WIDTH / 2, player.positionY + Player.HEIGHT / 2, 14, PowerUp.COLORS[PowerUp.HIT_SHIELD]));
            String message = player.hitShieldCharges > 0 ? ("SHIELD (" + player.hitShieldCharges + " LEFT)") : "SHIELD BROKEN!";
            popups.add(new Popup(player.positionX + Player.WIDTH / 2, player.positionY - 10, message, PowerUp.COLORS[PowerUp.HIT_SHIELD]));
            Sound.play("shieldbreak");
            return;
        }

        int scaledRaw = baseRawDmg >= 900 ? 999 : Math.max(2, (int) Math.round(baseRawDmg * enemyDmgMult));
        int damage = scaledRaw >= 999 ? 999 : player.computeIncomingDamage(scaledRaw, isExplosionOrBlast);

        Sound.play("hurt");
        player.health = Math.max(0, player.health - damage);
        String dmgLabel = damage >= 900 ? "TORPEDO HIT!" : ("-" + damage + " HP");
        popups.add(new Popup(player.positionX + Player.WIDTH / 2, player.positionY - 10, dmgLabel, red));
        explosions.add(new Explosion(player.positionX + Player.WIDTH / 2, player.positionY + Player.HEIGHT / 2, 24, null));
        player.invincible = 68;
        shake = 15;
        flash = 11;

        if (player.health <= 0) {
            player.fire = false;
            if (playerCount == 1) {
                endGame("SUBMARINE CRUSHED BY THE DEEP");
            } else {
                player.downed = true;
                player.reviveProgress = 0;
                Player ally = getPartner(player);
                if (ally == null || !ally.isAlive()) {
                    endGame("BOTH SUBMARINES LOST AT SEA");
                } else {
                    popups.add(new Popup(player.positionX + Player.WIDTH / 2, player.positionY - 18, "P" + (player.index + 1) + " DOWN! ALLY REVIVE!", gold));
                }
            }
        }
    }

    // Oyunu bitirir.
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
        for (Player player : players) {
            player.fire = false;
        }
        if (mode == ENDLESS) {
            updateEndlessScore();
        }
        if (score > highScore && !KeyCombo.used) {
            highScore = score;
            HighScore.save(mode, score);
            newRecord = true;
        }
        restartButton.setText(mode == CLASSIC ? "RETRY" : "RESTART");
        resumeButton.setVisible(false);
        quitButton.setVisible(false);
        menuButton.setLocation(SCREEN_WIDTH / 2 + 10, 468);
        restartButton.setVisible(true);
        menuButton.setVisible(true);
        cursor.open(700);
        printWebScore();
    }

    private void printWebScore() {
        if (AbyssDefender.WEB && !KeyCombo.used && score > 0) {
            System.out.println("ABYSS_SCORE " + mode + " " + playerCount + " " + score);
        }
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
            cursor.open(0);
            alienShootTimer.stop();
            speedTimer.stop();
        } else if (mode == CLASSIC && !inMinefieldTransition && boss == null) {
            alienShootTimer.start();
        } else if (mode == ENDLESS) {
            speedTimer.start();
        }
        repaint();
    }

    public void focusGained(FocusEvent event) {
    }

    public void focusLost(FocusEvent event) {
        Arrays.fill(rawKeys, false);
    }

    // Bir tusa basildiginda calisir.
    public void keyPressed(KeyEvent event) {
        int keyCode = event.getKeyCode();
        boolean alreadyDown = keyCode >= 0 && keyCode < rawKeys.length && rawKeys[keyCode];
        if (keyCode >= 0 && keyCode < rawKeys.length) {
            rawKeys[keyCode] = true;
        }

        // Ignore OS key-repeat for one-shot actions so holding Space never causes missed inputs!
        if (alreadyDown) {
            return;
        }

        if (levelUpActive) {
            handleLevelUpKey(keyCode);
            repaint();
            return;
        }

        if (keyCode == KeyEvent.VK_M) {
            Sound.toggleMute();
            return;
        }
        if (keyCode == KeyEvent.VK_B) {
            autoFire = !autoFire;
            KeyCombo.show("AUTO-FIRE: " + (autoFire ? "ON" : "OFF"));
            return;
        }
        if (keyCode == KeyEvent.VK_ESCAPE && (gameOver || chapterClear)) {
            frame.showMenu();
            return;
        }
        if ((keyCode == KeyEvent.VK_P || keyCode == KeyEvent.VK_ESCAPE) && !gameOver && !chapterClear) {
            togglePause();
            return;
        }
        if ((paused || gameOver || chapterClear) && cursor.key(keyCode)) {
            return;
        }
        if (keyCode == KeyEvent.VK_R && gameOver) {
            start(mode, difficulty, ship1Index, ship2Index, playerCount, mode == CLASSIC ? chapter : 0);
            return;
        }
        if (!hasPlayers() || paused) {
            return;
        }

        if (playerCount == 1) {
            Player playerOne = players[0];
            if (keyCode == KeyEvent.VK_E || keyCode == KeyEvent.VK_K) {
                useESkill(playerOne);
            } else if (keyCode == KeyEvent.VK_Q || keyCode == KeyEvent.VK_L) {
                useQSkill(playerOne);
            }
        } else {
            Player playerOne = players[0];
            Player playerTwo = players[1];
            if (keyCode == KeyEvent.VK_E || keyCode == KeyEvent.VK_G) {
                useESkill(playerOne);
            } else if (keyCode == KeyEvent.VK_Q || keyCode == KeyEvent.VK_C) {
                useQSkill(playerOne);
            } else if (keyCode == KeyEvent.VK_K || keyCode == KeyEvent.VK_O || keyCode == KeyEvent.VK_NUMPAD1 || keyCode == KeyEvent.VK_PERIOD) {
                useESkill(playerTwo);
            } else if (keyCode == KeyEvent.VK_L || keyCode == KeyEvent.VK_I || keyCode == KeyEvent.VK_NUMPAD2 || keyCode == KeyEvent.VK_SLASH) {
                useQSkill(playerTwo);
            }
        }
    }

    void handleLevelUpKey(int keyCode) {
        if (levelUpLockTimer > 0 || levelUpFinishTimer > 0) {
            return;
        }
        if (playerCount == 1) {
            if (keyCode == KeyEvent.VK_A || keyCode == KeyEvent.VK_LEFT) {
                playerCardCursor[0] = (playerCardCursor[0] + 2) % 3;
                Sound.play("move");
            } else if (keyCode == KeyEvent.VK_D || keyCode == KeyEvent.VK_RIGHT) {
                playerCardCursor[0] = (playerCardCursor[0] + 1) % 3;
                Sound.play("move");
            } else if (keyCode == KeyEvent.VK_1) {
                confirmPlayerCard(0, 0);
            } else if (keyCode == KeyEvent.VK_2) {
                confirmPlayerCard(0, 1);
            } else if (keyCode == KeyEvent.VK_3) {
                confirmPlayerCard(0, 2);
            } else if (keyCode == KeyEvent.VK_SPACE || keyCode == KeyEvent.VK_ENTER || keyCode == KeyEvent.VK_E || keyCode == KeyEvent.VK_F) {
                confirmPlayerCard(0, playerCardCursor[0]);
            }
        } else {
            // Simultaneous 2P selection: P1 on top row (A/D + Space/E/F), P2 on bottom row (Left/Right + Enter/Num0/K/O)
            if (!playerCardConfirmed[0]) {
                if (keyCode == KeyEvent.VK_A) {
                    playerCardCursor[0] = (playerCardCursor[0] + 2) % 3;
                    Sound.play("move");
                } else if (keyCode == KeyEvent.VK_D) {
                    playerCardCursor[0] = (playerCardCursor[0] + 1) % 3;
                    Sound.play("move");
                } else if (keyCode == KeyEvent.VK_SPACE || keyCode == KeyEvent.VK_E || keyCode == KeyEvent.VK_F) {
                    confirmPlayerCard(0, playerCardCursor[0]);
                }
            } else if (keyCode == KeyEvent.VK_Q) {
                playerCardConfirmed[0] = false;
                Sound.play("move");
            }

            if (!playerCardConfirmed[1]) {
                if (keyCode == KeyEvent.VK_LEFT) {
                    playerCardCursor[1] = (playerCardCursor[1] + 2) % 3;
                    Sound.play("move");
                } else if (keyCode == KeyEvent.VK_RIGHT) {
                    playerCardCursor[1] = (playerCardCursor[1] + 1) % 3;
                    Sound.play("move");
                } else if (keyCode == KeyEvent.VK_ENTER || keyCode == KeyEvent.VK_NUMPAD0 || keyCode == KeyEvent.VK_K || keyCode == KeyEvent.VK_O || keyCode == KeyEvent.VK_J) {
                    confirmPlayerCard(1, playerCardCursor[1]);
                }
            } else if (keyCode == KeyEvent.VK_L || keyCode == KeyEvent.VK_NUMPAD2) {
                playerCardConfirmed[1] = false;
                Sound.play("move");
            }
        }
    }

    // Tus birakildiginda calisir.
    public void keyReleased(KeyEvent event) {
        int keyCode = event.getKeyCode();
        if (keyCode >= 0 && keyCode < rawKeys.length) {
            rawKeys[keyCode] = false;
        }
    }

    public void keyTyped(KeyEvent event) {
    }

    public void mousePressed(MouseEvent event) {
        if (levelUpActive && levelUpLockTimer == 0 && levelUpFinishTimer == 0) {
            if (playerCount == 1) {
                for (int i = 0; i < 3; i++) {
                    if (soloCardRects[i].contains(event.getPoint())) {
                        confirmPlayerCard(0, i);
                    }
                }
            } else {
                for (int pIdx = 0; pIdx < 2; pIdx++) {
                    for (int i = 0; i < 3; i++) {
                        if (coopCardRects[pIdx][i].contains(event.getPoint())) {
                            confirmPlayerCard(pIdx, i);
                        }
                    }
                }
            }
            repaint();
        }
        requestFocusInWindow();
    }

    public void mouseMoved(MouseEvent event) {
        if (levelUpActive && levelUpFinishTimer == 0) {
            if (playerCount == 1) {
                for (int i = 0; i < 3; i++) {
                    if (soloCardRects[i].contains(event.getPoint()) && playerCardCursor[0] != i) {
                        playerCardCursor[0] = i;
                        repaint();
                    }
                }
            } else {
                for (int pIdx = 0; pIdx < 2; pIdx++) {
                    if (!playerCardConfirmed[pIdx]) {
                        for (int i = 0; i < 3; i++) {
                            if (coopCardRects[pIdx][i].contains(event.getPoint()) && playerCardCursor[pIdx] != i) {
                                playerCardCursor[pIdx] = i;
                                repaint();
                            }
                        }
                    }
                }
            }
        }
    }

    public void mouseClicked(MouseEvent event) {
    }

    public void mouseReleased(MouseEvent event) {
    }

    public void mouseEntered(MouseEvent event) {
    }

    public void mouseExited(MouseEvent event) {
    }

    public void mouseDragged(MouseEvent event) {
    }

    void text(Graphics2D graphics, String message, int drawX, int drawY, Color color) {
        graphics.setColor(new Color(0, 0, 0, Math.min(180, color.getAlpha())));
        graphics.drawString(message, drawX + 2, drawY + 2);
        graphics.setColor(color);
        graphics.drawString(message, drawX, drawY);
    }

    void center(Graphics2D graphics, String message, int drawY, Color color) {
        FontMetrics fontMetrics = graphics.getFontMetrics();
        text(graphics, message, (SCREEN_WIDTH - fontMetrics.stringWidth(message)) / 2, drawY, color);
    }

    // Swing tarafindan cagrilir: ekranin tamamini cizer.
    protected void paintComponent(Graphics baseGraphics) {
        super.paintComponent(baseGraphics);
        Graphics2D graphics2D = (Graphics2D) baseGraphics;

        Graphics2D worldGraphics = (Graphics2D) graphics2D.create();
        if (shake > 0) {
            worldGraphics.translate(random.nextInt(7) - 3, random.nextInt(7) - 3);
        }
        stars.draw(worldGraphics);

        // Draw Boss Giant Lasers (Warning red lanes & Blazing active beams)
        drawBossLasers(worldGraphics);

        if (boss != null && hasPlayers() && (bossDying == 0 || (bossDying / 3) % 2 == 0)) {
            Player look = nearestTargetPlayer(boss.positionX + boss.width / 2.0, boss.positionY + boss.height / 2.0);
            boss.draw(worldGraphics, look.positionX + Player.WIDTH / 2.0, look.positionY + Player.HEIGHT / 2.0);
        }
        for (Alien alien : aliens) {
            alien.draw(worldGraphics, frames);
        }
        for (Asteroid asteroid : asteroids) {
            asteroid.draw(worldGraphics);
        }
        for (Mine mine : mines) {
            mine.draw(worldGraphics);
        }

        // Tiny Upward-Arrow XP Pickups (Distinct from round bullets!)
        for (double[] orb : xpOrbs) {
            drawXpArrow(worldGraphics, (int) orb[0], (int) orb[1]);
        }

        for (Bullet bullet : bullets) {
            bullet.draw(worldGraphics);
        }
        for (Bullet bullet : enemyBullets) {
            bullet.draw(worldGraphics);
        }
        for (PowerUp powerUp : powerUps) {
            powerUp.draw(worldGraphics);
        }

        boolean darkAbyss = mode == CLASSIC && chapter == Chapter.ALL.length - 1;
        for (Player powerUp : players) {
            if (powerUp == null) {
                continue;
            }
            if (powerUp.downed || (powerUp.health > 0 && (powerUp.invincible == 0 || (powerUp.invincible / 5) % 2 == 0))) {
                powerUp.draw(worldGraphics, frames, playerCount > 1, darkAbyss);
            }
            if (powerUp.isAlive() && KeyCombo.guard) {
                int glowAlpha = 90 + (frames % 30) * 5;
                worldGraphics.setStroke(new BasicStroke(2));
                worldGraphics.setColor(new Color(255, 210, 70, glowAlpha));
                worldGraphics.drawRect((int) powerUp.positionX - 6, (int) powerUp.positionY - 6, Player.WIDTH + 12, Player.HEIGHT + 14);
                worldGraphics.setStroke(new BasicStroke(1));
            }
        }

        for (double[] ring : shockRings) {
            int radius = (int) ring[2];
            int alpha = Math.min(220, (int) (ring[4] * 11));
            worldGraphics.setStroke(new BasicStroke(3));
            worldGraphics.setColor(new Color(255, 160, 70, alpha));
            worldGraphics.drawOval((int) ring[0] - radius, (int) ring[1] - radius, radius * 2, radius * 2);
            worldGraphics.setStroke(new BasicStroke(1));
        }

        for (Explosion explosion : explosions) {
            explosion.draw(worldGraphics);
        }

        if (novaTime > 0) {
            int ringRadius = (36 - novaTime) * 6 + 20;
            Color color = novaColor;
            worldGraphics.setStroke(new BasicStroke(5));
            worldGraphics.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.min(240, novaTime * 6)));
            worldGraphics.drawOval((int) novaX - ringRadius, (int) novaY - ringRadius, ringRadius * 2, ringRadius * 2);
            worldGraphics.setStroke(new BasicStroke(1));
        }

        for (double[] inkSpot : inkSplats) {
            int alpha = Math.min(185, (int) (inkSpot[3] * 1.3));
            int inkRadius = (int) inkSpot[2];
            worldGraphics.setColor(new Color(14, 6, 26, alpha));
            worldGraphics.fillOval((int) inkSpot[0] - inkRadius, (int) inkSpot[1] - inkRadius, inkRadius * 2, inkRadius * 2);
            worldGraphics.fillOval((int) inkSpot[0] - inkRadius / 2 + 24, (int) inkSpot[1] - inkRadius + 12, inkRadius, inkRadius);
        }

        worldGraphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        for (Popup powerUp : popups) {
            powerUp.draw(worldGraphics);
        }
        worldGraphics.dispose();

        if (slowTime > 0) {
            graphics2D.setColor(new Color(60, 100, 255, 28));
            graphics2D.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
            graphics2D.setColor(new Color(90, 140, 255, 120));
            graphics2D.setStroke(new BasicStroke(4));
            graphics2D.drawRect(2, 2, SCREEN_WIDTH - 5, SCREEN_HEIGHT - 5);
            graphics2D.setStroke(new BasicStroke(1));
        }
        if (flash > 0) {
            graphics2D.setColor(new Color(255, 40, 40, flash * 6));
            graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics2D.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
            graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        }
        if (whiteFlash > 0) {
            graphics2D.setColor(new Color(255, 255, 255, Math.min(200, whiteFlash * 10)));
            graphics2D.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
        }

        graphics2D.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (hasPlayers()) {
            drawHud(graphics2D);
        }

        if (controlHintTimer > 0 && !levelUpActive && !gameOver && !chapterClear) {
            drawControlHintStrip(graphics2D, Math.min(220, controlHintTimer * 4));
        }

        if (bossWarning > 0) {
            drawWarning(graphics2D);
        }

        if (bannerTime > 0 && !gameOver && !chapterClear && !levelUpActive) {
            int alpha = Math.min(255, bannerTime * 6);
            graphics2D.setFont(bigFont);
            center(graphics2D, banner, SCREEN_HEIGHT / 2 - 20, new Color(255, 220, 80, alpha));
            if (subBanner.length() > 0) {
                graphics2D.setFont(smallFont);
                center(graphics2D, subBanner, SCREEN_HEIGHT / 2 + 16, new Color(cyan.getRed(), cyan.getGreen(), cyan.getBlue(), alpha));
            }
        }

        if (levelUpActive) {
            drawLevelUpOverlay(graphics2D);
        }

        if (paused) {
            graphics2D.setColor(new Color(0, 0, 0, 175));
            graphics2D.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
            graphics2D.setFont(bigFont);
            center(graphics2D, "PAUSED", 290, Color.WHITE);
            graphics2D.setFont(smallFont);
            center(graphics2D, "ESC: RESUME   [B]: AUTO-FIRE (" + (autoFire ? "ON" : "OFF") + ")   [M]: MUTE", 328, new Color(170, 185, 225));
            drawControlHintStrip(graphics2D, 235);
        }

        if (gameOver) {
            drawGameOver(graphics2D);
        }
        if (chapterClear) {
            drawChapterClear(graphics2D);
        }

        if (fade > 0) {
            graphics2D.setColor(new Color(0, 0, 0, fade));
            graphics2D.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
        }

        KeyCombo.drawToast(graphics2D);
        Toolkit.getDefaultToolkit().sync();
    }

    // Tiny upward arrow / double-chevron power-up mote for XP!
    void drawXpArrow(Graphics2D graphics, int drawX, int drawY) {
        int bobOffset = (frames / 10 + drawX) % 2;
        int centerY = drawY - bobOffset;
        // Soft lime-gold glow behind tiny arrow
        graphics.setColor(new Color(120, 255, 130, 55));
        graphics.fillRect(drawX - 4, centerY - 4, 9, 9);
        // Upward arrow chevron
        Polygon arrow = new Polygon(
                new int[]{drawX, drawX - 4, drawX - 2, drawX - 2, drawX + 2, drawX + 2, drawX + 4},
                new int[]{centerY - 5, centerY, centerY, centerY + 4, centerY + 4, centerY, centerY}, 7);
        graphics.setColor(new Color(120, 255, 120));
        graphics.fillPolygon(arrow);
        // Bright white arrow tip
        graphics.setColor(Color.WHITE);
        graphics.fillRect(drawX - 1, centerY - 4, 2, 3);
    }

    void drawBossLasers(Graphics2D graphics) {
        for (double[] laser : bossLasers) {
            boolean vert = laser[0] == 1;
            int laserPosition = (int) laser[1];
            int thick = (int) laser[2];
            int warn = (int) laser[3];
            int activeFrames = (int) laser[4];

            if (warn > 0) {
                boolean blink = (warn / 5) % 2 == 0;
                int fillA = blink ? 85 : 35;
                graphics.setColor(new Color(255, 25, 45, fillA));
                if (vert) {
                    graphics.fillRect(laserPosition - thick / 2, 0, thick, SCREEN_HEIGHT);
                    graphics.setStroke(new BasicStroke(2));
                    graphics.setColor(new Color(255, 70, 80, blink ? 230 : 120));
                    graphics.drawLine(laserPosition - thick / 2, 0, laserPosition - thick / 2, SCREEN_HEIGHT);
                    graphics.drawLine(laserPosition + thick / 2, 0, laserPosition + thick / 2, SCREEN_HEIGHT);
                    graphics.setStroke(new BasicStroke(1));
                    graphics.setFont(tinyFont);
                    text(graphics, "! SONAR BEAM !", laserPosition - 28, SCREEN_HEIGHT - 150, new Color(255, 110, 110));
                } else {
                    graphics.fillRect(0, laserPosition - thick / 2, SCREEN_WIDTH, thick);
                    graphics.setStroke(new BasicStroke(2));
                    graphics.setColor(new Color(255, 70, 80, blink ? 230 : 120));
                    graphics.drawLine(0, laserPosition - thick / 2, SCREEN_WIDTH, laserPosition - thick / 2);
                    graphics.drawLine(0, laserPosition + thick / 2, SCREEN_WIDTH, laserPosition + thick / 2);
                    graphics.setStroke(new BasicStroke(1));
                    graphics.setFont(tinyFont);
                    center(graphics, "!!! DANGER: SONAR BEAM !!!", laserPosition + 4, new Color(255, 120, 120));
                }
            } else if (activeFrames > 0) {
                if (vert) {
                    graphics.setColor(new Color(255, 30, 70, 130));
                    graphics.fillRect(laserPosition - thick / 2 - 10, 0, thick + 20, SCREEN_HEIGHT);
                    graphics.setColor(new Color(255, 85, 110, 225));
                    graphics.fillRect(laserPosition - thick / 2, 0, thick, SCREEN_HEIGHT);
                    graphics.setColor(Color.WHITE);
                    graphics.fillRect(laserPosition - thick / 4, 0, thick / 2, SCREEN_HEIGHT);
                } else {
                    graphics.setColor(new Color(255, 30, 70, 130));
                    graphics.fillRect(0, laserPosition - thick / 2 - 10, SCREEN_WIDTH, thick + 20);
                    graphics.setColor(new Color(255, 85, 110, 225));
                    graphics.fillRect(0, laserPosition - thick / 2, SCREEN_WIDTH, thick);
                    graphics.setColor(Color.WHITE);
                    graphics.fillRect(0, laserPosition - thick / 4, SCREEN_WIDTH, thick / 2);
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
    int uiPlayers;
    int warningChapter;
    String lastScore;
    String lastBest;
    int shownScore = -1;
    int shownBest = -1;

    void checkPanels() {
        if (uiPlayers == playerCount) {
            return;
        }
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

    void drawControlHintStrip(Graphics2D graphics, int alpha) {
        checkPanels();
        if (hintPanel == null) {
            hintPanel = PixelButton.layer(SCREEN_WIDTH - 24, 26);
            Graphics2D hintGraphics = PixelButton.painter(hintPanel);
            PixelButton.panel(hintGraphics, 0, 0, SCREEN_WIDTH - 24, 26, PixelButton.highlight(), 0);
            hintGraphics.setFont(PixelButton.LABEL);
            String hint = playerCount == 2
                    ? "P1  WASD  SPACE/F  E/Q    |    P2  ARROWS  ENTER/J  K/L    |    [B] Auto-fire"
                    : "WASD/Arrows  Move    SPACE/F  Fire    E/Q  Skills    [B] Auto-fire    ESC  Pause";
            PixelButton.label(hintGraphics, hint, SCREEN_WIDTH / 2 - 12, 17, PixelButton.LIGHT);
            hintGraphics.dispose();
        }
        java.awt.Composite previousComposite = graphics.getComposite();
        graphics.setComposite(java.awt.AlphaComposite.SrcOver.derive(Math.max(0, Math.min(255, alpha)) / 255f));
        graphics.drawImage(hintPanel, 12, SCREEN_HEIGHT - 88, null);
        graphics.setComposite(previousComposite);
    }

    void drawWarning(Graphics2D graphics) {
        checkPanels();
        if (warningPanel == null || warningChapter != chapter) {
            warningChapter = chapter;
            warningPanel = PixelButton.layer(SCREEN_WIDTH - 64, 102);
            Graphics2D warningGraphics = PixelButton.painter(warningPanel);
            PixelButton.panel(warningGraphics, 0, 0, SCREEN_WIDTH - 64, 102, danger, 60);
            for (int drawX = 18; drawX < SCREEN_WIDTH - 90; drawX += 24) {
                warningGraphics.setColor(danger);
                warningGraphics.fillPolygon(PixelButton.chamfer(drawX, 93, 16, 5, 4));
            }
            warningGraphics.setFont(PixelButton.BODY);
            PixelButton.label(warningGraphics, "3-PHASE LEVIATHAN   " + chap.getBossName(),
                    SCREEN_WIDTH / 2 - 32, 84, Color.WHITE);
            warningGraphics.dispose();
        }
        graphics.drawImage(warningPanel, 32, SCREEN_HEIGHT / 2 - 68, null);
        graphics.setFont(resultFont);
        PixelButton.label(graphics, "WARNING", SCREEN_WIDTH / 2, SCREEN_HEIGHT / 2 - 24, (bossWarning / 8) % 2 == 0 ? danger : Color.WHITE);
    }

    void buildHudPanel() {
        int height = playerCount == 2 ? 86 : 68;
        hudPanel = PixelButton.layer(SCREEN_WIDTH, height);
        Graphics2D panelGraphics = PixelButton.painter(hudPanel);
        PixelButton.panel(panelGraphics, 5, 2, SCREEN_WIDTH - 10, height - 3, PixelButton.highlight(), 0);
        panelGraphics.setColor(PixelButton.band());
        panelGraphics.fillRect(214, 11, 2, 48);
        panelGraphics.fillRect(SCREEN_WIDTH - 216, 11, 2, 48);
        if (playerCount == 2) {
            panelGraphics.fillRect(20, 64, SCREEN_WIDTH - 40, 1);
        }
        panelGraphics.setColor(PixelButton.INK_COLOR);
        panelGraphics.fillRect(SCREEN_WIDTH / 2 - 88, 34, 176, 8);
        panelGraphics.fillRect(17, 24, 120, 10);
        if (playerCount == 2) {
            panelGraphics.fillRect(SCREEN_WIDTH - 207, 24, 120, 10);
        }
        panelGraphics.drawImage(Sprites.getCurrency(), SCREEN_WIDTH / 2 - 67, 9, null);
        panelGraphics.dispose();
        for (int i = 0; i < hpBars.length; i++) {
            hpBars[i] = PixelButton.layer(120, 10);
            panelGraphics = PixelButton.painter(hpBars[i]);
            for (int drawX = 0; drawX < 120; drawX += 12) {
                panelGraphics.setColor(hpColors[i]);
                panelGraphics.fillRect(drawX, 0, 10, 10);
                panelGraphics.setColor(uiShine);
                panelGraphics.fillRect(drawX, 0, 10, 2);
            }
            panelGraphics.dispose();
        }
    }

    String scoreDigits(int value) {
        String digits = Integer.toString(value);
        return digits.length() >= 6 ? digits : "000000".substring(digits.length()) + digits;
    }

    void drawHud(Graphics2D graphics) {
        checkPanels();
        if (hudPanel == null) {
            buildHudPanel();
        }
        graphics.drawImage(hudPanel, 0, 0, null);
        drawPlayerHpAndCards(graphics, players[0], 17, 5);
        boolean coop = playerCount == 2;
        if (coop) {
            drawPlayerHpAndCards(graphics, players[1], SCREEN_WIDTH - 207, 5);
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
        graphics.setFont(scoreFont);
        PixelButton.label(graphics, lastScore, SCREEN_WIDTH / 2 + 10, 29, Color.WHITE);
        PixelButton.bar(graphics, SCREEN_WIDTH / 2 - 88, 34, 176, 8, (double) teamXp / Math.max(1, xpToNext), PixelButton.highlight());
        graphics.setFont(PixelButton.LABEL);
        PixelButton.label(graphics, "LV " + teamLevel + "   XP " + teamXp + "/" + xpToNext, SCREEN_WIDTH / 2, 57, PixelButton.LIGHT);
        int right = SCREEN_WIDTH - 112;
        graphics.setFont(coop ? PixelButton.LABEL : PixelButton.BODY);
        PixelButton.label(graphics, lastBest, coop ? 106 : right, coop ? 79 : 22, healthy);
        graphics.setFont(stageFont);
        PixelButton.label(graphics, hudStage(), right, coop ? 79 : 42, gold);
        if (autoFire) {
            graphics.setFont(PixelButton.LABEL);
            PixelButton.label(graphics, "[B] AUTO-FIRE ON", coop ? SCREEN_WIDTH / 2 : right, coop ? 79 : 59, PixelButton.highlight());
        }
        if (inMinefieldTransition) {
            PixelButton.bar(graphics, SCREEN_WIDTH / 2 - 120, coop ? 88 : 70, 240, 5,
                    minefieldTimer / (MINEFIELD_SECONDS * 60.0), amber);
        }
        if (boss != null && bossDying == 0) {
            drawBossBar(graphics);
        }
        drawBottomSkillBars(graphics);
    }

    String hudStage() {
        if (mode != CLASSIC || inMinefieldTransition) {
            return formatStageLabel();
        }
        String zone = "ZONE " + (chapter + 1) + " · ";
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
                return "MINES " + (minefieldTimer / 60 + 1) + "s";
            } else if (subWavesTotal > 1) {
                return "CH" + (chapter + 1) + " W" + wave + " (" + subWave + "/" + subWavesTotal + ")";
            } else {
                return "CH " + (chapter + 1) + " WAVE " + wave + "/3";
            }
        }
        return "DEPTH -" + (int) distance + "m";
    }

    void drawHpFill(Graphics2D graphics, int drawX, int drawY, double ratio, int color) {
        int fillWidth = Math.min(120, (int) Math.ceil(120 * ratio));
        if (fillWidth > 0) {
            graphics.drawImage(hpBars[color], drawX, drawY, drawX + fillWidth, drawY + 10, 0, 0, fillWidth, 10, null);
        }
    }

    void drawPlayerHpAndCards(Graphics2D graphics, Player player, int drawX, int drawY) {
        int armor = player.getArmorPct();
        String playerLabel = playerCount == 2 ? "P" + (player.index + 1) + " " : "";
        String name = playerLabel + player.type.getName();
        if (armor > 0) {
            name += " " + armor + "% ARM";
        }
        if (player.hitShieldCharges > 0) {
            name += " [+" + player.hitShieldCharges + "]";
        }
        graphics.setFont(PixelButton.LABEL);
        if (graphics.getFontMetrics().stringWidth(name) > 190) {
            graphics.setFont(tinyFont);
        }
        text(graphics, name, drawX, drawY + 14, player.index == 0 ? PixelButton.highlight() : gold);
        int barY = drawY + 19;
        if (player.displayHp > player.health) {
            drawHpFill(graphics, drawX, barY, (double) player.displayHp / player.maxHp, 4);
        }
        double healthRatio = (double) player.health / player.maxHp;
        int color = healthRatio > 0.5 ? 0 : healthRatio > 0.25 ? 1 : (frames / 14) % 2 == 0 ? 2 : 3;
        drawHpFill(graphics, drawX, barY, healthRatio, color);
        if (player.hitShieldCharges > 0) {
            graphics.setColor(PixelButton.highlight());
            graphics.drawRect(drawX - 1, barY - 1, 120, 11);
        }
        graphics.setFont(PixelButton.LABEL);
        text(graphics, player.downed ? "REVIVE!" : player.health + "/" + player.maxHp, drawX + 125, barY + 9, player.downed ? danger : Color.WHITE);
        drawOwnedCardsStrip(graphics, player, drawX, barY + 14);
    }

    void drawOwnedCardsStrip(Graphics2D graphics, Player player, int drawX, int drawY) {
        int upgradeId = player.index;
        if (owned[upgradeId] == null || !java.util.Arrays.equals(ownedLevels[upgradeId], player.upgradeLevels)) {
            ownedLevels[upgradeId] = player.upgradeLevels.clone();
            owned[upgradeId] = PixelButton.layer(190, 23);
            Graphics2D stripGraphics = PixelButton.painter(owned[upgradeId]);
            stripGraphics.setFont(tinyFont);
            int offsetX = 0;
            for (int i = 0; i < Upgrade.COUNT && offsetX < 190; i++) {
                if (player.upgradeLevels[i] <= 0) {
                    continue;
                }
                Upgrade upgrade = Upgrade.ALL[i];
                stripGraphics.setColor(PixelButton.INK_COLOR);
                stripGraphics.fillRect(offsetX, 0, 22, 22);
                stripGraphics.setColor(upgrade.color);
                stripGraphics.drawRect(offsetX, 0, 21, 22);
                stripGraphics.drawImage(upgrade.hudIcon, offsetX + 2, 2, null);
                stripGraphics.setColor(PixelButton.INK_COLOR);
                stripGraphics.fillRect(offsetX + 13, 12, 8, 10);
                stripGraphics.setColor(gold);
                stripGraphics.drawString(String.valueOf(player.upgradeLevels[i]), offsetX + 14, 21);
                offsetX += 24;
            }
            stripGraphics.dispose();
        }
        graphics.drawImage(owned[upgradeId], drawX, drawY, null);
    }

    void centerInBox(Graphics2D graphics, String message, int boxX, int boxWidth, int drawY, Color color) {
        FontMetrics fontMetrics = graphics.getFontMetrics();
        text(graphics, message, boxX + (boxWidth - fontMetrics.stringWidth(message)) / 2, drawY, color);
    }

    void drawBossBar(Graphics2D graphics) {
        int drawX = SCREEN_WIDTH / 2 - 220;
        int drawY = playerCount == 2 ? 88 : 72;
        if (bossPanel == null) {
            bossPanel = PixelButton.layer(440, 42);
            Graphics2D barGraphics = PixelButton.painter(bossPanel);
            PixelButton.panel(barGraphics, 0, 0, 440, 42, danger, 17);
            barGraphics.setColor(PixelButton.INK_COLOR);
            barGraphics.fillRect(10, 24, 420, 11);
            barGraphics.setColor(PixelButton.MUTED);
            barGraphics.drawRect(9, 23, 421, 12);
            barGraphics.dispose();
        }
        graphics.drawImage(bossPanel, drawX, drawY, null);
        Color color = boss.phase == 1 ? amber : boss.phase == 2 ? danger : rage;
        String phase = boss.phase == 1 ? "PHASE 1/3" : boss.phase == 2 ? "PHASE 2/3  ENRAGED" : "PHASE 3/3  BERSERK";
        graphics.setFont(stageFont);
        text(graphics, boss.name, drawX + 14, drawY + 16, Color.WHITE);
        text(graphics, phase, drawX + 426 - graphics.getFontMetrics().stringWidth(phase), drawY + 16, color);
        PixelButton.bar(graphics, drawX + 10, drawY + 24, 420, 11, (double) boss.health / boss.maxHp, color);
        for (int i = 1; i <= 2; i++) {
            int textX = drawX + 10 + i * 140;
            graphics.setColor(PixelButton.INK_COLOR);
            graphics.fillRect(textX - 2, drawY + 23, 5, 13);
            graphics.setColor(Color.WHITE);
            graphics.fillRect(textX - 1, drawY + 21, 3, 8);
        }
    }

    void drawBottomSkillBars(Graphics2D graphics) {
        int drawY = SCREEN_HEIGHT - 40;
        if (playerCount == 1) {
            drawSkillBox(graphics, players[0], true, 12, drawY, 155, "E");
            drawSkillBox(graphics, players[0], false, 173, drawY, 155, "Q");
            drawTempBuffIcons(graphics, players[0], 336, drawY + 4);
        } else {
            drawSkillBox(graphics, players[0], true, 10, drawY, 108, "E");
            drawSkillBox(graphics, players[0], false, 122, drawY, 108, "Q");
            drawTempBuffIcons(graphics, players[0], 236, SCREEN_HEIGHT - 56);
            drawSkillBox(graphics, players[1], true, SCREEN_WIDTH - 230, drawY, 108, "K");
            drawSkillBox(graphics, players[1], false, SCREEN_WIDTH - 118, drawY, 108, "L");
            drawTempBuffIcons(graphics, players[1], SCREEN_WIDTH - 312, SCREEN_HEIGHT - 56);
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

    void buildSkill(SkillFace face, Player player, boolean isESkill, int boxWidth, String keyLabel, Color color) {
        face.owner = player;
        face.ship = player.type;
        face.waiting = false;
        face.shine = -1;
        face.tint = new Color(color.getRed(), color.getGreen(), color.getBlue(), 80);
        face.base = PixelButton.layer(boxWidth, 32);
        Graphics2D boxGraphics = PixelButton.painter(face.base);
        PixelButton.panel(boxGraphics, 0, 0, boxWidth, 32, color, 0);
        boxGraphics.setColor(color.darker());
        boxGraphics.fillRect(7, 7, 21, 20);
        boxGraphics.setColor(color);
        boxGraphics.fillRect(7, 5, 21, 19);
        boxGraphics.setFont(PixelButton.BODY);
        boxGraphics.setColor(PixelButton.INK_COLOR);
        boxGraphics.drawString(keyLabel, 17 - boxGraphics.getFontMetrics().stringWidth(keyLabel) / 2, 20);
        boxGraphics.dispose();
        face.ready = PixelButton.layer(boxWidth, 32);
        boxGraphics = PixelButton.painter(face.ready);
        boxGraphics.drawImage(face.base, 0, 0, null);
        boxGraphics.setColor(face.tint);
        boxGraphics.fillRect(32, 4, boxWidth - 42, 24);
        String name = isESkill ? player.type.getEName() : player.type.getQName();
        boxGraphics.setFont(PixelButton.LABEL);
        int middleX = boxWidth / 2 + 11;
        if (boxGraphics.getFontMetrics().stringWidth(name) <= boxWidth - 42) {
            PixelButton.label(boxGraphics, name, middleX, 20, Color.WHITE);
        } else {
            int split = name.indexOf(' ');
            boxGraphics.setFont(tinyFont);
            if (split < 0 && boxGraphics.getFontMetrics().stringWidth(name) > boxWidth - 42) {
                split = name.length() / 2;
            }
            if (split > 0) {
                PixelButton.label(boxGraphics, name.substring(0, split), middleX, 13, Color.WHITE);
                PixelButton.label(boxGraphics, name.substring(split).trim(), middleX, 25, Color.WHITE);
            } else {
                PixelButton.label(boxGraphics, name, middleX, 20, Color.WHITE);
            }
        }
        boxGraphics.dispose();
    }

    void drawSkillBox(Graphics2D graphics, Player player, boolean isESkill, int drawX, int drawY, int boxWidth, String keyLabel) {
        SkillFace face = skills[player.index * 2 + (isESkill ? 0 : 1)];
        ShipType ship = player.type;
        Color color = isESkill ? ship.color : PixelButton.highlight();
        if (face.base == null || face.owner != player || face.ship != ship) {
            buildSkill(face, player, isESkill, boxWidth, keyLabel, color);
        }
        int active = isESkill ? player.eTimer : player.qTimer;
        int cooldown = isESkill ? player.eCooldown : player.qCooldown;
        if (active > 1) {
            face.waiting = true;
            graphics.drawImage(face.ready, drawX, drawY, null);
            int duration = Math.max(1, isESkill ? ship.eDuration : ship.qDuration);
            PixelButton.bar(graphics, drawX + 32, drawY + 27, boxWidth - 42, 2, (double) active / duration, color);
        } else if (cooldown > 0) {
            face.waiting = true;
            graphics.drawImage(face.base, drawX, drawY, null);
            int height = Math.max(0, 24 - 24 * cooldown / Math.max(1, player.getSkillMaxCooldown()));
            graphics.setColor(face.tint);
            graphics.fillRect(drawX + 32, drawY + 28 - height, boxWidth - 42, height);
            graphics.setFont(PixelButton.LABEL);
            PixelButton.label(graphics, (cooldown + 59) / 60 + "s", drawX + boxWidth / 2 + 11, drawY + 20, Color.WHITE);
        } else {
            graphics.drawImage(face.ready, drawX, drawY, null);
            if (face.waiting) {
                face.waiting = false;
                face.shine = frames;
            }
            int age = frames - face.shine;
            if (face.shine >= 0 && age >= 0 && age < 16) {
                graphics.setColor(uiShine);
                graphics.fillRect(drawX + 32 + age * (boxWidth - 54) / 15, drawY + 4, 12, 24);
            }
        }
    }

    final int[] buffTimes = new int[7];
    final int[] buffLengths = {540, 540, 600, 600, 540, 1, 600};
    final BufferedImage[] buffIcons = new BufferedImage[7];

    void drawTempBuffIcons(Graphics2D graphics, Player player, int drawX, int drawY) {
        buffTimes[0] = player.multiShotTime;
        buffTimes[1] = player.speedBootTime;
        buffTimes[2] = player.halfShieldTime;
        buffTimes[3] = player.hitShieldCharges * 200;
        buffTimes[4] = player.fastBulletTime;
        buffTimes[6] = player.magnetTime;
        int count = 0;
        for (int buffType = 0; buffType < PowerUp.COUNT; buffType++) {
            if (buffTimes[buffType] <= 0) {
                continue;
            }
            Color color = PowerUp.COLORS[buffType];
            if (buffIcons[buffType] == null) {
                buffIcons[buffType] = PixelButton.layer(25, 25);
                Graphics2D iconGraphics = PixelButton.painter(buffIcons[buffType]);
                iconGraphics.setColor(PixelButton.INK_COLOR);
                iconGraphics.fillRect(0, 0, 25, 25);
                iconGraphics.setColor(color);
                iconGraphics.drawRect(0, 0, 24, 24);
                iconGraphics.drawImage(PowerUp.MINI_ICONS[buffType], 3, 2, null);
                iconGraphics.dispose();
            }
            int cols = playerCount == 2 ? 3 : 6;
            int iconX = drawX + count % cols * 26;
            int iconY = drawY + count / cols * 26;
            graphics.drawImage(buffIcons[buffType], iconX, iconY, null);
            PixelButton.bar(graphics, iconX + 2, iconY + 20, 20, 3, (double) buffTimes[buffType] / buffLengths[buffType], color);
            count++;
        }
    }

    BufferedImage levelFooter;
    BufferedImage coopHeading;

    void buildLevelPanel() {
        int width = SCREEN_WIDTH - 42;
        boolean solo = playerCount == 1;
        levelPanel = PixelButton.layer(solo ? width : SCREEN_WIDTH - 10, solo ? 116 : 106);
        Graphics2D panelGraphics = PixelButton.painter(levelPanel);
        if (solo) {
            PixelButton.panel(panelGraphics, 0, 0, width, 116, PixelButton.highlight(), 52);
            panelGraphics.setFont(PixelButton.BODY);
            PixelButton.label(panelGraphics, "CHOOSE A PERMANENT UPGRADE   /   MAX LV 3", width / 2, 76, PixelButton.LIGHT);
            levelFooter = PixelButton.layer(width, 36);
            Graphics2D faceGraphics = PixelButton.painter(levelFooter);
            PixelButton.panel(faceGraphics, 0, 0, width, 36, PixelButton.highlight(), 0);
            faceGraphics.setFont(PixelButton.LABEL);
            PixelButton.label(faceGraphics, "A/D or LEFT/RIGHT   Select      SPACE / ENTER / CLICK / 1-3   Confirm",
                    width / 2, 22, Color.WHITE);
            faceGraphics.dispose();
        } else {
            panelGraphics.setColor(PixelButton.INK_COLOR);
            panelGraphics.fillPolygon(PixelButton.chamfer(0, 0, SCREEN_WIDTH - 11, 105, 9));
            PixelButton.panel(panelGraphics, 0, 0, SCREEN_WIDTH - 10, 106, PixelButton.highlight(), 34);
            panelGraphics.setFont(PixelButton.LABEL);
            PixelButton.label(panelGraphics, "BOTH PLAYERS CONFIRM", SCREEN_WIDTH / 2 - 5, 50, PixelButton.MUTED);
            coopHeading = PixelButton.layer(width, 52);
            Graphics2D headerGraphics = PixelButton.painter(coopHeading);
            PixelButton.panel(headerGraphics, 0, 0, width, 52, PixelButton.highlight(), 19);
            headerGraphics.dispose();
        }
        panelGraphics.dispose();
    }

    void drawLevelUpOverlay(Graphics2D graphics) {
        checkPanels();
        if (levelPanel == null) {
            buildLevelPanel();
        }
        Color accent = PixelButton.highlight();
        if (playerCount == 1) {
            graphics.drawImage(levelPanel, 21, 76, null);
            graphics.setFont(resultFont);
            PixelButton.label(graphics, "LEVEL UP!   LV " + teamLevel, SCREEN_WIDTH / 2, 116, gold);
            int count = 0;
            for (int level : players[0].upgradeLevels) {
                if (level > 0) {
                    count++;
                }
            }
            drawOwnedCardsStrip(graphics, players[0], SCREEN_WIDTH / 2 - Math.min(count, 8) * 12, 161);
            for (int i = 0; i < 3; i++) {
                boolean selected = i == playerCardCursor[0];
                drawUpgradeCard(graphics, soloCardRects[i], players[0], playerCardChoices[0][i], selected,
                        selected && playerCardConfirmed[0], accent);
            }
            graphics.drawImage(levelFooter, 21, 485, null);
        } else {
            graphics.drawImage(levelPanel, 5, 2, null);
            graphics.setFont(hudFont);
            PixelButton.label(graphics, "TEAM LEVEL UP!   LV " + teamLevel, SCREEN_WIDTH / 2, 29, gold);
            graphics.drawImage(coopHeading, 21, 56, null);
            graphics.drawImage(coopHeading, 21, 362, null);
            drawCoopUpgradeSection(graphics, 0, 56, "P1 " + players[0].type.getName() + "   A/D Select   SPACE Confirm   Q Undo", accent);
            drawCoopUpgradeSection(graphics, 1, 362, "P2 " + players[1].type.getName() + "   ARROWS Select   ENTER/K Confirm   L Undo", gold);
        }
    }

    void drawCoopUpgradeSection(Graphics2D graphics, int pIdx, int topY, String header, Color accent) {
        Player player = players[pIdx];
        graphics.setFont(tinyFont);
        text(graphics, header, 32, topY + 18, accent);
        drawOwnedCardsStrip(graphics, player, 32, topY + 24);

        for (int i = 0; i < 3; i++) {
            boolean isSelected = i == playerCardCursor[pIdx];
            boolean conf = playerCardConfirmed[pIdx] && isSelected;
            drawUpgradeCard(graphics, coopCardRects[pIdx][i], player, playerCardChoices[pIdx][i], isSelected, conf, accent);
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

    void drawUpgradeCard(Graphics2D graphics, Rectangle bounds, Player player, int upgId, boolean selected, boolean confirmed, Color playerAccent) {
        Rectangle[] row = playerCount == 1 ? soloCardRects : coopCardRects[player.index];
        int slot = bounds == row[0] ? 0 : bounds == row[1] ? 1 : 2;
        UpgradeFace face = upgradeCards[player.index * 3 + slot];
        int level = player.upgradeLevels[upgId];
        if (face.image == null || face.image.getWidth() != bounds.width || face.image.getHeight() != bounds.height) {
            face.image = PixelButton.layer(bounds.width, bounds.height);
            face.id = -1;
        }
        if (face.id != upgId || face.level != level || face.selected != selected || face.confirmed != confirmed) {
            face.id = upgId;
            face.level = level;
            face.selected = selected;
            face.confirmed = confirmed;
            drawUpgradeFace(face, playerAccent);
        }
        graphics.drawImage(face.image, bounds.x, bounds.y, null);
    }

    void drawCardText(Graphics2D graphics, String value, int cardWidth, int drawY, Font font, Color color) {
        graphics.setFont(font);
        if (graphics.getFontMetrics().stringWidth(value) > cardWidth - 12) {
            graphics.setFont(PixelButton.LABEL);
        }
        if (graphics.getFontMetrics().stringWidth(value) > cardWidth - 12) {
            graphics.setFont(tinyFont);
        }
        PixelButton.label(graphics, value, cardWidth / 2, drawY, color);
    }

    void drawUpgradeFace(UpgradeFace face, Color accent) {
        Upgrade upgrade = Upgrade.ALL[face.id];
        int next = Math.min(upgrade.maxLevel, face.level + 1);
        int cardWidth = face.image.getWidth();
        int cardHeight = face.image.getHeight();
        Graphics2D faceGraphics = PixelButton.painter(face.image);
        faceGraphics.setBackground(new Color(0, true));
        faceGraphics.clearRect(0, 0, cardWidth, cardHeight);
        Color edge = face.confirmed ? healthy : face.selected ? accent : upgrade.rare ? gold : PixelButton.MUTED;
        PixelButton.panel(faceGraphics, 0, 0, cardWidth, cardHeight, edge, 24);
        if (face.selected) {
            faceGraphics.setColor(edge);
            faceGraphics.drawPolygon(PixelButton.chamfer(2, 2, cardWidth - 5, cardHeight - 5, 8));
            faceGraphics.fillRect(6, cardHeight - 28, cardWidth - 16, 22);
        }
        drawCardText(faceGraphics, upgrade.getTitle(), cardWidth, 20, PixelButton.BODY, Color.WHITE);
        int centerX = cardWidth / 2;
        int centerY = cardHeight > 250 ? 76 : 60;
        faceGraphics.setColor(PixelButton.INK_COLOR);
        faceGraphics.fillOval(centerX - 26, centerY - 26, 52, 52);
        faceGraphics.setColor(upgrade.color);
        faceGraphics.drawOval(centerX - 26, centerY - 26, 52, 52);
        faceGraphics.drawImage(upgrade.cardIcon, centerX - upgrade.cardIcon.getWidth() / 2, centerY - upgrade.cardIcon.getHeight() / 2, null);
        String level = face.level >= upgrade.maxLevel ? "MAX LV " + upgrade.maxLevel : "LV " + face.level + " > " + next;
        drawCardText(faceGraphics, (upgrade.rare ? "RARE   " : "") + level, cardWidth, centerY + 42, PixelButton.LABEL, gold);
        for (int i = 0; i < upgrade.maxLevel; i++) {
            faceGraphics.setColor(i < next ? gold : PixelButton.band());
            faceGraphics.fillRect(centerX - upgrade.maxLevel * 13 + i * 26, centerY + 50, 22, 5);
        }
        int desc = centerY + (cardHeight > 250 ? 88 : 76);
        drawCardText(faceGraphics, upgrade.getDesc1(next), cardWidth, desc, PixelButton.BODY, Color.WHITE);
        drawCardText(faceGraphics, upgrade.getDesc2(next), cardWidth, desc + 19, PixelButton.LABEL, PixelButton.LIGHT);
        if (face.selected) {
            String action = face.confirmed ? "READY [OK]" : "> CONFIRM <";
            faceGraphics.setFont(PixelButton.LABEL);
            faceGraphics.setColor(PixelButton.INK_COLOR);
            faceGraphics.drawString(action, (cardWidth - faceGraphics.getFontMetrics().stringWidth(action)) / 2, cardHeight - 13);
        }
        faceGraphics.dispose();
    }

    void drawCard(Graphics2D graphics, Color border) {
        checkPanels();
        if (resultPanel == null || !border.equals(resultEdge)) {
            resultEdge = border;
            resultPanel = PixelButton.layer(478, 390);
            Graphics2D cardGraphics = PixelButton.painter(resultPanel);
            PixelButton.panel(cardGraphics, 0, 0, 478, 390, PixelButton.highlight(), 72);
            cardGraphics.setColor(border);
            cardGraphics.fillRect(143, 74, 192, 3);
            cardGraphics.setColor(PixelButton.band());
            cardGraphics.fillRect(24, 342, 430, 2);
            cardGraphics.dispose();
        }
        graphics.drawImage(resultPanel, SCREEN_WIDTH / 2 - 239, 165, null);
    }

    void drawCoopMvp(Graphics2D graphics, int drawY) {
        if (playerCount < 2) {
            return;
        }
        graphics.setFont(smallFont);
        int scoreOne = players[0].score;
        int scoreTwo = players[1].score;
        center(graphics, "P1: " + scoreOne + " PTS   |   P2: " + scoreTwo + " PTS", drawY, cyan);
        String mvpName = scoreOne > scoreTwo ? "MVP: PLAYER 1 (" + players[0].type.getName() + ")"
                : (scoreTwo > scoreOne ? "MVP: PLAYER 2 (" + players[1].type.getName() + ")" : "MVP: TIED TEAMWORK!");
        center(graphics, mvpName, drawY + 22, gold);
    }

    void drawGameOver(Graphics2D graphics) {
        drawCard(graphics, danger);
        graphics.setFont(resultFont);
        PixelButton.label(graphics, "SUB LOST", SCREEN_WIDTH / 2, 215, danger);
        drawCardText(graphics, overReason, SCREEN_WIDTH, 262, PixelButton.BODY, PixelButton.LIGHT);
        graphics.setFont(scoreFont);
        PixelButton.label(graphics, "FINAL SCORE  " + scoreDigits(score), SCREEN_WIDTH / 2, 310, Color.WHITE);
        graphics.setFont(hudFont);
        PixelButton.label(graphics, "PERSONAL BEST  " + scoreDigits(highScore), SCREEN_WIDTH / 2, 342, healthy);
        if (playerCount == 2) {
            drawCoopMvp(graphics, 382);
        } else if (newRecord) {
            graphics.setFont(PixelButton.BODY);
            PixelButton.label(graphics, "NEW RECORD!", SCREEN_WIDTH / 2, 388, (stars.tick / 20) % 2 == 0 ? gold : Color.WHITE);
        }
        if (mode == CLASSIC) {
            graphics.setFont(stageFont);
            PixelButton.label(graphics, "ZONE " + (chapter + 1) + " · " + chap.getTitle()
                    + "   LV " + teamLevel, SCREEN_WIDTH / 2, 453, PixelButton.highlight());
        }
        graphics.setFont(PixelButton.BODY);
        PixelButton.label(graphics, "R / ENTER   Retry      ESC   Menu", SCREEN_WIDTH / 2, 537, PixelButton.LIGHT);
    }

    void drawChapterClear(Graphics2D graphics) {
        if (victory) {
            drawCard(graphics, gold);
            graphics.setFont(resultFont);
            PixelButton.label(graphics, "ABYSS SECURED!", SCREEN_WIDTH / 2, 215, gold);
            graphics.setFont(PixelButton.BODY);
            PixelButton.label(graphics, "OCEAN SAFE! LEVIATHAN UNLOCKED!", SCREEN_WIDTH / 2, 259, Color.WHITE);
        } else {
            drawCard(graphics, chap.getColor());
            graphics.setFont(resultFont);
            PixelButton.label(graphics, "ZONE " + (chapter + 1) + " CLEAR", SCREEN_WIDTH / 2, 215, PixelButton.highlight());
            graphics.setFont(PixelButton.BODY);
            center(graphics, chap.getBossName() + " DEFEATED", 256, Color.WHITE);
        }
        graphics.setFont(hudFont);
        center(graphics, "TEAM SCORE: " + score, 300, Color.WHITE);
        graphics.setFont(smallFont);
        center(graphics, "TEAM LEVEL: LV " + teamLevel + "  (CARDS KEPT)", 330, green);
        if (playerCount == 2) {
            drawCoopMvp(graphics, 364);
        } else if (newRecord && (stars.tick / 20) % 2 == 0) {
            graphics.setFont(smallFont);
            center(graphics, "NEW RECORD!", 374, gold);
        }
        graphics.setFont(tinyFont);
        if (!victory) {
            Chapter next = Chapter.ALL[chapter + 1];
            center(graphics, "NEXT: ZONE " + (chapter + 2) + " - " + next.getTitle(), 436, next.getColor());
            center(graphics, "ENTER: NEXT CHAPTER   ESC: MENU", 538, new Color(150, 150, 190));
        } else {
            center(graphics, "ALL CHAPTERS COMPLETE", 436, gold);
            center(graphics, "ESC: MENU", 538, new Color(150, 150, 190));
        }
    }
}
