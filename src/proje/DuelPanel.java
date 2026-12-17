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

public class DuelPanel extends JPanel implements ActionListener, KeyListener, FocusListener {

    public static final int DUEL_MODE = 3;
    static final int W = GalaxyDefender.W;
    static final int H = GalaxyDefender.H;
    static final int MID_Y = H / 2;
    static final Color currentBand = new Color(30, 210, 200, 18);
    static final Color currentFoam = new Color(175, 255, 250, 150);
    static final BufferedImage currentWave = makeCurrentWave();

    GalaxyDefender frame;
    Starfield stars = new Starfield();
    Timer timer = new Timer(16, this);
    Random rnd = new Random();
    boolean[] rawKeys = new boolean[1024];

    Player p1, p2;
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

    Font tinyFont = new Font(Font.MONOSPACED, Font.BOLD, 11);
    Font smallFont = new Font(Font.MONOSPACED, Font.BOLD, 14);
    Font hudFont = new Font(Font.MONOSPACED, Font.BOLD, 22);
    Font bigFont = new Font(Font.MONOSPACED, Font.BOLD, 42);
    Color cyan = new Color(90, 235, 255);
    Color gold = new Color(255, 205, 75);
    Color green = new Color(120, 245, 140);
    Color red = new Color(255, 75, 80);

    public DuelPanel(GalaxyDefender frame) {
        this.frame = frame;
        setPreferredSize(new Dimension(W, H));
        setBackground(Color.BLACK);
        setLayout(null);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        addKeyListener(this);
        addFocusListener(this);

        rematchButton = makeBtn("REMATCH", W / 2 - 170, 440);
        menuButton = makeBtn("MENU", W / 2 + 10, 440);
        resumeButton = makeBtn("RESUME", W / 2 - 170, 380);
        quitButton = makeBtn("MENU", W / 2 + 10, 380);
    }

    PixelButton makeBtn(String txt, int x, int y) {
        PixelButton b = new PixelButton(txt, 17, cyan);
        b.setBounds(x, y, 160, 46);
        b.addActionListener(this);
        b.setVisible(false);
        add(b);
        return b;
    }

    public void start(int ship1, int ship2) {
        this.s1Idx = ship1;
        this.s2Idx = ship2;
        p1Wins = 0;
        p2Wins = 0;
        round = 1;
        matchOver = false;
        paused = false;
        stars.setTheme(Theme.isOcean() ? new Color(45, 185, 220) : new Color(140, 80, 220));
        Sound.music("battle2");
        startRound();
        timer.start();
    }

    public void stop() {
        Arrays.fill(rawKeys, false);
        timer.stop();
    }

    void startRound() {
        Arrays.fill(rawKeys, false);
        p1 = new Player(0, ShipType.ALL[s1Idx], W / 2.0 - Player.WIDTH / 2.0, H - 115);
        p2 = new Player(1, ShipType.ALL[s2Idx], W / 2.0 - Player.WIDTH / 2.0, 95);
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
        roundEndTimer = 0;
        roundBanner = "ROUND " + round + " - FIGHT!";
        frames = 0;

        rematchButton.setVisible(false);
        menuButton.setVisible(false);
        resumeButton.setVisible(false);
        quitButton.setVisible(false);
    }

    boolean isKeyDown(int c) {
        return c >= 0 && c < rawKeys.length && rawKeys[c];
    }

    void syncInputs() {
        p1.left = isKeyDown(KeyEvent.VK_A);
        p1.right = isKeyDown(KeyEvent.VK_D);
        p1.up = isKeyDown(KeyEvent.VK_W);
        p1.down = isKeyDown(KeyEvent.VK_S);
        p1.fire = GamePanel.autoFire || isKeyDown(KeyEvent.VK_SPACE) || isKeyDown(KeyEvent.VK_F);

        p2.left = isKeyDown(KeyEvent.VK_LEFT);
        p2.right = isKeyDown(KeyEvent.VK_RIGHT);
        p2.up = isKeyDown(KeyEvent.VK_UP);
        p2.down = isKeyDown(KeyEvent.VK_DOWN);
        p2.fire = GamePanel.autoFire || isKeyDown(KeyEvent.VK_ENTER) || isKeyDown(KeyEvent.VK_NUMPAD0) || isKeyDown(KeyEvent.VK_J);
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
        if (e.getSource() == timer) {
            runSteps();
        } else if (e.getSource() == rematchButton) {
            start(s1Idx, s2Idx);
        } else if (e.getSource() == menuButton || e.getSource() == quitButton) {
            frame.showMenu();
        } else if (e.getSource() == resumeButton) {
            togglePause();
        }
        requestFocusInWindow();
    }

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
            double[] sr = shockRings.get(i);
            sr[2] += (sr[3] - sr[2]) * 0.22;
            sr[4]--;
            if (sr[4] <= 0) {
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

        updateDuelPlayer(p1, -1, MID_Y + 26, H - Player.HEIGHT - 38, p1ChillTimer > 0 ? 0.58 : 1.0);
        updateDuelPlayer(p2, 1, 66, MID_Y - 26 - Player.HEIGHT, p2ChillTimer > 0 ? 0.58 : 1.0);

        // Spawn center belt hazards & shootable power-up crates!
        if (frames % 105 == 40) {
            boolean leftToRight = rnd.nextBoolean();
            double sx = leftToRight ? -36 : W + 4;
            double vx = (leftToRight ? 1 : -1) * (1.5 + rnd.nextDouble() * 1.3);
            double sy = MID_Y - 26 + rnd.nextInt(36);
            int roll = rnd.nextInt(10);
            if (roll < 4) {
                Asteroid r = new Asteroid(rnd.nextBoolean() ? 1 : 0, sx, sy - 10, vx, 0);
                beltRocks.add(r);
            } else if (roll < 7) {
                beltMines.add(new Mine(sx, sy - 14, vx, 0, false));
            } else {
                int pType = rnd.nextInt(5); // Multishot, Speed, 50% Shield, 3-Hit Shield, Fast Bullet
                beltCrates.add(new PowerUp(sx, sy, pType));
                beltCrateVel.add(new double[]{vx});
            }
        }

        for (int i = beltRocks.size() - 1; i >= 0; i--) {
            Asteroid r = beltRocks.get(i);
            r.x += r.vx;
            if (r.x < -80 || r.x > W + 80) {
                beltRocks.remove(i);
            }
        }
        for (int i = beltMines.size() - 1; i >= 0; i--) {
            Mine m = beltMines.get(i);
            m.t++;
            m.x += m.vx;
            if (m.x < -60 || m.x > W + 60) {
                beltMines.remove(i);
            }
        }
        for (int i = beltCrates.size() - 1; i >= 0; i--) {
            PowerUp pu = beltCrates.get(i);
            pu.t++;
            pu.x += beltCrateVel.get(i)[0];
            if (pu.x < -50 || pu.x > W + 50) {
                beltCrates.remove(i);
                beltCrateVel.remove(i);
            }
        }

        // Update projectiles & collisions
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet b = bullets.get(i);
            double f = (b.ownerIndex == 0 && p1ChillTimer > 0) || (b.ownerIndex == 1 && p2ChillTimer > 0) ? 0.65 : 1.0;
            b.update(f);
            if (b.skillBomb && b.tick >= 36) {
                bullets.remove(i);
                detonateDuelBomb(b);
                continue;
            }
            if (b.isOut()) {
                bullets.remove(i);
                continue;
            }

            // Hit center power-up crate -> shooter claims buff!
            boolean consumed = false;
            for (int c = beltCrates.size() - 1; c >= 0; c--) {
                PowerUp pu = beltCrates.get(c);
                if (b.getBounds().intersects(pu.getBounds())) {
                    Player owner = b.ownerIndex == 0 ? p1 : p2;
                    grantDuelBuff(owner, pu.type);
                    explosions.add(new Explosion(pu.x, pu.y, 12, PowerUp.COLORS[pu.type]));
                    beltCrates.remove(c);
                    beltCrateVel.remove(c);
                    bullets.remove(i);
                    consumed = true;
                    break;
                }
            }
            if (consumed) {
                continue;
            }

            // Hit center mine -> AoE explosion!
            for (int m = beltMines.size() - 1; m >= 0; m--) {
                if (b.getBounds().intersects(beltMines.get(m).getBounds())) {
                    bullets.remove(i);
                    detonateDuelMine(m);
                    consumed = true;
                    break;
                }
            }
            if (consumed) {
                continue;
            }

            // Hit center rock cover
            for (int r = beltRocks.size() - 1; r >= 0; r--) {
                Asteroid rock = beltRocks.get(r);
                if (b.getBounds().intersects(rock.getBounds())) {
                    bullets.remove(i);
                    if (b.explosive) {
                        detonateDuelBomb(b);
                    }
                    if (rock.hit(b.damage)) {
                        explosions.add(new Explosion(rock.x + rock.px / 2, rock.y + rock.px / 2, 12, rock.getColor()));
                        beltRocks.remove(r);
                        Sound.play("rock");
                    } else {
                        explosions.add(new Explosion(b.x, b.y, 4, rock.getColor()));
                    }
                    consumed = true;
                    break;
                }
            }
            if (consumed) {
                continue;
            }

            // Hit opponent!
            Player target = b.ownerIndex == 0 ? p2 : p1;
            Player attacker = b.ownerIndex == 0 ? p1 : p2;
            if (target.isAlive() && b.getBounds().intersects(target.hitBox()) && target.canBeHit()) {
                bullets.remove(i);
                if (b.explosive) {
                    detonateDuelBomb(b);
                } else {
                    damageDuelPlayer(target, attacker, Math.max(3, (int) Math.round(b.damage * 0.58)), false);
                }
            }
        }
    }

    void updateDuelPlayer(Player p, int dirY, int minY, int maxY, double chillMult) {
        double dx = (p.right ? 1 : 0) - (p.left ? 1 : 0);
        double dy = (p.down ? 1 : 0) - (p.up ? 1 : 0);
        if (dx != 0 && dy != 0) {
            dx *= 0.7071;
            dy *= 0.7071;
        }
        double sp = p.getSpeed() * chillMult;
        if (p.dashTime > 0) {
            double k = p.dashTime / (double) Player.DASH_TIME;
            p.x += p.dashDX * 14 * k;
            p.y += p.dashDY * 14 * k;
            p.dashTime--;
        } else {
            p.x += dx * sp;
            p.y += dy * sp;
        }
        p.x = Math.max(8, Math.min(W - Player.WIDTH - 8, p.x));
        p.y = Math.max(minY, Math.min(maxY, p.y));
        p.pushTrail();
        if (dx != 0) {
            p.lastDirX = dx > 0 ? 1 : -1;
        }

        if (p.eTimer > 0) p.eTimer--;
        if (p.qTimer > 0) p.qTimer--;
        if (p.eCooldown > 0) p.eCooldown--;
        if (p.qCooldown > 0) p.qCooldown--;
        if (p.fireCooldown > 0) p.fireCooldown--;
        if (p.invincible > 0) p.invincible--;
        if (p.multiShotTime > 0) p.multiShotTime--;
        if (p.speedBootTime > 0) p.speedBootTime--;
        if (p.halfShieldTime > 0) p.halfShieldTime--;
        if (p.fastBulletTime > 0) p.fastBulletTime--;

        if (p.fire && p.fireCooldown == 0) {
            duelShoot(p, dirY);
        }
    }

    void duelShoot(Player p, int dirY) {
        ShipType ship = p.type;
        int delay = Math.max(4, (int) Math.round(ship.fireDelay / p.getFireRateMult()));
        int style = (ship.id == ShipType.SHIP_BALANCED && p.eTimer > 0) ? 4 : ship.weapon;
        double bSpd = p.getBulletSpeed() * dirY;
        int dmg = Math.max(2, (int) Math.round(ship.baseDamage * p.getDamageMult()));
        int count = (ship.weapon == ShipType.TWIN ? 2 : 1) + p.getExtraBullets();
        double cx = p.x + Player.WIDTH / 2.0;
        double sy = dirY < 0 ? (p.y - 8) : (p.y + Player.HEIGHT + 4);

        if (count == 1) {
            addDuelBullet(p, cx, sy, 0, bSpd, style, dmg);
        } else if (count == 2) {
            addDuelBullet(p, p.x + 10, sy, 0, bSpd, style, dmg);
            addDuelBullet(p, p.x + Player.WIDTH - 10, sy, 0, bSpd, style, dmg);
        } else {
            double maxSp = Math.min(0.40, 0.11 * (count - 1));
            double baseAng = dirY < 0 ? -Math.PI / 2.0 : Math.PI / 2.0;
            double absSpd = Math.abs(bSpd);
            for (int i = 0; i < count; i++) {
                double frac = (double) i / (count - 1) - 0.5;
                double ang = baseAng + frac * maxSp * 2.0 * (-dirY);
                addDuelBullet(p, cx + frac * 18, sy, Math.cos(ang) * absSpd, Math.sin(ang) * absSpd, style, dmg);
            }
        }
        p.fireCooldown = delay;
        Sound.play("shoot" + Math.min(3, ship.weapon));
    }

    void addDuelBullet(Player p, double cx, double y, double vx, double vy, int style, int dmg) {
        Bullet b = new Bullet(cx, y, vx, vy, style);
        b.ownerIndex = p.index;
        b.damage = dmg;
        if (style == ShipType.TORPEDO) {
            b.explosive = true;
            b.blastRadius = (p.type.id == ShipType.SHIP_SIEGE && p.eTimer > 0) ? 105 : 75;
        }
        bullets.add(b);
    }

    void useDuelE(Player p, int dirY) {
        if (matchOver || paused || roundEndTimer > 0 || p.eCooldown > 0) {
            return;
        }
        p.eCooldown = p.getSkillMaxCooldown();
        p.eTimer = p.type.eDuration;
        popups.add(new Popup(p.x + Player.WIDTH / 2, p.y - 8, p.type.getEName() + "!", p.type.color));
        if (p.type.id == ShipType.SHIP_SIPHON) {
            double sy = dirY < 0 ? (p.y - 12) : (p.y + Player.HEIGHT + 4);
            Bullet bomb = new Bullet(p.x + Player.WIDTH / 2.0, sy, 0, 7.6 * dirY, 6);
            bomb.ownerIndex = p.index;
            bomb.damage = 42;
            bullets.add(bomb);
            Sound.play("shoot2");
        } else {
            Sound.play("ab0");
        }
    }

    void useDuelQ(Player p) {
        if (matchOver || paused || roundEndTimer > 0 || p.qCooldown > 0) {
            return;
        }
        p.qCooldown = p.getSkillMaxCooldown();
        p.qTimer = p.type.qDuration;
        popups.add(new Popup(p.x + Player.WIDTH / 2, p.y - 8, p.type.getQName() + "!", p.type.color));

        if (p.type.id == ShipType.SHIP_BALANCED) {
            double dx = (p.right ? 1 : 0) - (p.left ? 1 : 0);
            double dy = (p.down ? 1 : 0) - (p.up ? 1 : 0);
            if (dx == 0 && dy == 0) dx = p.lastDirX;
            double l = Math.sqrt(dx * dx + dy * dy);
            p.dashDX = dx / l;
            p.dashDY = dy / l;
            p.dashTime = Player.DASH_TIME;
            Sound.play("dash");
        } else if (p.type.id == ShipType.SHIP_TANK) {
            p.hitShieldCharges = Math.min(6, Math.max(3, p.hitShieldCharges + 3));
            Sound.play("ab2");
        } else if (p.type.id == ShipType.SHIP_SIPHON) {
            if (p.index == 0) p2ChillTimer = 210;
            else p1ChillTimer = 210;
            Sound.play("sonar");
        } else if (p.type.id == ShipType.SHIP_SIEGE) {
            double cx = p.x + Player.WIDTH / 2.0;
            double cy = p.y + Player.HEIGHT / 2.0;
            shockRings.add(new double[]{cx, cy, 10, 190, 20});
            for (int i = bullets.size() - 1; i >= 0; i--) {
                Bullet b = bullets.get(i);
                if (b.ownerIndex != p.index) {
                    double d2 = (b.x - cx) * (b.x - cx) + (b.y - cy) * (b.y - cy);
                    if (d2 <= 190 * 190) {
                        explosions.add(new Explosion(b.x, b.y, 4, p.type.color));
                        bullets.remove(i);
                    }
                }
            }
            Sound.play("sonar");
        } else {
            Sound.play("ab1");
        }
    }

    void grantDuelBuff(Player p, int type) {
        popups.add(new Popup(p.x + Player.WIDTH / 2, p.y - 10, PowerUp.getName(type), PowerUp.COLORS[type]));
        Sound.play("powerup");
        if (type == PowerUp.MULTISHOT) p.multiShotTime = 480;
        else if (type == PowerUp.SPEED) p.speedBootTime = 480;
        else if (type == PowerUp.HALF_SHIELD) p.halfShieldTime = 540;
        else if (type == PowerUp.HIT_SHIELD) p.hitShieldCharges = Math.min(5, p.hitShieldCharges + 3);
        else p.fastBulletTime = 480;
    }

    void detonateDuelMine(int idx) {
        Mine m = beltMines.remove(idx);
        double cx = m.x + Mine.SIZE / 2.0;
        double cy = m.y + Mine.SIZE / 2.0;
        explosions.add(new Explosion(cx, cy, 24, null));
        shockRings.add(new double[]{cx, cy, 10, 130, 20});
        shake = 12;
        Sound.play("mineboom");
        checkDuelBlastHit(p1, null, cx, cy, 130, 26);
        checkDuelBlastHit(p2, null, cx, cy, 130, 26);
    }

    void detonateDuelBomb(Bullet b) {
        double cx = b.x + b.w / 2.0;
        double cy = b.y + b.h / 2.0;
        double rad = b.blastRadius;
        explosions.add(new Explosion(cx, cy, 18, null));
        shockRings.add(new double[]{cx, cy, 8, rad, 18});
        Sound.play("explode");
        Player target = b.ownerIndex == 0 ? p2 : p1;
        Player attacker = b.ownerIndex == 0 ? p1 : p2;
        checkDuelBlastHit(target, attacker, cx, cy, rad, b.skillBomb ? 34 : 20);
    }

    void checkDuelBlastHit(Player target, Player attacker, double cx, double cy, double rad, int dmg) {
        if (!target.isAlive() || !target.canBeHit()) {
            return;
        }
        double dx = (target.x + Player.WIDTH / 2.0) - cx;
        double dy = (target.y + Player.HEIGHT / 2.0) - cy;
        if (dx * dx + dy * dy <= rad * rad) {
            damageDuelPlayer(target, attacker, dmg, true);
        }
    }

    void damageDuelPlayer(Player target, Player attacker, int rawDmg, boolean isBlast) {
        if (roundEndTimer > 0 || matchOver) {
            return;
        }
        if (target.hitShieldCharges > 0) {
            target.hitShieldCharges--;
            target.invincible = 28;
            popups.add(new Popup(target.x + Player.WIDTH / 2, target.y - 8, "BLOCKED!", cyan));
            Sound.play("shieldbreak");
            return;
        }
        int dmg = target.computeIncomingDamage(rawDmg, isBlast);
        target.hp = Math.max(0, target.hp - dmg);
        target.invincible = 24;
        shake = 10;
        Sound.play("hurt");
        popups.add(new Popup(target.x + Player.WIDTH / 2, target.y - 8, "-" + dmg, red));
        explosions.add(new Explosion(target.x + Player.WIDTH / 2, target.y + Player.HEIGHT / 2, 14, null));

        // Ship 4 Siphon Passive in Duel: every 3 hits steals +4 HP!
        if (attacker != null && attacker.type.id == ShipType.SHIP_SIPHON && attacker.isAlive()) {
            if (attacker.index == 0) {
                p1HitStreak++;
                if (p1HitStreak >= 3) {
                    p1HitStreak = 0;
                    attacker.heal(4);
                    popups.add(new Popup(attacker.x + Player.WIDTH / 2, attacker.y - 8, "+4 HP DRAIN", green));
                }
            } else {
                p2HitStreak++;
                if (p2HitStreak >= 3) {
                    p2HitStreak = 0;
                    attacker.heal(4);
                    popups.add(new Popup(attacker.x + Player.WIDTH / 2, attacker.y - 8, "+4 HP DRAIN", green));
                }
            }
        }

        if (target.hp <= 0) {
            explosions.add(new Explosion(target.x + Player.WIDTH / 2, target.y + Player.HEIGHT / 2, 42, null));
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
        repaint();
    }

    public void focusGained(FocusEvent e) {
    }

    public void focusLost(FocusEvent e) {
        Arrays.fill(rawKeys, false);
    }

    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        boolean already = k >= 0 && k < rawKeys.length && rawKeys[k];
        if (k >= 0 && k < rawKeys.length) {
            rawKeys[k] = true;
        }
        if (already) {
            return;
        }
        if (k == KeyEvent.VK_M) {
            Sound.toggleMute();
            return;
        }
        if (k == KeyEvent.VK_B) {
            GamePanel.autoFire = !GamePanel.autoFire;
            KeyCombo.show("AUTO-FIRE: " + (GamePanel.autoFire ? "ON" : "OFF"));
            return;
        }
        if (k == KeyEvent.VK_ESCAPE) {
            if (matchOver) frame.showMenu();
            else togglePause();
            return;
        }
        if (paused || matchOver || roundEndTimer > 0) {
            return;
        }
        if (k == KeyEvent.VK_E || k == KeyEvent.VK_G) useDuelE(p1, -1);
        else if (k == KeyEvent.VK_Q || k == KeyEvent.VK_C) useDuelQ(p1);
        else if (k == KeyEvent.VK_K || k == KeyEvent.VK_O || k == KeyEvent.VK_NUMPAD1 || k == KeyEvent.VK_PERIOD) useDuelE(p2, 1);
        else if (k == KeyEvent.VK_L || k == KeyEvent.VK_I || k == KeyEvent.VK_NUMPAD2 || k == KeyEvent.VK_SLASH) useDuelQ(p2);
    }

    public void keyReleased(KeyEvent e) {
        int k = e.getKeyCode();
        if (k >= 0 && k < rawKeys.length) {
            rawKeys[k] = false;
        }
    }

    public void keyTyped(KeyEvent e) {
    }

    void text(Graphics2D g, String s, int x, int y, Color c) {
        g.setColor(new Color(0, 0, 0, 175));
        g.drawString(s, x + 2, y + 2);
        g.setColor(c);
        g.drawString(s, x, y);
    }

    void center(Graphics2D g, String s, int y, Color c) {
        FontMetrics fm = g.getFontMetrics();
        text(g, s, (W - fm.stringWidth(s)) / 2, y, c);
    }

    static BufferedImage makeCurrentWave() {
        BufferedImage wave = new BufferedImage(128, 24, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = wave.createGraphics();
        Color ripple = new Color(70, 225, 220, 70);
        for (int x = 0; x < wave.getWidth(); x += 4) {
            int y = 10 + 2 * (int) Math.round(2 * Math.sin(x * Math.PI / 64));
            g.setColor(ripple);
            g.fillRect(x, y + 2, 4, 2);
            if (x < 36 || x >= 96) {
                g.fillRect(x, y + 6, 4, 2);
            }
            g.setColor(currentFoam);
            g.fillRect(x, y, 4, 2);
        }
        g.dispose();
        return wave;
    }

    void drawCurrent(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(currentBand);
        g.fillRect(0, MID_Y - 30, W, 60);
        int width = currentWave.getWidth();
        for (int x = frames % width - width; x < W; x += width) {
            g.drawImage(currentWave, x, MID_Y - 11, null);
        }
        g.setColor(currentFoam);
        for (int i = 0; i < 15; i++) {
            int x = (i * 87 + frames * (2 + i % 3) / 2) % (W + 12) - 6;
            int y = MID_Y + (i * 13 % 35) - 17 + (int) (4 * Math.sin(frames / 20.0 + i));
            int size = i % 4 == 0 ? 6 : 4;
            g.fillRect(x + 1, y, size - 2, 1);
            g.fillRect(x + 1, y + size - 1, size - 2, 1);
            g.fillRect(x, y + 1, 1, size - 2);
            g.fillRect(x + size - 1, y + 1, 1, size - 2);
            g.fillRect(x + 1, y + 1, 1, 1);
        }
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        Graphics2D w = (Graphics2D) g2.create();
        if (shake > 0) {
            w.translate(rnd.nextInt(7) - 3, rnd.nextInt(7) - 3);
        }
        stars.draw(w);

        // Central River / Asteroid Belt Divider Zone
        if (Theme.isOcean()) {
            drawCurrent(w);
        } else {
            w.setColor(new Color(90, 200, 255, 22));
            w.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            w.fillRect(0, MID_Y - 30, W, 60);
            w.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{10, 8}, 0));
            w.setColor(new Color(140, 220, 255, 95));
            w.drawLine(0, MID_Y, W, MID_Y);
            w.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            w.setStroke(new BasicStroke(1));
        }

        for (Asteroid r : beltRocks) r.draw(w);
        for (Mine m : beltMines) m.draw(w);
        for (PowerUp pu : beltCrates) pu.draw(w);
        for (Bullet b : bullets) b.draw(w);

        // Draw P1 (bottom, facing up)
        if (p1 != null && p1.hp > 0 && (p1.invincible == 0 || (p1.invincible / 4) % 2 == 0)) {
            p1.draw(w, frames, true, false);
        }
        // Draw P2 (top, rotated 180 deg facing down!)
        if (p2 != null && p2.hp > 0 && (p2.invincible == 0 || (p2.invincible / 4) % 2 == 0)) {
            AffineTransform old = w.getTransform();
            w.rotate(Math.PI, p2.x + Player.WIDTH / 2.0, p2.y + Player.HEIGHT / 2.0);
            p2.draw(w, frames, false, false);
            w.setTransform(old);
            w.setFont(tinyFont);
            w.setColor(gold);
            w.drawString("P2", (int) p2.x + Player.WIDTH / 2 - 6, (int) p2.y - 6);
        }

        for (double[] sr : shockRings) {
            int rad = (int) sr[2];
            w.setStroke(new BasicStroke(3));
            w.setColor(new Color(255, 170, 75, Math.min(220, (int) (sr[4] * 11))));
            w.drawOval((int) sr[0] - rad, (int) sr[1] - rad, rad * 2, rad * 2);
            w.setStroke(new BasicStroke(1));
        }
        for (Explosion ex : explosions) ex.draw(w);

        w.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        for (Popup p : popups) p.draw(w);
        w.dispose();

        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        drawDuelHud(g2);

        if (frames < 90 && roundEndTimer == 0 && !matchOver) {
            g2.setFont(bigFont);
            center(g2, roundBanner, MID_Y + 14, gold);
        } else if (roundEndTimer > 0) {
            g2.setFont(hudFont);
            center(g2, roundBanner, MID_Y + 10, gold);
        }

        if (paused) {
            g2.setColor(new Color(0, 0, 0, 175));
            g2.fillRect(0, 0, W, H);
            g2.setFont(bigFont);
            center(g2, "DUEL PAUSED", 300, Color.WHITE);
            g2.setFont(tinyFont);
            center(g2, "P1: WASD + SPACE/F + E/Q   |   P2: ARROWS + ENTER/J + K/L   |   [B] Auto-Fire", 342, cyan);
        }

        if (matchOver) {
            g2.setColor(new Color(0, 0, 0, 175));
            g2.fillRect(0, 0, W, H);
            Polygon card = PixelButton.chamfer(W / 2 - 210, 195, 420, 320, 16);
            g2.setColor(new Color(12, 16, 42, 235));
            g2.fillPolygon(card);
            Color winC = p1Wins > p2Wins ? cyan : gold;
            g2.setStroke(new BasicStroke(3));
            g2.setColor(winC);
            g2.drawPolygon(card);
            g2.setStroke(new BasicStroke(1));

            g2.setFont(bigFont);
            center(g2, p1Wins > p2Wins ? "PLAYER 1 WINS!" : "PLAYER 2 WINS!", 270, winC);
            g2.setFont(hudFont);
            center(g2, "ROUNDS:  " + p1Wins + "  -  " + p2Wins, 325, Color.WHITE);
            g2.setFont(smallFont);
            ShipType wt = p1Wins > p2Wins ? p1.type : p2.type;
            center(g2, "CHAMPION VESSEL: " + wt.getName(), 365, green);
        }

        KeyCombo.drawToast(g2);
        Toolkit.getDefaultToolkit().sync();
    }

    void drawDuelHud(Graphics2D g) {
        // Top HUD for P2 + Round Score
        g.setColor(new Color(6, 10, 28, 200));
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.fillRect(0, 0, W, 52);
        g.fillRect(0, H - 36, W, 36);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        if (p2 != null) {
            drawBar(g, p2, 14, 10, gold, "P2 " + p2.type.getName() + " [K:" + p2.type.getEName() + " | L:" + p2.type.getQName() + "]");
        }
        if (p1 != null) {
            drawBar(g, p1, 14, H - 32, cyan, "P1 " + p1.type.getName() + " [E:" + p1.type.getEName() + " | Q:" + p1.type.getQName() + "]");
        }

        g.setFont(smallFont);
        String scoreStr = "P1 " + (p1Wins >= 1 ? "[*]" : "[ ]") + (p1Wins >= 2 ? "[*]" : "[ ]")
                + "  R" + round + "  "
                + (p2Wins >= 1 ? "[*]" : "[ ]") + (p2Wins >= 2 ? "[*]" : "[ ]") + " P2";
        FontMetrics fm = g.getFontMetrics();
        text(g, scoreStr, W - 16 - fm.stringWidth(scoreStr), 30, Color.WHITE);

        if (p1 != null) {
            g.setFont(tinyFont);
            String cd1 = "E:" + (p1.eCooldown > 0 ? (p1.eCooldown / 60 + 1) + "s" : "OK")
                    + "  Q:" + (p1.qCooldown > 0 ? (p1.qCooldown / 60 + 1) + "s" : "OK")
                    + "  [B]Auto:" + (GamePanel.autoFire ? "ON" : "OFF");
            fm = g.getFontMetrics();
            text(g, cd1, W - 16 - fm.stringWidth(cd1), H - 14, cyan);
        }
    }

    void drawBar(Graphics2D g, Player p, int x, int y, Color col, String label) {
        g.setFont(tinyFont);
        text(g, label, x, y + 9, col);
        int bw = 200;
        int by = y + 13;
        g.setColor(new Color(18, 22, 48));
        g.fillRect(x, by, bw, 11);
        double r = Math.max(0, (double) p.hp / p.maxHp);
        g.setColor(r > 0.4 ? green : red);
        g.fillRect(x + 1, by + 1, (int) ((bw - 2) * r), 9);
        g.setColor(col);
        g.drawRect(x, by, bw, 11);
        text(g, p.hp + "/" + p.maxHp, x + bw + 8, by + 10, Color.WHITE);
    }
}
