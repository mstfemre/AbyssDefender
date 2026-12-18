package proje;

import java.awt.Color;
import java.awt.image.BufferedImage;

public class ShipType {

    public static final int SINGLE = 0;
    public static final int NEEDLE = 1;
    public static final int HEAVY_CANNON = 2;
    public static final int TWIN = 3;
    public static final int TORPEDO = 5;

    // Ship IDs
    public static final int SHIP_BALANCED = 0; // Falcon / Marlin
    public static final int SHIP_STEALTH = 1;  // Viper / Barracuda
    public static final int SHIP_TANK = 2;     // Titan / Tortuga
    public static final int SHIP_SIPHON = 3;   // Nova / Medusa
    public static final int SHIP_SIEGE = 4;    // Dreadnought / Leviathan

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
    String oceanName;
    String oceanRole;
    String oceanWeapon;

    String oceanEName;
    String oceanEDesc;
    String oceanQName;
    String oceanQDesc;
    String oceanPassive;

    double speed;
    double bulletSpeed;
    int baseDamage;
    int fireDelay;
    int maxHp;
    int passiveArmorPct; // 0 for Ships 0..3, 15 for Ship 4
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

    BufferedImage oceanSprite, oceanIcon, oceanBig;

    public static ShipType[] ALL = new ShipType[5];

    public String getName() {
        return oceanName;
    }

    public String getRole() {
        return oceanRole;
    }

    public String getWeaponName() {
        return oceanWeapon;
    }

    public String getEName() {
        return oceanEName;
    }

    public String getEDesc() {
        return oceanEDesc;
    }

    public String getQName() {
        return oceanQName;
    }

    public String getQDesc() {
        return oceanQDesc;
    }

    public String getPassiveInfo() {
        return oceanPassive;
    }

    public BufferedImage getSprite() {
        return oceanSprite;
    }

    public BufferedImage getIcon() {
        return oceanIcon;
    }

    public BufferedImage getBig() {
        return oceanBig;
    }

    static {
        // 1) FALCON / MARLIN: Balanced, E = Multishot Barrage, Q = Power Dash, Passive = +30% XP
        ShipType s = new ShipType();
        s.id = SHIP_BALANCED;
        s.oceanName = "MARLIN";
        s.oceanRole = "BALANCED SUBMARINE";
        s.oceanWeapon = "STEEL HARPOON";
        s.oceanEName = "HARPOON BARRAGE";
        s.oceanEDesc = "Rapid +2 harpoons (4.5s)";
        s.oceanQName = "JET DASH";
        s.oceanQDesc = "Invuln dash + 2.5s haste";
        s.oceanPassive = "Fast Learner (+30% XP)";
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
        s.setOceanImages(MARLIN_SUB, new char[]{'P', 'W', 'C', 'Y', 'B', 'G'}, new Color[]{
            new Color(180, 200, 220), Color.WHITE, new Color(110, 240, 255),
            new Color(245, 195, 45), new Color(45, 125, 205), new Color(90, 105, 125)
        });
        ALL[0] = s;

        // 2) VIPER / BARRACUDA: Low HP, High Move & Bullet Speed, Low-ish Dmg, E = Speed Boost, Q = Stealth, Passive = -50% E & Q CD
        s = new ShipType();
        s.id = SHIP_STEALTH;
        s.oceanName = "BARRACUDA";
        s.oceanRole = "STEALTH PREDATOR";
        s.oceanWeapon = "RAPID DART";
        s.oceanEName = "JET STREAM";
        s.oceanEDesc = "+75% speed & +45% fire (3.5s)";
        s.oceanQName = "SHADOW DIVE";
        s.oceanQDesc = "Invisible & untouchable (3s)";
        s.oceanPassive = "-50% E & Q Cooldown (7.5s)";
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
        s.setOceanImages(BARRACUDA_SUB, new char[]{'R', 'D', 'W', 'C', 'G'}, new Color[]{
            new Color(230, 55, 70), new Color(120, 25, 45), new Color(240, 245, 255),
            new Color(110, 245, 255), new Color(95, 105, 125)
        });
        ALL[1] = s;

        // 3) TITAN / TORTUGA: 130 HP, Slow Move & Bullet Speed, E = 50% Armor (6s), Q = 3-Hit 0-Dmg Shield, Passive = -50% Blast Dmg
        s = new ShipType();
        s.id = SHIP_TANK;
        s.oceanName = "TORTUGA";
        s.oceanRole = "ARMORED BATHYSPHERE";
        s.oceanWeapon = "HEAVY SLUG";
        s.oceanEName = "SHELL GUARD";
        s.oceanEDesc = "50% damage reduction (6s)";
        s.oceanQName = "3-HIT BUBBLE";
        s.oceanQDesc = "Blocks next 3 hits (0 dmg)";
        s.oceanPassive = "-50% Blast & Mine Damage";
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
        s.setOceanImages(TORTUGA_SUB, new char[]{'O', 'W', 'G', 'C', 'D'}, new Color[]{
            new Color(70, 155, 95), new Color(185, 225, 195), new Color(95, 115, 120),
            new Color(140, 245, 255), new Color(35, 85, 55)
        });
        ALL[2] = s;

        // 4) NOVA / MEDUSA: 85 HP, Twin Shot, Avg Move, Low-ish Dmg, Above-Avg Bullet Speed, E = Forward AoE Bomb, Q = Time Slow, Passive = Steal 25% Killed Enemy HP
        s = new ShipType();
        s.id = SHIP_SIPHON;
        s.oceanName = "MEDUSA";
        s.oceanRole = "SIPHON BATHYSCAPHE";
        s.oceanWeapon = "TWIN STINGERS";
        s.oceanEName = "ABYSS BOMB";
        s.oceanEDesc = "Fires forward AoE bomb";
        s.oceanQName = "STASIS TIDE";
        s.oceanQDesc = "Slows enemies & shots (4.5s)";
        s.oceanPassive = "Life Drain (25% foe HP)";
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
        s.setOceanImages(MEDUSA_SUB, new char[]{'P', 'M', 'W', 'C'}, new Color[]{
            new Color(145, 70, 225), new Color(240, 105, 220), new Color(230, 245, 255),
            new Color(95, 245, 255)
        });
        ALL[3] = s;

        // 5) DREADNOUGHT / LEVIATHAN: Locked, 115 HP, Slow-ish Move, Very Slow Fire, High AoE Bomb Shots, E = +65% Dmg Boost, Q = Radial Blast + Magnet, Passive = +15% Armor
        s = new ShipType();
        s.id = SHIP_SIEGE;
        s.oceanName = "LEVIATHAN";
        s.oceanRole = "ABYSSAL BOMBARDIER";
        s.oceanWeapon = "BOMB TORPEDO";
        s.oceanEName = "WARHEAD SURGE";
        s.oceanEDesc = "+65% damage & blast (5.5s)";
        s.oceanQName = "PULSE & VORTEX";
        s.oceanQDesc = "Clears shots + 6s Magnet";
        s.oceanPassive = "Heavy Plating (+15% Armor)";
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
        s.setOceanImages(LEVIATHAN_SUB, new char[]{'Y', 'G', 'W', 'C', 'D'}, new Color[]{
            new Color(255, 190, 50), new Color(95, 110, 130), Color.WHITE,
            new Color(105, 240, 255), new Color(36, 46, 66)
        });
        ALL[4] = s;
    }

    void setOceanImages(String[] rows, char[] keys, Color[] colors) {
        oceanSprite = Sprites.make(rows, keys, colors, 3);
        oceanIcon = Sprites.make(rows, keys, colors, 2);
        oceanBig = Sprites.make(rows, keys, colors, 6);
    }
}
