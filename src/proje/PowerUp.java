package proje;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

/** Toplanabilen guclendirme kutusu. */
public class PowerUp {

    public static final int MULTISHOT = 0;
    public static final int SPEED = 1;
    public static final int HALF_SHIELD = 2;
    public static final int HIT_SHIELD = 3;
    public static final int FAST_BULLET = 4;
    public static final int BOMB = 5;
    public static final int MAGNET = 6;

    public static final int COUNT = 7;

    // Compatibility aliases if referenced externally
    public static final int BARRIER = HIT_SHIELD;

    static String[] OCEAN_NAMES = {
        "TRIPLE HARPOON", "TURBO FINS x2", "50% SHELL", "3-HIT BUBBLE", "TORPEDO SPD x2", "DEPTH BLAST", "MAGNET (10s)"
    };

    public static Color[] COLORS = {
        new Color(255, 165, 50),  // Multishot - orange
        new Color(110, 250, 145), // Speed boot - green
        new Color(85, 195, 255),  // 50% shield - blue
        new Color(130, 245, 255), // 3-hit shield - bright cyan
        new Color(255, 235, 75),  // Bullet speed - yellow
        new Color(255, 85, 85),   // Bomb - red
        new Color(215, 115, 255)  // Magnet - violet
    };

    // 9x9 pixel icons for each temporary power-up
    static String[][] ICON_GRIDS = {
        { // 0: MULTISHOT - 3 bullets side by side
            ".W..W..W.",
            "WCWWCWWCW",
            ".C..C..C.",
            ".C..C..C.",
            ".C..C..C.",
            ".C..C..C.",
            ".W..W..W.",
            ".........",
            "........."
        },
        { // 1: SPEED - winged fast boot
            "....CCC..",
            "..WWCCC..",
            "...WCCC..",
            ".WW.CCC..",
            "....CCCC.",
            "...CCCCCC",
            "..CCCCCCC",
            "..WWWWWWW",
            "........."
        },
        { // 2: 50% SHIELD - classic shield half-filled
            ".WWWWWWW.",
            "WCCCCCCWW",
            "WCCCWWWW.",
            "WCCCWWWW.",
            "WCCCWWWW.",
            ".WCCWWW..",
            "..WCWW...",
            "...WW....",
            "........."
        },
        { // 3: 3-HIT SHIELD - shield with 3 bright stars/ pips
            ".CCCCCCC.",
            "C..CCC..C",
            "C.W.C.W.C",
            "C..CCC..C",
            "C...W...C",
            ".CC...CC.",
            "..CC.CC..",
            "...CCC...",
            "........."
        },
        { // 4: BULLET SPEED - fast sideways/upward rocket bullet with speed lines
            "....W....",
            "...WCW...",
            "...WCW...",
            "..WCCCW..",
            "...CCC...",
            ".W.CCC.W.",
            ".W..W..W.",
            "W...W...W",
            "....W...."
        },
        { // 5: BOMB - round bomb with sparking fuse
            ".....YW..",
            "....C....",
            "..CCCCC..",
            ".CCWWCCC.",
            ".CCCCCCC.",
            ".CCCCCCC.",
            "..CCCCC..",
            ".........",
            "........."
        },
        { // 6: MAGNET - U magnet with white tips
            ".WW...WW.",
            ".WW...WW.",
            ".CC...CC.",
            ".CC...CC.",
            ".CC...CC.",
            ".CCC.CCC.",
            "..CCCCC..",
            "...CCC...",
            "........."
        }
    };

    public static BufferedImage[] ICONS = new BufferedImage[COUNT];
    public static BufferedImage[] MINI_ICONS = new BufferedImage[COUNT];

    static {
        for (int i = 0; i < COUNT; i++) {
            Color color = COLORS[i];
            char[] keys = {'C', 'W', 'Y'};
            Color[] cols = {color, Color.WHITE, new Color(255, 240, 90)};
            ICONS[i] = Sprites.make(ICON_GRIDS[i], keys, cols, 2);
            MINI_ICONS[i] = Sprites.make(ICON_GRIDS[i], keys, cols, 2);
        }
    }

    double positionX, positionY;
    int type;
    int ticks = 0;

    public PowerUp(double positionX, double positionY, int type) {
        this.positionX = positionX;
        this.positionY = positionY;
        this.type = type;
    }

    public static String getName(int type) {
        return OCEAN_NAMES[type];
    }

    // Her karede cagrilir: durumu bir adim ilerletir.
    public boolean update(double slowFactor) {
        positionY += 1.45 * slowFactor;
        ticks++;
        return positionY < AbyssDefender.SCREEN_HEIGHT + 24;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) positionX - 16, (int) positionY - 16, 32, 32);
    }

    // Bu nesneyi ekrana cizer.
    public void draw(Graphics2D graphics) {
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawBody(graphics);
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
    }

    void drawBody(Graphics2D graphics) {
        Color color = COLORS[type];
        int centerX = (int) positionX;
        int centerY = (int) positionY + (int) (Math.sin(ticks / 8.0) * 2);
        int glow = 45 + (ticks % 30) * 3;
        graphics.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), glow));
        graphics.fillOval(centerX - 21, centerY - 21, 42, 42);

        graphics.setColor(new Color(10, 34, 60, 215));
        graphics.fillOval(centerX - 15, centerY - 15, 30, 30);
        graphics.setStroke(new BasicStroke(2));
        graphics.setColor(color);
        graphics.drawOval(centerX - 15, centerY - 15, 30, 30);
        graphics.setColor(new Color(230, 255, 255, 180));
        graphics.drawArc(centerX - 11, centerY - 11, 22, 22, 45, 70);
        graphics.setStroke(new BasicStroke(1));

        BufferedImage icon = ICONS[type];
        graphics.drawImage(icon, centerX - icon.getWidth() / 2, centerY - icon.getHeight() / 2 + 1, null);
    }
}
