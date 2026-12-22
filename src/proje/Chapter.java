package proje;

import java.awt.Color;

/** Bir hikaye bolumunun verileri. */
public class Chapter {

    String oceanTitle;
    String oceanStory;
    String oceanBoss;
    Color oceanColor;
    double speed;
    int bossType;
    String[][] waves;

    public static Chapter[] ALL = new Chapter[5];

    public String getTitle() {
        return oceanTitle;
    }

    public String getStory() {
        return oceanStory;
    }

    public String getBossName() {
        return oceanBoss;
    }

    public Color getColor() {
        return oceanColor;
    }

    static {
        Chapter c = new Chapter();
        c.oceanTitle = "CORAL REEF";
        c.oceanStory = "Giant claws stir beneath the shallow reef.";
        c.oceanBoss = "KING CLAW";
        c.bossType = Boss.MOTHERSHIP;
        c.oceanColor = new Color(65, 225, 220);
        c.speed = 0.7;
        c.waves = new String[][]{
            {"00000000", "11111111", "11111111", "22222222"},
            {"00000000", "11111111", "22222222", "22222222"},
            {"..3333..", "00000000", "11111111", "22222222"}
        };
        ALL[0] = c;

        c = new Chapter();
        c.oceanTitle = "SUNKEN TRENCH";
        c.oceanStory = "Armored beasts prowl the shipwreck graveyard.";
        c.oceanBoss = "IRON JAW";
        c.bossType = Boss.FORTRESS;
        c.oceanColor = new Color(110, 210, 155);
        c.speed = 0.8;
        c.waves = new String[][]{
            {"33333333", "11111111", "22222222"},
            {"3.7..7.3", "5.5..5.5", "33333333", "22222222"},
            {"55555555", "7.3333.7", "33333333", "11111111"}
        };
        ALL[1] = c;

        c = new Chapter();
        c.oceanTitle = "MIDNIGHT ZONE";
        c.oceanStory = "Eight ancient arms rise from the black water.";
        c.oceanBoss = "THE KRAKEN";
        c.bossType = Boss.EYE_TYPE;
        c.oceanColor = new Color(165, 90, 245);
        c.speed = 0.75;
        c.waves = new String[][]{
            {"44444444", "11111111", "22222222"},
            {"55577555", "6.4444.6", "44444444", "22222222"},
            {"44.66.44", "73333337", "55555555", "44444444"}
        };
        ALL[2] = c;

        c = new Chapter();
        c.oceanTitle = "STORM CURRENT";
        c.oceanStory = "Electric rays hunt through the charged currents.";
        c.oceanBoss = "VOLT RAY";
        c.bossType = Boss.VOLT;
        c.oceanColor = new Color(120, 200, 255);
        c.speed = 0.85;
        c.waves = new String[][]{
            {"7.7..7.7", "55555555", "33333333", "11111111"},
            {"77.44.77", "53333335", "44444444", "22222222"},
            {"77777777", "64.77.46", "55555555", "33333333"}
        };
        ALL[3] = c;

        c = new Chapter();
        c.oceanTitle = "DARK ABYSS";
        c.oceanStory = "An ancient serpent coils through the black deep.";
        c.oceanBoss = "SEA SERPENT";
        c.bossType = Boss.QUEEN;
        c.oceanColor = new Color(80, 220, 150);
        c.speed = 0.95;
        c.waves = new String[][]{
            {"33377333", "55555555", "44666644", "33333333"},
            {"53735373", "44444444", "63333336", "55555555"},
            {"44444444", "55677655", "33333333", "33333333", "44444444"}
        };
        ALL[4] = c;
    }
}
