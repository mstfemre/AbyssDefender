package proje;

import java.io.File;
import java.io.PrintWriter;
import java.util.Scanner;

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
            File f = new File(FILE);
            if (!f.exists()) {
                return;
            }
            Scanner sc = new Scanner(f);
            if (sc.hasNextInt()) {
                unlockedChapters = sc.nextInt();
            }
            if (sc.hasNextInt()) {
                sc.nextInt();
            }
            if (sc.hasNextInt()) {
                fifthShipUnlocked = sc.nextInt() == 1;
            }
            sc.close();
        } catch (Exception e) {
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
            PrintWriter pw = new PrintWriter(FILE);
            pw.println(unlockedChapters);
            pw.println(1);
            pw.println(fifthShipUnlocked ? 1 : 0);
            pw.close();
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
        if (n > CAMPAIGN_COMPLETE) {
            n = CAMPAIGN_COMPLETE;
        }
        boolean changed = false;
        if (n > unlockedChapters) {
            unlockedChapters = n;
            changed = true;
        }
        if (n >= CAMPAIGN_COMPLETE && !fifthShipUnlocked) {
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
