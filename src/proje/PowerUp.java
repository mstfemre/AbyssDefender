package proje;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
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

    // Compatibility aliases if referenced externally
    public static final int BARRIER = HIT_SHIELD;

    static String[] SPACE_NAMES = {
        "MULTISHOT (+2)", "SPEED x2", "50% SHIELD", "3-HIT SHIELD", "BULLET SPD x2", "PULSE BOMB", "MAGNET (10s)"
    };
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
            Color c = COLORS[i];
            char[] keys = {'C', 'W', 'Y'};
            Color[] cols = {c, Color.WHITE, new Color(255, 240, 90)};
            ICONS[i] = Sprites.make(ICON_GRIDS[i], keys, cols, 2);
            MINI_ICONS[i] = Sprites.make(ICON_GRIDS[i], keys, cols, 2);
        }
    }

    double x, y;
    int type;
    int t = 0;

    public PowerUp(double x, double y, int type) {
        this.x = x;
        this.y = y;
        this.type = type;
    }

    public static String getName(int type) {
        return Theme.isOcean() ? OCEAN_NAMES[type] : SPACE_NAMES[type];
    }

    public boolean update(double f) {
        y += 1.45 * f;
        t++;
        return y < GalaxyDefender.H + 24;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x - 16, (int) y - 16, 32, 32);
    }

    public void draw(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawBody(g);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
    }

    void drawBody(Graphics2D g) {
        Color c = COLORS[type];
        int cx = (int) x;
        int cy = (int) y + (int) (Math.sin(t / 8.0) * 2);
        int glow = 45 + (t % 30) * 3;
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), glow));
        g.fillOval(cx - 21, cy - 21, 42, 42);

        if (Theme.isOcean()) {
            g.setColor(new Color(10, 34, 60, 215));
            g.fillOval(cx - 15, cy - 15, 30, 30);
            g.setStroke(new BasicStroke(2));
            g.setColor(c);
            g.drawOval(cx - 15, cy - 15, 30, 30);
            g.setColor(new Color(230, 255, 255, 180));
            g.drawArc(cx - 11, cy - 11, 22, 22, 45, 70);
            g.setStroke(new BasicStroke(1));
        } else {
            Polygon p = PixelButton.chamfer(cx - 14, cy - 14, 28, 28, 6);
            g.setColor(new Color(14, 16, 42, 235));
            g.fillPolygon(p);
            g.setStroke(new BasicStroke(2));
            g.setColor(c);
            g.drawPolygon(p);
            g.setStroke(new BasicStroke(1));
        }

        BufferedImage ic = ICONS[type];
        g.drawImage(ic, cx - ic.getWidth() / 2, cy - ic.getHeight() / 2 + 1, null);
    }
}
