package proje;

import java.io.File;
import java.io.PrintWriter;
import java.util.Scanner;

public class Progress {

    static String FILE = "progress.txt";
    static boolean loaded = false;
    static int unlockedChapters = 1;
    static boolean fifthShipUnlocked = false;

    static void ensureLoaded() {
        if (loaded) {
            return;
        }
        loaded = true;
        try {
            File file = new File(FILE);
            if (!file.exists()) {
                return;
            }
            Scanner scanner = new Scanner(file);
            if (scanner.hasNextInt()) {
                unlockedChapters = scanner.nextInt();
            }
            if (scanner.hasNextInt()) {
                fifthShipUnlocked = scanner.nextInt() == 1;
            }
            scanner.close();
        } catch (Exception e) {
        }
        if (unlockedChapters < 1) {
            unlockedChapters = 1;
        }
        if (unlockedChapters > 5) {
            unlockedChapters = 5;
        }
        if (unlockedChapters >= 5) {
            fifthShipUnlocked = true;
        }
    }

    static void saveAll() {
        try {
            PrintWriter writer = new PrintWriter(FILE);
            writer.println(unlockedChapters);
            writer.println(fifthShipUnlocked ? 1 : 0);
            writer.close();
        } catch (Exception e) {
            System.out.println("Ilerleme kaydedilemedi");
        }
    }

    public static int getUnlocked() {
        ensureLoaded();
        return unlockedChapters;
    }

    public static void unlock(int n) {
        ensureLoaded();
        if (n > 5) {
            n = 5;
        }
        boolean changed = false;
        if (n > unlockedChapters) {
            unlockedChapters = n;
            changed = true;
        }
        if (n >= 5 && !fifthShipUnlocked) {
            fifthShipUnlocked = true;
            changed = true;
        }
        if (changed) {
            saveAll();
        }
    }

    public static boolean isShipUnlocked(int shipIndex) {
        ensureLoaded();
        if (shipIndex < 4) {
            return true;
        }
        return fifthShipUnlocked || unlockedChapters >= 5;
    }

    public static void unlockFifthShip() {
        ensureLoaded();
        if (!fifthShipUnlocked) {
            fifthShipUnlocked = true;
            saveAll();
        }
    }
}
