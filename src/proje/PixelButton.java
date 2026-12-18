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

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        if (getModel().isArmed() && getModel().isPressed()) {
            g2.translate(0, 2);
        }
        Polygon p = chamfer(1, 1, w - 3, h - 3, 10);

        int r = accent.getRed();
        int gr = accent.getGreen();
        int b = accent.getBlue();
        if (chosen) {
            g2.setColor(new Color(r, gr, b, 190));
        } else if (hover) {
            g2.setColor(new Color(r, gr, b, 70));
        } else {
            g2.setColor(new Color(14, 16, 44, 220));
        }
        g2.fillPolygon(p);

        if (hover || chosen) {
            g2.setColor(new Color(r, gr, b, 70));
            g2.setStroke(new BasicStroke(6));
            g2.drawPolygon(p);
            g2.setColor(accent.brighter());
        } else {
            g2.setColor(accent);
        }
        g2.setStroke(new BasicStroke(2));
        g2.drawPolygon(p);
        g2.fillRect(w - 9, 4, 4, 4);
        g2.fillRect(5, h - 9, 4, 4);

        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        String s = getText();
        int tx = (w - fm.stringWidth(s)) / 2;
        int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.setColor(new Color(0, 0, 0, 150));
        g2.drawString(s, tx + 1, ty + 1);
        if (!isEnabled()) {
            g2.setColor(Color.GRAY);
        } else if (chosen || hover) {
            g2.setColor(Color.WHITE);
        } else {
            g2.setColor(new Color(220, 225, 240));
        }
        g2.drawString(s, tx, ty);
        g2.dispose();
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
