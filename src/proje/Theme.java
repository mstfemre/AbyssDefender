package proje;

public class Theme {

    public static final int SPACE = 0;
    public static final int OCEAN = 1;

    public static int current = OCEAN;

    public static boolean isOcean() {
        return current == OCEAN;
    }

    public static void toggle() {
        if (current == SPACE) {
            current = OCEAN;
        } else {
            current = SPACE;
        }
        Progress.saveTheme(current);
    }

    public static String pick(String space, String ocean) {
        return current == OCEAN ? ocean : space;
    }

    public static String gameTitleTop() {
        return pick("GALAXY", "ABYSS");
    }

    public static String gameTitleBottom() {
        return "DEFENDER";
    }

    public static String windowTitle() {
        return pick("Galaxy Defender", "Abyss Defender");
    }
}
