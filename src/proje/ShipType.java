package proje;

import java.awt.Color;
import java.awt.image.BufferedImage;

/** Secilebilen denizalti turleri ve ozellikleri (can, hiz, hasar, ates araligi). */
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
        "......PWP......",
        ".....PWCWP.....",
        ".....PCCCP.....",
        ".....PWBWP.....",
        "..Y..PWBWP..Y..",
        ".YY.PPWBWPP.YY.",
        "YYYPPWWWWWPPYYY",
        ".YPPWWYYYWWPPY.",
        "..G.PWWBWWP.G..",
        "....PPWWWPP....",
        "....GG.P.GG....",
        "....GG...GG...."
    };

    static String[] BARRACUDA_SUB = {
        ".......W.......",
        ".......R.......",
        "......RWR......",
        "......RCR......",
        ".....RRCRR.....",
        ".....RWWWR.....",
        "....DRRWRRD....",
        "...DDRRWRRDD...",
        "..DD.RRWRR.DD..",
        ".DD...RWR...DD.",
        "D....DGWGD....D",
        "......G.G......"
    };

    static String[] TORTUGA_SUB = {
        "......GGG......",
        ".....GCCCG.....",
        "....OGCCCGO....",
        "..OOOWGGGWOOO..",
        ".OOWWWWWWWWWOO.",
        "OOWOOWWOWWOOWOO",
        "OWWOOOWWWOOOWWO",
        "OOWOOWWOWWOOWOO",
        ".OOWWWWWWWWWOO.",
        "..OOOWGGGWOOO..",
        "..DD..OOO..DD..",
        "..DD.......DD.."
    };

    static String[] MEDUSA_SUB = {
        "......WWW......",
        ".....WCCCW.....",
        "P....WCCCW....P",
        "PP..PPWWWPP..PP",
        ".PPPMPPWPPMPPP.",
        "..PPMPPWPPMPP..",
        "...PPMPPPMPP...",
        "....PPMMMPP....",
        "....PMPWPMP....",
        ".....M.M.M.....",
        ".....M...M.....",
        "..............."
    };

    static String[] LEVIATHAN_SUB = {
        "...Y.......Y...",
        "..YWY.....YWY..",
        "..GWG.GGG.GWG..",
        ".GGWGGWCWGGWGG.",
        "GGGGGWCCCWGGGGG",
        "GGDGYYYYYYYGDGG",
        "GDDGYWWWWWYGDDG",
        "GGDGGGGGGGGGDGG",
        ".GGDDYYYYYDDGG.",
        "..GGGYYYYYGGG..",
        "...GDD.G.DDG...",
        "....D.....D...."
    };

    int shipId;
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
        ShipType ship = new ShipType();
        ship.shipId = SHIP_BALANCED;
        ship.oceanName = "MARLIN";
        ship.oceanRole = "BALANCED SUBMARINE";
        ship.oceanWeapon = "STEEL HARPOON";
        ship.oceanEName = "HARPOON BARRAGE";
        ship.oceanEDesc = "Rapid +2 harpoons (4.5s)";
        ship.oceanQName = "JET DASH";
        ship.oceanQDesc = "Invuln dash + 2.5s haste";
        ship.oceanPassive = "Fast Learner (+30% XP)";
        ship.maxHp = 100;
        ship.passiveArmorPct = 0;
        ship.speed = 5.8;
        ship.bulletSpeed = 10.5;
        ship.baseDamage = 12;
        ship.fireDelay = 14;
        ship.weapon = SINGLE;
        ship.eDuration = 270;
        ship.qDuration = 150;
        ship.statSpeed = 3;
        ship.statPower = 3;
        ship.statBulletSpd = 3;
        ship.statFire = 3;
        ship.engines = new int[]{15, 30};
        ship.engineY = 36;
        ship.color = new Color(90, 210, 255);
        ship.setOceanImages(MARLIN_SUB, new char[]{'P', 'W', 'C', 'Y', 'B', 'G'}, new Color[]{
            new Color(180, 200, 220), Color.WHITE, new Color(110, 240, 255),
            new Color(245, 195, 45), new Color(45, 125, 205), new Color(90, 105, 125)
        });
        ALL[0] = ship;

        // 2) VIPER / BARRACUDA: Low HP, High Move & Bullet Speed, Low-ish Dmg, E = Speed Boost, Q = Stealth, Passive = -50% E & Q CD
        ship = new ShipType();
        ship.shipId = SHIP_STEALTH;
        ship.oceanName = "BARRACUDA";
        ship.oceanRole = "STEALTH PREDATOR";
        ship.oceanWeapon = "RAPID DART";
        ship.oceanEName = "JET STREAM";
        ship.oceanEDesc = "+75% speed & +45% fire (3.5s)";
        ship.oceanQName = "SHADOW DIVE";
        ship.oceanQDesc = "Invisible & untouchable (3s)";
        ship.oceanPassive = "-50% E & Q Cooldown (7.5s)";
        ship.maxHp = 75;
        ship.passiveArmorPct = 0;
        ship.speed = 7.6;
        ship.bulletSpeed = 14.8;
        ship.baseDamage = 8;
        ship.fireDelay = 10;
        ship.weapon = NEEDLE;
        ship.eDuration = 210;
        ship.qDuration = 180;
        ship.statSpeed = 5;
        ship.statPower = 2;
        ship.statBulletSpd = 5;
        ship.statFire = 5;
        ship.engines = new int[]{20, 25};
        ship.engineY = 36;
        ship.color = new Color(255, 85, 95);
        ship.setOceanImages(BARRACUDA_SUB, new char[]{'R', 'D', 'W', 'C', 'G'}, new Color[]{
            new Color(230, 55, 70), new Color(120, 25, 45), new Color(240, 245, 255),
            new Color(110, 245, 255), new Color(95, 105, 125)
        });
        ALL[1] = ship;

        // 3) TITAN / TORTUGA: 130 HP, Slow Move & Bullet Speed, E = 50% Armor (6s), Q = 3-Hit 0-Dmg Shield, Passive = -50% Blast Dmg
        ship = new ShipType();
        ship.shipId = SHIP_TANK;
        ship.oceanName = "TORTUGA";
        ship.oceanRole = "ARMORED BATHYSPHERE";
        ship.oceanWeapon = "HEAVY SLUG";
        ship.oceanEName = "SHELL GUARD";
        ship.oceanEDesc = "50% damage reduction (6s)";
        ship.oceanQName = "3-HIT BUBBLE";
        ship.oceanQDesc = "Blocks next 3 hits (0 dmg)";
        ship.oceanPassive = "-50% Blast & Mine Damage";
        ship.maxHp = 130;
        ship.passiveArmorPct = 0;
        ship.speed = 4.2;
        ship.bulletSpeed = 7.6;
        ship.baseDamage = 17;
        ship.fireDelay = 18;
        ship.weapon = HEAVY_CANNON;
        ship.eDuration = 360;
        ship.qDuration = 1;
        ship.statSpeed = 2;
        ship.statPower = 4;
        ship.statBulletSpd = 2;
        ship.statFire = 2;
        ship.engines = new int[]{9, 36};
        ship.engineY = 34;
        ship.color = new Color(130, 225, 95);
        ship.setOceanImages(TORTUGA_SUB, new char[]{'O', 'W', 'G', 'C', 'D'}, new Color[]{
            new Color(70, 155, 95), new Color(185, 225, 195), new Color(95, 115, 120),
            new Color(140, 245, 255), new Color(35, 85, 55)
        });
        ALL[2] = ship;

        // 4) NOVA / MEDUSA: 85 HP, Twin Shot, Avg Move, Low-ish Dmg, Above-Avg Bullet Speed, E = Forward AoE Bomb, Q = Time Slow, Passive = Steal 25% Killed Enemy HP
        ship = new ShipType();
        ship.shipId = SHIP_SIPHON;
        ship.oceanName = "MEDUSA";
        ship.oceanRole = "SIPHON BATHYSCAPHE";
        ship.oceanWeapon = "TWIN STINGERS";
        ship.oceanEName = "ABYSS BOMB";
        ship.oceanEDesc = "Fires forward AoE bomb";
        ship.oceanQName = "STASIS TIDE";
        ship.oceanQDesc = "Slows enemies & shots (4.5s)";
        ship.oceanPassive = "Life Drain (25% foe HP)";
        ship.maxHp = 85;
        ship.passiveArmorPct = 0;
        ship.speed = 5.8;
        ship.bulletSpeed = 12.6;
        ship.baseDamage = 7;
        ship.fireDelay = 15;
        ship.weapon = TWIN;
        ship.eDuration = 30;
        ship.qDuration = 270;
        ship.statSpeed = 3;
        ship.statPower = 3;
        ship.statBulletSpd = 4;
        ship.statFire = 3;
        ship.engines = new int[]{17, 28};
        ship.engineY = 33;
        ship.color = new Color(190, 120, 255);
        ship.setOceanImages(MEDUSA_SUB, new char[]{'P', 'M', 'W', 'C'}, new Color[]{
            new Color(145, 70, 225), new Color(240, 105, 220), new Color(230, 245, 255),
            new Color(95, 245, 255)
        });
        ALL[3] = ship;

        // 5) DREADNOUGHT / LEVIATHAN: Locked, 115 HP, Slow-ish Move, Very Slow Fire, High AoE Bomb Shots, E = +65% Dmg Boost, Q = Radial Blast + Magnet, Passive = +15% Armor
        ship = new ShipType();
        ship.shipId = SHIP_SIEGE;
        ship.oceanName = "LEVIATHAN";
        ship.oceanRole = "ABYSSAL BOMBARDIER";
        ship.oceanWeapon = "BOMB TORPEDO";
        ship.oceanEName = "WARHEAD SURGE";
        ship.oceanEDesc = "+65% damage & blast (5.5s)";
        ship.oceanQName = "PULSE & VORTEX";
        ship.oceanQDesc = "Clears shots + 6s Magnet";
        ship.oceanPassive = "Heavy Plating (+15% Armor)";
        ship.maxHp = 115;
        ship.passiveArmorPct = 15;
        ship.speed = 4.8;
        ship.bulletSpeed = 8.0;
        ship.baseDamage = 30;
        ship.fireDelay = 32;
        ship.weapon = TORPEDO;
        ship.eDuration = 330;
        ship.qDuration = 360;
        ship.statSpeed = 2;
        ship.statPower = 5;
        ship.statBulletSpd = 2;
        ship.statFire = 1;
        ship.engines = new int[]{14, 31};
        ship.engineY = 35;
        ship.color = new Color(255, 185, 55);
        ship.setOceanImages(LEVIATHAN_SUB, new char[]{'Y', 'G', 'W', 'C', 'D'}, new Color[]{
            new Color(255, 190, 50), new Color(95, 110, 130), Color.WHITE,
            new Color(105, 240, 255), new Color(36, 46, 66)
        });
        ALL[4] = ship;
    }

    void setOceanImages(String[] rows, char[] keys, Color[] colors) {
        oceanSprite = Sprites.make(rows, keys, colors, 3);
        oceanIcon = Sprites.make(rows, keys, colors, 2);
        oceanBig = Sprites.make(rows, keys, colors, 6);
    }
}
