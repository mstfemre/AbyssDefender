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
import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import javax.swing.JButton;

/** Oyuna ozel piksel tarzi dugme. */
public class PixelButton extends JButton implements MouseListener {

    Color accent;
    boolean hover = false;
    boolean chosen = false;
    boolean cursorOn = false;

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

    public void setChosen(boolean shouldBeChosen) {
        chosen = shouldBeChosen;
        repaint();
    }

    // Yon tuslari ya da oyun kolu bu dugmenin uzerindeyken true olur.
    public void setCursorOn(boolean on) {
        cursorOn = on;
        repaint();
    }

    public void press() {
        Sound.play("click");
        fireActionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, getActionCommand()));
    }

    public static Polygon chamfer(int drawX, int drawY, int width, int height, int cornerSize) {
        int[] xPoints = {drawX + cornerSize, drawX + width, drawX + width, drawX + width - cornerSize, drawX, drawX};
        int[] yPoints = {drawY, drawY, drawY + height - cornerSize, drawY + height, drawY + height, drawY + cornerSize};
        return new Polygon(xPoints, yPoints, 6);
    }

    static final Font LABEL = new Font(Font.MONOSPACED, Font.BOLD, 12);
    static final Font BODY = new Font(Font.MONOSPACED, Font.BOLD, 14);
    static final Color INK_COLOR = new Color(3, 10, 27);
    static final Color LIGHT = new Color(226, 247, 255);
    static final Color MUTED = new Color(168, 201, 225);
    static final Color AQUA = new Color(80, 245, 222);
    static final Color ICE_COLOR = new Color(126, 199, 255);
    static final Color SEA_COLOR = new Color(4, 24, 40, 224);
    static final Color SKY_COLOR = new Color(14, 15, 48, 224);
    static final Color TEAL = new Color(16, 65, 81);
    static final Color INDIGO = new Color(44, 43, 98);

    boolean primary;
    BufferedImage face;
    int faceState;
    String caption;
    Color faceColor;
    Font faceFont;

    static Color highlight() {
        return AQUA;
    }

    static Color band() {
        return TEAL;
    }

    static BufferedImage layer(int width, int height) {
        return new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB_PRE);
    }

    static Graphics2D painter(BufferedImage image) {
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return graphics;
    }

    static void panel(Graphics2D graphics, int drawX, int drawY, int width, int height, Color edge, int header) {
        Polygon outline = chamfer(drawX, drawY, width - 1, height - 1, 9);
        graphics.setColor(SEA_COLOR);
        graphics.fillPolygon(outline);
        if (header > 0) {
            graphics.setColor(band());
            graphics.fillPolygon(chamfer(drawX + 3, drawY + 3, width - 7, header, 7));
        }
        graphics.setColor(edge);
        graphics.drawPolygon(outline);
        graphics.fillRect(drawX + 10, drawY + 1, 22, 2);
        graphics.fillRect(drawX + width - 32, drawY + height - 3, 22, 2);
    }

    static void bar(Graphics2D graphics, int drawX, int drawY, int width, int height, double ratio, Color color) {
        int fill = (int) (width * Math.min(1, Math.max(0, ratio)));
        graphics.setColor(color);
        graphics.fillRect(drawX, drawY, fill, height);
    }

    static void label(Graphics2D graphics, String message, int centerX, int drawY, Color color) {
        int textX = centerX - graphics.getFontMetrics().stringWidth(message) / 2;
        graphics.setColor(INK_COLOR);
        graphics.drawString(message, textX + 1, drawY + 2);
        graphics.setColor(color);
        graphics.drawString(message, textX, drawY);
    }

    // Swing tarafindan cagrilir: ekranin tamamini cizer.
    protected void paintComponent(Graphics baseGraphics) {
        int width = getWidth();
        int height = getHeight();
        if (width < 1 || height < 1) {
            return;
        }
        boolean isHovered = isEnabled() && (hover || cursorOn || hasFocus());
        boolean down = getModel().isArmed() && getModel().isPressed();
        int state = (isHovered ? 1 : 0) + (down ? 2 : 0) + (chosen ? 4 : 0) + (isEnabled() ? 8 : 0);
        Color color = primary ? highlight() : accent;
        if (face == null || face.getWidth() != width || face.getHeight() != height) {
            face = layer(width, height);
            faceState = -1;
        }
        if (state != faceState || faceColor != color
                || faceFont != getFont() || !getText().equals(caption)) {
            faceState = state;
            caption = getText();
            faceColor = color;
            faceFont = getFont();
            Graphics2D bufferGraphics = painter(face);
            bufferGraphics.setBackground(new Color(0, true));
            bufferGraphics.clearRect(0, 0, width, height);
            drawFace(bufferGraphics, width, height - 2, isHovered, down, color);
            bufferGraphics.dispose();
        }
        baseGraphics.drawImage(face, 0, down ? 2 : 0, null);
    }

    void drawFace(Graphics2D graphics, int width, int height, boolean isHovered, boolean down, Color color) {
        Polygon outline = chamfer(2, 2, width - 5, height - 5, Math.min(10, height / 4));
        if (isHovered || chosen || down) {
            graphics.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 85));
            graphics.setStroke(new BasicStroke(5));
            graphics.drawPolygon(outline);
        }
        graphics.setColor(primary ? band() : INK_COLOR);
        graphics.fillPolygon(outline);
        if (chosen || isHovered || down) {
            graphics.setColor(down ? LIGHT : chosen ? color : new Color(color.getRed(), color.getGreen(), color.getBlue(), 88));
            graphics.fillPolygon(outline);
        }
        graphics.setStroke(new BasicStroke(primary || isHovered || chosen ? 2 : 1));
        graphics.setColor(isHovered || down ? Color.WHITE : color);
        graphics.drawPolygon(outline);
        if (primary) {
            for (int i = 0; i < 3; i++) {
                int offset = 14 + i * 3;
                int length = 14 - i * 4;
                graphics.fillRect(offset, (height - length) / 2, 2, length);
                graphics.fillRect(width - offset - 2, (height - length) / 2, 2, length);
            }
        } else if (isHovered) {
            graphics.fillRect(6, height - 9, 4, 4);
            graphics.fillRect(width - 10, 5, 4, 4);
        }
        graphics.setFont(getFont());
        FontMetrics fontMetrics = graphics.getFontMetrics();
        int drawY = (height + fontMetrics.getAscent() - fontMetrics.getDescent()) / 2;
        if (isEnabled() && (down || chosen)) {
            graphics.setColor(INK_COLOR);
            graphics.drawString(caption, width / 2 - fontMetrics.stringWidth(caption) / 2, drawY);
        } else {
            label(graphics, caption, width / 2, drawY, !isEnabled() ? Color.GRAY : isHovered ? Color.WHITE : LIGHT);
        }
    }

    public void mouseEntered(MouseEvent event) {
        hover = true;
        Sound.play("hover");
        repaint();
    }

    public void mouseExited(MouseEvent event) {
        hover = false;
        repaint();
    }

    public void mouseClicked(MouseEvent event) {
    }

    public void mousePressed(MouseEvent event) {
        Sound.play("click");
    }

    public void mouseReleased(MouseEvent event) {
    }
}
