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

/** Dalistan once denizalti secme ekrani. */
public class HangarPanel extends JPanel implements ActionListener, KeyListener, MouseListener, MouseMotionListener {

    AbyssDefender frame;
    Ocean stars = new Ocean();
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

    public HangarPanel(AbyssDefender frame) {
        this.frame = frame;
        setPreferredSize(new Dimension(AbyssDefender.SCREEN_WIDTH, AbyssDefender.SCREEN_HEIGHT));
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
        gray = new Color(160, 211, 220);
        cyan = new Color(80, 235, 210);
        gold = new Color(255, 150, 145);
        green = new Color(135, 245, 195);
        panelColor = new Color(4, 31, 50, 210);
        statBackground = new Color(22, 67, 82);
        backButton.accent = gray;
        launchButton.accent = cyan;
    }

    public void open(int gameMode, int difficultyLevel, int shipOne, int shipTwo, int players, int chapterNumber) {
        applyColors();
        mode = gameMode;
        difficulty = difficultyLevel;
        chapter = chapterNumber;
        playerCount = gameMode == DuelPanel.DUEL_MODE ? 2 : players;
        selected1 = Progress.isShipUnlocked(shipOne) ? shipOne : 0;
        selected2 = Progress.isShipUnlocked(shipTwo) ? shipTwo : 1;
        launchButton.setText(gameMode == DuelPanel.DUEL_MODE ? "FIGHT >" : "DIVE >");
        tick = 0;
        timer.start();
    }

    int stepUnlocked(int current, int direction) {
        int next = ShipType.ALL.length;
        for (int step = 1; step <= next; step++) {
            int cand = (current + direction * step + next * 4) % next;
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

    // Zamanlayici ve dugme olaylarini karsilar.
    public void actionPerformed(ActionEvent event) {
        if (event.getSource() == timer) {
            tick++;
            stars.update(1);
            repaint();
        } else if (event.getSource() == backButton) {
            goBack();
        } else if (event.getSource() == launchButton) {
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

    // Bir tusa basildiginda calisir.
    public void keyPressed(KeyEvent event) {
        int keyCode = event.getKeyCode();
        if (playerCount == 1) {
            if (keyCode == KeyEvent.VK_LEFT || keyCode == KeyEvent.VK_A) {
                selectP1(stepUnlocked(selected1, -1));
            } else if (keyCode == KeyEvent.VK_RIGHT || keyCode == KeyEvent.VK_D) {
                selectP1(stepUnlocked(selected1, 1));
            }
        } else {
            if (keyCode == KeyEvent.VK_A) {
                selectP1(stepUnlocked(selected1, -1));
            } else if (keyCode == KeyEvent.VK_D) {
                selectP1(stepUnlocked(selected1, 1));
            } else if (keyCode == KeyEvent.VK_LEFT) {
                selectP2(stepUnlocked(selected2, -1));
            } else if (keyCode == KeyEvent.VK_RIGHT) {
                selectP2(stepUnlocked(selected2, 1));
            }
        }
        if (keyCode == KeyEvent.VK_ENTER || keyCode == KeyEvent.VK_SPACE) {
            frame.startGame(mode, difficulty, selected1, selected2, playerCount, chapter);
        } else if (keyCode == KeyEvent.VK_ESCAPE) {
            goBack();
        } else if (keyCode == KeyEvent.VK_M) {
            Sound.toggleMute();
        }
    }

    // Tus birakildiginda calisir.
    public void keyReleased(KeyEvent event) {
    }

    public void keyTyped(KeyEvent event) {
    }

    public void mousePressed(MouseEvent event) {
        for (int i = 0; i < 5; i++) {
            if (cards[i].contains(event.getPoint())) {
                if (playerCount == 2 && SwingUtilities.isRightMouseButton(event)) {
                    selectP2(i);
                } else {
                    selectP1(i);
                }
            }
        }
        requestFocusInWindow();
    }

    public void mouseMoved(MouseEvent event) {
        hover = -1;
        for (int i = 0; i < 5; i++) {
            if (cards[i].contains(event.getPoint())) {
                hover = i;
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
        hover = -1;
    }

    public void mouseDragged(MouseEvent event) {
    }

    Color alpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    void center(Graphics2D graphics, String message, int centerX, int drawY) {
        FontMetrics fontMetrics = graphics.getFontMetrics();
        graphics.drawString(message, centerX - fontMetrics.stringWidth(message) / 2, drawY);
    }

    // Swing tarafindan cagrilir: ekranin tamamini cizer.
    protected void paintComponent(Graphics baseGraphics) {
        super.paintComponent(baseGraphics);
        Graphics2D graphics2D = (Graphics2D) baseGraphics;
        stars.draw(graphics2D);
        graphics2D.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int bobOffset = (int) (Math.sin(tick / 20.0) * 5);

        String title;
        if (mode == DuelPanel.DUEL_MODE) {
            title = "1v1 SUB DUEL - PICK SUBS";
        } else if (playerCount == 2) {
            title = "CO-OP DOCKYARD (P1 & P2)";
        } else {
            title = "SELECT SUBMARINE";
        }
        graphics2D.setFont(new Font(Font.MONOSPACED, Font.BOLD, 30));
        graphics2D.setColor(new Color(6, 35, 65));
        center(graphics2D, title, 323, 56);
        graphics2D.setPaint(new GradientPaint(0, 30, new Color(180, 255, 250), 0, 56, new Color(40, 185, 225)));
        center(graphics2D, title, 320, 53);

        String diffName = difficulty == 0 ? "EASY" : (difficulty == 1 ? "NORMAL" : (difficulty == 2 ? "HARD" : "INSANE"));
        String modeName = mode == DuelPanel.DUEL_MODE ? "BEST OF 3 ROUNDS TRENCH"
                : (mode == GamePanel.CLASSIC
                ? ("ZONE " + (chapter + 1) + ": " + Chapter.ALL[chapter].getTitle() + "  -  " + diffName)
                : ("ENDLESS ABYSS" + "  -  " + diffName));
        graphics2D.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
        graphics2D.setColor(gray);
        center(graphics2D, modeName, 320, 78);

        if (playerCount == 1) {
            drawSingleShowcase(graphics2D, ShipType.ALL[selected1], bobOffset);
        } else {
            drawCoopHalf(graphics2D, ShipType.ALL[selected1], 25, 92, 288, 376, "PLAYER 1 [A / D]",
                    "MOVE:WASD  FIRE:SPACE/F  E & Q", cyan, bobOffset);
            drawCoopHalf(graphics2D, ShipType.ALL[selected2], 327, 92, 288, 376, "PLAYER 2 [LEFT / RIGHT]",
                    "MOVE:ARROWS FIRE:ENTER/J K & L", gold, -bobOffset);
        }

        for (int i = 0; i < 5; i++) {
            Rectangle bounds = cards[i];
            ShipType ship = ShipType.ALL[i];
            Color accent = subColors[i];
            boolean unlocked = Progress.isShipUnlocked(i);
            boolean isP1 = i == selected1;
            boolean isP2 = playerCount == 2 && i == selected2;
            Polygon outline = PixelButton.chamfer(bounds.x, bounds.y, bounds.width, bounds.height, 10);

            if (isP1 || isP2) {
                graphics2D.setColor(alpha(accent, 55));
            } else if (i == hover) {
                graphics2D.setColor(alpha(cyan, 35));
            } else {
                graphics2D.setColor(panelColor);
            }
            graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics2D.fillPolygon(outline);
            graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

            if (isP1 && isP2) {
                graphics2D.setStroke(new BasicStroke(3));
                graphics2D.setColor(Color.WHITE);
            } else if (isP1) {
                graphics2D.setStroke(new BasicStroke(3));
                graphics2D.setColor(playerCount == 2 ? cyan : accent);
            } else if (isP2) {
                graphics2D.setStroke(new BasicStroke(3));
                graphics2D.setColor(gold);
            } else {
                graphics2D.setStroke(new BasicStroke(2));
                graphics2D.setColor(i == hover ? accent.darker() : (new Color(40, 105, 120)));
            }
            graphics2D.drawPolygon(outline);

            int statY = bounds.y + 22 + ((isP1 || isP2) ? bobOffset / 2 : 0);
            if (unlocked) {
                Player.drawShip(graphics2D, ship, ship.getSprite(), bounds.x + (bounds.width - Player.WIDTH) / 2, statY, 1, tick / 3, 0);
            } else {
                Composite previousComposite = graphics2D.getComposite();
                graphics2D.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.2f));
                graphics2D.drawImage(ship.getSprite(), bounds.x + (bounds.width - Player.WIDTH) / 2, statY, null);
                graphics2D.setComposite(previousComposite);
                graphics2D.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
                graphics2D.setColor(gold);
                center(graphics2D, "LOCKED", bounds.x + bounds.width / 2, statY + 22);
            }

            if (playerCount == 2) {
                graphics2D.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
                if (isP1) {
                    graphics2D.setColor(cyan);
                    graphics2D.drawString("P1", bounds.x + 7, bounds.y + 15);
                }
                if (isP2) {
                    graphics2D.setColor(gold);
                    graphics2D.drawString("P2", bounds.x + bounds.width - 21, bounds.y + 15);
                }
            }

            graphics2D.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
            graphics2D.setColor(!unlocked ? (gray) : ((isP1 || isP2) ? accent : Color.WHITE));
            center(graphics2D, ship.getName(), bounds.x + bounds.width / 2, bounds.y + 92);

            graphics2D.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 10));
            graphics2D.setColor(gray);
            String subtitle = unlocked ? (ship.maxHp + " HP") : "Beat Ch.4";
            center(graphics2D, subtitle, bounds.x + bounds.width / 2, bounds.y + 110);
        }
        graphics2D.setStroke(new BasicStroke(1));

        graphics2D.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        graphics2D.setColor(gray);
        if (playerCount == 1) {
            center(graphics2D, "A/D or LEFT/RIGHT: select   ENTER: launch   ESC: back", 320, 700);
        } else {
            center(graphics2D, "P1: A/D (L-Click)   P2: ARROWS (R-Click)   ENTER: start   ESC: back", 320, 700);
        }

        KeyCombo.drawToast(graphics2D);
        Toolkit.getDefaultToolkit().sync();
    }

    void drawSingleShowcase(Graphics2D graphics2D, ShipType ship, int bobOffset) {
        Color accent = subColors[ship.shipId];
        Polygon frameShape = PixelButton.chamfer(25, 92, 590, 374, 16);
        graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics2D.setColor(panelColor);
        graphics2D.fillPolygon(frameShape);
        graphics2D.setStroke(new BasicStroke(2));
        graphics2D.setColor(alpha(accent, 175));
        graphics2D.drawPolygon(frameShape);

        int centerX = 145;
        int baseY = 392;
        graphics2D.setPaint(new GradientPaint(0, baseY, alpha(accent, 70), 0, baseY - 230, alpha(accent, 0)));
        graphics2D.fillPolygon(new int[]{centerX - 86, centerX + 86, centerX + 62, centerX - 62}, new int[]{baseY, baseY, baseY - 230, baseY - 230}, 4);
        graphics2D.setColor(alpha(accent, 40));
        graphics2D.fillOval(centerX - 86, baseY - 18, 172, 36);
        graphics2D.setColor(alpha(accent, 150));
        graphics2D.drawOval(centerX - 86, baseY - 18, 172, 36);
        graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        Player.drawShip(graphics2D, ship, ship.getBig(), centerX - 45, 206 + bobOffset, 2, tick / 3, 0);

        int infoX = 272;
        graphics2D.setFont(new Font(Font.MONOSPACED, Font.BOLD, 28));
        graphics2D.setColor(accent);
        graphics2D.drawString(ship.getName(), infoX, 130);
        graphics2D.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
        graphics2D.setColor(gray);
        graphics2D.drawString(ship.getRole() + "  |  " + ship.getWeaponName(), infoX, 150);

        graphics2D.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        graphics2D.setColor(Color.WHITE);
        graphics2D.drawString("HULL HP", infoX, 178);
        graphics2D.setColor(statBackground);
        graphics2D.fillRect(infoX + 95, 166, 140, 12);
        graphics2D.setColor(green);
        graphics2D.fillRect(infoX + 95, 166, Math.min(140, ship.maxHp * 140 / 140), 12);
        graphics2D.setColor(Color.WHITE);
        graphics2D.drawString(ship.maxHp + " HP", infoX + 244, 178);

        String[] labels = {"MOVE SPD", "DAMAGE", "PROJ SPD", "FIRE RATE"};
        int[] values = {ship.statSpeed, ship.statPower, ship.statBulletSpd, ship.statFire};
        for (int i = 0; i < 4; i++) {
            int drawY = 204 + i * 22;
            graphics2D.setColor(Color.WHITE);
            graphics2D.drawString(labels[i], infoX, drawY);
            for (int statIndex = 0; statIndex < 5; statIndex++) {
                graphics2D.setColor(statIndex < values[i] ? accent : statBackground);
                graphics2D.fillRect(infoX + 95 + statIndex * 28, drawY - 10, 24, 10);
            }
        }

        String cdTxt = ship.shipId == ShipType.SHIP_STEALTH ? "7.5s" : "15s";
        graphics2D.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
        graphics2D.setColor(Color.WHITE);
        graphics2D.drawString("PASSIVE:", infoX, 304);
        graphics2D.setColor(green);
        graphics2D.drawString(ship.getPassiveInfo(), infoX + 74, 304);

        graphics2D.setColor(accent);
        graphics2D.drawString("[E] " + ship.getEName() + " (" + cdTxt + ")", infoX, 336);
        graphics2D.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        graphics2D.setColor(gray);
        graphics2D.drawString(ship.getEDesc(), infoX + 14, 354);

        graphics2D.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
        graphics2D.setColor(cyan);
        graphics2D.drawString("[Q] " + ship.getQName() + " (" + cdTxt + ")", infoX, 386);
        graphics2D.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        graphics2D.setColor(gray);
        graphics2D.drawString(ship.getQDesc(), infoX + 14, 404);
    }

    void drawCoopHalf(Graphics2D graphics2D, ShipType ship, int drawX, int drawY, int halfWidth, int halfHeight, String header, String keyHint, Color badge, int bobOffset) {
        Color accent = subColors[ship.shipId];
        Polygon frameShape = PixelButton.chamfer(drawX, drawY, halfWidth, halfHeight, 14);
        graphics2D.setColor(panelColor);
        graphics2D.fillPolygon(frameShape);
        graphics2D.setStroke(new BasicStroke(2));
        graphics2D.setColor(badge);
        graphics2D.drawPolygon(frameShape);

        graphics2D.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        graphics2D.setColor(badge);
        center(graphics2D, header, drawX + halfWidth / 2, drawY + 20);

        Player.drawShip(graphics2D, ship, ship.getBig(), drawX + halfWidth / 2 - 45, drawY + 32 + bobOffset, 2, tick / 3, 0);

        graphics2D.setFont(new Font(Font.MONOSPACED, Font.BOLD, 20));
        graphics2D.setColor(accent);
        center(graphics2D, ship.getName() + " (" + ship.maxHp + " HP)", drawX + halfWidth / 2, drawY + 144);

        String cdTxt = ship.shipId == ShipType.SHIP_STEALTH ? "7.5s" : "15s";
        int labelX = drawX + 14;
        graphics2D.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
        graphics2D.setColor(green);
        graphics2D.drawString("PAS: " + ship.getPassiveInfo(), labelX, drawY + 170);

        graphics2D.setColor(accent);
        graphics2D.drawString("[1] " + ship.getEName() + " (" + cdTxt + ")", labelX, drawY + 198);
        graphics2D.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        graphics2D.setColor(gray);
        graphics2D.drawString(ship.getEDesc(), labelX + 8, drawY + 214);

        graphics2D.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
        graphics2D.setColor(cyan);
        graphics2D.drawString("[2] " + ship.getQName() + " (" + cdTxt + ")", labelX, drawY + 242);
        graphics2D.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        graphics2D.setColor(gray);
        graphics2D.drawString(ship.getQDesc(), labelX + 8, drawY + 258);

        // Explicit Keybind Hint Box at bottom of each player's panel!
        graphics2D.setColor(new Color(9, 56, 76, 220));
        graphics2D.fillRoundRect(drawX + 10, drawY + halfHeight - 54, halfWidth - 20, 42, 8, 8);
        graphics2D.setColor(badge);
        graphics2D.drawRoundRect(drawX + 10, drawY + halfHeight - 54, halfWidth - 20, 42, 8, 8);
        graphics2D.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
        center(graphics2D, "CONTROLS:", drawX + halfWidth / 2, drawY + halfHeight - 38);
        graphics2D.setColor(Color.WHITE);
        center(graphics2D, keyHint, drawX + halfWidth / 2, drawY + halfHeight - 20);
    }
}
