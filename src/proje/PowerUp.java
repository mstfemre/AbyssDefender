package proje;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class PowerUp {

    public static final int MULTISHOT = 0;
    public static final int SPEED = 1;
    public static final int HALF_SHIELD = 2;
    public static final int HIT_SHIELD = 3;
    public static final int FAST_BULLET = 4;
    public static final int BOMB = 5;
    public static final int MAGNET = 6;

    public static final int COUNT = 7;

    static String[] OCEAN_NAMES = {
        "TRIPLE HARPOON", "TURBO FINS x2", "50% SHELL", "3-HIT BUBBLE", "TORPEDO SPD x2", "DEPTH BLAST", "MAGNET (10s)"
    };

    public static Color[] COLORS = {
        new Color(255, 165, 50),
        new Color(110, 250, 145),
        new Color(85, 195, 255),
        new Color(130, 245, 255),
        new Color(255, 235, 75),
        new Color(255, 85, 85),
        new Color(215, 115, 255)
    };

    static String[][] ICON_GRIDS = {
        {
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
        {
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
        {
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
        {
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
        {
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
        {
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
        {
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
            Color accentColor = COLORS[i];
            char[] colorKeys = {'C', 'W', 'Y'};
            Color[] colorPalette = {accentColor, Color.WHITE, new Color(255, 240, 90)};
            ICONS[i] = Sprites.make(ICON_GRIDS[i], colorKeys, colorPalette, 2);
            MINI_ICONS[i] = Sprites.make(ICON_GRIDS[i], colorKeys, colorPalette, 2);
        }
    }

    double x, y;
    int type;
    int tick = 0;

    public PowerUp(double x, double y, int type) {
        this.x = x;
        this.y = y;
        this.type = type;
    }

    public static String getName(int type) {
        return OCEAN_NAMES[type];
    }

    public boolean update(double timeScale) {
        y += 1.45 * timeScale;
        tick++;
        return y < GalaxyDefender.H + 24;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x - 16, (int) y - 16, 32, 32);
    }

    public void draw(Graphics2D graphics) {
        Color accentColor = COLORS[type];
        int centerX = (int) x;
        int centerY = (int) y + (int) (Math.sin(tick / 8.0) * 2);
        int glowAlpha = 45 + (tick % 30) * 3;
        graphics.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), glowAlpha));
        graphics.fillOval(centerX - 21, centerY - 21, 42, 42);

        graphics.setColor(new Color(10, 34, 60, 215));
        graphics.fillOval(centerX - 15, centerY - 15, 30, 30);
        graphics.setStroke(new BasicStroke(2));
        graphics.setColor(accentColor);
        graphics.drawOval(centerX - 15, centerY - 15, 30, 30);
        graphics.setColor(new Color(230, 255, 255, 180));
        graphics.drawArc(centerX - 11, centerY - 11, 22, 22, 45, 70);
        graphics.setStroke(new BasicStroke(1));

        BufferedImage iconImg = ICONS[type];
        graphics.drawImage(iconImg, centerX - iconImg.getWidth() / 2, centerY - iconImg.getHeight() / 2 + 1, null);
    }
}
