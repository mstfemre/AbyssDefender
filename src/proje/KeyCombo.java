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

/** Gizli tus kombinasyonu (hile) ve ekrandaki kisa bildirim. */
public class KeyCombo implements KeyEventDispatcher {

    static boolean guard = false;
    static boolean used = false;
    static String toast = "";
    static long toastTime = 0;
    static Font font = new Font(Font.MONOSPACED, Font.BOLD, 16);

    static int[] SECRET_SEQUENCE = {38, 38, 40, 40, 37, 39, 37, 39, 66, 65};
    static int[] CODES = {74459666, 72786632, 66891760, 63289349, 70945108};

    AbyssDefender frame;
    String typed = "";
    int[] history = new int[10];

    public KeyCombo(AbyssDefender frame) {
        this.frame = frame;
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(this);
    }

    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getID() != KeyEvent.KEY_PRESSED) {
            return false;
        }
        int keyCode = event.getKeyCode();
        for (int i = 0; i < 9; i++) {
            history[i] = history[i + 1];
        }
        history[9] = keyCode;
        boolean match = true;
        for (int i = 0; i < 10; i++) {
            if (history[i] != SECRET_SEQUENCE[i]) {
                match = false;
            }
        }
        if (match) {
            history = new int[10];
            unlockAll();
        }

        if (keyCode >= KeyEvent.VK_A && keyCode <= KeyEvent.VK_Z) {
            typed = typed + (char) keyCode;
            if (typed.length() > 5) {
                typed = typed.substring(typed.length() - 5);
            }
            int hash = typed.hashCode();
            if (hash == CODES[0]) {
                typed = "";
                toggleGuard();
            } else if (hash == CODES[1]) {
                typed = "";
                refill();
            } else if (hash == CODES[2]) {
                typed = "";
                skip();
            } else if (hash == CODES[3]) {
                typed = "";
                bomb();
            } else if (hash == CODES[4]) {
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
        GamePanel game = frame.game;
        return frame.screen.equals("game") && game.hasPlayers() && !game.gameOver && !game.chapterClear && !game.paused && !game.levelUpActive;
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
        for (Player player : frame.game.players) {
            player.downed = false;
            player.reviveProgress = 0;
            player.health = player.maxHp;
            player.displayHp = player.maxHp;
            player.hitShieldCharges = 3;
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
        show("DEPTH BLAST");
    }

    void boost() {
        if (!inGame()) {
            return;
        }
        for (Player player : frame.game.players) {
            player.multiShotTime = 600;
            player.fastBulletTime = 600;
            player.speedBootTime = 600;
            player.halfShieldTime = 600;
            player.hitShieldCharges = 3;
            player.magnetTime = 600;
            player.eCooldown = 0;
            player.qCooldown = 0;
        }
        used = true;
        show("ALL POWER-UPS STACKED");
    }

    void unlockAll() {
        Progress.unlock(Progress.CAMPAIGN_COMPLETE);
        Progress.unlockFifthShip();
        if (frame.chapters != null) {
            frame.chapters.unlocked = Progress.getUnlocked();
        }
        frame.repaint();
        show("ALL CHAPTERS & 5TH SHIP UNLOCKED");
    }

    static void show(String message) {
        toast = message;
        toastTime = System.currentTimeMillis();
        Sound.play("oneup");
    }

    public static void drawToast(Graphics2D graphics) {
        drawToast(graphics, 120);
    }

    public static void drawToast(Graphics2D graphics, int drawY) {
        long age = System.currentTimeMillis() - toastTime;
        if (toast.length() == 0 || age > 2500) {
            return;
        }
        int alpha = 255;
        if (age > 2000) {
            alpha = (int) (255 * (2500 - age) / 500.0);
        }
        graphics.setFont(font);
        FontMetrics fontMetrics = graphics.getFontMetrics();
        int textWidth = fontMetrics.stringWidth(toast) + 40;
        int drawX = (AbyssDefender.SCREEN_WIDTH - textWidth) / 2;
        Polygon outline = PixelButton.chamfer(drawX, drawY, textWidth, 36, 8);
        graphics.setColor(new Color(40, 25, 0, alpha * 85 / 100));
        graphics.fillPolygon(outline);
        graphics.setStroke(new BasicStroke(2));
        graphics.setColor(new Color(255, 210, 70, alpha));
        graphics.drawPolygon(outline);
        graphics.setStroke(new BasicStroke(1));
        graphics.drawString(toast, drawX + 20, drawY + 24);
    }
}
