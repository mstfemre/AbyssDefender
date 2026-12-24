package proje;

import java.awt.CardLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Programin giris noktasi. Pencereyi acar ve ekranlar (menu, hangar, oyun, duello) arasinda gecis yapar. */
public class AbyssDefender extends JFrame {

    public static final int SCREEN_WIDTH = 640;
    public static final int SCREEN_HEIGHT = 720;
    public static boolean WEB = false;
    public static boolean TOUCH = false;

    CardLayout cards = new CardLayout();
    JPanel root = new JPanel(cards);
    MenuPanel menu;
    HangarPanel hangar;
    ChapterPanel chapters;
    GamePanel game;
    DuelPanel duel;
    int shipIndex = 0;
    int ship2Index = 1;
    int playerCount = 1;
    String screen = "menu";
    KeyCombo combo;

    public AbyssDefender() {
        Progress.getUnlocked();
        setTitle("Abyss Defender");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        if (WEB) {
            setUndecorated(true);
        }
        Sound.init();

        menu = new MenuPanel(this);
        root.add(menu, "menu");
        add(root);
        combo = new KeyCombo(this);

        if (WEB) {
            System.out.println("ABYSS_BOOT 3");
        }
        pack();
        setLocationRelativeTo(null);
        if (WEB) {
            setLocation(0, 0);
        }
        setVisible(true);
        menu.timer.start();
        menu.requestFocusInWindow();
        Sound.music("menu");
        if (!WEB) {
            Gamepad.init(this);
        }
    }

    HangarPanel hangar() {
        if (hangar == null) {
            hangar = new HangarPanel(this);
            root.add(hangar, "hangar");
        }
        return hangar;
    }

    ChapterPanel chapters() {
        if (chapters == null) {
            chapters = new ChapterPanel(this);
            root.add(chapters, "chapters");
        }
        return chapters;
    }

    GamePanel game() {
        if (game == null) {
            game = new GamePanel(this);
            root.add(game, "game");
        }
        return game;
    }

    DuelPanel duel() {
        if (duel == null) {
            duel = new DuelPanel(this);
            root.add(duel, "duel");
        }
        return duel;
    }

    void stopScreens() {
        menu.timer.stop();
        if (hangar != null) {
            hangar.timer.stop();
        }
        if (chapters != null) {
            chapters.timer.stop();
        }
        if (game != null) {
            game.stop();
        }
        if (duel != null) {
            duel.stop();
        }
    }

    public void openChapters(int difficulty, int players) {
        this.playerCount = players;
        stopScreens();
        chapters().open(difficulty, players);
        Sound.music("menu");
        screen = "chapters";
        cards.show(root, "chapters");
        chapters().requestFocusInWindow();
    }

    public void openHangar(int mode, int difficulty, int chapter, int players) {
        this.playerCount = players;
        stopScreens();
        int effPlayers = mode == DuelPanel.DUEL_MODE ? 2 : players;
        hangar().open(mode, difficulty, shipIndex, ship2Index, effPlayers, chapter);
        Sound.music("menu");
        screen = "hangar";
        cards.show(root, "hangar");
        hangar().requestFocusInWindow();
    }

    public void startGame(int mode, int difficulty, int shipOne, int shipTwo, int players, int chapter) {
        shipIndex = shipOne;
        ship2Index = shipTwo;
        Sound.play("launch");
        stopScreens();
        if (mode == DuelPanel.DUEL_MODE) {
            screen = "duel";
            duel();
            cards.show(root, "duel");
            duel.start(shipOne, shipTwo);
            duel.requestFocusInWindow();
            return;
        }
        playerCount = players;
        screen = "game";
        game();
        cards.show(root, "game");
        game.start(mode, difficulty, shipOne, shipTwo, players, chapter);
        game.requestFocusInWindow();
    }

    public void showMenu() {
        stopScreens();
        menu.refresh();
        Sound.music("menu");
        screen = "menu";
        cards.show(root, "menu");
        menu.timer.start();
        menu.requestFocusInWindow();
    }

    public static void main(String[] args) {
        for (String a : args) {
            if (a.equals("--web")) {
                WEB = true;
                HighScore.FILE = "/files/highscore.txt";
                Progress.FILE = "/files/progress.txt";
            }
            if (a.equals("--touch")) {
                TOUCH = true;
                GamePanel.autoFire = true;
            }
        }
        if (WEB) {
            System.out.println("ABYSS_BOOT 2");
        }
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new AbyssDefender();
            }
        });
    }
}
