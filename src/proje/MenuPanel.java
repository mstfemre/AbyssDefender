package proje;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.geom.AffineTransform;
import javax.swing.JPanel;
import javax.swing.Timer;

public class MenuPanel extends JPanel implements ActionListener, KeyListener {

    GalaxyDefender frame;
    Ocean ocean = new Ocean();
    Timer timer = new Timer(GalaxyDefender.webMode ? 33 : 16, this);
    int tick = 0;
    int difficulty = 1; // 0=EASY, 1=NORMAL, 2=HARD, 3=INSANE
    int playerCount = 1;
    int classicBest;
    int endlessBest;

    PixelButton classicButton;
    PixelButton endlessButton;
    PixelButton duelButton;
    PixelButton playersButton;
    PixelButton autoFireButton;
    PixelButton easyButton;
    PixelButton normalButton;
    PixelButton hardButton;
    PixelButton insaneButton;
    PixelButton exitButton;

    Color cyan = new Color(90, 230, 255);

    public MenuPanel(GalaxyDefender frame) {
        this.frame = frame;
        setPreferredSize(new Dimension(GalaxyDefender.W, GalaxyDefender.H));
        setBackground(Color.BLACK);
        setLayout(null);
        setFocusable(true);
        addKeyListener(this);

        int cx = GalaxyDefender.W / 2;

        classicButton = makeButton("CLASSIC CAMPAIGN", 18, cx - 160, 252, 320, 44, cyan);
        endlessButton = makeButton("ENDLESS ABYSS", 18, cx - 160, 304, 320, 44, cyan);
        duelButton = makeButton("1v1 DUEL (PROTOTYPE)", 16, cx - 160, 356, 320, 42, new Color(255, 130, 200));

        playersButton = makeButton("1P SOLO", 14, cx - 160, 408, 155, 38, new Color(255, 200, 75));
        autoFireButton = makeButton("AUTOFIRE:OFF", 13, cx + 5, 408, 155, 38, new Color(165, 195, 255));

        easyButton = makeButton("EASY", 14, cx - 190, 478, 88, 38, new Color(120, 230, 120));
        normalButton = makeButton("NORMAL", 14, cx - 94, 478, 88, 38, new Color(255, 200, 60));
        hardButton = makeButton("HARD", 14, cx + 2, 478, 88, 38, new Color(255, 80, 90));
        insaneButton = makeButton("INSANE", 14, cx + 98, 478, 92, 38, new Color(210, 85, 255));

        exitButton = makeButton("EXIT", 17, cx - 75, 594, 150, 42, new Color(150, 160, 200));

        updateDifficultyButtons();
        updateToggleLabels();
        refresh();
    }

    PixelButton makeButton(String text, int fontSize, int x, int y, int width, int height, Color accentColor) {
        PixelButton button = new PixelButton(text, fontSize, accentColor);
        button.setBounds(x, y, width, height);
        button.addActionListener(this);
        add(button);
        return button;
    }

    public void refresh() {
        classicBest = HighScore.get(GamePanel.CLASSIC);
        endlessBest = HighScore.get(GamePanel.ENDLESS);
        updateToggleLabels();
    }

    void updateDifficultyButtons() {
        easyButton.setChosen(difficulty == 0);
        normalButton.setChosen(difficulty == 1);
        hardButton.setChosen(difficulty == 2);
        insaneButton.setChosen(difficulty == 3);
    }

    void updateToggleLabels() {
        playersButton.setText(playerCount == 2 ? "2P CO-OP" : "1P SOLO");
        playersButton.setChosen(playerCount == 2);
        autoFireButton.setText(GamePanel.autoFire ? "AUTOFIRE:ON" : "AUTOFIRE:OFF");
        autoFireButton.setChosen(GamePanel.autoFire);
        repaint();
    }

    void togglePlayers() {
        playerCount = playerCount == 1 ? 2 : 1;
        Sound.play("move");
        updateToggleLabels();
    }

    void toggleAutoFire() {
        GamePanel.autoFire = !GamePanel.autoFire;
        Sound.play("move");
        updateToggleLabels();
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == timer) {
            tick++;
            ocean.update(1);
            repaint();
        } else if (e.getSource() == classicButton) {
            frame.openChapters(difficulty, playerCount);
        } else if (e.getSource() == endlessButton) {
            frame.openHangar(GamePanel.ENDLESS, difficulty, 0, playerCount);
        } else if (e.getSource() == duelButton) {
            frame.openHangar(DuelPanel.DUEL_MODE, difficulty, 0, 2);
        } else if (e.getSource() == playersButton) {
            togglePlayers();
        } else if (e.getSource() == autoFireButton) {
            toggleAutoFire();
        } else if (e.getSource() == easyButton) {
            difficulty = 0;
            updateDifficultyButtons();
        } else if (e.getSource() == normalButton) {
            difficulty = 1;
            updateDifficultyButtons();
        } else if (e.getSource() == hardButton) {
            difficulty = 2;
            updateDifficultyButtons();
        } else if (e.getSource() == insaneButton) {
            difficulty = 3;
            updateDifficultyButtons();
        } else if (e.getSource() == exitButton) {
            System.exit(0);
        }
        requestFocusInWindow();
    }

    public void keyPressed(KeyEvent event) {
        int keyCode = event.getKeyCode();
        if (keyCode == KeyEvent.VK_C) {
            togglePlayers();
        } else if (keyCode == KeyEvent.VK_B) {
            toggleAutoFire();
        } else if (keyCode == KeyEvent.VK_M) {
            Sound.toggleMute();
        }
    }

    public void keyReleased(KeyEvent event) {
    }

    public void keyTyped(KeyEvent event) {
    }

    void center(Graphics2D graphics, String text, int y) {
        FontMetrics metrics = graphics.getFontMetrics();
        graphics.drawString(text, (GalaxyDefender.W - metrics.stringWidth(text)) / 2, y);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D graphics = (Graphics2D) g;
        ocean.draw(graphics);
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        for (int i = 0; i < 5; i++) {
            int enemyX = 140 + i * 76;
            int enemyY = 42 + (int) (Math.sin((tick + i * 12) / 18.0) * 6);
            graphics.drawImage(Sprites.getEnemy(i % 3, (tick / 15) % 2), enemyX, enemyY, null);
        }

        for (int i = 0; i < 4; i++) {
            ShipType shipType = ShipType.ALL[i];
            int shipX = (tick * 2 + i * 190) % 760 - 60;
            int shipY = 212 + (int) (Math.sin((tick + i * 30) / 15.0) * 3);
            graphics.setColor(new Color(shipType.color.getRed(), shipType.color.getGreen(), shipType.color.getBlue(), 45));
            graphics.drawOval(shipX - 24, shipY + 14, 8, 8);
            graphics.drawOval(shipX - 38, shipY + 16, 5, 5);
            AffineTransform oldTransform = graphics.getTransform();
            graphics.rotate(Math.PI / 2, shipX + Player.WIDTH / 2.0, shipY + Player.HEIGHT / 2.0);
            Player.drawShip(graphics, shipType, shipType.getSprite(), shipX, shipY, 1, tick / 3, -2);
            graphics.setTransform(oldTransform);
        }

        graphics.setFont(new Font(Font.MONOSPACED, Font.BOLD, 54));
        graphics.setColor(new Color(6, 35, 65));
        center(graphics, "ABYSS", 138);
        center(graphics, "DEFENDER", 194);
        graphics.setPaint(new GradientPaint(0, 100, new Color(180, 255, 250), 0, 140, new Color(40, 185, 225)));
        center(graphics, "ABYSS", 133);
        graphics.setPaint(new GradientPaint(0, 156, new Color(140, 245, 255), 0, 194, new Color(55, 130, 235)));
        center(graphics, "DEFENDER", 189);

        graphics.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        graphics.setColor(cyan);
        String diffInfo = difficulty == 0 ? "DIFFICULTY: EASY (Low Dmg)"
                : (difficulty == 1 ? "DIFFICULTY: NORMAL (Balanced)"
                : (difficulty == 2 ? "DIFFICULTY: HARD (+HP & +Bullets)"
                : "DIFFICULTY: INSANE (+Speed, +HP & Bullet Hell!)"));
        center(graphics, diffInfo, 468);

        graphics.setColor(new Color(140, 255, 120));
        center(graphics, String.format("BEST  CLASSIC %06d   ENDLESS %06d", classicBest, endlessBest), 554);

        graphics.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        graphics.setColor(new Color(175, 195, 235));
        center(graphics, "P1: WASD + SPACE/F + E/Q   |   P2: ARROWS + ENTER/J + K/L", 674);
        graphics.setColor(new Color(140, 160, 200));
        center(graphics, "[C] 1P/2P   [B] Auto-Fire (Fixes keyboard ghosting!)   [M] Mute", 694);

        KeyCombo.drawToast(graphics, 12);
        if (!GalaxyDefender.webMode) {
            Toolkit.getDefaultToolkit().sync();
        }
    }
}
