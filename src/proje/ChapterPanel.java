package proje;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;
import javax.swing.Timer;

/** Hikaye modunda bolum secme ekrani. */
public class ChapterPanel extends JPanel implements ActionListener, KeyListener, MouseListener, MouseMotionListener {

    AbyssDefender frame;
    Ocean stars = new Ocean();
    Timer timer = new Timer(16, this);
    int difficulty;
    int playerCount = 1;
    int selected = 0;
    int hover = -1;
    int tick = 0;
    int unlocked = 1;
    Rectangle[] cards = new Rectangle[Chapter.ALL.length];
    PixelButton backButton;
    PixelButton nextButton;

    Color aqua = new Color(80, 235, 210);
    Color gray, dim, clearedColor, newColor;

    public ChapterPanel(AbyssDefender frame) {
        this.frame = frame;
        setPreferredSize(new Dimension(AbyssDefender.SCREEN_WIDTH, AbyssDefender.SCREEN_HEIGHT));
        setBackground(Color.BLACK);
        setLayout(null);
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);

        for (int i = 0; i < cards.length; i++) {
            cards[i] = new Rectangle(30, 106 + i * 100, 580, 92);
        }

        backButton = new PixelButton("< BACK", 18, new Color(150, 160, 200));
        backButton.setBounds(30, 622, 170, 50);
        backButton.addActionListener(this);
        add(backButton);

        nextButton = new PixelButton("SELECT SUB >", 17, new Color(255, 200, 60));
        nextButton.setBounds(420, 622, 190, 50);
        nextButton.addActionListener(this);
        add(nextButton);
        applyColors();
    }

    void applyColors() {
        gray = new Color(160, 211, 220);
        dim = new Color(90, 145, 160);
        clearedColor = aqua;
        newColor = new Color(155, 245, 255);
        backButton.accent = gray;
        nextButton.accent = aqua;
    }

    public void open(int difficultyLevel, int players) {
        applyColors();
        difficulty = difficultyLevel;
        playerCount = players;
        unlocked = Progress.getUnlocked();
        if (selected >= unlocked) {
            selected = Math.min(unlocked, cards.length) - 1;
        }
        nextButton.setText("SELECT SUB >");
        tick = 0;
        timer.start();
    }

    boolean isOpen(int i) {
        return i < unlocked;
    }

    void select(int i) {
        if (i >= 0 && i < cards.length && isOpen(i)) {
            if (i != selected) {
                Sound.play("move");
            }
            selected = i;
            repaint();
        }
    }

    // Zamanlayici ve dugme olaylarini karsilar.
    public void actionPerformed(ActionEvent event) {
        if (event.getSource() == timer) {
            tick++;
            stars.update(1);
            repaint();
        } else if (event.getSource() == backButton) {
            frame.showMenu();
        } else if (event.getSource() == nextButton) {
            frame.openHangar(GamePanel.CLASSIC, difficulty, selected, playerCount);
        }
    }

    // Bir tusa basildiginda calisir.
    public void keyPressed(KeyEvent event) {
        int keyCode = event.getKeyCode();
        if (keyCode == KeyEvent.VK_UP || keyCode == KeyEvent.VK_W) {
            select(selected - 1);
        } else if (keyCode == KeyEvent.VK_DOWN || keyCode == KeyEvent.VK_S) {
            select(selected + 1);
        } else if (keyCode == KeyEvent.VK_ENTER || keyCode == KeyEvent.VK_SPACE) {
            frame.openHangar(GamePanel.CLASSIC, difficulty, selected, playerCount);
        } else if (keyCode == KeyEvent.VK_ESCAPE) {
            frame.showMenu();
        } else if (keyCode == KeyEvent.VK_M) {
            Sound.toggleMute();
        }
    }

    // Tus birakildiginda calisir.
    public void keyReleased(KeyEvent event) {
    }

    public void keyTyped(KeyEvent event) {
    }

    public void mousePressed(MouseEvent event) {
        for (int i = 0; i < cards.length; i++) {
            if (cards[i].contains(event.getPoint()) && isOpen(i)) {
                if (i == selected && event.getClickCount() >= 2) {
                    frame.openHangar(GamePanel.CLASSIC, difficulty, selected, playerCount);
                } else {
                    select(i);
                }
            }
        }
        requestFocusInWindow();
    }

    public void mouseMoved(MouseEvent event) {
        hover = -1;
        for (int i = 0; i < cards.length; i++) {
            if (cards[i].contains(event.getPoint())) {
                hover = i;
            }
        }
    }

    public void mouseClicked(MouseEvent event) {
    }

    public void mouseReleased(MouseEvent event) {
    }

    public void mouseEntered(MouseEvent event) {
    }

    public void mouseExited(MouseEvent event) {
        hover = -1;
    }

    public void mouseDragged(MouseEvent event) {
    }

    Color alpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    void center(Graphics2D graphics, String message, int drawY) {
        FontMetrics fontMetrics = graphics.getFontMetrics();
        graphics.drawString(message, (AbyssDefender.SCREEN_WIDTH - fontMetrics.stringWidth(message)) / 2, drawY);
    }

    // Swing tarafindan cagrilir: ekranin tamamini cizer.
    protected void paintComponent(Graphics baseGraphics) {
        super.paintComponent(baseGraphics);
        Graphics2D graphics2D = (Graphics2D) baseGraphics;
        stars.draw(graphics2D);
        graphics2D.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        String heading = "SELECT DEPTH ZONE";
        graphics2D.setFont(new Font(Font.MONOSPACED, Font.BOLD, 34));
        graphics2D.setColor(new Color(6, 35, 65));
        center(graphics2D, heading, 65);
        graphics2D.setPaint(new GradientPaint(0, 35, new Color(180, 255, 250), 0, 62, new Color(40, 185, 225)));
        center(graphics2D, heading, 62);

        String diffName = difficulty == 0 ? "EASY" : (difficulty == 1 ? "NORMAL" : (difficulty == 2 ? "HARD" : "INSANE"));
        String pTag = playerCount == 2 ? "2P CO-OP" : "1P SOLO";
        graphics2D.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        graphics2D.setColor(gray);
        center(graphics2D, "CAMPAIGN (" + pTag + ")  -  " + diffName, 90);

        int bobOffset = (int) (Math.sin(tick / 20.0) * 4);

        for (int i = 0; i < cards.length; i++) {
            Chapter chapter = Chapter.ALL[i];
            Color chapterColor = chapter.getColor();
            Rectangle bounds = cards[i];
            boolean open = isOpen(i);
            boolean cleared = i + 1 < unlocked;
            Polygon outline = PixelButton.chamfer(bounds.x, bounds.y, bounds.width, bounds.height, 14);

            if (i == selected) {
                graphics2D.setColor(alpha(chapterColor, 50));
            } else if (i == hover && open) {
                graphics2D.setColor(alpha(aqua, 35));
            } else {
                graphics2D.setColor(new Color(4, 31, 50, 210));
            }
            graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics2D.fillPolygon(outline);
            graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            if (i == selected) {
                graphics2D.setStroke(new BasicStroke(3));
                graphics2D.setColor(chapterColor);
            } else if (open) {
                graphics2D.setStroke(new BasicStroke(2));
                graphics2D.setColor(chapterColor.darker());
            } else {
                graphics2D.setStroke(new BasicStroke(2));
                graphics2D.setColor(new Color(40, 90, 110));
            }
            graphics2D.drawPolygon(outline);
            graphics2D.setStroke(new BasicStroke(1));

            graphics2D.setFont(new Font(Font.MONOSPACED, Font.BOLD, 40));
            graphics2D.setColor(open ? chapterColor : (dim));
            graphics2D.drawString("0" + (i + 1), bounds.x + 22, bounds.y + 62);

            graphics2D.setFont(new Font(Font.MONOSPACED, Font.BOLD, 22));
            graphics2D.setColor(open ? Color.WHITE : dim);
            graphics2D.drawString(chapter.getTitle(), bounds.x + 110, bounds.y + 32);

            graphics2D.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            if (open) {
                graphics2D.setColor(gray);
                graphics2D.drawString(chapter.getStory(), bounds.x + 110, bounds.y + 52);
            } else {
                graphics2D.setColor(dim);
                graphics2D.drawString("Clear chapter " + i + " to unlock", bounds.x + 110, bounds.y + 52);
            }

            graphics2D.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
            if (open) {
                graphics2D.setColor(new Color(255, 150, 145));
                graphics2D.drawString("BOSS: " + chapter.getBossName(), bounds.x + 110, bounds.y + 74);
            } else {
                graphics2D.setColor(dim);
                graphics2D.drawString("BOSS: ???", bounds.x + 110, bounds.y + 74);
            }

            String tag = cleared ? "CLEARED" : (!open ? "LOCKED" : "NEW");
            Color tagColor = cleared ? clearedColor : (!open ? dim : newColor);
            graphics2D.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
            graphics2D.setColor(tagColor);
            FontMetrics fontMetrics = graphics2D.getFontMetrics();
            graphics2D.drawString(tag, bounds.x + bounds.width - 18 - fontMetrics.stringWidth(tag), bounds.y + 18);

            BufferedImage image = open ? Sprites.getBoss(chapter.bossType) : Sprites.getBossWhite(chapter.bossType);
            int textWidth = image.getWidth() * 6 / 10;
            int textHeight = image.getHeight() * 6 / 10;
            int textY = bounds.y + (bounds.height - textHeight) / 2 + (i == selected ? bobOffset : 0);
            Composite previousComposite = graphics2D.getComposite();
            if (!open) {
                graphics2D.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.12f));
            }
            graphics2D.drawImage(image, bounds.x + bounds.width - textWidth - 24, textY, textWidth, textHeight, null);
            graphics2D.setComposite(previousComposite);
        }

        graphics2D.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        graphics2D.setColor(gray);
        center(graphics2D, "UP/DOWN: select   ENTER: continue   ESC: back", 700);

        KeyCombo.drawToast(graphics2D);
        Toolkit.getDefaultToolkit().sync();
    }
}
