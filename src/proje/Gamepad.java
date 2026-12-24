package proje;

import java.awt.Component;
import java.awt.KeyboardFocusManager;
import java.awt.event.KeyEvent;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;

/**
 * Oyun kolunu Linux'un /dev/input/js* dosyalarindan okur ve klavye tuslarina cevirir.
 * Ilk kol 1. oyuncu, ikinci kol 2. oyuncudur. Kol oyun acikken de takilip cikarilabilir.
 */
public class Gamepad implements Runnable {

    static final int UP = 0, DOWN = 1, LEFT = 2, RIGHT = 3, FIRE = 4, SKILL_E = 5, SKILL_Q = 6, START = 7;
    static final int[][] KEYS = {
        {KeyEvent.VK_W, KeyEvent.VK_S, KeyEvent.VK_A, KeyEvent.VK_D, KeyEvent.VK_SPACE, KeyEvent.VK_E, KeyEvent.VK_Q, KeyEvent.VK_ESCAPE},
        {KeyEvent.VK_UP, KeyEvent.VK_DOWN, KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT, KeyEvent.VK_ENTER, KeyEvent.VK_K, KeyEvent.VK_L, KeyEvent.VK_ESCAPE}
    };
    static final double SLOPE = Math.tan(Math.PI / 8);

    static final Gamepad[] SLOTS = new Gamepad[2];

    AbyssDefender frame;
    int slot;
    int device;
    int[] buttonCodes = new int[0];
    int[] axisCodes = new int[0];
    boolean[] buttons = new boolean[0x300];
    int[] axes = new int[64];
    boolean hasGas;
    int[] heldKeys = new int[8];

    Gamepad(AbyssDefender frame, int slot, int device) {
        this.frame = frame;
        this.slot = slot;
        this.device = device;
    }

    // Yeni takilan kollari arka planda arar.
    public static void init(final AbyssDefender frame) {
        if (!System.getProperty("os.name").toLowerCase().contains("linux")) {
            return;
        }
        Thread scanner = new Thread(new Runnable() {
            public void run() {
                while (true) {
                    for (int device = 0; device < 8; device++) {
                        connect(frame, device);
                    }
                    try {
                        Thread.sleep(1500);
                    } catch (InterruptedException e) {
                        return;
                    }
                }
            }
        }, "gamepad-scan");
        scanner.setDaemon(true);
        scanner.start();
    }

    static synchronized void connect(AbyssDefender frame, int device) {
        if (!new File("/dev/input/js" + device).canRead()) {
            return;
        }
        int free = -1;
        for (int i = SLOTS.length - 1; i >= 0; i--) {
            if (SLOTS[i] == null) {
                free = i;
            } else if (SLOTS[i].device == device) {
                return;
            }
        }
        if (free < 0) {
            return;
        }
        Gamepad pad = new Gamepad(frame, free, device);
        String info = "/sys/class/input/js" + device + "/device/capabilities/";
        try {
            pad.setLayout(readBits(info + "key"), readBits(info + "abs"));
        } catch (IOException | NumberFormatException e) {
            return;
        }
        // Klavye ve fareler de js dosyasi acabilir; A tusu (0x130) olmayan aygit oyun kolu degildir.
        if (!contains(pad.buttonCodes, 0x130)) {
            return;
        }
        SLOTS[free] = pad;
        Thread reader = new Thread(pad, "gamepad-" + (free + 1));
        reader.setDaemon(true);
        reader.start();
    }

    static synchronized void disconnect(Gamepad pad) {
        SLOTS[pad.slot] = null;
    }

    static boolean contains(int[] codes, int code) {
        for (int c : codes) {
            if (c == code) {
                return true;
            }
        }
        return false;
    }

    // Aygitin destekledigi tus/eksen kodlarini verir. Dosyada en anlamli 64 bit en basta yazar.
    static List<Integer> readBits(String path) throws IOException {
        String[] words = new String(Files.readAllBytes(new File(path).toPath()), "US-ASCII").trim().split("\\s+");
        List<Integer> codes = new ArrayList<Integer>();
        for (int i = 0; i < words.length; i++) {
            long word = Long.parseUnsignedLong(words[words.length - 1 - i], 16);
            for (int bit = 0; bit < 64; bit++) {
                if ((word >>> bit & 1) != 0) {
                    codes.add(i * 64 + bit);
                }
            }
        }
        return codes;
    }

    // Surucu tuslari 0x120'den baslayarak, 0x100-0x11f arasini ise en sona koyarak numaralar.
    void setLayout(List<Integer> keys, List<Integer> absolutes) {
        List<Integer> ordered = new ArrayList<Integer>();
        for (int code : keys) {
            if (code >= 0x120) {
                ordered.add(code);
            }
        }
        for (int code : keys) {
            if (code >= 0x100 && code < 0x120) {
                ordered.add(code);
            }
        }
        buttonCodes = toArray(ordered);
        axisCodes = toArray(absolutes);
        hasGas = contains(axisCodes, 9);
    }

    static int[] toArray(List<Integer> list) {
        int[] array = new int[list.size()];
        for (int i = 0; i < array.length; i++) {
            array[i] = list.get(i);
        }
        return array;
    }

    public void run() {
        try (InputStream input = new FileInputStream("/dev/input/js" + device)) {
            read(input);
        } catch (IOException e) {
            // Kol cikarildi.
        }
        sync(new boolean[8]);
        disconnect(this);
    }

    // Her olay 8 bayttir: zaman (4), deger (2), tur (1), numara (1).
    void read(InputStream input) throws IOException {
        DataInputStream data = new DataInputStream(input);
        byte[] event = new byte[8];
        while (true) {
            data.readFully(event);
            int value = (short) ((event[4] & 0xff) | event[5] << 8);
            int type = event[6] & 0x7f;
            int number = event[7] & 0xff;
            if (type == 1 && number < buttonCodes.length && buttonCodes[number] < buttons.length) {
                buttons[buttonCodes[number]] = value != 0;
            } else if (type == 2 && number < axisCodes.length && axisCodes[number] < axes.length) {
                axes[axisCodes[number]] = value;
            }
            sync(actions());
        }
    }

    boolean[] actions() {
        boolean[] on = new boolean[8];
        double stickX = axes[0] / 32767.0;
        double stickY = axes[1] / 32767.0;
        if (Math.hypot(stickX, stickY) > 0.4) {
            // Sekiz esit yon: caprazda iki yon birden basili sayilir.
            if (Math.abs(stickX) > Math.abs(stickY) * SLOPE) {
                on[stickX < 0 ? LEFT : RIGHT] = true;
            }
            if (Math.abs(stickY) > Math.abs(stickX) * SLOPE) {
                on[stickY < 0 ? UP : DOWN] = true;
            }
        }
        on[UP] |= axes[17] < -16000 || buttons[0x220];
        on[DOWN] |= axes[17] > 16000 || buttons[0x221];
        on[LEFT] |= axes[16] < -16000 || buttons[0x222];
        on[RIGHT] |= axes[16] > 16000 || buttons[0x223];
        on[FIRE] = buttons[0x130] || buttons[0x139] || axes[hasGas ? 9 : 5] > 3000;
        on[SKILL_E] = buttons[0x133] || buttons[0x134] || buttons[0x136];
        on[SKILL_Q] = buttons[0x131] || buttons[0x137];
        on[START] = buttons[0x13b];
        return on;
    }

    void sync(final boolean[] on) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                apply(on);
            }
        });
    }

    void apply(boolean[] on) {
        for (int i = 0; i < on.length; i++) {
            if (!on[i] && heldKeys[i] != 0) {
                send(KeyEvent.KEY_RELEASED, heldKeys[i]);
                heldKeys[i] = 0;
            }
        }
        for (int i = 0; i < on.length; i++) {
            if (on[i] && heldKeys[i] == 0) {
                boolean playing = frame.screen.equals("game") || frame.screen.equals("duel");
                // Menulerde B geri gider.
                int keyCode = i == SKILL_Q && !playing ? KeyEvent.VK_ESCAPE : KEYS[slot][i];
                heldKeys[i] = keyCode;
                send(KeyEvent.KEY_PRESSED, keyCode);
            }
        }
    }

    // Pencere odakta degilse odakli bilesen yoktur ve tus gonderilmez.
    void send(int id, int keyCode) {
        Component target = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        if (target != null) {
            target.dispatchEvent(new KeyEvent(target, id, System.currentTimeMillis(), 0, keyCode, KeyEvent.CHAR_UNDEFINED));
        }
    }
}
