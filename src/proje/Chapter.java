package proje;

import java.awt.Color;

public class Chapter {

    // Wave haritasindaki karakterlerin anlamlari:
    // '.' = Bosluk
    // '0' = Konuma Nisan Alan Denizanasi
    // '1','2' = Duz Ates Eden Basit Denizanasi
    // '3' = Dalis Yapan Yengec
    // '4' = Tank (Yuksek Canli Kaplumbaga)
    // '5' = 3'lu Ates Eden Fener Baligi
    // '6' = Yari Tank + Olunce Etrafa Mermi Sacan Kirpi Baligi
    // '7' = Gudumlu Mermi Atan Elektrikli Vatoz

    String title;
    String story;
    String bossName;
    Color color;
    double speed;
    int bossType;
    String[][] waves;

    public static Chapter[] ALL = new Chapter[4];

    public String getTitle() {
        return title;
    }

    public String getStory() {
        return story;
    }

    public String getBossName() {
        return bossName;
    }

    public Color getColor() {
        return color;
    }

    static {
        Chapter c = new Chapter();
        c.title = "CORAL REEF";
        c.story = "Giant claws stir beneath the shallow reef.";
        c.bossName = "KING CLAW";
        c.bossType = Boss.MOTHERSHIP;
        c.color = new Color(65, 225, 220);
        c.speed = 0.7;
        c.waves = new String[][]{
            {"00000000", "11111111", "11111111", "22222222"},
            {"00000000", "11111111", "22222222", "22222222"},
            {"..3333..", "00000000", "11111111", "22222222"}
        };
        ALL[0] = c;

        c = new Chapter();
        c.title = "VENOM CURRENT";
        c.story = "Toxic jellyfish blooms choke the currents.";
        c.bossName = "JELLY QUEEN";
        c.bossType = Boss.QUEEN;
        c.color = new Color(245, 95, 185);
        c.speed = 0.8;
        c.waves = new String[][]{
            {"33333333", "11111111", "22222222"},
            {"3.7..7.3", "5.5..5.5", "33333333", "22222222"},
            {"55555555", "7.3333.7", "33333333", "11111111"}
        };
        ALL[1] = c;

        c = new Chapter();
        c.title = "SUNKEN TRENCH";
        c.story = "Armored beasts prowl the shipwreck graveyard.";
        c.bossName = "IRON JAW";
        c.bossType = Boss.FORTRESS;
        c.color = new Color(110, 210, 155);
        c.speed = 0.75;
        c.waves = new String[][]{
            {"44444444", "11111111", "22222222"},
            {"55577555", "6.4444.6", "44444444", "22222222"},
            {"44.66.44", "73333337", "55555555", "44444444"}
        };
        ALL[2] = c;

        c = new Chapter();
        c.title = "DARK ABYSS";
        c.story = "Eight ancient arms rise from the pitch-black deep.";
        c.bossName = "THE KRAKEN";
        c.bossType = Boss.EYE;
        c.color = new Color(165, 90, 245);
        c.speed = 0.95;
        c.waves = new String[][]{
            {"33377333", "55555555", "44666644", "33333333"},
            {"53735373", "44444444", "63333336", "55555555"},
            {"44444444", "55677655", "33333333", "33333333", "44444444"}
        };
        ALL[3] = c;
    }
}
