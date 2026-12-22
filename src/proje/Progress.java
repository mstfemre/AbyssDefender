package proje;

import java.io.File;
import java.io.PrintWriter;
import java.util.Scanner;

/** Acilan bolumleri dosyaya kaydeder. */
public class Progress {

    static final int CAMPAIGN_COMPLETE = Chapter.ALL.length + 1;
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
            File saveFile = new File(FILE);
            if (!saveFile.exists()) {
                return;
            }
            Scanner scanner = new Scanner(saveFile);
            if (scanner.hasNextInt()) {
                unlockedChapters = scanner.nextInt();
            }
            if (scanner.hasNextInt()) {
                scanner.nextInt();
            }
            if (scanner.hasNextInt()) {
                fifthShipUnlocked = scanner.nextInt() == 1;
            }
            scanner.close();
        } catch (Exception error) {
        }
        if (unlockedChapters < 1) {
            unlockedChapters = 1;
        }
        if (unlockedChapters > CAMPAIGN_COMPLETE) {
            unlockedChapters = CAMPAIGN_COMPLETE;
        }
        if (unlockedChapters >= CAMPAIGN_COMPLETE) {
            fifthShipUnlocked = true;
        }
    }

    static void saveAll() {
        try {
            PrintWriter writer = new PrintWriter(FILE);
            writer.println(unlockedChapters);
            writer.println(1);
            writer.println(fifthShipUnlocked ? 1 : 0);
            writer.close();
        } catch (Exception error) {
            System.out.println("Ilerleme kaydedilemedi");
        }
    }

    public static int getUnlocked() {
        ensureLoaded();
        return unlockedChapters;
    }

    public static void unlock(int chapterNumber) {
        ensureLoaded();
        if (chapterNumber > CAMPAIGN_COMPLETE) {
            chapterNumber = CAMPAIGN_COMPLETE;
        }
        boolean changed = false;
        if (chapterNumber > unlockedChapters) {
            unlockedChapters = chapterNumber;
            changed = true;
        }
        if (chapterNumber >= CAMPAIGN_COMPLETE && !fifthShipUnlocked) {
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
        return fifthShipUnlocked || unlockedChapters >= CAMPAIGN_COMPLETE;
    }

    public static void unlockFifthShip() {
        ensureLoaded();
        if (!fifthShipUnlocked) {
            fifthShipUnlocked = true;
            saveAll();
        }
    }
}
