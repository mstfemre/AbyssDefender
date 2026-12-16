package proje;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Random;

public class Upgrade {

    public static final int DAMAGE = 0;       // +10% / +20% / +30% damage
    public static final int EXTRA_BULLET = 1; // +1 / +2 / +3 bullets (RARE)
    public static final int FIRERATE = 2;     // +10% / +20% / +30% fire rate
    public static final int ARMOR = 3;        // +10% / +20% / +30% armor
    public static final int REGEN = 4;        // +5 HP every 3.0s / 2.2s / 1.5s
    public static final int MAX_HP = 5;       // +10 / +20 / +30 Max HP
    public static final int MOVE_SPEED = 6;   // +10% / +20% / +30% speed
    public static final int COOLDOWN = 7;     // -10% / -20% / -30% skill cooldown
    public static final int MAGNET = 8;       // +30% / +50% / +80% magnet

    public static final int COUNT = 9;
    public static final int MAX_LEVEL = 3;

    int id;
    String spaceTitle, oceanTitle;
    int maxLevel = MAX_LEVEL;
    boolean rare;
    Color color;
    BufferedImage cardIcon;
    BufferedImage hudIcon;

    public static Upgrade[] ALL = new Upgrade[COUNT];

    public String getTitle() {
        return Theme.pick(spaceTitle, oceanTitle);
    }

    public String getDesc1(int nextLv) {
        switch (id) {
            case DAMAGE:
                return "Damage +" + (nextLv * 10) + "%";
            case EXTRA_BULLET:
                return "Projectiles +" + nextLv;
            case FIRERATE:
                return "Fire Rate +" + (nextLv * 10) + "%";
            case ARMOR:
                return "Shield Armor +" + (nextLv * 10) + "%";
            case REGEN:
                String sec = nextLv == 1 ? "3.0s" : (nextLv == 2 ? "2.2s" : "1.5s");
                return "+5 HP every " + sec;
            case MAX_HP:
                return "Max HP +" + (nextLv * 10);
            case MOVE_SPEED:
                return "Move Speed +" + (nextLv * 10) + "%";
            case COOLDOWN:
                return "Skill CD -" + (nextLv * 10) + "%";
            case MAGNET:
                int pct = nextLv == 1 ? 30 : (nextLv == 2 ? 50 : 80);
                return "Magnet +" + pct + "%";
            default:
                return "";
        }
    }

    public String getDesc2(int nextLv) {
        switch (id) {
            case DAMAGE:
                return "(+10% per level)";
            case EXTRA_BULLET:
                return "(Rare +1 bullet)";
            case FIRERATE:
                return "(+10% per level)";
            case ARMOR:
                return "(Reduces damage)";
            case REGEN:
                return "(Faster each lv)";
            case MAX_HP:
                return "(& heals +10 HP)";
            case MOVE_SPEED:
                return "(+10% per level)";
            case COOLDOWN:
                return "(Faster E & Q)";
            case MAGNET:
                return "(30% / 50% / 80%)";
            default:
                return "";
        }
    }

    static String[][] GRIDS = {
        { // 0: DAMAGE - sharp harpoon / sword blade
            "....W....",
            "...WCW...",
            "...WCW...",
            "..WCCCW..",
            "..WCCCW..",
            "...CCC...",
            "..WWWWW..",
            "....C....",
            "....C...."
        },
        { // 1: EXTRA BULLET - 3 glowing projectiles + plus
            ".W..W..W.",
            "WCWWCWWCW",
            ".C..C..C.",
            ".C..C..C.",
            "....W....",
            "...WWW...",
            "....W....",
            ".........",
            "........."
        },
        { // 2: FIRERATE - double rapid chevrons
            "....W....",
            "..WWCWW..",
            ".WC...CW.",
            "....W....",
            "..WWCWW..",
            ".WC...CW.",
            "...CCC...",
            "..C...C..",
            "........."
        },
        { // 3: ARMOR - sturdy shield
            ".WWWWWWW.",
            "WCCCCCCCW",
            "WCCWWWCCW",
            "WCCWWWCCW",
            "WCCCCCCCW",
            ".WCCCCCW.",
            "..WCCCW..",
            "...WWW...",
            "........."
        },
        { // 4: REGEN - heart with medical cross
            ".CC...CC.",
            "CCCC.CCCC",
            "CCCWWWCCC",
            "CCWWWWWCc".toUpperCase(),
            ".CCCWCCC.",
            "..CCCCC..",
            "...CCC...",
            "....C....",
            "........."
        },
        { // 5: MAX_HP - bold plus / hull cross
            "...WWW...",
            "...WCW...",
            "WWWWCWWWW",
            "WCCCCCCCW",
            "WWWWCWWWW",
            "...WCW...",
            "...WWW...",
            ".........",
            "........."
        },
        { // 6: MOVE_SPEED - winged boot / fin
            "....CCC..",
            ".WWWCCC..",
            "..WWCCC..",
            "....CCCC.",
            "...CCCCCC",
            "..CCCCCCC",
            "..WWWWWWW",
            ".........",
            "........."
        },
        { // 7: COOLDOWN - hourglass timer
            "WWWWWWWWW",
            ".WCCCCCW.",
            "..WCCCW..",
            "...WCW...",
            "...WCW...",
            "..WC.CW..",
            ".WCCWCCW.",
            "WWWWWWWWW",
            "........."
        },
        { // 8: MAGNET - horseshoe magnet
            ".WW...WW.",
            ".WW...WW.",
            ".CC...CC.",
            ".CC...CC.",
            ".CC...CC.",
            ".CCC.CCC.",
            "..CCCCC..",
            "...CCC...",
            "........."
        }
    };

    static {
        add(DAMAGE, "DAMAGE UP", "SHARP HARPOON", false, new Color(255, 100, 85));
        add(EXTRA_BULLET, "EXTRA SHOT", "EXTRA HARPOON", true, new Color(255, 210, 65));
        add(FIRERATE, "RAPID FIRE", "FAST LOADER", false, new Color(255, 175, 70));
        add(ARMOR, "SHIELD ARMOR", "SHELL ARMOR", false, new Color(100, 210, 255));
        add(REGEN, "NANO REPAIR", "BIO REGEN", false, new Color(95, 250, 160));
        add(MAX_HP, "MAX HULL", "THICK HULL", false, new Color(130, 245, 110));
        add(MOVE_SPEED, "THRUSTERS", "SWIFT FINS", false, new Color(120, 235, 235));
        add(COOLDOWN, "FAST SKILLS", "SKILL HASTE", false, new Color(195, 130, 255));
        add(MAGNET, "MAGNET CORE", "TIDAL MAGNET", false, new Color(235, 120, 245));
    }

    static void add(int id, String st, String ot, boolean rare, Color c) {
        Upgrade u = new Upgrade();
        u.id = id;
        u.spaceTitle = st;
        u.oceanTitle = ot;
        u.rare = rare;
        u.color = c;
        char[] keys = {'C', 'W'};
        Color[] cols = {c, Color.WHITE};
        u.cardIcon = Sprites.make(GRIDS[id], keys, cols, 3);
        u.hudIcon = Sprites.make(GRIDS[id], keys, cols, 2);
        ALL[id] = u;
    }

    public static int[] rollThree(Player p, Random rnd) {
        ArrayList<Integer> pool = new ArrayList<Integer>();
        for (int i = 0; i < COUNT; i++) {
            Upgrade u = ALL[i];
            if (p.upg[i] < u.maxLevel) {
                pool.add(i);
                if (!u.rare) {
                    pool.add(i);
                    pool.add(i);
                    pool.add(i);
                }
            }
        }
        ArrayList<Integer> chosen = new ArrayList<Integer>();
        int guard = 0;
        while (chosen.size() < 3 && !pool.isEmpty() && guard < 80) {
            guard++;
            int pick = pool.get(rnd.nextInt(pool.size()));
            if (!chosen.contains(pick)) {
                chosen.add(pick);
            }
        }
        // Fallback if almost everything is maxed
        for (int i = 0; chosen.size() < 3 && i < COUNT; i++) {
            if (!chosen.contains(i)) {
                chosen.add(i);
            }
        }
        return new int[]{chosen.get(0), chosen.get(1), chosen.get(2)};
    }
}
