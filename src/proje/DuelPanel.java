package proje;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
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
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.Timer;

/** 1v1 duello modu: sarjor, mermi paketi, raundlar ve duelloya ozel carpismalar. */
public class DuelPanel extends JPanel implements ActionListener, KeyListener, FocusListener {

    public static final int DUEL_MODE = 3;
    static final int SCREEN_WIDTH = AbyssDefender.SCREEN_WIDTH;
    static final int SCREEN_HEIGHT = AbyssDefender.SCREEN_HEIGHT;
    static final int MID_Y = SCREEN_HEIGHT / 2;
    static final Color currentBand = new Color(30, 210, 200, 18);
    static final Color currentFoam = new Color(175, 255, 250, 150);
    static final BufferedImage currentWave = makeCurrentWave();

    // Mühimmat ayarları (60 kare = 1 saniye)
    static final int MAX_AMMO = 4;
    static final int PACK_AMMO = 6;      // paket: 4 dolu + 2 yedek
    static final int RELOAD_FRAMES = 45; // 1 atış dolma süresi
    static final int SHOT_GAP = 15;      // iki atış arası en az süre
    static final int FIRE_BUFFER = 8;    // erken basılan tuş kısa süre hatırlanır
    int[] ammo = new int[2];
    double[] reload = new double[2];
    int[] fireQueued = new int[2];

    // Ortadan geçen mermi paketi
    static class AmmoPack extends PowerUp {
        AmmoPack(double positionX, double positionY) {
            super(positionX, positionY, PowerUp.FAST_BULLET);
        }

        @Override
        public void draw(Graphics2D graphics) {
            int centerX = (int) positionX;
            int centerY = (int) positionY + (int) (Math.sin(ticks / 8.0) * 2);
            graphics.setColor(new Color(10, 34, 60, 230));
            graphics.fillRect(centerX - 15, centerY - 15, 30, 30);
            graphics.setColor(Color.WHITE);
            graphics.drawRect(centerX - 15, centerY - 15, 30, 30);
            graphics.setColor(new Color(255, 205, 75));
            for (int i = -1; i <= 1; i++) {
                graphics.fillRect(centerX + i * 8 - 2, centerY - 6, 5, 14);
                graphics.fillRect(centerX + i * 8 - 1, centerY - 9, 3, 3);
            }
        }
    }

    AbyssDefender frame;
    Ocean stars = new Ocean();
    Timer timer = new Timer(16, this);
    Random random = new Random();
    boolean[] rawKeys = new boolean[1024];

    Player playerOne, playerTwo;
    int s1Idx, s2Idx;
    int p1Wins = 0;
    int p2Wins = 0;
    int round = 1;
    int roundEndTimer = 0;
    String roundBanner = "";

    int frames = 0;
    int shake = 0;
    int p1ChillTimer = 0;
    int p2ChillTimer = 0;
    int p1HitStreak = 0;
    int p2HitStreak = 0;
    boolean paused = false;
    boolean matchOver = false;

    ArrayList<Bullet> bullets = new ArrayList<Bullet>();
    ArrayList<Asteroid> beltRocks = new ArrayList<Asteroid>();
    ArrayList<Mine> beltMines = new ArrayList<Mine>();
    ArrayList<PowerUp> beltCrates = new ArrayList<PowerUp>();
    ArrayList<double[]> beltCrateVel = new ArrayList<double[]>();
    ArrayList<Explosion> explosions = new ArrayList<Explosion>();
    ArrayList<Popup> popups = new ArrayList<Popup>();
    ArrayList<double[]> shockRings = new ArrayList<double[]>();

    PixelButton rematchButton;
    PixelButton menuButton;
    PixelButton resumeButton;
    PixelButton quitButton;
    ButtonCursor cursor;

    Font tinyFont = new Font(Font.MONOSPACED, Font.BOLD, 11);
    Font smallFont = new Font(Font.MONOSPACED, Font.BOLD, 14);
    Font hudFont = new Font(Font.MONOSPACED, Font.BOLD, 22);
    Font bigFont = new Font(Font.MONOSPACED, Font.BOLD, 42);
    Color cyan = new Color(90, 235, 255);
    Color gold = new Color(255, 205, 75);
    Color green = new Color(120, 245, 140);
    Color red = new Color(255, 75, 80);

    public DuelPanel(AbyssDefender frame) {
        this.frame = frame;
        setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        setBackground(Color.BLACK);
        setLayout(null);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        addKeyListener(this);
        addFocusListener(this);

        rematchButton = makeBtn("REMATCH", SCREEN_WIDTH / 2 - 170, 440);
        menuButton = makeBtn("MENU", SCREEN_WIDTH / 2 + 10, 440);
        resumeButton = makeBtn("RESUME", SCREEN_WIDTH / 2 - 170, 380);
        quitButton = makeBtn("MENU", SCREEN_WIDTH / 2 + 10, 380);
        cursor = new ButtonCursor(new PixelButton[][] {{resumeButton, quitButton, rematchButton, menuButton}});
    }

    PixelButton makeBtn(String label, int drawX, int drawY) {
        PixelButton button = new PixelButton(label, 17, cyan);
        button.setBounds(drawX, drawY, 160, 46);
        button.addActionListener(this);
        button.setVisible(false);
        add(button);
        return button;
    }

    public void start(int ship1, int ship2) {
        this.s1Idx = ship1;
        this.s2Idx = ship2;
        p1Wins = 0;
        p2Wins = 0;
        round = 1;
        matchOver = false;
        paused = false;
        stars.setTheme(new Color(45, 185, 220));
        Sound.music("battle2");
        startRound();
        timer.start();
    }

    public void stop() {
        Arrays.fill(rawKeys, false);
        timer.stop();
    }

    // Yeni raund icin oyunculari, sarjorleri ve listeleri sifirlar.
    void startRound() {
        Arrays.fill(rawKeys, false);
        playerOne = new Player(0, ShipType.ALL[s1Idx], SCREEN_WIDTH / 2.0 - Player.WIDTH / 2.0, SCREEN_HEIGHT - 115);
        playerTwo = new Player(1, ShipType.ALL[s2Idx], SCREEN_WIDTH / 2.0 - Player.WIDTH / 2.0, 95);
        bullets.clear();
        beltRocks.clear();
        beltMines.clear();
        beltCrates.clear();
        beltCrateVel.clear();
        explosions.clear();
        popups.clear();
        shockRings.clear();
        p1ChillTimer = 0;
        p2ChillTimer = 0;
        p1HitStreak = 0;
        p2HitStreak = 0;
        Arrays.fill(ammo, MAX_AMMO);
        Arrays.fill(reload, 0);
        Arrays.fill(fireQueued, 0);
        roundEndTimer = 0;
        roundBanner = "ROUND " + round + " - FIGHT!";
        frames = 0;

        rematchButton.setVisible(false);
        menuButton.setVisible(false);
        resumeButton.setVisible(false);
        quitButton.setVisible(false);
    }

    boolean isKeyDown(int keyCode) {
        return keyCode >= 0 && keyCode < rawKeys.length && rawKeys[keyCode];
    }

    void syncInputs() {
        playerOne.left = isKeyDown(KeyEvent.VK_A);
        playerOne.right = isKeyDown(KeyEvent.VK_D);
        playerOne.movingUp = isKeyDown(KeyEvent.VK_W);
        playerOne.down = isKeyDown(KeyEvent.VK_S);

        playerTwo.left = isKeyDown(KeyEvent.VK_LEFT);
        playerTwo.right = isKeyDown(KeyEvent.VK_RIGHT);
        playerTwo.movingUp = isKeyDown(KeyEvent.VK_UP);
        playerTwo.down = isKeyDown(KeyEvent.VK_DOWN);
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
        if (event.getSource() == timer) {
            runSteps();
        } else if (event.getSource() == rematchButton) {
            start(s1Idx, s2Idx);
        } else if (event.getSource() == menuButton || event.getSource() == quitButton) {
            frame.showMenu();
        } else if (event.getSource() == resumeButton) {
            togglePause();
        }
        requestFocusInWindow();
    }

    // Her karede cagrilir: durumu bir adim ilerletir.
    void update() {
        if (paused) {
            return;
        }
        stars.update(1.0);
        if (shake > 0) {
            shake--;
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
        if (matchOver) {
            return;
        }
        if (roundEndTimer > 0) {
            roundEndTimer--;
            if (roundEndTimer == 0) {
                round++;
                startRound();
            }
            return;
        }

        frames++;
        syncInputs();

        if (p1ChillTimer > 0) {
            p1ChillTimer--;
        }
        if (p2ChillTimer > 0) {
            p2ChillTimer--;
        }

        updateDuelPlayer(playerOne, -1, MID_Y + 26, SCREEN_HEIGHT - Player.HEIGHT - 38, p1ChillTimer > 0 ? 0.58 : 1.0);
        updateDuelPlayer(playerTwo, 1, 66, MID_Y - 26 - Player.HEIGHT, p2ChillTimer > 0 ? 0.58 : 1.0);

        // Spawn center belt hazards & shootable power-up crates!
        if (frames % 70 == 40) {
            boolean leftToRight = random.nextBoolean();
            double spawnX = leftToRight ? -36 : SCREEN_WIDTH + 4;
            double spawnSpeed = (leftToRight ? 1 : -1) * (1.5 + random.nextDouble() * 1.3);
            double spawnY = MID_Y - 26 + random.nextInt(36);
            int roll = random.nextInt(20);
            if (roll < 12) { // %60 kaya, ekranda en fazla 3
                if (beltRocks.size() < 3) {
                    beltRocks.add(new Asteroid(random.nextBoolean() ? 1 : 0, spawnX, spawnY - 10, spawnSpeed, 0));
                }
            } else if (roll < 14) { // %10 mayın
                beltMines.add(new Mine(spawnX, spawnY - 14, spawnSpeed, 0, false));
            } else if (roll < 17) { // %15 güçlendirme
                beltCrates.add(new PowerUp(spawnX, spawnY, random.nextInt(5)));
                beltCrateVel.add(new double[]{spawnSpeed});
            } else { // %15 mermi paketi
                beltCrates.add(new AmmoPack(spawnX, spawnY));
                beltCrateVel.add(new double[]{spawnSpeed});
            }
        }

        for (int i = beltRocks.size() - 1; i >= 0; i--) {
            Asteroid rockIndex = beltRocks.get(i);
            rockIndex.positionX += rockIndex.velocityX;
            if (rockIndex.positionX < -80 || rockIndex.positionX > SCREEN_WIDTH + 80) {
                beltRocks.remove(i);
            }
        }
        for (int i = beltMines.size() - 1; i >= 0; i--) {
            Mine mineIndex = beltMines.get(i);
            mineIndex.ticks++;
            mineIndex.positionX += mineIndex.velocityX;
            if (mineIndex.positionX < -60 || mineIndex.positionX > SCREEN_WIDTH + 60) {
                beltMines.remove(i);
            }
        }
        for (int i = beltCrates.size() - 1; i >= 0; i--) {
            PowerUp powerUp = beltCrates.get(i);
            powerUp.ticks++;
            powerUp.positionX += beltCrateVel.get(i)[0];
            if (powerUp.positionX < -50 || powerUp.positionX > SCREEN_WIDTH + 50) {
                beltCrates.remove(i);
                beltCrateVel.remove(i);
            }
        }

        // Update projectiles & collisions
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet bullet = bullets.get(i);
            double slowFactor = (bullet.ownerIndex == 0 && p1ChillTimer > 0) || (bullet.ownerIndex == 1 && p2ChillTimer > 0) ? 0.65 : 1.0;
            bullet.update(slowFactor);
            if (bullet.skillBomb && bullet.tick >= 36) {
                bullets.remove(i);
                detonateDuelBomb(bullet);
                continue;
            }
            if (bullet.isOut()) {
                bullets.remove(i);
                continue;
            }

            // Hit center power-up crate -> shooter claims buff!
            boolean consumed = false;
            for (int crateIndex = beltCrates.size() - 1; crateIndex >= 0; crateIndex--) {
                PowerUp powerUp = beltCrates.get(crateIndex);
                if (bullet.getBounds().intersects(powerUp.getBounds())) {
                    Player owner = bullet.ownerIndex == 0 ? playerOne : playerTwo;
                    if (powerUp instanceof AmmoPack) {
                        ammo[owner.index] = PACK_AMMO;
                        popups.add(new Popup(owner.positionX + Player.WIDTH / 2, owner.positionY - 10, "AMMO +", gold));
                        Sound.play("powerup");
                    } else {
                        grantDuelBuff(owner, powerUp.type);
                    }
                    explosions.add(new Explosion(powerUp.positionX, powerUp.positionY, 12, PowerUp.COLORS[powerUp.type]));
                    beltCrates.remove(crateIndex);
                    beltCrateVel.remove(crateIndex);
                    bullets.remove(i);
                    consumed = true;
                    break;
                }
            }
            if (consumed) {
                continue;
            }

            // Hit center mine -> AoE explosion!
            for (int mineIndex = beltMines.size() - 1; mineIndex >= 0; mineIndex--) {
                if (bullet.getBounds().intersects(beltMines.get(mineIndex).getBounds())) {
                    bullets.remove(i);
                    detonateDuelMine(mineIndex);
                    consumed = true;
                    break;
                }
            }
            if (consumed) {
                continue;
            }

            // Hit center rock cover
            for (int rockIndex = beltRocks.size() - 1; rockIndex >= 0; rockIndex--) {
                Asteroid rock = beltRocks.get(rockIndex);
                if (bullet.getBounds().intersects(rock.getBounds())) {
                    bullets.remove(i);
                    if (bullet.explosive) {
                        detonateDuelBomb(bullet);
                    }
                    if (rock.hit(bullet.damage)) {
                        explosions.add(new Explosion(rock.positionX + rock.sizePixels / 2, rock.positionY + rock.sizePixels / 2, 12, rock.getColor()));
                        beltRocks.remove(rockIndex);
                        Sound.play("rock");
                    } else {
                        explosions.add(new Explosion(bullet.positionX, bullet.positionY, 4, rock.getColor()));
                    }
                    consumed = true;
                    break;
                }
            }
            if (consumed) {
                continue;
            }

            // Hit opponent!
            Player target = bullet.ownerIndex == 0 ? playerTwo : playerOne;
            Player attacker = bullet.ownerIndex == 0 ? playerOne : playerTwo;
            if (target.isAlive() && bullet.getBounds().intersects(target.hitBox()) && target.canBeHit()) {
                bullets.remove(i);
                if (bullet.explosive) {
                    detonateDuelBomb(bullet);
                } else {
                    damageDuelPlayer(target, attacker, Math.max(3, (int) Math.round(bullet.damage * 1.1)), false);
                }
            }
        }
    }

    // Oyuncuyu hareket ettirir, sureleri azaltir, sarjoru doldurur ve ates eder.
    void updateDuelPlayer(Player player, int dirY, int minY, int maxY, double chillMult) {
        double deltaX = (player.right ? 1 : 0) - (player.left ? 1 : 0);
        double deltaY = (player.down ? 1 : 0) - (player.movingUp ? 1 : 0);
        if (deltaX != 0 && deltaY != 0) {
            deltaX *= 0.7071;
            deltaY *= 0.7071;
        }
        double speed = player.getSpeed() * chillMult;
        if (player.dashTime > 0) {
            double dashProgress = player.dashTime / (double) Player.DASH_TIME;
            player.positionX += player.dashDX * 14 * dashProgress;
            player.positionY += player.dashDY * 14 * dashProgress;
            player.dashTime--;
        } else {
            player.positionX += deltaX * speed;
            player.positionY += deltaY * speed;
        }
        player.positionX = Math.max(8, Math.min(SCREEN_WIDTH - Player.WIDTH - 8, player.positionX));
        player.positionY = Math.max(minY, Math.min(maxY, player.positionY));
        player.pushTrail();
        if (deltaX != 0) {
            player.lastDirX = deltaX > 0 ? 1 : -1;
        }

        if (player.eTimer > 0) player.eTimer--;
        if (player.qTimer > 0) player.qTimer--;
        if (player.eCooldown > 0) player.eCooldown--;
        if (player.qCooldown > 0) player.qCooldown--;
        if (player.fireCooldown > 0) player.fireCooldown--;
        if (player.invincible > 0) player.invincible--;
        if (player.multiShotTime > 0) player.multiShotTime--;
        if (player.speedBootTime > 0) player.speedBootTime--;
        if (player.halfShieldTime > 0) player.halfShieldTime--;
        if (player.fastBulletTime > 0) player.fastBulletTime--;

        int i = player.index;
        if (ammo[i] < MAX_AMMO) {
            reload[i] += player.getFireRateMult(); // hızlı ateş yetenekleri dolumu hızlandırır
            if (reload[i] >= RELOAD_FRAMES) {
                reload[i] = 0;
                ammo[i]++;
            }
        } else {
            reload[i] = 0;
        }
        if (fireQueued[i] > 0) {
            fireQueued[i]--;
            if (player.fireCooldown == 0 && ammo[i] > 0) {
                duelShoot(player, dirY);
                ammo[i]--;
                fireQueued[i] = 0;
            }
        }
    }

    // Geminin turune gore mermileri olusturur.
    void duelShoot(Player player, int dirY) {
        ShipType ship = player.type;
        int delay = Math.max(SHOT_GAP, (int) Math.round(ship.fireDelay / player.getFireRateMult()));
        int style = (ship.shipId == ShipType.SHIP_BALANCED && player.eTimer > 0) ? 4 : ship.weapon;
        double bSpd = player.getBulletSpeed() * dirY;
        int damage = Math.max(2, (int) Math.round(ship.baseDamage * player.getDamageMult()));
        int count = (ship.weapon == ShipType.TWIN ? 2 : 1) + player.getExtraBullets();
        double centerX = player.positionX + Player.WIDTH / 2.0;
        double sy = dirY < 0 ? (player.positionY - 8) : (player.positionY + Player.HEIGHT + 4);

        if (count == 1) {
            addDuelBullet(player, centerX, sy, 0, bSpd, style, damage);
        } else if (count == 2) {
            addDuelBullet(player, player.positionX + 10, sy, 0, bSpd, style, damage);
            addDuelBullet(player, player.positionX + Player.WIDTH - 10, sy, 0, bSpd, style, damage);
        } else {
            double maxSp = Math.min(0.40, 0.11 * (count - 1));
            double baseAng = dirY < 0 ? -Math.PI / 2.0 : Math.PI / 2.0;
            double absSpd = Math.abs(bSpd);
            for (int i = 0; i < count; i++) {
                double frac = (double) i / (count - 1) - 0.5;
                double angle = baseAng + frac * maxSp * 2.0 * (-dirY);
                addDuelBullet(player, centerX + frac * 18, sy, Math.cos(angle) * absSpd, Math.sin(angle) * absSpd, style, damage);
            }
        }
        player.fireCooldown = delay;
        Sound.play("shoot" + Math.min(3, ship.weapon));
    }

    void addDuelBullet(Player player, double centerX, double positionY, double velocityX, double velocityY, int style, int damage) {
        Bullet bullet = new Bullet(centerX, positionY, velocityX, velocityY, style);
        bullet.ownerIndex = player.index;
        bullet.damage = damage;
        if (style == ShipType.TORPEDO) {
            bullet.explosive = true;
            bullet.blastRadius = (player.type.shipId == ShipType.SHIP_SIEGE && player.eTimer > 0) ? 105 : 75;
        }
        bullets.add(bullet);
    }

    // E yetenegini kullanir.
    void useDuelE(Player player, int dirY) {
        if (matchOver || paused || roundEndTimer > 0 || player.eCooldown > 0) {
            return;
        }
        player.eCooldown = player.getSkillMaxCooldown();
        player.eTimer = player.type.eDuration;
        popups.add(new Popup(player.positionX + Player.WIDTH / 2, player.positionY - 8, player.type.getEName() + "!", player.type.color));
        if (player.type.shipId == ShipType.SHIP_SIPHON) {
            double sy = dirY < 0 ? (player.positionY - 12) : (player.positionY + Player.HEIGHT + 4);
            Bullet bomb = new Bullet(player.positionX + Player.WIDTH / 2.0, sy, 0, 7.6 * dirY, 6);
            bomb.ownerIndex = player.index;
            bomb.damage = 42;
            bullets.add(bomb);
            Sound.play("shoot2");
        } else {
            Sound.play("ab0");
        }
    }

    // Q yetenegini kullanir.
    void useDuelQ(Player player) {
        if (matchOver || paused || roundEndTimer > 0 || player.qCooldown > 0) {
            return;
        }
        player.qCooldown = player.getSkillMaxCooldown();
        player.qTimer = player.type.qDuration;
        popups.add(new Popup(player.positionX + Player.WIDTH / 2, player.positionY - 8, player.type.getQName() + "!", player.type.color));

        if (player.type.shipId == ShipType.SHIP_BALANCED) {
            double deltaX = (player.right ? 1 : 0) - (player.left ? 1 : 0);
            double deltaY = (player.down ? 1 : 0) - (player.movingUp ? 1 : 0);
            if (deltaX == 0 && deltaY == 0) deltaX = player.lastDirX;
            double length = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
            player.dashDX = deltaX / length;
            player.dashDY = deltaY / length;
            player.dashTime = Player.DASH_TIME;
            Sound.play("dash");
        } else if (player.type.shipId == ShipType.SHIP_TANK) {
            player.hitShieldCharges = Math.min(6, Math.max(3, player.hitShieldCharges + 3));
            Sound.play("ab2");
        } else if (player.type.shipId == ShipType.SHIP_SIPHON) {
            if (player.index == 0) p2ChillTimer = 210;
            else p1ChillTimer = 210;
            Sound.play("sonar");
        } else if (player.type.shipId == ShipType.SHIP_SIEGE) {
            double centerX = player.positionX + Player.WIDTH / 2.0;
            double centerY = player.positionY + Player.HEIGHT / 2.0;
            shockRings.add(new double[]{centerX, centerY, 10, 190, 20});
            for (int i = bullets.size() - 1; i >= 0; i--) {
                Bullet bullet = bullets.get(i);
                if (bullet.ownerIndex != player.index) {
                    double distanceSquared = (bullet.positionX - centerX) * (bullet.positionX - centerX) + (bullet.positionY - centerY) * (bullet.positionY - centerY);
                    if (distanceSquared <= 190 * 190) {
                        explosions.add(new Explosion(bullet.positionX, bullet.positionY, 4, player.type.color));
                        bullets.remove(i);
                    }
                }
            }
            Sound.play("sonar");
        } else {
            Sound.play("ab1");
        }
    }

    // Vurulan kutunun guclendirmesini oyuncuya verir.
    void grantDuelBuff(Player player, int type) {
        popups.add(new Popup(player.positionX + Player.WIDTH / 2, player.positionY - 10, PowerUp.getName(type), PowerUp.COLORS[type]));
        Sound.play("powerup");
        if (type == PowerUp.MULTISHOT) player.multiShotTime = 480;
        else if (type == PowerUp.SPEED) player.speedBootTime = 480;
        else if (type == PowerUp.HALF_SHIELD) player.halfShieldTime = 540;
        else if (type == PowerUp.HIT_SHIELD) player.hitShieldCharges = Math.min(5, player.hitShieldCharges + 3);
        else player.fastBulletTime = 480;
    }

    // Mayini patlatir ve yakindaki oyunculara hasar verir.
    void detonateDuelMine(int index) {
        Mine mine = beltMines.remove(index);
        double centerX = mine.positionX + Mine.SIZE / 2.0;
        double centerY = mine.positionY + Mine.SIZE / 2.0;
        explosions.add(new Explosion(centerX, centerY, 24, null));
        shockRings.add(new double[]{centerX, centerY, 10, 130, 20});
        shake = 12;
        Sound.play("mineboom");
        checkDuelBlastHit(playerOne, null, centerX, centerY, 130, 26);
        checkDuelBlastHit(playerTwo, null, centerX, centerY, 130, 26);
    }

    // Patlayici mermiyi patlatir.
    void detonateDuelBomb(Bullet bullet) {
        double centerX = bullet.positionX + bullet.width / 2.0;
        double centerY = bullet.positionY + bullet.height / 2.0;
        double radius = bullet.blastRadius;
        explosions.add(new Explosion(centerX, centerY, 18, null));
        shockRings.add(new double[]{centerX, centerY, 8, radius, 18});
        Sound.play("explode");
        Player target = bullet.ownerIndex == 0 ? playerTwo : playerOne;
        Player attacker = bullet.ownerIndex == 0 ? playerOne : playerTwo;
        checkDuelBlastHit(target, attacker, centerX, centerY, radius, bullet.skillBomb ? 34 : 20);
    }

    void checkDuelBlastHit(Player target, Player attacker, double centerX, double centerY, double radius, int damage) {
        if (!target.isAlive() || !target.canBeHit()) {
            return;
        }
        double deltaX = (target.positionX + Player.WIDTH / 2.0) - centerX;
        double deltaY = (target.positionY + Player.HEIGHT / 2.0) - centerY;
        if (deltaX * deltaX + deltaY * deltaY <= radius * radius) {
            damageDuelPlayer(target, attacker, damage, true);
        }
    }

    // Hasari uygular; kalkani ve raund bitisini kontrol eder.
    void damageDuelPlayer(Player target, Player attacker, int rawDmg, boolean isBlast) {
        if (roundEndTimer > 0 || matchOver) {
            return;
        }
        if (target.hitShieldCharges > 0) {
            target.hitShieldCharges--;
            target.invincible = 28;
            popups.add(new Popup(target.positionX + Player.WIDTH / 2, target.positionY - 8, "BLOCKED!", cyan));
            Sound.play("shieldbreak");
            return;
        }
        int damage = target.computeIncomingDamage(rawDmg, isBlast);
        target.health = Math.max(0, target.health - damage);
        target.invincible = 24;
        shake = 10;
        Sound.play("hurt");
        popups.add(new Popup(target.positionX + Player.WIDTH / 2, target.positionY - 8, "-" + damage, red));
        explosions.add(new Explosion(target.positionX + Player.WIDTH / 2, target.positionY + Player.HEIGHT / 2, 14, null));

        // Ship 4 Siphon Passive in Duel: every 3 hits steals +4 HP!
        if (attacker != null && attacker.type.shipId == ShipType.SHIP_SIPHON && attacker.isAlive()) {
            if (attacker.index == 0) {
                p1HitStreak++;
                if (p1HitStreak >= 3) {
                    p1HitStreak = 0;
                    attacker.heal(4);
                    popups.add(new Popup(attacker.positionX + Player.WIDTH / 2, attacker.positionY - 8, "+4 HP DRAIN", green));
                }
            } else {
                p2HitStreak++;
                if (p2HitStreak >= 3) {
                    p2HitStreak = 0;
                    attacker.heal(4);
                    popups.add(new Popup(attacker.positionX + Player.WIDTH / 2, attacker.positionY - 8, "+4 HP DRAIN", green));
                }
            }
        }

        if (target.health <= 0) {
            explosions.add(new Explosion(target.positionX + Player.WIDTH / 2, target.positionY + Player.HEIGHT / 2, 42, null));
            Sound.play("bigboom");
            if (target.index == 1) {
                p1Wins++;
                roundBanner = "PLAYER 1 WINS ROUND " + round + "!";
            } else {
                p2Wins++;
                roundBanner = "PLAYER 2 WINS ROUND " + round + "!";
            }
            if (p1Wins >= 2 || p2Wins >= 2) {
                matchOver = true;
                Sound.music("victory");
                rematchButton.setVisible(true);
                menuButton.setVisible(true);
                cursor.open(700);
            } else {
                roundEndTimer = 130;
            }
        }
    }

    void togglePause() {
        if (matchOver) {
            return;
        }
        paused = !paused;
        Arrays.fill(rawKeys, false);
        Sound.play("pause");
        resumeButton.setVisible(paused);
        quitButton.setVisible(paused);
        if (paused) {
            cursor.open(0);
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
        boolean already = keyCode >= 0 && keyCode < rawKeys.length && rawKeys[keyCode];
        if (keyCode >= 0 && keyCode < rawKeys.length) {
            rawKeys[keyCode] = true;
        }
        if (already) {
            return;
        }
        if (keyCode == KeyEvent.VK_M) {
            Sound.toggleMute();
            return;
        }
        if (keyCode == KeyEvent.VK_ESCAPE) {
            if (matchOver) frame.showMenu();
            else togglePause();
            return;
        }
        if ((paused || matchOver) && cursor.key(keyCode)) {
            return;
        }
        if (paused || matchOver || roundEndTimer > 0) {
            return;
        }
        if (keyCode == KeyEvent.VK_SPACE || keyCode == KeyEvent.VK_F) fireQueued[0] = FIRE_BUFFER;
        else if (keyCode == KeyEvent.VK_ENTER || keyCode == KeyEvent.VK_NUMPAD0 || keyCode == KeyEvent.VK_J) fireQueued[1] = FIRE_BUFFER;
        else if (keyCode == KeyEvent.VK_E || keyCode == KeyEvent.VK_G) useDuelE(playerOne, -1);
        else if (keyCode == KeyEvent.VK_Q || keyCode == KeyEvent.VK_C) useDuelQ(playerOne);
        else if (keyCode == KeyEvent.VK_K || keyCode == KeyEvent.VK_O || keyCode == KeyEvent.VK_NUMPAD1 || keyCode == KeyEvent.VK_PERIOD) useDuelE(playerTwo, 1);
        else if (keyCode == KeyEvent.VK_L || keyCode == KeyEvent.VK_I || keyCode == KeyEvent.VK_NUMPAD2 || keyCode == KeyEvent.VK_SLASH) useDuelQ(playerTwo);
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

    void text(Graphics2D graphics, String message, int drawX, int drawY, Color color) {
        graphics.setColor(new Color(0, 0, 0, 175));
        graphics.drawString(message, drawX + 2, drawY + 2);
        graphics.setColor(color);
        graphics.drawString(message, drawX, drawY);
    }

    void center(Graphics2D graphics, String message, int drawY, Color color) {
        FontMetrics fontMetrics = graphics.getFontMetrics();
        text(graphics, message, (SCREEN_WIDTH - fontMetrics.stringWidth(message)) / 2, drawY, color);
    }

    static BufferedImage makeCurrentWave() {
        BufferedImage wave = new BufferedImage(128, 24, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = wave.createGraphics();
        Color ripple = new Color(70, 225, 220, 70);
        for (int drawX = 0; drawX < wave.getWidth(); drawX += 4) {
            int drawY = 10 + 2 * (int) Math.round(2 * Math.sin(drawX * Math.PI / 64));
            graphics.setColor(ripple);
            graphics.fillRect(drawX, drawY + 2, 4, 2);
            if (drawX < 36 || drawX >= 96) {
                graphics.fillRect(drawX, drawY + 6, 4, 2);
            }
            graphics.setColor(currentFoam);
            graphics.fillRect(drawX, drawY, 4, 2);
        }
        graphics.dispose();
        return wave;
    }

    void drawCurrent(Graphics2D graphics) {
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setColor(currentBand);
        graphics.fillRect(0, MID_Y - 30, SCREEN_WIDTH, 60);
        int width = currentWave.getWidth();
        for (int drawX = frames % width - width; drawX < SCREEN_WIDTH; drawX += width) {
            graphics.drawImage(currentWave, drawX, MID_Y - 11, null);
        }
        graphics.setColor(currentFoam);
        for (int i = 0; i < 15; i++) {
            int drawX = (i * 87 + frames * (2 + i % 3) / 2) % (SCREEN_WIDTH + 12) - 6;
            int drawY = MID_Y + (i * 13 % 35) - 17 + (int) (4 * Math.sin(frames / 20.0 + i));
            int size = i % 4 == 0 ? 6 : 4;
            graphics.fillRect(drawX + 1, drawY, size - 2, 1);
            graphics.fillRect(drawX + 1, drawY + size - 1, size - 2, 1);
            graphics.fillRect(drawX, drawY + 1, 1, size - 2);
            graphics.fillRect(drawX + size - 1, drawY + 1, 1, size - 2);
            graphics.fillRect(drawX + 1, drawY + 1, 1, 1);
        }
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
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

        // Central River / Asteroid Belt Divider Zone
        drawCurrent(worldGraphics);

        for (Asteroid rock : beltRocks) rock.draw(worldGraphics);
        for (Mine mine : beltMines) mine.draw(worldGraphics);
        for (PowerUp powerUp : beltCrates) powerUp.draw(worldGraphics);
        for (Bullet bullet : bullets) bullet.draw(worldGraphics);

        // Draw P1 (bottom, facing up)
        if (playerOne != null && playerOne.health > 0 && (playerOne.invincible == 0 || (playerOne.invincible / 4) % 2 == 0)) {
            playerOne.draw(worldGraphics, frames, true, false);
        }
        // Draw P2 (top, rotated 180 deg facing down!)
        if (playerTwo != null && playerTwo.health > 0 && (playerTwo.invincible == 0 || (playerTwo.invincible / 4) % 2 == 0)) {
            AffineTransform previousTransform = worldGraphics.getTransform();
            worldGraphics.rotate(Math.PI, playerTwo.positionX + Player.WIDTH / 2.0, playerTwo.positionY + Player.HEIGHT / 2.0);
            playerTwo.draw(worldGraphics, frames, false, false);
            worldGraphics.setTransform(previousTransform);
            worldGraphics.setFont(tinyFont);
            worldGraphics.setColor(gold);
            worldGraphics.drawString("P2", (int) playerTwo.positionX + Player.WIDTH / 2 - 6, (int) playerTwo.positionY - 6);
        }

        for (double[] ring : shockRings) {
            int radius = (int) ring[2];
            worldGraphics.setStroke(new BasicStroke(3));
            worldGraphics.setColor(new Color(255, 170, 75, Math.min(220, (int) (ring[4] * 11))));
            worldGraphics.drawOval((int) ring[0] - radius, (int) ring[1] - radius, radius * 2, radius * 2);
            worldGraphics.setStroke(new BasicStroke(1));
        }
        for (Explosion explosion : explosions) explosion.draw(worldGraphics);

        worldGraphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        for (Popup popup : popups) popup.draw(worldGraphics);
        worldGraphics.dispose();

        graphics2D.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        drawDuelHud(graphics2D);

        if (frames < 90 && roundEndTimer == 0 && !matchOver) {
            graphics2D.setFont(bigFont);
            center(graphics2D, roundBanner, MID_Y + 14, gold);
        } else if (roundEndTimer > 0) {
            graphics2D.setFont(hudFont);
            center(graphics2D, roundBanner, MID_Y + 10, gold);
        }

        if (paused) {
            graphics2D.setColor(new Color(0, 0, 0, 175));
            graphics2D.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
            graphics2D.setFont(bigFont);
            center(graphics2D, "DUEL PAUSED", 300, Color.WHITE);
            graphics2D.setFont(tinyFont);
            center(graphics2D, "P1: WASD + SPACE/F + E/Q   |   P2: ARROWS + ENTER/J + K/L", 342, cyan);
        }

        if (matchOver) {
            graphics2D.setColor(new Color(0, 0, 0, 175));
            graphics2D.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
            Polygon card = PixelButton.chamfer(SCREEN_WIDTH / 2 - 210, 195, 420, 320, 16);
            graphics2D.setColor(new Color(12, 16, 42, 235));
            graphics2D.fillPolygon(card);
            Color winC = p1Wins > p2Wins ? cyan : gold;
            graphics2D.setStroke(new BasicStroke(3));
            graphics2D.setColor(winC);
            graphics2D.drawPolygon(card);
            graphics2D.setStroke(new BasicStroke(1));

            graphics2D.setFont(bigFont);
            center(graphics2D, p1Wins > p2Wins ? "PLAYER 1 WINS!" : "PLAYER 2 WINS!", 270, winC);
            graphics2D.setFont(hudFont);
            center(graphics2D, "ROUNDS:  " + p1Wins + "  -  " + p2Wins, 325, Color.WHITE);
            graphics2D.setFont(smallFont);
            ShipType winnerShip = p1Wins > p2Wins ? playerOne.type : playerTwo.type;
            center(graphics2D, "CHAMPION VESSEL: " + winnerShip.getName(), 365, green);
        }

        KeyCombo.drawToast(graphics2D);
        Toolkit.getDefaultToolkit().sync();
    }

    void drawDuelHud(Graphics2D graphics) {
        // Top HUD for P2 + Round Score
        graphics.setColor(new Color(6, 10, 28, 200));
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.fillRect(0, 0, SCREEN_WIDTH, 52);
        graphics.fillRect(0, SCREEN_HEIGHT - 36, SCREEN_WIDTH, 36);
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        if (playerTwo != null) {
            drawBar(graphics, playerTwo, 14, 10, gold, "P2 " + playerTwo.type.getName() + " [K:" + playerTwo.type.getEName() + " | L:" + playerTwo.type.getQName() + "]");
        }
        if (playerOne != null) {
            drawBar(graphics, playerOne, 14, SCREEN_HEIGHT - 32, cyan, "P1 " + playerOne.type.getName() + " [E:" + playerOne.type.getEName() + " | Q:" + playerOne.type.getQName() + "]");
        }

        graphics.setFont(smallFont);
        String scoreStr = "P1 " + (p1Wins >= 1 ? "[*]" : "[ ]") + (p1Wins >= 2 ? "[*]" : "[ ]")
                + "  R" + round + "  "
                + (p2Wins >= 1 ? "[*]" : "[ ]") + (p2Wins >= 2 ? "[*]" : "[ ]") + " P2";
        FontMetrics fontMetrics = graphics.getFontMetrics();
        text(graphics, scoreStr, SCREEN_WIDTH - 16 - fontMetrics.stringWidth(scoreStr), 30, Color.WHITE);

        if (playerOne != null) {
            graphics.setFont(tinyFont);
            String cooldownText = "E:" + (playerOne.eCooldown > 0 ? (playerOne.eCooldown / 60 + 1) + "s" : "OK")
                    + "  Q:" + (playerOne.qCooldown > 0 ? (playerOne.qCooldown / 60 + 1) + "s" : "OK");
            fontMetrics = graphics.getFontMetrics();
            text(graphics, cooldownText, SCREEN_WIDTH - 16 - fontMetrics.stringWidth(cooldownText), SCREEN_HEIGHT - 14, cyan);
        }
    }

    void drawBar(Graphics2D graphics, Player player, int drawX, int drawY, Color color, String label) {
        graphics.setFont(tinyFont);
        text(graphics, label, drawX, drawY + 9, color);
        int barWidth = 200;
        int barY = drawY + 13;
        graphics.setColor(new Color(18, 22, 48));
        graphics.fillRect(drawX, barY, barWidth, 11);
        double healthRatio = Math.max(0, (double) player.health / player.maxHp);
        graphics.setColor(healthRatio > 0.4 ? green : red);
        graphics.fillRect(drawX + 1, barY + 1, (int) ((barWidth - 2) * healthRatio), 9);
        graphics.setColor(color);
        graphics.drawRect(drawX, barY, barWidth, 11);
        text(graphics, player.health + "/" + player.maxHp, drawX + barWidth + 8, barY + 10, Color.WHITE);

        // Mermi göstergesi
        int have = ammo[player.index];
        for (int i = 0; i < Math.max(MAX_AMMO, have); i++) {
            int ammoX = drawX + barWidth + 74 + i * 11;
            graphics.setColor(i < have ? (i < MAX_AMMO ? gold : Color.WHITE) : new Color(60, 66, 100));
            graphics.fillRect(ammoX, barY - 2, 7, 14);
        }
    }
}
