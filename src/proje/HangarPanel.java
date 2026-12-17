package proje;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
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
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class HangarPanel extends JPanel implements ActionListener, KeyListener, MouseListener, MouseMotionListener {

    GalaxyDefender frame;
    Starfield stars = new Starfield();
    Timer timer = new Timer(16, this);
    int mode;
    int difficulty;
    int chapter;
    int playerCount = 1;
    int selected1 = 0;
    int selected2 = 1;
    int hover = -1;
    int tick = 0;
    Rectangle[] cards = new Rectangle[5];
    PixelButton backButton;
    PixelButton launchButton;

    Color gray, cyan, gold, green, panelColor, statBackground;
    Color[] subColors = {
        new Color(90, 235, 255), new Color(255, 150, 145), new Color(135, 235, 175),
        new Color(205, 170, 255), new Color(255, 210, 135)
    };

    public HangarPanel(GalaxyDefender frame) {
        this.frame = frame;
        setPreferredSize(new Dimension(GalaxyDefender.W, GalaxyDefender.H));
        setBackground(Color.BLACK);
        setLayout(null);
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);

        for (int i = 0; i < 5; i++) {
            cards[i] = new Rectangle(25 + i * 120, 480, 110, 124);
        }

        backButton = new PixelButton("< BACK", 18, new Color(150, 160, 200));
        backButton.setBounds(30, 622, 170, 50);
        backButton.addActionListener(this);
        add(backButton);

        launchButton = new PixelButton("LAUNCH >", 20, new Color(255, 200, 60));
        launchButton.setBounds(440, 622, 170, 50);
        launchButton.addActionListener(this);
        add(launchButton);
        applyColors();
    }

    void applyColors() {
        boolean ocean = Theme.isOcean();
        gray = ocean ? new Color(160, 211, 220) : new Color(165, 175, 210);
        cyan = ocean ? new Color(80, 235, 210) : new Color(90, 235, 255);
        gold = ocean ? new Color(255, 150, 145) : new Color(255, 205, 75);
        green = ocean ? new Color(135, 245, 195) : new Color(120, 245, 140);
        panelColor = ocean ? new Color(4, 31, 50, 210) : new Color(10, 14, 36, 210);
        statBackground = ocean ? new Color(22, 67, 82) : new Color(40, 44, 80);
        backButton.accent = ocean ? gray : new Color(150, 160, 200);
        launchButton.accent = ocean ? cyan : new Color(255, 200, 60);
    }

    public void open(int m, int d, int s1, int s2, int players, int ch) {
        applyColors();
        mode = m;
        difficulty = d;
        chapter = ch;
        playerCount = m == DuelPanel.DUEL_MODE ? 2 : players;
        selected1 = Progress.isShipUnlocked(s1) ? s1 : 0;
        selected2 = Progress.isShipUnlocked(s2) ? s2 : 1;
        launchButton.setText(m == DuelPanel.DUEL_MODE ? "FIGHT >" : Theme.pick("LAUNCH >", "DIVE >"));
        tick = 0;
        timer.start();
    }

    int stepUnlocked(int cur, int dir) {
        int n = ShipType.ALL.length;
        for (int step = 1; step <= n; step++) {
            int cand = (cur + dir * step + n * 4) % n;
            if (Progress.isShipUnlocked(cand)) {
                return cand;
            }
        }
        return 0;
    }

    void selectP1(int i) {
        if (!Progress.isShipUnlocked(i)) {
            KeyCombo.show("BEAT CHAPTER 4 OR KONAMI CODE TO UNLOCK!");
            return;
        }
        if (i != selected1) {
            Sound.play("move");
        }
        selected1 = i;
        repaint();
    }

    void selectP2(int i) {
        if (!Progress.isShipUnlocked(i)) {
            KeyCombo.show("BEAT CHAPTER 4 OR KONAMI CODE TO UNLOCK!");
            return;
        }
        if (i != selected2) {
            Sound.play("move");
        }
        selected2 = i;
        repaint();
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == timer) {
            tick++;
            stars.update(1);
            repaint();
        } else if (e.getSource() == backButton) {
            goBack();
        } else if (e.getSource() == launchButton) {
            frame.startGame(mode, difficulty, selected1, selected2, playerCount, chapter);
        }
    }

    void goBack() {
        if (mode == GamePanel.CLASSIC) {
            frame.openChapters(difficulty, playerCount);
        } else {
            frame.showMenu();
        }
    }

    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        if (playerCount == 1) {
            if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A) {
                selectP1(stepUnlocked(selected1, -1));
            } else if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) {
                selectP1(stepUnlocked(selected1, 1));
            }
        } else {
            if (k == KeyEvent.VK_A) {
                selectP1(stepUnlocked(selected1, -1));
            } else if (k == KeyEvent.VK_D) {
                selectP1(stepUnlocked(selected1, 1));
            } else if (k == KeyEvent.VK_LEFT) {
                selectP2(stepUnlocked(selected2, -1));
            } else if (k == KeyEvent.VK_RIGHT) {
                selectP2(stepUnlocked(selected2, 1));
            }
        }
        if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE) {
            frame.startGame(mode, difficulty, selected1, selected2, playerCount, chapter);
        } else if (k == KeyEvent.VK_ESCAPE) {
            goBack();
        } else if (k == KeyEvent.VK_M) {
            Sound.toggleMute();
        }
    }

    public void keyReleased(KeyEvent e) {
    }

    public void keyTyped(KeyEvent e) {
    }

    public void mousePressed(MouseEvent e) {
        for (int i = 0; i < 5; i++) {
            if (cards[i].contains(e.getPoint())) {
                if (playerCount == 2 && SwingUtilities.isRightMouseButton(e)) {
                    selectP2(i);
                } else {
                    selectP1(i);
                }
            }
        }
        requestFocusInWindow();
    }

    public void mouseMoved(MouseEvent e) {
        hover = -1;
        for (int i = 0; i < 5; i++) {
            if (cards[i].contains(e.getPoint())) {
                hover = i;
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
        hover = -1;
    }

    public void mouseDragged(MouseEvent e) {
    }

    Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }

    void center(Graphics2D g, String s, int cx, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(s, cx - fm.stringWidth(s) / 2, y);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        stars.draw(g2);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int bob = (int) (Math.sin(tick / 20.0) * 5);

        String title;
        if (mode == DuelPanel.DUEL_MODE) {
            title = Theme.pick("1v1 DUEL - PICK VESSELS", "1v1 SUB DUEL - PICK SUBS");
        } else if (playerCount == 2) {
            title = Theme.pick("CO-OP HANGAR (P1 & P2)", "CO-OP DOCKYARD (P1 & P2)");
        } else {
            title = Theme.pick("SELECT YOUR SHIP", "SELECT SUBMARINE");
        }
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 30));
        boolean ocean = Theme.isOcean();
        g2.setColor(ocean ? new Color(6, 35, 65) : new Color(20, 24, 75));
        center(g2, title, 323, 56);
        g2.setPaint(ocean
                ? new GradientPaint(0, 30, new Color(180, 255, 250), 0, 56, new Color(40, 185, 225))
                : new GradientPaint(0, 30, new Color(120, 240, 255), 0, 56, new Color(60, 130, 255)));
        center(g2, title, 320, 53);

        String diffName = difficulty == 0 ? "EASY" : (difficulty == 1 ? "NORMAL" : (difficulty == 2 ? "HARD" : "INSANE"));
        String modeName = mode == DuelPanel.DUEL_MODE ? Theme.pick("BEST OF 3 ROUNDS ARENA", "BEST OF 3 ROUNDS TRENCH")
                : (mode == GamePanel.CLASSIC
                ? (Theme.pick("CHAPTER ", "ZONE ") + (chapter + 1) + ": " + Chapter.ALL[chapter].getTitle() + "  -  " + diffName)
                : (Theme.pick("ENDLESS ASTEROIDS", "ENDLESS ABYSS") + "  -  " + diffName));
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
        g2.setColor(gray);
        center(g2, modeName, 320, 78);

        if (playerCount == 1) {
            drawSingleShowcase(g2, ShipType.ALL[selected1], bob);
        } else {
            drawCoopHalf(g2, ShipType.ALL[selected1], 25, 92, 288, 376, "PLAYER 1 [A / D]",
                    "MOVE:WASD  FIRE:SPACE/F  E & Q", cyan, bob);
            drawCoopHalf(g2, ShipType.ALL[selected2], 327, 92, 288, 376, "PLAYER 2 [LEFT / RIGHT]",
                    "MOVE:ARROWS FIRE:ENTER/J K & L", gold, -bob);
        }

        for (int i = 0; i < 5; i++) {
            Rectangle r = cards[i];
            ShipType s = ShipType.ALL[i];
            Color accent = ocean ? subColors[i] : s.color;
            boolean unlocked = Progress.isShipUnlocked(i);
            boolean isP1 = i == selected1;
            boolean isP2 = playerCount == 2 && i == selected2;
            Polygon p = PixelButton.chamfer(r.x, r.y, r.width, r.height, 10);

            if (isP1 || isP2) {
                g2.setColor(alpha(accent, 55));
            } else if (i == hover) {
                g2.setColor(ocean ? alpha(cyan, 35) : new Color(255, 255, 255, 25));
            } else {
                g2.setColor(ocean ? panelColor : new Color(10, 14, 36, 205));
            }
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.fillPolygon(p);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

            if (isP1 && isP2) {
                g2.setStroke(new BasicStroke(3));
                g2.setColor(Color.WHITE);
            } else if (isP1) {
                g2.setStroke(new BasicStroke(3));
                g2.setColor(playerCount == 2 ? cyan : accent);
            } else if (isP2) {
                g2.setStroke(new BasicStroke(3));
                g2.setColor(gold);
            } else {
                g2.setStroke(new BasicStroke(2));
                g2.setColor(i == hover ? accent.darker() : (ocean ? new Color(40, 105, 120) : new Color(55, 65, 105)));
            }
            g2.drawPolygon(p);

            int sy = r.y + 22 + ((isP1 || isP2) ? bob / 2 : 0);
            if (unlocked) {
                Player.drawShip(g2, s, s.getSprite(), r.x + (r.width - Player.WIDTH) / 2, sy, 1, tick / 3, 0);
            } else {
                Composite old = g2.getComposite();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.2f));
                g2.drawImage(s.getSprite(), r.x + (r.width - Player.WIDTH) / 2, sy, null);
                g2.setComposite(old);
                g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
                g2.setColor(gold);
                center(g2, "LOCKED", r.x + r.width / 2, sy + 22);
            }

            if (playerCount == 2) {
                g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
                if (isP1) {
                    g2.setColor(cyan);
                    g2.drawString("P1", r.x + 7, r.y + 15);
                }
                if (isP2) {
                    g2.setColor(gold);
                    g2.drawString("P2", r.x + r.width - 21, r.y + 15);
                }
            }

            g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
            g2.setColor(!unlocked ? (ocean ? gray : new Color(110, 115, 145)) : ((isP1 || isP2) ? accent : Color.WHITE));
            center(g2, s.getName(), r.x + r.width / 2, r.y + 92);

            g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 10));
            g2.setColor(gray);
            String sub = unlocked ? (s.maxHp + " HP") : "Beat Ch.4";
            center(g2, sub, r.x + r.width / 2, r.y + 110);
        }
        g2.setStroke(new BasicStroke(1));

        g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        g2.setColor(ocean ? gray : new Color(150, 165, 205));
        if (playerCount == 1) {
            center(g2, "A/D or LEFT/RIGHT: select   ENTER: launch   ESC: back", 320, 700);
        } else {
            center(g2, "P1: A/D (L-Click)   P2: ARROWS (R-Click)   ENTER: start   ESC: back", 320, 700);
        }

        KeyCombo.drawToast(g2);
        Toolkit.getDefaultToolkit().sync();
    }

    void drawSingleShowcase(Graphics2D g2, ShipType t, int bob) {
        Color accent = Theme.isOcean() ? subColors[t.id] : t.color;
        Polygon box = PixelButton.chamfer(25, 92, 590, 374, 16);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(panelColor);
        g2.fillPolygon(box);
        g2.setStroke(new BasicStroke(2));
        g2.setColor(alpha(accent, 175));
        g2.drawPolygon(box);

        int cx = 145;
        int baseY = 392;
        g2.setPaint(new GradientPaint(0, baseY, alpha(accent, 70), 0, baseY - 230, alpha(accent, 0)));
        g2.fillPolygon(new int[]{cx - 86, cx + 86, cx + 62, cx - 62}, new int[]{baseY, baseY, baseY - 230, baseY - 230}, 4);
        g2.setColor(alpha(accent, 40));
        g2.fillOval(cx - 86, baseY - 18, 172, 36);
        g2.setColor(alpha(accent, 150));
        g2.drawOval(cx - 86, baseY - 18, 172, 36);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        Player.drawShip(g2, t, t.getBig(), cx - 45, 206 + bob, 2, tick / 3, 0);

        int ix = 272;
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 28));
        g2.setColor(accent);
        g2.drawString(t.getName(), ix, 130);
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
        g2.setColor(gray);
        g2.drawString(t.getRole() + "  |  " + t.getWeaponName(), ix, 150);

        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        g2.setColor(Color.WHITE);
        g2.drawString("HULL HP", ix, 178);
        g2.setColor(Theme.isOcean() ? statBackground : new Color(30, 38, 70));
        g2.fillRect(ix + 95, 166, 140, 12);
        g2.setColor(green);
        g2.fillRect(ix + 95, 166, Math.min(140, t.maxHp * 140 / 140), 12);
        g2.setColor(Color.WHITE);
        g2.drawString(t.maxHp + " HP", ix + 244, 178);

        String[] labels = {"MOVE SPD", "DAMAGE", "PROJ SPD", "FIRE RATE"};
        int[] values = {t.statSpeed, t.statPower, t.statBulletSpd, t.statFire};
        for (int i = 0; i < 4; i++) {
            int y = 204 + i * 22;
            g2.setColor(Color.WHITE);
            g2.drawString(labels[i], ix, y);
            for (int s = 0; s < 5; s++) {
                g2.setColor(s < values[i] ? accent : statBackground);
                g2.fillRect(ix + 95 + s * 28, y - 10, 24, 10);
            }
        }

        String cdTxt = t.id == ShipType.SHIP_STEALTH ? "7.5s" : "15s";
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
        g2.setColor(Color.WHITE);
        g2.drawString("PASSIVE:", ix, 304);
        g2.setColor(green);
        g2.drawString(t.getPassiveInfo(), ix + 74, 304);

        g2.setColor(accent);
        g2.drawString("[E] " + t.getEName() + " (" + cdTxt + ")", ix, 336);
        g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        g2.setColor(gray);
        g2.drawString(t.getEDesc(), ix + 14, 354);

        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
        g2.setColor(cyan);
        g2.drawString("[Q] " + t.getQName() + " (" + cdTxt + ")", ix, 386);
        g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        g2.setColor(gray);
        g2.drawString(t.getQDesc(), ix + 14, 404);
    }

    void drawCoopHalf(Graphics2D g2, ShipType t, int x, int y, int w, int h, String header, String keyHint, Color badge, int bob) {
        Color accent = Theme.isOcean() ? subColors[t.id] : t.color;
        Polygon box = PixelButton.chamfer(x, y, w, h, 14);
        g2.setColor(panelColor);
        g2.fillPolygon(box);
        g2.setStroke(new BasicStroke(2));
        g2.setColor(badge);
        g2.drawPolygon(box);

        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        g2.setColor(badge);
        center(g2, header, x + w / 2, y + 20);

        Player.drawShip(g2, t, t.getBig(), x + w / 2 - 45, y + 32 + bob, 2, tick / 3, 0);

        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 20));
        g2.setColor(accent);
        center(g2, t.getName() + " (" + t.maxHp + " HP)", x + w / 2, y + 144);

        String cdTxt = t.id == ShipType.SHIP_STEALTH ? "7.5s" : "15s";
        int lx = x + 14;
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
        g2.setColor(green);
        g2.drawString("PAS: " + t.getPassiveInfo(), lx, y + 170);

        g2.setColor(accent);
        g2.drawString("[1] " + t.getEName() + " (" + cdTxt + ")", lx, y + 198);
        g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        g2.setColor(gray);
        g2.drawString(t.getEDesc(), lx + 8, y + 214);

        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
        g2.setColor(cyan);
        g2.drawString("[2] " + t.getQName() + " (" + cdTxt + ")", lx, y + 242);
        g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        g2.setColor(gray);
        g2.drawString(t.getQDesc(), lx + 8, y + 258);

        // Explicit Keybind Hint Box at bottom of each player's panel!
        g2.setColor(Theme.isOcean() ? new Color(9, 56, 76, 220) : new Color(20, 28, 65, 220));
        g2.fillRoundRect(x + 10, y + h - 54, w - 20, 42, 8, 8);
        g2.setColor(badge);
        g2.drawRoundRect(x + 10, y + h - 54, w - 20, 42, 8, 8);
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
        center(g2, "CONTROLS:", x + w / 2, y + h - 38);
        g2.setColor(Color.WHITE);
        center(g2, keyHint, x + w / 2, y + h - 20);
    }
}
