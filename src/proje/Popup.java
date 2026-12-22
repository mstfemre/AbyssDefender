package proje;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

/** Ekranda yukari suzulen kisa yazi (hasar miktari gibi). */
public class Popup {

    static Font font = new Font(Font.MONOSPACED, Font.BOLD, 14);

    double positionX, positionY;
    String text;
    Color color;
    int life = 50;

    public Popup(double positionX, double positionY, String text, Color color) {
        this.positionX = positionX;
        this.positionY = positionY;
        this.text = text;
        this.color = color;
    }

    // Her karede cagrilir: durumu bir adim ilerletir.
    public boolean update() {
        positionY -= 0.8;
        life--;
        return life > 0;
    }

    // Bu nesneyi ekrana cizer.
    public void draw(Graphics2D graphics) {
        int alpha = Math.min(255, life * 8);
        graphics.setFont(font);
        int textWidth = graphics.getFontMetrics().stringWidth(text);
        graphics.setColor(new Color(0, 0, 0, alpha / 2));
        graphics.drawString(text, (int) positionX - textWidth / 2 + 1, (int) positionY + 1);
        graphics.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
        graphics.drawString(text, (int) positionX - textWidth / 2, (int) positionY);
    }
}
