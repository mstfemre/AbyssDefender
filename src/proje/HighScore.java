package proje;

import java.io.File;
import java.io.PrintWriter;
import java.util.Scanner;

/** En yuksek skorlari dosyaya kaydeder ve okur. */
public class HighScore {

    static String FILE = "highscore.txt";

    public static int get(int mode) {
        int[] scores = load();
        return scores[mode - 1];
    }

    public static void save(int mode, int score) {
        int[] scores = load();
        scores[mode - 1] = score;
        try {
            PrintWriter writer = new PrintWriter(FILE);
            writer.println(scores[0]);
            writer.println(scores[1]);
            writer.close();
        } catch (Exception error) {
            System.out.println("Skor kaydedilemedi");
        }
    }

    static int[] load() {
        int[] scores = new int[2];
        try {
            Scanner scanner = new Scanner(new File(FILE));
            if (scanner.hasNextInt()) {
                scores[0] = scanner.nextInt();
            }
            if (scanner.hasNextInt()) {
                scores[1] = scanner.nextInt();
            }
            scanner.close();
        } catch (Exception error) {
        }
        return scores;
    }
}
