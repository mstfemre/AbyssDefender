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

    static String[] FALCON = {
        ".......W.......",
        "......WCW......",
        "......WCW......",
        ".....WWCWW.....",
        ".....WBBBW.....",
        "..R..WBBBW..R..",
        "..R.WWBBBWW.R..",
        "..WWWWWBWWWWW..",
        ".WWGWWWWWWWGWW.",
        "WWGGWWWBWWWGGWW",
        "WW.GGWWWWWGG.WW",
        "W...GG...GG...W"
    };

    static String[] VIPER = {
        ".......R.......",
        ".......R.......",
        "......RWR......",
        "......RCR......",
        ".....RRCRR.....",
        "....DRRWRRD....",
        "...DDRRWRRDD...",
        "..DDRRWWWRRDD..",
        ".DDRR.WWW.RRDD.",
        "DDR...GWG...RDD",
        "D.....G.G.....D",
        "......G.G......"
    };

    static String[] TITAN = {
        "......GGG......",
        ".....GCCCG.....",
        ".....GCCCG.....",
        "..O..GGGGG..O..",
        ".OOO.GWWWG.OOO.",
        ".OWOGGWWWGGOWO.",
        "OOWOWWWWWWWOWOO",
        "OOOOWWGGGWWOOOO",
        "OWOOWWGGGWWOOWO",
        "OOOOOWWWWWOOOOO",
        ".DD.OO...OO.DD.",
        ".DD.........DD."
    };

    static String[] NOVA_SHIP = {
        "P.............P",
        "PP.....W.....PP",
        "PPP...WCW...PPP",
        ".PPP..WCW..PPP.",
        "..PPPWWCWWPPP..",
        "..PMPPWWWPPMP..",
        "...PMPPWPPMP...",
        "...PPPMMMPPP...",
        "....PPMWMPP....",
        ".....PP.PP.....",
        ".....M...M.....",
        "..............."
    };

    static String[] DREADNOUGHT = {
        "....R.....R....",
        "...RGR...RGR...",
        "...GWGGGGGGWG..",
        "..GGWWCCCWWGG..",
        ".GGGWWCCCWWGGG.",
        "GGGGYYYYYYYGGGG",
        "GGDGYWWWWWYGDGG",
        "GGDDGGGGGGGDDGG",
        ".GGDDYYYYYDDGG.",
        "..GGGYYYYYGGG..",
        "...DD.GGG.DD...",
        "...DD.....DD..."
    };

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
    String spaceName, oceanName;
    String spaceRole, oceanRole;
    String spaceWeapon, oceanWeapon;

    String spaceEName, oceanEName;
    String spaceEDesc, oceanEDesc;
    String spaceQName, oceanQName;
    String spaceQDesc, oceanQDesc;
    String spacePassive, oceanPassive;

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

    BufferedImage spaceSprite, spaceIcon, spaceBig;
    BufferedImage oceanSprite, oceanIcon, oceanBig;

    public static ShipType[] ALL = new ShipType[5];

    public String getName() {
        return Theme.pick(spaceName, oceanName);
    }

    public String getRole() {
        return Theme.pick(spaceRole, oceanRole);
    }

    public String getWeaponName() {
        return Theme.pick(spaceWeapon, oceanWeapon);
    }

    public String getEName() {
        return Theme.pick(spaceEName, oceanEName);
    }

    public String getEDesc() {
        return Theme.pick(spaceEDesc, oceanEDesc);
    }

    public String getQName() {
        return Theme.pick(spaceQName, oceanQName);
    }

    public String getQDesc() {
        return Theme.pick(spaceQDesc, oceanQDesc);
    }

    public String getPassiveInfo() {
        return Theme.pick(spacePassive, oceanPassive);
    }

    public BufferedImage getSprite() {
        return Theme.isOcean() ? oceanSprite : spaceSprite;
    }

    public BufferedImage getIcon() {
        return Theme.isOcean() ? oceanIcon : spaceIcon;
    }

    public BufferedImage getBig() {
        return Theme.isOcean() ? oceanBig : spaceBig;
    }

    static {
        // 1) FALCON / MARLIN: Balanced, E = Multishot Barrage, Q = Power Dash, Passive = +30% XP
        ShipType s = new ShipType();
        s.id = SHIP_BALANCED;
        s.spaceName = "FALCON";
        s.oceanName = "MARLIN";
        s.spaceRole = "BALANCED ALL-ROUNDER";
        s.oceanRole = "BALANCED SUBMARINE";
        s.spaceWeapon = "PULSE LASER";
        s.oceanWeapon = "STEEL HARPOON";
        s.spaceEName = "VOLLEY BURST";
        s.oceanEName = "HARPOON BARRAGE";
        s.spaceEDesc = "Rapid +2 multishot (4.5s)";
        s.oceanEDesc = "Rapid +2 harpoons (4.5s)";
        s.spaceQName = "POWER DASH";
        s.oceanQName = "JET DASH";
        s.spaceQDesc = "Invuln dash + 2.5s haste";
        s.oceanQDesc = "Invuln dash + 2.5s haste";
        s.spacePassive = "Fast Learner (+30% XP)";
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
        s.setSpaceImages(FALCON, new char[]{'W', 'C', 'B', 'R', 'G'}, new Color[]{
            new Color(205, 215, 230), new Color(90, 230, 255), new Color(40, 110, 220),
            new Color(230, 60, 60), new Color(90, 95, 120)
        });
        s.setOceanImages(MARLIN_SUB, new char[]{'P', 'W', 'C', 'Y', 'B', 'G'}, new Color[]{
            new Color(180, 200, 220), Color.WHITE, new Color(110, 240, 255),
            new Color(245, 195, 45), new Color(45, 125, 205), new Color(90, 105, 125)
        });
        ALL[0] = s;

        // 2) VIPER / BARRACUDA: Low HP, High Move & Bullet Speed, Low-ish Dmg, E = Speed Boost, Q = Stealth, Passive = -50% E & Q CD
        s = new ShipType();
        s.id = SHIP_STEALTH;
        s.spaceName = "VIPER";
        s.oceanName = "BARRACUDA";
        s.spaceRole = "STEALTH STRIKER";
        s.oceanRole = "STEALTH PREDATOR";
        s.spaceWeapon = "NEEDLE DART";
        s.oceanWeapon = "RAPID DART";
        s.spaceEName = "TURBO BOOST";
        s.oceanEName = "JET STREAM";
        s.spaceEDesc = "+75% speed & +45% fire (3.5s)";
        s.oceanEDesc = "+75% speed & +45% fire (3.5s)";
        s.spaceQName = "CLOAK";
        s.oceanQName = "SHADOW DIVE";
        s.spaceQDesc = "Invisible & untouchable (3s)";
        s.oceanQDesc = "Invisible & untouchable (3s)";
        s.spacePassive = "-50% E & Q Cooldown (7.5s)";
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
        s.setSpaceImages(VIPER, new char[]{'R', 'D', 'W', 'C', 'G'}, new Color[]{
            new Color(225, 55, 65), new Color(120, 20, 45), new Color(235, 235, 245),
            new Color(90, 230, 255), new Color(90, 95, 120)
        });
        s.setOceanImages(BARRACUDA_SUB, new char[]{'R', 'D', 'W', 'C', 'G'}, new Color[]{
            new Color(230, 55, 70), new Color(120, 25, 45), new Color(240, 245, 255),
            new Color(110, 245, 255), new Color(95, 105, 125)
        });
        ALL[1] = s;

        // 3) TITAN / TORTUGA: 130 HP, Slow Move & Bullet Speed, E = 50% Armor (6s), Q = 3-Hit 0-Dmg Shield, Passive = -50% Blast Dmg
        s = new ShipType();
        s.id = SHIP_TANK;
        s.spaceName = "TITAN";
        s.oceanName = "TORTUGA";
        s.spaceRole = "HEAVY BULWARK";
        s.oceanRole = "ARMORED BATHYSPHERE";
        s.spaceWeapon = "HEAVY CANNON";
        s.oceanWeapon = "HEAVY SLUG";
        s.spaceEName = "IRON GUARD";
        s.oceanEName = "SHELL GUARD";
        s.spaceEDesc = "50% damage reduction (6s)";
        s.oceanEDesc = "50% damage reduction (6s)";
        s.spaceQName = "TRIPLE AEGIS";
        s.oceanQName = "3-HIT BUBBLE";
        s.spaceQDesc = "Blocks next 3 hits (0 dmg)";
        s.oceanQDesc = "Blocks next 3 hits (0 dmg)";
        s.spacePassive = "-50% Blast & Mine Damage";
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
        s.setSpaceImages(TITAN, new char[]{'O', 'W', 'G', 'C', 'D'}, new Color[]{
            new Color(95, 150, 70), new Color(185, 205, 170), new Color(100, 105, 120),
            new Color(255, 210, 80), new Color(45, 75, 40)
        });
        s.setOceanImages(TORTUGA_SUB, new char[]{'O', 'W', 'G', 'C', 'D'}, new Color[]{
            new Color(70, 155, 95), new Color(185, 225, 195), new Color(95, 115, 120),
            new Color(140, 245, 255), new Color(35, 85, 55)
        });
        ALL[2] = s;

        // 4) NOVA / MEDUSA: 85 HP, Twin Shot, Avg Move, Low-ish Dmg, Above-Avg Bullet Speed, E = Forward AoE Bomb, Q = Time Slow, Passive = Steal 25% Killed Enemy HP
        s = new ShipType();
        s.id = SHIP_SIPHON;
        s.spaceName = "NOVA";
        s.oceanName = "MEDUSA";
        s.spaceRole = "SIPHON & CHRONO";
        s.oceanRole = "SIPHON BATHYSCAPHE";
        s.spaceWeapon = "TWIN BOLTS";
        s.oceanWeapon = "TWIN STINGERS";
        s.spaceEName = "NOVA BOMB";
        s.oceanEName = "ABYSS BOMB";
        s.spaceEDesc = "Fires forward AoE bomb";
        s.oceanEDesc = "Fires forward AoE bomb";
        s.spaceQName = "TIME DILATION";
        s.oceanQName = "STASIS TIDE";
        s.spaceQDesc = "Slows enemies & shots (4.5s)";
        s.oceanQDesc = "Slows enemies & shots (4.5s)";
        s.spacePassive = "Life Drain (25% foe HP)";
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
        s.setSpaceImages(NOVA_SHIP, new char[]{'P', 'M', 'W', 'C'}, new Color[]{
            new Color(140, 75, 225), new Color(240, 90, 200), new Color(235, 225, 255),
            new Color(90, 230, 255)
        });
        s.setOceanImages(MEDUSA_SUB, new char[]{'P', 'M', 'W', 'C'}, new Color[]{
            new Color(145, 70, 225), new Color(240, 105, 220), new Color(230, 245, 255),
            new Color(95, 245, 255)
        });
        ALL[3] = s;

        // 5) DREADNOUGHT / LEVIATHAN: Locked, 115 HP, Slow-ish Move, Very Slow Fire, High AoE Bomb Shots, E = +65% Dmg Boost, Q = Radial Blast + Magnet, Passive = +15% Armor
        s = new ShipType();
        s.id = SHIP_SIEGE;
        s.spaceName = "DREADNOUGHT";
        s.oceanName = "LEVIATHAN";
        s.spaceRole = "HEAVY BOMBARDIER";
        s.oceanRole = "ABYSSAL BOMBARDIER";
        s.spaceWeapon = "PLASMA MORTAR";
        s.oceanWeapon = "BOMB TORPEDO";
        s.spaceEName = "OVERCHARGE";
        s.oceanEName = "WARHEAD SURGE";
        s.spaceEDesc = "+65% damage & blast (5.5s)";
        s.oceanEDesc = "+65% damage & blast (5.5s)";
        s.spaceQName = "SHOCK & MAGNET";
        s.oceanQName = "PULSE & VORTEX";
        s.spaceQDesc = "Clears shots + 6s Magnet";
        s.oceanQDesc = "Clears shots + 6s Magnet";
        s.spacePassive = "Heavy Plating (+15% Armor)";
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
        s.setSpaceImages(DREADNOUGHT, new char[]{'R', 'G', 'W', 'C', 'Y', 'D'}, new Color[]{
            new Color(235, 80, 55), new Color(110, 120, 140), new Color(235, 240, 250),
            new Color(100, 235, 255), new Color(255, 195, 55), new Color(55, 60, 80)
        });
        s.setOceanImages(LEVIATHAN_SUB, new char[]{'Y', 'G', 'W', 'C', 'D'}, new Color[]{
            new Color(255, 190, 50), new Color(95, 110, 130), Color.WHITE,
            new Color(105, 240, 255), new Color(36, 46, 66)
        });
        ALL[4] = s;
    }

    void setSpaceImages(String[] rows, char[] keys, Color[] colors) {
        spaceSprite = Sprites.make(rows, keys, colors, 3);
        spaceIcon = Sprites.make(rows, keys, colors, 2);
        spaceBig = Sprites.make(rows, keys, colors, 6);
    }

    void setOceanImages(String[] rows, char[] keys, Color[] colors) {
        oceanSprite = Sprites.make(rows, keys, colors, 3);
        oceanIcon = Sprites.make(rows, keys, colors, 2);
        oceanBig = Sprites.make(rows, keys, colors, 6);
    }
}
