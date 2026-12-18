package proje;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public class Popup {

    static Font font = new Font(Font.MONOSPACED, Font.BOLD, 14);

    double x, y;
    String text;
    Color color;
    int life = 50;

    public Popup(double x, double y, String text, Color color) {
        this.x = x;
        this.y = y;
        this.text = text;
        this.color = color;
    }

    public boolean update() {
        y -= 0.8;
        life--;
        return life > 0;
    }

    public void draw(Graphics2D graphics) {
        int alpha = Math.min(255, life * 8);
        graphics.setFont(font);
        int textWidth = graphics.getFontMetrics().stringWidth(text);
        graphics.setColor(new Color(0, 0, 0, alpha / 2));
        graphics.drawString(text, (int) x - textWidth / 2 + 1, (int) y + 1);
        graphics.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
        graphics.drawString(text, (int) x - textWidth / 2, (int) y);
    }
}
