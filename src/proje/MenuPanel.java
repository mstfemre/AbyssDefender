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

/** Ana menu ekrani: mod secimi, ayarlar ve logo. */
public class MenuPanel extends JPanel implements ActionListener, KeyListener {

    AbyssDefender frame;
    Ocean stars = new Ocean();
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
    PixelButton autoFireButton;
    PixelButton easyButton;
    PixelButton normalButton;
    PixelButton hardButton;
    PixelButton insaneButton;
    PixelButton exitButton;
    ButtonCursor cursor;
    static boolean readySent = false;
    static int readyPaints = 0;

    final Color cyan = new Color(90, 230, 255);
    final Color trail = new Color(125, 230, 255, 115);
    final Font hintFont = new Font(Font.MONOSPACED, Font.BOLD, 13);
    BufferedImage logo;
    BufferedImage settings;
    BufferedImage hints;
    int shownDifficulty = -1;
    int shownClassic;
    int shownEndless;

    public MenuPanel(AbyssDefender frame) {
        this.frame = frame;
        setPreferredSize(new Dimension(AbyssDefender.SCREEN_WIDTH, AbyssDefender.SCREEN_HEIGHT));
        setBackground(Color.BLACK);
        setLayout(null);
        setFocusable(true);
        addKeyListener(this);

        int centerX = AbyssDefender.SCREEN_WIDTH / 2;

        classicButton = makeButton("CLASSIC CAMPAIGN", 21, centerX - 178, 224, 356, 52, cyan);
        endlessButton = makeButton("ENDLESS ABYSS", 21, centerX - 178, 280, 356, 52, cyan);
        duelButton = makeButton("1v1 DUEL", 16, centerX - 178, 336, 356, 46, new Color(255, 148, 200));
        classicButton.primary = true;
        endlessButton.primary = true;

        playersButton = makeButton("1P SOLO", 14, centerX - 136, 406, 128, 38, new Color(255, 200, 75));
        autoFireButton = makeButton("AUTOFIRE:OFF", 13, centerX + 8, 406, 128, 38, new Color(165, 195, 255));

        easyButton = makeButton("EASY", 14, centerX - 202, 478, 95, 38, new Color(120, 230, 145));
        normalButton = makeButton("NORMAL", 14, centerX - 99, 478, 95, 38, new Color(255, 209, 96));
        hardButton = makeButton("HARD", 14, centerX + 4, 478, 95, 38, new Color(255, 112, 115));
        insaneButton = makeButton("INSANE", 14, centerX + 107, 478, 95, 38, new Color(218, 135, 255));

        exitButton = makeButton("EXIT", 15, centerX - 66, 586, 132, 38, new Color(150, 170, 200));
        exitButton.setVisible(!AbyssDefender.WEB);
        cursor = new ButtonCursor(new PixelButton[][] {
            {classicButton}, {endlessButton}, {duelButton}, {playersButton, autoFireButton},
            {easyButton, normalButton, hardButton, insaneButton}, {exitButton}
        });

        updateDifficultyButtons();
        updateToggleLabels();
        refresh();
    }

    PixelButton makeButton(String text, int size, int drawX, int drawY, int width, int height, Color color) {
        PixelButton button = new PixelButton(text, size, color);
        button.setFocusable(true);
        button.addKeyListener(this);
        button.setBounds(drawX, drawY, width, height);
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
        endlessButton.setText("ENDLESS ABYSS");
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

    // Zamanlayici ve dugme olaylarini karsilar.
    public void actionPerformed(ActionEvent event) {
        if (event.getSource() == timer) {
            tick++;
            stars.update(1);
            repaint();
        } else if (event.getSource() == classicButton) {
            frame.openChapters(difficulty, playerCount);
        } else if (event.getSource() == endlessButton) {
            frame.openHangar(GamePanel.ENDLESS, difficulty, 0, playerCount);
        } else if (event.getSource() == duelButton) {
            frame.openHangar(DuelPanel.DUEL_MODE, difficulty, 0, 2);
        } else if (event.getSource() == playersButton) {
            togglePlayers();
        } else if (event.getSource() == autoFireButton) {
            toggleAutoFire();
        } else if (event.getSource() == easyButton) {
            difficulty = 0;
            updateDifficultyButtons();
        } else if (event.getSource() == normalButton) {
            difficulty = 1;
            updateDifficultyButtons();
        } else if (event.getSource() == hardButton) {
            difficulty = 2;
            updateDifficultyButtons();
        } else if (event.getSource() == insaneButton) {
            difficulty = 3;
            updateDifficultyButtons();
        } else if (event.getSource() == exitButton) {
            System.exit(0);
        }
        requestFocusInWindow();
    }

    // Bir tusa basildiginda calisir.
    public void keyPressed(KeyEvent event) {
        int keyCode = event.getKeyCode();
        if (keyCode == KeyEvent.VK_C) {
            togglePlayers();
        } else if (keyCode == KeyEvent.VK_B) {
            toggleAutoFire();
        } else if (keyCode == KeyEvent.VK_M) {
            Sound.toggleMute();
        } else if (event.getSource() == this || (keyCode != KeyEvent.VK_SPACE && keyCode != KeyEvent.VK_ENTER)) {
            cursor.key(keyCode);
        }
    }

    // Tus birakildiginda calisir.
    public void keyReleased(KeyEvent event) {
    }

    public void keyTyped(KeyEvent event) {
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

    void drawWord(Graphics2D graphics, String word, int drawY, int size, Color light, Color dark) {
        int drawX = (logo.getWidth() - (word.length() * 6 - 1) * size) / 2;
        for (int pass = 0; pass < 3; pass++) {
            for (int i = 0; i < word.length(); i++) {
                int[] glyph = PIXELS[LETTERS.indexOf(word.charAt(i))];
                for (int row = 0; row < 7; row++) {
                    for (int column = 0; column < 5; column++) {
                        if ((glyph[row] & (16 >> column)) == 0) {
                            continue;
                        }
                        int pixelX = drawX + (i * 6 + column) * size;
                        int pixelY = drawY + row * size;
                        if (pass == 0) {
                            graphics.setColor(PixelButton.INK_COLOR);
                            graphics.fillRect(pixelX - 3, pixelY - 3, size + 6, size + 12);
                        } else if (pass == 1) {
                            graphics.setColor(dark.darker().darker());
                            graphics.fillRect(pixelX, pixelY + 5, size, size);
                        } else {
                            graphics.setColor(row < 3 ? light : dark);
                            graphics.fillRect(pixelX, pixelY, size, size);
                            if (row == 0 || (glyph[row - 1] & (16 >> column)) == 0) {
                                graphics.setColor(Color.WHITE);
                                graphics.fillRect(pixelX, pixelY, size, 2);
                            }
                        }
                    }
                }
            }
        }
    }

    void buildLogo() {
        logo = PixelButton.layer(480, 176);
        Graphics2D graphics = PixelButton.painter(logo);
        graphics.setColor(new Color(43, 177, 184, 105));
        for (int ringRadius = 40; ringRadius <= 80; ringRadius += 20) {
            graphics.drawOval(240 - ringRadius, 88 - ringRadius, ringRadius * 2, ringRadius * 2);
        }
        graphics.drawLine(240, 2, 240, 174);
        graphics.drawLine(240, 88, 294, 34);
        for (int side = 0; side < 2; side++) {
            int drawX = side == 0 ? 30 : 390;
            for (int i = 0; i < 60; i += 3) {
                int wave = (int) (5 * Math.sin(i * Math.PI / 15));
                graphics.fillRect(drawX + i, 60 + wave, 3, 2);
                graphics.fillRect(drawX + i, 67 + wave, 3, 2);
            }
            graphics.drawOval(drawX + 24, 32, 11, 11);
            graphics.drawOval(drawX + 36, 23, 6, 6);
        }
        drawWord(graphics, "ABYSS", 24, 8, PixelButton.LIGHT, PixelButton.highlight());
        drawWord(graphics, "DEFENDER", 96, 8, cyan,
                new Color(50, 153, 235));
        graphics.dispose();
    }

    void buildSettings() {
        int width = 432;
        int middleX = width / 2;
        settings = PixelButton.layer(width, AbyssDefender.WEB ? 228 : 184);
        Graphics2D graphics = PixelButton.painter(settings);
        Color edge = PixelButton.highlight();
        PixelButton.panel(graphics, 0, 0, width, 138, edge, 0);
        graphics.setFont(hintFont);
        String info = difficulty == 0 ? "EASY  /  Low damage"
                : difficulty == 1 ? "NORMAL  /  Balanced"
                : difficulty == 2 ? "HARD  /  More HP and bullets"
                : "INSANE  /  More speed, HP and bullets";
        PixelButton.label(graphics, "DIFFICULTY   " + info, middleX, 74, PixelButton.LIGHT);
        int height = settings.getHeight() - 148;
        PixelButton.panel(graphics, 0, 148, width, height, edge, 0);
        graphics.setFont(AbyssDefender.WEB ? PixelButton.BODY : hintFont);
        int drawY = AbyssDefender.WEB ? 178 : 171;
        PixelButton.label(graphics, AbyssDefender.WEB ? "CLASSIC BEST" : "CLASSIC", AbyssDefender.WEB ? 108 : 80, drawY, edge);
        PixelButton.label(graphics, AbyssDefender.WEB ? "ENDLESS BEST" : "ENDLESS", AbyssDefender.WEB ? 324 : 286, drawY, edge);
        graphics.setColor(PixelButton.band());
        graphics.fillRect(middleX, 156, 2, height - 16);
        if (AbyssDefender.WEB) {
            graphics.setFont(classicButton.getFont());
            PixelButton.label(graphics, String.format("%06d", classicBest), 108, 207, Color.WHITE);
            PixelButton.label(graphics, String.format("%06d", endlessBest), 324, 207, Color.WHITE);
        } else {
            PixelButton.label(graphics, String.format("%06d", classicBest), 154, drawY, Color.WHITE);
            PixelButton.label(graphics, String.format("%06d", endlessBest), 360, drawY, Color.WHITE);
        }
        graphics.dispose();
        shownDifficulty = difficulty;
        shownClassic = classicBest;
        shownEndless = endlessBest;
    }

    void buildHints() {
        int width = AbyssDefender.SCREEN_WIDTH - 36;
        hints = PixelButton.layer(width, 68);
        Graphics2D graphics = PixelButton.painter(hints);
        PixelButton.panel(graphics, 0, 0, width, 68, PixelButton.highlight(), 29);
        graphics.setFont(hintFont);
        PixelButton.label(graphics, "P1   WASD   SPACE/F   E/Q", width / 4, 22, Color.WHITE);
        PixelButton.label(graphics, "P2   ARROWS   ENTER/J   K/L", width * 3 / 4, 22, Color.WHITE);
        PixelButton.label(graphics, "[C] Players     [B] Auto-fire     [M] Mute", width / 2, 54, PixelButton.highlight());
        graphics.dispose();
    }

    // Swing tarafindan cagrilir: ekranin tamamini cizer.
    protected void paintComponent(Graphics baseGraphics) {
        if (AbyssDefender.WEB && !readySent && ++readyPaints >= 10) {
            readySent = true;
            System.out.println("ABYSS_READY");
        }
        super.paintComponent(baseGraphics);
        Graphics2D graphics2D = (Graphics2D) baseGraphics;
        stars.draw(graphics2D);
        if (logo == null) {
            buildLogo();
            buildHints();
            buildSettings();
        } else if (shownDifficulty != difficulty || shownClassic != classicBest || shownEndless != endlessBest) {
            buildSettings();
        }
        int centerX = AbyssDefender.SCREEN_WIDTH / 2;
        graphics2D.drawImage(logo, centerX - 240, 6 + (int) (Math.sin(tick / 28.0) * 2.5), null);
        graphics2D.drawImage(settings, centerX - 216, 392, null);
        graphics2D.drawImage(hints, 18, AbyssDefender.SCREEN_HEIGHT - 80, null);

        for (int i = 0; i < 4; i++) {
            ShipType ship = ShipType.ALL[i];
            int drawX = (tick * 2 + i * 190) % 760 - 60;
            int drawY = 177 + (int) (Math.sin((tick + i * 30) / 15.0) * 3);
            graphics2D.setColor(trail);
            graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics2D.drawOval(drawX - 24, drawY + 14, 8, 8);
            graphics2D.drawOval(drawX - 38, drawY + 16, 5, 5);
            graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            AffineTransform previousTransform = graphics2D.getTransform();
            graphics2D.rotate(Math.PI / 2, drawX + Player.WIDTH / 2.0, drawY + Player.HEIGHT / 2.0);
            Player.drawShip(graphics2D, ship, ship.getSprite(), drawX, drawY, 1, tick / 3, -2);
            graphics2D.setTransform(previousTransform);
        }

        KeyCombo.drawToast(graphics2D, 12);
        Toolkit.getDefaultToolkit().sync();
    }
}
