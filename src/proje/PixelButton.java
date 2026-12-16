package proje;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import javax.swing.JButton;

public class PixelButton extends JButton implements MouseListener {

    Color accent;
    boolean hover = false;
    boolean chosen = false;

    public PixelButton(String text, int size, Color accent) {
        super(text);
        this.accent = accent;
        setFont(new Font(Font.MONOSPACED, Font.BOLD, size));
        setForeground(Color.WHITE);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFocusable(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(this);
    }

    public void setChosen(boolean c) {
        chosen = c;
        repaint();
    }

    public static Polygon chamfer(int x, int y, int w, int h, int c) {
        int[] xs = {x + c, x + w, x + w, x + w - c, x, x};
        int[] ys = {y, y, y + h - c, y + h, y + h, y + c};
        return new Polygon(xs, ys, 6);
    }

    static final Font LABEL = new Font(Font.MONOSPACED, Font.BOLD, 12);
    static final Font BODY = new Font(Font.MONOSPACED, Font.BOLD, 14);
    static final Color INK = new Color(3, 10, 27);
    static final Color LIGHT = new Color(226, 247, 255);
    static final Color MUTED = new Color(168, 201, 225);
    static final Color AQUA = new Color(80, 245, 222);
    static final Color ICE = new Color(126, 199, 255);
    static final Color SEA = new Color(4, 24, 40, 224);
    static final Color SKY = new Color(14, 15, 48, 224);
    static final Color TEAL = new Color(16, 65, 81);
    static final Color INDIGO = new Color(44, 43, 98);

    boolean primary;
    BufferedImage face;
    int faceState;
    int faceTheme;
    String caption;
    Color faceColor;
    Font faceFont;

    static Color highlight() {
        return Theme.isOcean() ? AQUA : ICE;
    }

    static Color band() {
        return Theme.isOcean() ? TEAL : INDIGO;
    }

    static BufferedImage layer(int w, int h) {
        return new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB_PRE);
    }

    static Graphics2D painter(BufferedImage img) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g;
    }

    static void panel(Graphics2D g, int x, int y, int w, int h, Color edge, int header) {
        Polygon outline = chamfer(x, y, w - 1, h - 1, 9);
        g.setColor(Theme.isOcean() ? SEA : SKY);
        g.fillPolygon(outline);
        if (header > 0) {
            g.setColor(band());
            g.fillPolygon(chamfer(x + 3, y + 3, w - 7, header, 7));
        }
        g.setColor(edge);
        g.drawPolygon(outline);
        g.fillRect(x + 10, y + 1, 22, 2);
        g.fillRect(x + w - 32, y + h - 3, 22, 2);
    }

    static void bar(Graphics2D g, int x, int y, int w, int h, double ratio, Color color) {
        int fill = (int) (w * Math.min(1, Math.max(0, ratio)));
        g.setColor(color);
        g.fillRect(x, y, fill, h);
    }

    static void label(Graphics2D g, String str, int cx, int y, Color color) {
        int x = cx - g.getFontMetrics().stringWidth(str) / 2;
        g.setColor(INK);
        g.drawString(str, x + 1, y + 2);
        g.setColor(color);
        g.drawString(str, x, y);
    }

    protected void paintComponent(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        if (w < 1 || h < 1) {
            return;
        }
        boolean hot = isEnabled() && (hover || hasFocus());
        boolean down = getModel().isArmed() && getModel().isPressed();
        int state = (hot ? 1 : 0) + (down ? 2 : 0) + (chosen ? 4 : 0) + (isEnabled() ? 8 : 0);
        Color color = primary ? highlight() : accent;
        if (face == null || face.getWidth() != w || face.getHeight() != h) {
            face = layer(w, h);
            faceState = -1;
        }
        if (state != faceState || faceTheme != Theme.current || faceColor != color
                || faceFont != getFont() || !getText().equals(caption)) {
            faceState = state;
            faceTheme = Theme.current;
            caption = getText();
            faceColor = color;
            faceFont = getFont();
            Graphics2D b = painter(face);
            b.setBackground(new Color(0, true));
            b.clearRect(0, 0, w, h);
            drawFace(b, w, h - 2, hot, down, color);
            b.dispose();
        }
        g.drawImage(face, 0, down ? 2 : 0, null);
    }

    void drawFace(Graphics2D g, int w, int h, boolean hot, boolean down, Color color) {
        Polygon p = chamfer(2, 2, w - 5, h - 5, Math.min(10, h / 4));
        if (hot || chosen || down) {
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 85));
            g.setStroke(new BasicStroke(5));
            g.drawPolygon(p);
        }
        g.setColor(primary ? band() : INK);
        g.fillPolygon(p);
        if (chosen || hot || down) {
            g.setColor(down ? LIGHT : chosen ? color : new Color(color.getRed(), color.getGreen(), color.getBlue(), 88));
            g.fillPolygon(p);
        }
        g.setStroke(new BasicStroke(primary || hot || chosen ? 2 : 1));
        g.setColor(hot || down ? Color.WHITE : color);
        g.drawPolygon(p);
        if (primary) {
            for (int i = 0; i < 3; i++) {
                int offset = 14 + i * 3;
                int len = 14 - i * 4;
                g.fillRect(offset, (h - len) / 2, 2, len);
                g.fillRect(w - offset - 2, (h - len) / 2, 2, len);
            }
        } else if (hot) {
            g.fillRect(6, h - 9, 4, 4);
            g.fillRect(w - 10, 5, 4, 4);
        }
        g.setFont(getFont());
        FontMetrics fm = g.getFontMetrics();
        int y = (h + fm.getAscent() - fm.getDescent()) / 2;
        if (isEnabled() && (down || chosen)) {
            g.setColor(INK);
            g.drawString(caption, w / 2 - fm.stringWidth(caption) / 2, y);
        } else {
            label(g, caption, w / 2, y, !isEnabled() ? Color.GRAY : hot ? Color.WHITE : LIGHT);
        }
    }

    public void mouseEntered(MouseEvent e) {
        hover = true;
        Sound.play("hover");
        repaint();
    }

    public void mouseExited(MouseEvent e) {
        hover = false;
        repaint();
    }

    public void mouseClicked(MouseEvent e) {
    }

    public void mousePressed(MouseEvent e) {
        Sound.play("click");
    }

    public void mouseReleased(MouseEvent e) {
    }
}
