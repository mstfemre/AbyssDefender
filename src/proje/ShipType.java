package proje;

import java.awt.Color;
import java.awt.image.BufferedImage;

public class ShipType {

    public static final int SINGLE = 0;
    public static final int NEEDLE = 1;
    public static final int HEAVY_CANNON = 2;
    public static final int TWIN = 3;
    public static final int TORPEDO = 5;

    public static final int SHIP_BALANCED = 0; // Marlin
    public static final int SHIP_STEALTH = 1;  // Barracuda
    public static final int SHIP_TANK = 2;     // Tortuga
    public static final int SHIP_SIPHON = 3;   // Medusa
    public static final int SHIP_SIEGE = 4;    // Leviathan

    public static final int BASE_SKILL_COOLDOWN = 900; // 15 seconds at 60 FPS

    static String[] MARLIN_SUB = {
        ".......P.......",
        "......PPP......",
        "......WCW......",
        ".....YCCCY.....",
        "....YYYYYYY....",
        "..GGYYBBBYYGG..",
        "..GGYYBBBYYGG..",
        "....YYYYYYY....",
        "....YYGGGYY....",
        ".....YYYYY.....",
        "....GG.Y.GG....",
        "......G.G......"
    };

    static String[] BARRACUDA_SUB = {
        ".......W.......",
        "......RWR......",
        "......RCR......",
        ".....RRCRR.....",
        ".....RRRRR.....",
        "...DRRRWRRRD...",
        "..DDRRRWRRRDD..",
        ".DD.RRRRRRR.DD.",
        "....DRRRRRD....",
        ".....RRRRR.....",
        "....DD.R.DD....",
        "......G.G......"
    };

    static String[] TORTUGA_SUB = {
        ".....GGGGG.....",
        "...GGCCCCCGG...",
        "..GOOCCCCCOOG..",
        ".OOOOOWWWOOOOO.",
        "OOODOWWWWWODOOO",
        "OODDDWWGWWDDDOO",
        "OOODOWWGWWODOOO",
        ".OOOOOWWWOOOOO.",
        "..OOOOOOOOOOO..",
        "...GG.OOO.GG...",
        "..GG.......GG..",
        "..............."
    };

    static String[] MEDUSA_SUB = {
        ".....CCCCC.....",
        "...CCWWWWWCC...",
        "..CPPPPPPPPPC..",
        ".CPPMWWWWWMPPC.",
        "CPPMMWWWWWMMMPC",
        "CPPPPPWWWWPPPPC",
        ".CPPPPMMMPPPPC.",
        "..CPPPPPPPPPC..",
        "...CC.PPP.CC...",
        "..C...P.P...C..",
        ".....M...M.....",
        "..............."
    };

    static String[] LEVIATHAN_SUB = {
        "...Y.......Y...",
        "..YGY..W..YGY..",
        "..YGY.WCW.YGY..",
        ".GGDDWWCWWDDGG.",
        "GGDDDDCCCDDDDGG",
        "GDDYYYYYYYYYDDG",
        "GDDYYDDDDDYYDDG",
        "GGDDDDYYYYDDDGG",
        ".GGDDDDDDDDDGG.",
        "..GGDDDDDDDGG..",
        "...YY.GGG.YY...",
        ".....G...G....."
    };

    int id;
    String name;
    String role;
    String weaponName;
    String eName;
    String eDesc;
    String qName;
    String qDesc;
    String passiveInfo;

    double speed;
    double bulletSpeed;
    int baseDamage;
    int fireDelay;
    int maxHp;
    int passiveArmorPct;
    int weapon;

    int eDuration;
    int qDuration;

    int statSpeed;
    int statPower;
    int statBulletSpd;
    int statFire;
    int[] engines;
    int engineY;
    Color color;

    BufferedImage sprite, icon, big;

    public static ShipType[] ALL = new ShipType[5];

    public String getName() {
        return name;
    }

    public String getRole() {
        return role;
    }

    public String getWeaponName() {
        return weaponName;
    }

    public String getEName() {
        return eName;
    }

    public String getEDesc() {
        return eDesc;
    }

    public String getQName() {
        return qName;
    }

    public String getQDesc() {
        return qDesc;
    }

    public String getPassiveInfo() {
        return passiveInfo;
    }

    public BufferedImage getSprite() {
        return sprite;
    }

    public BufferedImage getIcon() {
        return icon;
    }

    public BufferedImage getBig() {
        return big;
    }

    static {
        ShipType s = new ShipType();
        s.id = SHIP_BALANCED;
        s.name = "MARLIN";
        s.role = "BALANCED SUBMARINE";
        s.weaponName = "STEEL HARPOON";
        s.eName = "HARPOON BARRAGE";
        s.eDesc = "Rapid +2 harpoons (4.5s)";
        s.qName = "JET DASH";
        s.qDesc = "Invuln dash + 2.5s haste";
        s.passiveInfo = "Fast Learner (+30% XP)";
        s.maxHp = 100;
        s.passiveArmorPct = 0;
        s.speed = 5.8;
        s.bulletSpeed = 10.5;
        s.baseDamage = 12;
        s.fireDelay = 14;
        s.weapon = SINGLE;
        s.eDuration = 270;
        s.qDuration = 150;
        s.statSpeed = 3;
        s.statPower = 3;
        s.statBulletSpd = 3;
        s.statFire = 3;
        s.engines = new int[]{15, 30};
        s.engineY = 36;
        s.color = new Color(90, 210, 255);
        s.setImages(MARLIN_SUB, new char[]{'P', 'W', 'C', 'Y', 'B', 'G'}, new Color[]{
            new Color(180, 200, 220), Color.WHITE, new Color(110, 240, 255),
            new Color(245, 195, 45), new Color(45, 125, 205), new Color(90, 105, 125)
        });
        ALL[0] = s;

        s = new ShipType();
        s.id = SHIP_STEALTH;
        s.name = "BARRACUDA";
        s.role = "STEALTH PREDATOR";
        s.weaponName = "RAPID DART";
        s.eName = "JET STREAM";
        s.eDesc = "+75% speed & +45% fire (3.5s)";
        s.qName = "SHADOW DIVE";
        s.qDesc = "Invisible & untouchable (3s)";
        s.passiveInfo = "-50% E & Q Cooldown (7.5s)";
        s.maxHp = 75;
        s.passiveArmorPct = 0;
        s.speed = 7.6;
        s.bulletSpeed = 14.8;
        s.baseDamage = 8;
        s.fireDelay = 10;
        s.weapon = NEEDLE;
        s.eDuration = 210;
        s.qDuration = 180;
        s.statSpeed = 5;
        s.statPower = 2;
        s.statBulletSpd = 5;
        s.statFire = 5;
        s.engines = new int[]{20, 25};
        s.engineY = 36;
        s.color = new Color(255, 85, 95);
        s.setImages(BARRACUDA_SUB, new char[]{'R', 'D', 'W', 'C', 'G'}, new Color[]{
            new Color(230, 55, 70), new Color(120, 25, 45), new Color(240, 245, 255),
            new Color(110, 245, 255), new Color(95, 105, 125)
        });
        ALL[1] = s;

        s = new ShipType();
        s.id = SHIP_TANK;
        s.name = "TORTUGA";
        s.role = "ARMORED BATHYSPHERE";
        s.weaponName = "HEAVY SLUG";
        s.eName = "SHELL GUARD";
        s.eDesc = "50% damage reduction (6s)";
        s.qName = "3-HIT BUBBLE";
        s.qDesc = "Blocks next 3 hits (0 dmg)";
        s.passiveInfo = "-50% Blast & Mine Damage";
        s.maxHp = 130;
        s.passiveArmorPct = 0;
        s.speed = 4.2;
        s.bulletSpeed = 7.6;
        s.baseDamage = 17;
        s.fireDelay = 18;
        s.weapon = HEAVY_CANNON;
        s.eDuration = 360;
        s.qDuration = 1;
        s.statSpeed = 2;
        s.statPower = 4;
        s.statBulletSpd = 2;
        s.statFire = 2;
        s.engines = new int[]{9, 36};
        s.engineY = 34;
        s.color = new Color(130, 225, 95);
        s.setImages(TORTUGA_SUB, new char[]{'O', 'W', 'G', 'C', 'D'}, new Color[]{
            new Color(70, 155, 95), new Color(185, 225, 195), new Color(95, 115, 120),
            new Color(140, 245, 255), new Color(35, 85, 55)
        });
        ALL[2] = s;

        s = new ShipType();
        s.id = SHIP_SIPHON;
        s.name = "MEDUSA";
        s.role = "SIPHON BATHYSCAPHE";
        s.weaponName = "TWIN STINGERS";
        s.eName = "ABYSS BOMB";
        s.eDesc = "Fires forward AoE bomb";
        s.qName = "STASIS TIDE";
        s.qDesc = "Slows enemies & shots (4.5s)";
        s.passiveInfo = "Life Drain (25% foe HP)";
        s.maxHp = 85;
        s.passiveArmorPct = 0;
        s.speed = 5.8;
        s.bulletSpeed = 12.6;
        s.baseDamage = 7;
        s.fireDelay = 15;
        s.weapon = TWIN;
        s.eDuration = 30;
        s.qDuration = 270;
        s.statSpeed = 3;
        s.statPower = 3;
        s.statBulletSpd = 4;
        s.statFire = 3;
        s.engines = new int[]{17, 28};
        s.engineY = 33;
        s.color = new Color(190, 120, 255);
        s.setImages(MEDUSA_SUB, new char[]{'P', 'M', 'W', 'C'}, new Color[]{
            new Color(145, 70, 225), new Color(240, 105, 220), new Color(230, 245, 255),
            new Color(95, 245, 255)
        });
        ALL[3] = s;

        s = new ShipType();
        s.id = SHIP_SIEGE;
        s.name = "LEVIATHAN";
        s.role = "ABYSSAL BOMBARDIER";
        s.weaponName = "BOMB TORPEDO";
        s.eName = "WARHEAD SURGE";
        s.eDesc = "+65% damage & blast (5.5s)";
        s.qName = "PULSE & VORTEX";
        s.qDesc = "Clears shots + 6s Magnet";
        s.passiveInfo = "Heavy Plating (+15% Armor)";
        s.maxHp = 115;
        s.passiveArmorPct = 15;
        s.speed = 4.8;
        s.bulletSpeed = 8.0;
        s.baseDamage = 30;
        s.fireDelay = 32;
        s.weapon = TORPEDO;
        s.eDuration = 330;
        s.qDuration = 360;
        s.statSpeed = 2;
        s.statPower = 5;
        s.statBulletSpd = 2;
        s.statFire = 1;
        s.engines = new int[]{14, 31};
        s.engineY = 35;
        s.color = new Color(255, 185, 55);
        s.setImages(LEVIATHAN_SUB, new char[]{'Y', 'G', 'W', 'C', 'D'}, new Color[]{
            new Color(255, 190, 50), new Color(95, 110, 130), Color.WHITE,
            new Color(105, 240, 255), new Color(36, 46, 66)
        });
        ALL[4] = s;
    }

    void setImages(String[] rows, char[] keys, Color[] colors) {
        sprite = Sprites.make(rows, keys, colors, 3);
        icon = Sprites.make(rows, keys, colors, 2);
        big = Sprites.make(rows, keys, colors, 6);
    }
}
