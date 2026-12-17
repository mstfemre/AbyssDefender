package proje;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.Polygon;
import java.awt.event.KeyEvent;

public class KeyCombo implements KeyEventDispatcher {

    static boolean guard = false;
    static boolean used = false;
    static String toast = "";
    static long toastTime = 0;
    static Font font = new Font(Font.MONOSPACED, Font.BOLD, 16);

    static int[] SEQ = {38, 38, 40, 40, 37, 39, 37, 39, 66, 65};
    static int[] CODES = {74459666, 72786632, 66891760, 63289349, 70945108};

    GalaxyDefender frame;
    String typed = "";
    int[] history = new int[10];

    public KeyCombo(GalaxyDefender frame) {
        this.frame = frame;
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(this);
    }

    public boolean dispatchKeyEvent(KeyEvent e) {
        if (e.getID() != KeyEvent.KEY_PRESSED) {
            return false;
        }
        int k = e.getKeyCode();
        for (int i = 0; i < 9; i++) {
            history[i] = history[i + 1];
        }
        history[9] = k;
        boolean match = true;
        for (int i = 0; i < 10; i++) {
            if (history[i] != SEQ[i]) {
                match = false;
            }
        }
        if (match) {
            history = new int[10];
            unlockAll();
        }

        if (k >= KeyEvent.VK_A && k <= KeyEvent.VK_Z) {
            typed = typed + (char) k;
            if (typed.length() > 5) {
                typed = typed.substring(typed.length() - 5);
            }
            int h = typed.hashCode();
            if (h == CODES[0]) {
                typed = "";
                toggleGuard();
            } else if (h == CODES[1]) {
                typed = "";
                refill();
            } else if (h == CODES[2]) {
                typed = "";
                skip();
            } else if (h == CODES[3]) {
                typed = "";
                bomb();
            } else if (h == CODES[4]) {
                typed = "";
                boost();
            }
        }
        return false;
    }

    boolean inGame() {
        if (frame.game == null) {
            return false;
        }
        GamePanel g = frame.game;
        return frame.screen.equals("game") && g.hasPlayers() && !g.gameOver && !g.chapterClear && !g.paused && !g.levelUpActive;
    }

    void toggleGuard() {
        guard = !guard;
        if (guard) {
            used = true;
            show("GOD MODE ON");
        } else {
            show("GOD MODE OFF");
        }
    }

    void refill() {
        if (!inGame()) {
            return;
        }
        for (Player p : frame.game.players) {
            p.downed = false;
            p.reviveProgress = 0;
            p.hp = p.maxHp;
            p.displayHp = p.maxHp;
            p.hitShieldCharges = 3;
        }
        used = true;
        show("FULL HP & 3-HIT SHIELD");
    }

    void skip() {
        if (!inGame() || frame.game.mode != GamePanel.CLASSIC) {
            return;
        }
        if (frame.game.skipToBoss()) {
            used = true;
            show("SKIP TO BOSS");
        }
    }

    void bomb() {
        if (!inGame()) {
            return;
        }
        frame.game.megaBomb();
        used = true;
        show(Theme.pick("PULSE BOMB", "DEPTH BLAST"));
    }

    void boost() {
        if (!inGame()) {
            return;
        }
        for (Player p : frame.game.players) {
            p.multiShotTime = 600;
            p.fastBulletTime = 600;
            p.speedBootTime = 600;
            p.halfShieldTime = 600;
            p.hitShieldCharges = 3;
            p.magnetTime = 600;
            p.eCooldown = 0;
            p.qCooldown = 0;
        }
        used = true;
        show("ALL POWER-UPS STACKED");
    }

    void unlockAll() {
        Progress.unlock(5);
        Progress.unlockFifthShip();
        if (frame.chapters != null) {
            frame.chapters.unlocked = Progress.getUnlocked();
        }
        frame.repaint();
        show("ALL CHAPTERS & 5TH SHIP UNLOCKED");
    }

    static void show(String s) {
        toast = s;
        toastTime = System.currentTimeMillis();
        Sound.play("oneup");
    }

    public static void drawToast(Graphics2D g) {
        drawToast(g, 120);
    }

    public static void drawToast(Graphics2D g, int y) {
        long age = System.currentTimeMillis() - toastTime;
        if (toast.length() == 0 || age > 2500) {
            return;
        }
        int a = 255;
        if (age > 2000) {
            a = (int) (255 * (2500 - age) / 500.0);
        }
        g.setFont(font);
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(toast) + 40;
        int x = (GalaxyDefender.W - w) / 2;
        Polygon p = PixelButton.chamfer(x, y, w, 36, 8);
        g.setColor(new Color(40, 25, 0, a * 85 / 100));
        g.fillPolygon(p);
        g.setStroke(new BasicStroke(2));
        g.setColor(new Color(255, 210, 70, a));
        g.drawPolygon(p);
        g.setStroke(new BasicStroke(1));
        g.drawString(toast, x + 20, y + 24);
    }
}
