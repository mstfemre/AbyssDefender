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

public class ChapterPanel extends JPanel implements ActionListener, KeyListener, MouseListener, MouseMotionListener {

    GalaxyDefender frame;
    Starfield stars = new Starfield();
    Timer timer = new Timer(16, this);
    int difficulty;
    int playerCount = 1;
    int selected = 0;
    int hover = -1;
    int tick = 0;
    int unlocked = 1;
    Rectangle[] cards = new Rectangle[4];
    PixelButton backButton;
    PixelButton nextButton;

    Color aqua = new Color(80, 235, 210);
    Color gray, dim, clearedColor, newColor;

    public ChapterPanel(GalaxyDefender frame) {
        this.frame = frame;
        setPreferredSize(new Dimension(GalaxyDefender.W, GalaxyDefender.H));
        setBackground(Color.BLACK);
        setLayout(null);
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);

        for (int i = 0; i < 4; i++) {
            cards[i] = new Rectangle(30, 112 + i * 120, 580, 108);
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
        boolean ocean = Theme.isOcean();
        gray = ocean ? new Color(160, 211, 220) : new Color(160, 168, 205);
        dim = ocean ? new Color(90, 145, 160) : new Color(90, 95, 125);
        clearedColor = ocean ? aqua : new Color(255, 210, 70);
        newColor = ocean ? new Color(155, 245, 255) : new Color(120, 255, 140);
        backButton.accent = ocean ? gray : new Color(150, 160, 200);
        nextButton.accent = ocean ? aqua : new Color(255, 200, 60);
    }

    public void open(int d, int players) {
        applyColors();
        difficulty = d;
        playerCount = players;
        unlocked = Progress.getUnlocked();
        if (selected >= unlocked) {
            selected = Math.min(unlocked, 4) - 1;
        }
        nextButton.setText(Theme.pick("SELECT SHIP >", "SELECT SUB >"));
        tick = 0;
        timer.start();
    }

    boolean isOpen(int i) {
        return i < unlocked;
    }

    void select(int i) {
        if (i >= 0 && i < 4 && isOpen(i)) {
            if (i != selected) {
                Sound.play("move");
            }
            selected = i;
            repaint();
        }
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == timer) {
            tick++;
            stars.update(1);
            repaint();
        } else if (e.getSource() == backButton) {
            frame.showMenu();
        } else if (e.getSource() == nextButton) {
            frame.openHangar(GamePanel.CLASSIC, difficulty, selected, playerCount);
        }
    }

    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_UP || k == KeyEvent.VK_W) {
            select(selected - 1);
        } else if (k == KeyEvent.VK_DOWN || k == KeyEvent.VK_S) {
            select(selected + 1);
        } else if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE) {
            frame.openHangar(GamePanel.CLASSIC, difficulty, selected, playerCount);
        } else if (k == KeyEvent.VK_ESCAPE) {
            frame.showMenu();
        } else if (k == KeyEvent.VK_M) {
            Sound.toggleMute();
        }
    }

    public void keyReleased(KeyEvent e) {
    }

    public void keyTyped(KeyEvent e) {
    }

    public void mousePressed(MouseEvent e) {
        for (int i = 0; i < 4; i++) {
            if (cards[i].contains(e.getPoint()) && isOpen(i)) {
                if (i == selected && e.getClickCount() >= 2) {
                    frame.openHangar(GamePanel.CLASSIC, difficulty, selected, playerCount);
                } else {
                    select(i);
                }
            }
        }
        requestFocusInWindow();
    }

    public void mouseMoved(MouseEvent e) {
        hover = -1;
        for (int i = 0; i < 4; i++) {
            if (cards[i].contains(e.getPoint())) {
                hover = i;
            }
        }
    }

    public void mouseClicked(MouseEvent e) {
    }

    public void mouseReleased(MouseEvent e) {
    }

    public void mouseEntered(MouseEvent e) {
    }

    public void mouseExited(MouseEvent e) {
        hover = -1;
    }

    public void mouseDragged(MouseEvent e) {
    }

    Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }

    void center(Graphics2D g, String s, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(s, (GalaxyDefender.W - fm.stringWidth(s)) / 2, y);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        stars.draw(g2);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        boolean ocean = Theme.isOcean();
        String heading = Theme.pick("SELECT CHAPTER", "SELECT DEPTH ZONE");
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 34));
        g2.setColor(ocean ? new Color(6, 35, 65) : new Color(20, 25, 75));
        center(g2, heading, 65);
        g2.setPaint(ocean
                ? new GradientPaint(0, 35, new Color(180, 255, 250), 0, 62, new Color(40, 185, 225))
                : new GradientPaint(0, 35, new Color(255, 235, 120), 0, 62, new Color(255, 130, 40)));
        center(g2, heading, 62);

        String diffName = difficulty == 0 ? "EASY" : (difficulty == 1 ? "NORMAL" : (difficulty == 2 ? "HARD" : "INSANE"));
        String pTag = playerCount == 2 ? "2P CO-OP" : "1P SOLO";
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        g2.setColor(gray);
        center(g2, "CAMPAIGN (" + pTag + ")  -  " + diffName, 90);

        int bob = (int) (Math.sin(tick / 20.0) * 4);

        for (int i = 0; i < 4; i++) {
            Chapter c = Chapter.ALL[i];
            Color cc = c.getColor();
            Rectangle r = cards[i];
            boolean open = isOpen(i);
            boolean cleared = i + 1 < unlocked;
            Polygon p = PixelButton.chamfer(r.x, r.y, r.width, r.height, 14);

            if (i == selected) {
                g2.setColor(alpha(cc, 50));
            } else if (i == hover && open) {
                g2.setColor(ocean ? alpha(aqua, 35) : new Color(255, 255, 255, 22));
            } else {
                g2.setColor(ocean ? new Color(4, 31, 50, 210) : new Color(10, 14, 36, 210));
            }
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.fillPolygon(p);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            if (i == selected) {
                g2.setStroke(new BasicStroke(3));
                g2.setColor(cc);
            } else if (open) {
                g2.setStroke(new BasicStroke(2));
                g2.setColor(cc.darker());
            } else {
                g2.setStroke(new BasicStroke(2));
                g2.setColor(ocean ? new Color(40, 90, 110) : new Color(50, 55, 80));
            }
            g2.drawPolygon(p);
            g2.setStroke(new BasicStroke(1));

            g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 40));
            g2.setColor(open ? cc : (ocean ? dim : new Color(60, 65, 95)));
            g2.drawString("0" + (i + 1), r.x + 22, r.y + 68);

            g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 22));
            g2.setColor(open ? Color.WHITE : dim);
            g2.drawString(c.getTitle(), r.x + 110, r.y + 38);

            g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            if (open) {
                g2.setColor(gray);
                g2.drawString(c.getStory(), r.x + 110, r.y + 60);
            } else {
                g2.setColor(dim);
                g2.drawString("Clear chapter " + i + " to unlock", r.x + 110, r.y + 60);
            }

            g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
            if (open) {
                g2.setColor(ocean ? new Color(255, 150, 145) : new Color(255, 110, 90));
                g2.drawString("BOSS: " + c.getBossName(), r.x + 110, r.y + 86);
            } else {
                g2.setColor(dim);
                g2.drawString("BOSS: ???", r.x + 110, r.y + 86);
            }

            String tag = cleared ? "CLEARED" : (!open ? "LOCKED" : "NEW");
            Color tagColor = cleared ? clearedColor : (!open ? dim : newColor);
            g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
            g2.setColor(tagColor);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(tag, r.x + r.width - 18 - fm.stringWidth(tag), r.y + 22);

            BufferedImage img = open ? Sprites.getBoss(c.bossType) : Sprites.getBossWhite(c.bossType);
            int tw = img.getWidth() * 6 / 10;
            int th = img.getHeight() * 6 / 10;
            int ty = r.y + (r.height - th) / 2 + 10 + (i == selected ? bob : 0);
            Composite old = g2.getComposite();
            if (!open) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.12f));
            }
            g2.drawImage(img, r.x + r.width - tw - 24, ty, tw, th, null);
            g2.setComposite(old);
        }

        g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        g2.setColor(ocean ? gray : new Color(150, 150, 190));
        center(g2, "UP/DOWN: select   ENTER: continue   ESC: back", 700);

        KeyCombo.drawToast(g2);
        Toolkit.getDefaultToolkit().sync();
    }
}
