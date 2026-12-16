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
    Starfield stars = new Starfield();
    Timer timer = new Timer(16, this);
    int tick = 0;
    int difficulty = 1; // 0=EASY, 1=NORMAL, 2=HARD, 3=INSANE
    int playerCount = 1;
    int classicBest;
    int endlessBest;

    PixelButton classicButton;
    PixelButton endlessButton;
    PixelButton duelButton;
    PixelButton playersButton;
    PixelButton themeButton;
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

        playersButton = makeButton("1P SOLO", 13, cx - 190, 408, 120, 38, new Color(255, 200, 75));
        themeButton = makeButton("OCEAN", 13, cx - 62, 408, 124, 38, new Color(80, 235, 210));
        autoFireButton = makeButton("AUTOFIRE:OFF", 12, cx + 70, 408, 120, 38, new Color(165, 195, 255));

        easyButton = makeButton("EASY", 14, cx - 190, 478, 88, 38, new Color(120, 230, 120));
        normalButton = makeButton("NORMAL", 14, cx - 94, 478, 88, 38, new Color(255, 200, 60));
        hardButton = makeButton("HARD", 14, cx + 2, 478, 88, 38, new Color(255, 80, 90));
        insaneButton = makeButton("INSANE", 14, cx + 98, 478, 92, 38, new Color(210, 85, 255));

        exitButton = makeButton("EXIT", 17, cx - 75, 594, 150, 42, new Color(150, 160, 200));
        exitButton.setVisible(!GalaxyDefender.WEB);

        updateDifficultyButtons();
        updateToggleLabels();
        refresh();
    }

    PixelButton makeButton(String text, int size, int x, int y, int w, int h, Color c) {
        PixelButton b = new PixelButton(text, size, c);
        b.setBounds(x, y, w, h);
        b.addActionListener(this);
        add(b);
        return b;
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
        endlessButton.setText(Theme.pick("ENDLESS ASTEROIDS", "ENDLESS ABYSS"));
        themeButton.setText(Theme.isOcean() ? "THEME:OCEAN" : "THEME:SPACE");
        themeButton.setChosen(Theme.isOcean());
        playersButton.setText(playerCount == 2 ? "2P CO-OP" : "1P SOLO");
        playersButton.setChosen(playerCount == 2);
        autoFireButton.setText(GamePanel.autoFire ? "AUTOFIRE:ON" : "AUTOFIRE:OFF");
        autoFireButton.setChosen(GamePanel.autoFire);
        if (frame != null) {
            frame.refreshThemeTitle();
        }
        repaint();
    }

    void toggleTheme() {
        Theme.toggle();
        Sound.music("menu");
        Sound.play("move");
        updateToggleLabels();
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
            stars.update(1);
            repaint();
        } else if (e.getSource() == classicButton) {
            frame.openChapters(difficulty, playerCount);
        } else if (e.getSource() == endlessButton) {
            frame.openHangar(GamePanel.ENDLESS, difficulty, 0, playerCount);
        } else if (e.getSource() == duelButton) {
            frame.openHangar(DuelPanel.DUEL_MODE, difficulty, 0, 2);
        } else if (e.getSource() == playersButton) {
            togglePlayers();
        } else if (e.getSource() == themeButton) {
            toggleTheme();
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

    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_T) {
            toggleTheme();
        } else if (k == KeyEvent.VK_C) {
            togglePlayers();
        } else if (k == KeyEvent.VK_B) {
            toggleAutoFire();
        } else if (k == KeyEvent.VK_M) {
            Sound.toggleMute();
        }
    }

    public void keyReleased(KeyEvent e) {
    }

    public void keyTyped(KeyEvent e) {
    }

    void center(Graphics2D g, String s, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(s, (GalaxyDefender.W - fm.stringWidth(s)) / 2, y);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        stars.draw(g2);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        for (int i = 0; i < 5; i++) {
            int x = 140 + i * 76;
            int y = 42 + (int) (Math.sin((tick + i * 12) / 18.0) * 6);
            g2.drawImage(Sprites.getEnemy(i % 3, (tick / 15) % 2), x, y, null);
        }

        for (int i = 0; i < 4; i++) {
            ShipType s = ShipType.ALL[i];
            int x = (tick * 2 + i * 190) % 760 - 60;
            int y = 212 + (int) (Math.sin((tick + i * 30) / 15.0) * 3);
            g2.setColor(new Color(s.color.getRed(), s.color.getGreen(), s.color.getBlue(), 45));
            if (Theme.isOcean()) {
                g2.drawOval(x - 24, y + 14, 8, 8);
                g2.drawOval(x - 38, y + 16, 5, 5);
            } else {
                g2.fillRect(x - 52, y + 17, 44, 3);
            }
            AffineTransform old = g2.getTransform();
            g2.rotate(Math.PI / 2, x + Player.WIDTH / 2.0, y + Player.HEIGHT / 2.0);
            Player.drawShip(g2, s, s.getSprite(), x, y, 1, tick / 3, -2);
            g2.setTransform(old);
        }

        String topTitle = Theme.gameTitleTop();
        String botTitle = Theme.gameTitleBottom();
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 54));
        g2.setColor(Theme.isOcean() ? new Color(6, 35, 65) : new Color(30, 15, 90));
        center(g2, topTitle, 138);
        center(g2, botTitle, 194);
        if (Theme.isOcean()) {
            g2.setPaint(new GradientPaint(0, 100, new Color(180, 255, 250), 0, 140, new Color(40, 185, 225)));
            center(g2, topTitle, 133);
            g2.setPaint(new GradientPaint(0, 156, new Color(140, 245, 255), 0, 194, new Color(55, 130, 235)));
            center(g2, botTitle, 189);
        } else {
            g2.setPaint(new GradientPaint(0, 100, new Color(160, 250, 255), 0, 140, new Color(50, 140, 255)));
            center(g2, topTitle, 133);
            g2.setPaint(new GradientPaint(0, 156, new Color(255, 235, 120), 0, 194, new Color(255, 130, 40)));
            center(g2, botTitle, 189);
        }

        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        g2.setColor(cyan);
        String diffInfo = difficulty == 0 ? "DIFFICULTY: EASY (Low Dmg)"
                : (difficulty == 1 ? "DIFFICULTY: NORMAL (Balanced)"
                : (difficulty == 2 ? "DIFFICULTY: HARD (+HP & +Bullets)"
                : "DIFFICULTY: INSANE (+Speed, +HP & Bullet Hell!)"));
        center(g2, diffInfo, 468);

        g2.setColor(new Color(140, 255, 120));
        center(g2, String.format("BEST  CLASSIC %06d   ENDLESS %06d", classicBest, endlessBest), 554);

        g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        g2.setColor(new Color(175, 195, 235));
        center(g2, "P1: WASD + SPACE/F + E/Q   |   P2: ARROWS + ENTER/J + K/L", 674);
        g2.setColor(new Color(140, 160, 200));
        center(g2, "[T] Theme   [C] 1P/2P   [B] Auto-Fire (Fixes keyboard ghosting!)   [M] Mute", 694);

        KeyCombo.drawToast(g2, 12);
        Toolkit.getDefaultToolkit().sync();
    }
}
