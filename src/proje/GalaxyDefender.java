package proje;

import java.awt.CardLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class GalaxyDefender extends JFrame {

    public static final int W = 640;
    public static final int H = 720;
    public static boolean WEB = false;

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

    public GalaxyDefender() {
        Progress.getUnlocked();
        setTitle(Theme.windowTitle());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        if (WEB) {
            setUndecorated(true);
        }
        Sound.init();

        menu = new MenuPanel(this);
        hangar = new HangarPanel(this);
        chapters = new ChapterPanel(this);
        game = new GamePanel(this);
        duel = new DuelPanel(this);
        root.add(menu, "menu");
        root.add(hangar, "hangar");
        root.add(chapters, "chapters");
        root.add(game, "game");
        root.add(duel, "duel");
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
    }

    public void refreshThemeTitle() {
        setTitle(Theme.windowTitle());
    }

    public void openChapters(int difficulty, int players) {
        this.playerCount = players;
        menu.timer.stop();
        hangar.timer.stop();
        duel.stop();
        chapters.open(difficulty, players);
        Sound.music("menu");
        screen = "chapters";
        cards.show(root, "chapters");
        chapters.requestFocusInWindow();
    }

    public void openHangar(int mode, int difficulty, int chapter, int players) {
        this.playerCount = players;
        menu.timer.stop();
        chapters.timer.stop();
        duel.stop();
        int effPlayers = mode == DuelPanel.DUEL_MODE ? 2 : players;
        hangar.open(mode, difficulty, shipIndex, ship2Index, effPlayers, chapter);
        Sound.music("menu");
        screen = "hangar";
        cards.show(root, "hangar");
        hangar.requestFocusInWindow();
    }

    public void startGame(int mode, int difficulty, int s1, int s2, int players, int chapter) {
        shipIndex = s1;
        ship2Index = s2;
        Sound.play("launch");
        hangar.timer.stop();
        if (mode == DuelPanel.DUEL_MODE) {
            screen = "duel";
            cards.show(root, "duel");
            duel.start(s1, s2);
            duel.requestFocusInWindow();
            return;
        }
        playerCount = players;
        screen = "game";
        cards.show(root, "game");
        game.start(mode, difficulty, s1, s2, players, chapter);
        game.requestFocusInWindow();
    }

    public void showMenu() {
        game.stop();
        duel.stop();
        hangar.timer.stop();
        chapters.timer.stop();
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
        }
        if (WEB) {
            System.out.println("ABYSS_BOOT 2");
        }
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new GalaxyDefender();
            }
        });
    }
}
