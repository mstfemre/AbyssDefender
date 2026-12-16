package proje;

import java.awt.Color;

public class Chapter {

    String spaceTitle, oceanTitle;
    String spaceStory, oceanStory;
    String spaceBoss, oceanBoss;
    Color spaceColor, oceanColor;
    double speed;
    int bossType;
    String[][] waves;

    public static Chapter[] ALL = new Chapter[4];

    public String getTitle() {
        return Theme.pick(spaceTitle, oceanTitle);
    }

    public String getStory() {
        return Theme.pick(spaceStory, oceanStory);
    }

    public String getBossName() {
        return Theme.pick(spaceBoss, oceanBoss);
    }

    public Color getColor() {
        return Theme.isOcean() ? oceanColor : spaceColor;
    }

    static {
        Chapter c = new Chapter();
        c.spaceTitle = "FIRST CONTACT";
        c.oceanTitle = "CORAL REEF";
        c.spaceStory = "The invasion begins at the outer rim.";
        c.oceanStory = "Giant claws stir beneath the shallow reef.";
        c.spaceBoss = "MOTHERSHIP";
        c.oceanBoss = "KING CLAW";
        c.bossType = Boss.MOTHERSHIP;
        c.spaceColor = new Color(90, 200, 255);
        c.oceanColor = new Color(65, 225, 220);
        c.speed = 0.7;
        c.waves = new String[][]{
            {"00000000", "11111111", "11111111", "22222222"},
            {"00000000", "11111111", "22222222", "22222222"},
            {"..3333..", "00000000", "11111111", "22222222"}
        };
        ALL[0] = c;

        c = new Chapter();
        c.spaceTitle = "CRIMSON SWARM";
        c.oceanTitle = "VENOM CURRENT";
        c.spaceStory = "A living swarm hunts in the red nebula.";
        c.oceanStory = "Toxic jellyfish blooms choke the currents.";
        c.spaceBoss = "HIVE QUEEN";
        c.oceanBoss = "JELLY QUEEN";
        c.bossType = Boss.QUEEN;
        c.spaceColor = new Color(255, 90, 80);
        c.oceanColor = new Color(245, 95, 185);
        c.speed = 0.8;
        c.waves = new String[][]{
            {"33333333", "11111111", "22222222"},
            {"3.3.3.3.", "5.5..5.5", "33333333", "22222222"},
            {"55555555", "33333333", "33333333", "11111111"}
        };
        ALL[1] = c;

        c = new Chapter();
        c.spaceTitle = "IRON ARMADA";
        c.oceanTitle = "SUNKEN TRENCH";
        c.spaceStory = "Armored fleets guard the war lanes.";
        c.oceanStory = "Armored beasts prowl the shipwreck graveyard.";
        c.spaceBoss = "WAR FORTRESS";
        c.oceanBoss = "IRON JAW";
        c.bossType = Boss.FORTRESS;
        c.spaceColor = new Color(160, 175, 210);
        c.oceanColor = new Color(110, 210, 155);
        c.speed = 0.75;
        c.waves = new String[][]{
            {"44444444", "11111111", "22222222"},
            {"55555555", "6.4444.6", "44444444", "22222222"},
            {"44.66.44", "33333333", "55555555", "44444444"}
        };
        ALL[2] = c;

        c = new Chapter();
        c.spaceTitle = "THE VOID";
        c.oceanTitle = "DARK ABYSS";
        c.spaceStory = "Something ancient watches from the dark.";
        c.oceanStory = "Eight ancient arms rise from the pitch-black deep.";
        c.spaceBoss = "VOID EYE";
        c.oceanBoss = "THE KRAKEN";
        c.bossType = Boss.EYE;
        c.spaceColor = new Color(190, 100, 255);
        c.oceanColor = new Color(165, 90, 245);
        c.speed = 0.95;
        c.waves = new String[][]{
            {"33333333", "55555555", "44666644", "33333333"},
            {"53535353", "44444444", "63333336", "55555555"},
            {"44444444", "55666655", "33333333", "33333333", "44444444"}
        };
        ALL[3] = c;
    }
}
