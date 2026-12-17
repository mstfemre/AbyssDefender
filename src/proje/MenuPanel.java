package proje;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.image.BufferedImage;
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
    static boolean readySent = false;
    static int readyPaints = 0;

    final Color cyan = new Color(90, 230, 255);
    final Color trail = new Color(125, 230, 255, 115);
    final Font hintFont = new Font(Font.MONOSPACED, Font.BOLD, 13);
    BufferedImage logo;
    BufferedImage settings;
    BufferedImage hints;
    int menuTheme = -1;
    int shownDifficulty = -1;
    int shownClassic;
    int shownEndless;

    public MenuPanel(GalaxyDefender frame) {
        this.frame = frame;
        setPreferredSize(new Dimension(GalaxyDefender.W, GalaxyDefender.H));
        setBackground(Color.BLACK);
        setLayout(null);
        setFocusable(true);
        addKeyListener(this);

        int cx = GalaxyDefender.W / 2;

        classicButton = makeButton("CLASSIC CAMPAIGN", 21, cx - 178, 224, 356, 52, cyan);
        endlessButton = makeButton("ENDLESS ABYSS", 21, cx - 178, 280, 356, 52, cyan);
        duelButton = makeButton("1v1 DUEL (PROTOTYPE)", 16, cx - 178, 336, 356, 46, new Color(255, 148, 200));
        classicButton.primary = true;
        endlessButton.primary = true;

        playersButton = makeButton("1P SOLO", 14, cx - 202, 406, 128, 38, new Color(255, 200, 75));
        themeButton = makeButton("OCEAN", 14, cx - 66, 406, 132, 38, cyan);
        autoFireButton = makeButton("AUTOFIRE:OFF", 13, cx + 74, 406, 128, 38, new Color(165, 195, 255));

        easyButton = makeButton("EASY", 14, cx - 202, 478, 95, 38, new Color(120, 230, 145));
        normalButton = makeButton("NORMAL", 14, cx - 99, 478, 95, 38, new Color(255, 209, 96));
        hardButton = makeButton("HARD", 14, cx + 4, 478, 95, 38, new Color(255, 112, 115));
        insaneButton = makeButton("INSANE", 14, cx + 107, 478, 95, 38, new Color(218, 135, 255));

        exitButton = makeButton("EXIT", 15, cx - 66, 586, 132, 38, new Color(150, 170, 200));
        exitButton.setVisible(!GalaxyDefender.WEB);

        updateDifficultyButtons();
        updateToggleLabels();
        refresh();
    }

    PixelButton makeButton(String text, int size, int x, int y, int w, int h, Color c) {
        PixelButton b = new PixelButton(text, size, c);
        b.setFocusable(true);
        b.addKeyListener(this);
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

    static final String LETTERS = "ABYSG LXDEFNR";
    static final int[][] PIXELS = {
        {14,17,17,31,17,17,17}, {30,17,17,30,17,17,30},
        {17,17,17,10,4,4,4}, {15,16,16,14,1,1,30},
        {14,17,16,23,17,17,14}, {0,0,0,0,0,0,0},
        {16,16,16,16,16,16,31}, {17,17,10,4,10,17,17},
        {30,17,17,17,17,17,30}, {31,16,16,30,16,16,31},
        {31,16,16,30,16,16,16}, {17,25,25,21,19,19,17},
        {30,17,17,30,20,18,17}
    };

    void drawWord(Graphics2D g, String word, int y, int size, Color light, Color dark) {
        int x = (logo.getWidth() - (word.length() * 6 - 1) * size) / 2;
        for (int pass = 0; pass < 3; pass++) {
            for (int i = 0; i < word.length(); i++) {
                int[] glyph = PIXELS[LETTERS.indexOf(word.charAt(i))];
                for (int row = 0; row < 7; row++) {
                    for (int col = 0; col < 5; col++) {
                        if ((glyph[row] & (16 >> col)) == 0) {
                            continue;
                        }
                        int px = x + (i * 6 + col) * size;
                        int py = y + row * size;
                        if (pass == 0) {
                            g.setColor(PixelButton.INK);
                            g.fillRect(px - 3, py - 3, size + 6, size + 12);
                        } else if (pass == 1) {
                            g.setColor(dark.darker().darker());
                            g.fillRect(px, py + 5, size, size);
                        } else {
                            g.setColor(row < 3 ? light : dark);
                            g.fillRect(px, py, size, size);
                            if (row == 0 || (glyph[row - 1] & (16 >> col)) == 0) {
                                g.setColor(Color.WHITE);
                                g.fillRect(px, py, size, 2);
                            }
                        }
                    }
                }
            }
        }
    }

    void buildLogo() {
        logo = PixelButton.layer(480, 176);
        Graphics2D g = PixelButton.painter(logo);
        boolean ocean = Theme.isOcean();
        g.setColor(ocean ? new Color(43, 177, 184, 105) : new Color(143, 136, 255, 130));
        for (int r = 40; r <= 80; r += 20) {
            g.drawOval(240 - r, 88 - r, r * 2, r * 2);
        }
        g.drawLine(240, 2, 240, 174);
        g.drawLine(240, 88, 294, 34);
        for (int side = 0; side < 2; side++) {
            int x = side == 0 ? 30 : 390;
            for (int i = 0; i < 60; i += 3) {
                int wave = ocean ? (int) (5 * Math.sin(i * Math.PI / 15)) : 0;
                g.fillRect(x + i, 60 + wave, 3, 2);
                g.fillRect(x + i, 67 + wave, 3, 2);
            }
            if (ocean) {
                g.drawOval(x + 24, 32, 11, 11);
                g.drawOval(x + 36, 23, 6, 6);
            } else {
                g.fillRect(x + 30, 28, 3, 15);
                g.fillRect(x + 24, 34, 15, 3);
            }
        }
        drawWord(g, Theme.gameTitleTop(), 24, 8, PixelButton.LIGHT, PixelButton.highlight());
        drawWord(g, Theme.gameTitleBottom(), 96, 8, ocean ? cyan : new Color(255, 229, 129),
                ocean ? new Color(50, 153, 235) : new Color(255, 153, 56));
        g.dispose();
    }

    void buildSettings() {
        int width = 432;
        int mid = width / 2;
        settings = PixelButton.layer(width, GalaxyDefender.WEB ? 228 : 184);
        Graphics2D g = PixelButton.painter(settings);
        Color edge = PixelButton.highlight();
        PixelButton.panel(g, 0, 0, width, 138, edge, 0);
        g.setFont(hintFont);
        String info = difficulty == 0 ? "EASY  /  Low damage"
                : difficulty == 1 ? "NORMAL  /  Balanced"
                : difficulty == 2 ? "HARD  /  More HP and bullets"
                : "INSANE  /  More speed, HP and bullets";
        PixelButton.label(g, "DIFFICULTY   " + info, mid, 74, PixelButton.LIGHT);
        int height = settings.getHeight() - 148;
        PixelButton.panel(g, 0, 148, width, height, edge, 0);
        g.setFont(GalaxyDefender.WEB ? PixelButton.BODY : hintFont);
        int y = GalaxyDefender.WEB ? 178 : 171;
        PixelButton.label(g, GalaxyDefender.WEB ? "CLASSIC BEST" : "CLASSIC", GalaxyDefender.WEB ? 108 : 80, y, edge);
        PixelButton.label(g, GalaxyDefender.WEB ? "ENDLESS BEST" : "ENDLESS", GalaxyDefender.WEB ? 324 : 286, y, edge);
        g.setColor(PixelButton.band());
        g.fillRect(mid, 156, 2, height - 16);
        if (GalaxyDefender.WEB) {
            g.setFont(classicButton.getFont());
            PixelButton.label(g, String.format("%06d", classicBest), 108, 207, Color.WHITE);
            PixelButton.label(g, String.format("%06d", endlessBest), 324, 207, Color.WHITE);
        } else {
            PixelButton.label(g, String.format("%06d", classicBest), 154, y, Color.WHITE);
            PixelButton.label(g, String.format("%06d", endlessBest), 360, y, Color.WHITE);
        }
        g.dispose();
        shownDifficulty = difficulty;
        shownClassic = classicBest;
        shownEndless = endlessBest;
    }

    void buildHints() {
        int width = GalaxyDefender.W - 36;
        hints = PixelButton.layer(width, 68);
        Graphics2D g = PixelButton.painter(hints);
        PixelButton.panel(g, 0, 0, width, 68, PixelButton.highlight(), 29);
        g.setFont(hintFont);
        PixelButton.label(g, "P1   WASD   SPACE/F   E/Q", width / 4, 22, Color.WHITE);
        PixelButton.label(g, "P2   ARROWS   ENTER/J   K/L", width * 3 / 4, 22, Color.WHITE);
        PixelButton.label(g, "[T] Theme     [C] Players     [B] Auto-fire     [M] Mute", width / 2, 54, PixelButton.highlight());
        g.dispose();
    }

    protected void paintComponent(Graphics g) {
        if (GalaxyDefender.WEB && !readySent && ++readyPaints >= 10) {
            readySent = true;
            System.out.println("ABYSS_READY");
        }
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        stars.draw(g2);
        if (menuTheme != Theme.current) {
            menuTheme = Theme.current;
            buildLogo();
            buildHints();
            buildSettings();
        } else if (shownDifficulty != difficulty || shownClassic != classicBest || shownEndless != endlessBest) {
            buildSettings();
        }
        int cx = GalaxyDefender.W / 2;
        g2.drawImage(logo, cx - 240, 6 + (int) (Math.sin(tick / 28.0) * 2.5), null);
        g2.drawImage(settings, cx - 216, 392, null);
        g2.drawImage(hints, 18, GalaxyDefender.H - 80, null);

        for (int i = 0; i < 4; i++) {
            ShipType s = ShipType.ALL[i];
            int x = (tick * 2 + i * 190) % 760 - 60;
            int y = 177 + (int) (Math.sin((tick + i * 30) / 15.0) * 3);
            g2.setColor(trail);
            if (Theme.isOcean()) {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.drawOval(x - 24, y + 14, 8, 8);
                g2.drawOval(x - 38, y + 16, 5, 5);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            } else {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.fillRect(x - 52, y + 17, 44, 3);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            }
            AffineTransform old = g2.getTransform();
            g2.rotate(Math.PI / 2, x + Player.WIDTH / 2.0, y + Player.HEIGHT / 2.0);
            Player.drawShip(g2, s, s.getSprite(), x, y, 1, tick / 3, -2);
            g2.setTransform(old);
        }

        KeyCombo.drawToast(g2, 12);
        Toolkit.getDefaultToolkit().sync();
    }
}
