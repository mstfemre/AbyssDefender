package proje;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class Sprites {

    static String[] UFO = {
        "...CCCCC...",
        "..CWWCCCC..",
        ".PPPPPPPPP.",
        "PPYPPYPPYPP",
        ".PPPPPPPPP.",
        "..D.D.D.D.."
    };

    static String[] DIVER = {
        "R.........R",
        ".R..RRR..R.",
        "..RRYRYRR..",
        ".RRRRRRRRR.",
        "RR.RRRRR.RR",
        "R...R.R...R"
    };

    static String[] ARMOR = {
        "..SSSSSSS..",
        ".SLLSSSLLS.",
        "SSSSRRRSSSS",
        "SDSSSSSSSDS",
        "SDDSSSSSDDS",
        ".DD.....DD."
    };

    static String[] SHOOTER = {
        "...GGGGG...",
        "..GWGGGWG..",
        ".GGGGGGGGG.",
        "GGYGGGGGYGG",
        "..G..O..G..",
        ".....O....."
    };

    static String[] SPIKER = {
        "..R..R..R..",
        "...DDDDD...",
        "R.DDYRYDD.R",
        "...DDDDD...",
        "..R.DDD.R..",
        ".....R....."
    };

    static String[] JELLY_A = {
        "...CCCCC...",
        "..CWWCCCC..",
        ".PPPPPPPPP.",
        ".PPYPPYPPY.",
        "..D..D..D..",
        ".D..D..D..."
    };

    static String[] JELLY_B = {
        "...CCCCC...",
        "..CWWCCCC..",
        ".PPPPPPPPP.",
        "PPPYPPYPPYP",
        ".D..D..D..D",
        "..D..D..D.."
    };

    static String[] CRAB_A = {
        "C..R...R..C",
        "CC..RRR..CC",
        ".CRWYRYWRC.",
        "..RRRRRRR..",
        ".R.RRRRR.R.",
        "R..R...R..R"
    };

    static String[] CRAB_B = {
        ".C.R...R.C.",
        "C...RRR...C",
        ".CRWYRYWRC.",
        "..RRRRRRR..",
        "R..RRRRR..R",
        ".R..R.R..R."
    };

    static String[] TURTLE_A = {
        "...GGGGG...",
        "F.GLLLLLG.F",
        "FFGDDDDDGFF",
        ".GGLLLLLGG.",
        "..GGGGGGG..",
        ".F..WY...F."
    };

    static String[] TURTLE_B = {
        "...GGGGG...",
        ".FGLLLLLGF.",
        "F.GDDDDDG.F",
        ".GGLLLLLGG.",
        "..GGGGGGG..",
        "F...WY....F"
    };

    static String[] ANGLER_A = {
        "....YY.....",
        "...O..BBBB.",
        "..O..BWWBBB",
        ".BBBBBBBBBB",
        "..BWWWWBB.B",
        "...BBBB...."
    };

    static String[] ANGLER_B = {
        "...YYY.....",
        "...O..BBBB.",
        "..O..BWWBBB",
        ".BBBBBBBBBB",
        "..BW.W.BB.B",
        "...BBBB...."
    };

    static String[] PUFFER_A = {
        "..W..W..W..",
        "...YYYYY...",
        "W.YWBYBWY.W",
        ".YYYYYYYYY.",
        "W.OOOOOOO.W",
        "..W..O..W.."
    };

    static String[] PUFFER_B = {
        ".W...W...W.",
        "..YYYYYYY..",
        "W.YWBYBWY.W",
        "YYYYYYYYYYY",
        "W.OOOOOOO.W",
        ".W...O...W."
    };

    static String[] COIN = {
        "..YYY..",
        ".YWYYY.",
        "YWYOYYY",
        "YYYOYYO",
        "YYYOYYO",
        ".YYYYO.",
        "..OOO.."
    };

    static String[] PEARL = {
        "..SSS..",
        ".SPWPS.",
        "SPWWWPS",
        "SWWWWPS",
        "SPPPCCS",
        ".SCCCS.",
        "..SSS.."
    };

    static String[] MOTHERSHIP = mirror(new String[]{
        "..........CCC",
        "........CCWWC",
        ".......CCWCCC",
        ".....PPPPPPPP",
        "...PPPPPPPPPP",
        ".PPYPPPYPPPYP",
        "PPPPPPPPPPPPP",
        "DPPDPPPDPPPDP",
        ".DDDDDDDDDDDD",
        "...GG....DDDD",
        "...GG.....RRR",
        "..........RRR",
        "...........R."
    });

    static String[] QUEEN = mirror(new String[]{
        ".....O.......",
        "......O....RR",
        ".......O..RRR",
        "........RRRYR",
        "WW.....RRRRRR",
        "WWW...RROORRR",
        ".WWWWRRRRRRRR",
        "..WWWWRROORRR",
        "...WWWWRRRRRR",
        "....WW..ROORR",
        "........RRRRR",
        ".........ROOR",
        "..........RRR",
        "............R"
    });

    static String[] FORTRESS = mirror(new String[]{
        "..TT.......SS",
        "..TT......SSS",
        ".SSSS....SSLS",
        "SSSSSSSSSSSSS",
        "SLLSSDSSSSRRR",
        "SSSSSDSSSRRYR",
        "SDDSSDSSSSRRR",
        "SSSSSSSSSSSSS",
        ".SSDDSSSDDSSS",
        "..SS.....SSSS",
        "..GG......GGG",
        "..GG.......G."
    });

    static String[] EYE = mirror(new String[]{
        ".........PPPP",
        "......PPPMMMM",
        "....PPMMMMMMM",
        "...PMMWWWWWWW",
        "..PMWWWWWWWWW",
        ".PMWWWWWWWWWW",
        "PPMWWWWWWWWWW",
        ".PMWWWWWWWWWW",
        "..PMWWWWWWWWW",
        "...PMMWWWWWWW",
        "....PPMMMMMMM",
        "......PPPMMMM",
        ".........PPPP"
    });

    static String[] KING_CLAW = mirror(new String[]{
        "CC...........",
        "CCC.......WW.",
        "CC.C.....WYB.",
        ".CCCC...RRRRR",
        "..CCC..RRRRRR",
        "...CC.RROORRR",
        "....CRRROORRR",
        "....RRRRDDRRR",
        "...RRRRRRRRRR",
        "..RR.RRRRRRRR",
        ".RR...DDDDDDD",
        "RR..RR..DDDDD",
        "R..RR....RRRR",
        "..R.........."
    });

    static String[] JELLY_QUEEN = mirror(new String[]{
        "........CCCCC",
        "......CCCWWWC",
        "....CCCCWWCCC",
        "...PPPPPPPPPP",
        "..PPPPYPPPYPP",
        ".PPPPPYPPPYPP",
        "PPPPPPPPPPPPP",
        "CCCCCCCCCCCCC",
        ".MM..MMM..MMM",
        "..MM..MM...MM",
        ".MM....MM..MM",
        "..MM..MM....M",
        "...M...MM...M",
        "..M.....M...."
    });

    static String[] IRON_JAW = mirror(new String[]{
        "...........DD",
        "..........DDD",
        "........BBBBB",
        "......BBBBBBB",
        "....BBBBLLLBB",
        "..BBBBYYBBBBB",
        "BBBBBBYRBBBBB",
        ".BBBBBBBBBBBB",
        "..BBBWWWWWWWW",
        "...BBW.W.W.W.",
        "....BW.W.W.W.",
        "....BBBBLLLLL",
        "......BBBBBBB"
    });

    static String[] KRAKEN_HEAD = mirror(new String[]{
        "........DDDDD",
        "......DDKRRRR",
        ".....DRKRRRRR",
        "....DRRRRRRRR",
        "...DRRKRWWWWW",
        "..DRRRRWWWWWW",
        "..DRRRRWWWWWW",
        "..DRRRRWWWWWW",
        "...DRRRWWWWWW",
        "..DDRRRRRRRRR",
        ".DDKRRRRKRRRR",
        "..DDRR.RR.RRR",
        ".DD.RR..RR.DD",
        "D..RR....RR.."
    });

    public static BufferedImage coin;
    public static BufferedImage pearl;
    public static BufferedImage[][] ufo = new BufferedImage[7][2];
    public static BufferedImage[] ufoWhite = new BufferedImage[7];
    public static BufferedImage[][] sea = new BufferedImage[7][2];
    public static BufferedImage[] seaWhite = new BufferedImage[7];

    public static BufferedImage[] boss = new BufferedImage[4];
    public static BufferedImage[] bossWhite = new BufferedImage[4];
    public static BufferedImage[] seaBoss = new BufferedImage[4];
    public static BufferedImage[] seaBossWhite = new BufferedImage[4];

    static final BufferedImage poisonBubble = make(new String[]{
        "...gggg...", "..grrrrg..", ".grhhhhrg.",
        ".rhWWtttr.", "grWWttttrg", "grWtttttrg",
        "grttttttrg", "grttttthrg", ".rtttthhr.",
        ".grhhhhrg.", "..grrrrg..", "...gggg..."
    }, new char[]{'g', 'r', 'h', 't', 'W'}, new Color[]{
        new Color(255, 45, 105, 105), new Color(255, 60, 110), new Color(255, 180, 185),
        new Color(220, 15, 90, 125), Color.WHITE
    }, 1);

    static final String[] urchin = {
        "......hh......", ".h....rr....h.", "..r.rrrrrr.r..",
        "...rrhhhhrr...", "..rrhWWtttrr..", "..rhWWtttttr..",
        "hrrhWttttttrrh", "hrrttttttthrrh", "..rtttttthhr..",
        "..rrtttthhrr..", "...rrhhhhrr...", "..r.rrrrrr.r..",
        ".h....rr....h.", "......hh......"
    };
    static final BufferedImage coralUrchin = make(urchin, new char[]{'r', 'h', 't', 'W'}, new Color[]{
        new Color(255, 100, 55), new Color(255, 222, 130), new Color(206, 40, 32, 180), Color.WHITE
    }, 1);
    static final BufferedImage inkUrchin = make(urchin, new char[]{'r', 'h', 't', 'W'}, new Color[]{
        new Color(255, 75, 195), new Color(255, 190, 250), new Color(115, 30, 165, 190), Color.WHITE
    }, 1);

    static BufferedImage seaShot(String[] rows, Color accent, int scale) {
        return make(rows, new char[]{'D', 'C', 'W', 'A'}, new Color[]{
            new Color(10, 95, 135), new Color(75, 235, 245), Color.WHITE, accent
        }, scale);
    }

    static final String[] harpoon = {
        "....W....", "...CWC...", "...CWC...", "..CWWWC..", "..CWWCC..",
        ".ACWWCCA.", ".A.DWD.A.", "...DWD...", "...DWD...", "...DWD...",
        "...ACA...", "...ACA...", "..ACWCA..", "..A.D.A..", ".A.....A."
    };
    static final BufferedImage spear = seaShot(harpoon, new Color(75, 235, 245), 1);
    static final BufferedImage twinSpear = seaShot(harpoon, new Color(180, 175, 255), 1);
    static final BufferedImage powerSpear = seaShot(harpoon, new Color(255, 235, 110), 1);
    static final BufferedImage needle = seaShot(new String[]{
        "...WW...", "...WW...", "..CWWC..", "..CWWC..",
        ".ACWWCA.", ".A.CC.A.", "...CC...", "...CC...",
        "...CC...", "...CC...", "...CC...", "...CC...",
        "...AA...", "..AWCA..", "..A..A..", "..A..A.."
    }, new Color(145, 255, 220), 1);
    static final BufferedImage heavyShot = seaShot(new String[]{
        "...CCC...", "..CWWWC..", ".CWWCCCD.", ".CWCCCDD.", ".DAAAAAD.",
        ".DAAAAAD.", ".DWWCCDD.", ".DWWCCDD.", ".DWWCCDD.", ".DDCCCDD.",
        ".CAAAAAC.", ".CDDDDDC.", "CC.AAA.CC", "C.......C"
    }, new Color(145, 255, 155), 1);
    static final BufferedImage torpedo = seaShot(new String[]{
        "....CCC....", "...CWWWC...", "..CWWWWCC..", ".CWWWWCCCD.", ".CWWWCCCCD.",
        ".DAAAAAAAD.", ".DAAAAAAAD.", ".DCWWCCCDD.", ".DCWWCCCDD.", ".DCWWCCCDD.",
        ".DCWWCCCDD.", ".DCWWCCCDD.", "..DCCCCDD..", ".CDDAAADDC.",
        ".CCDCCCDCC.", "CCADDDDDACC", "CA.DCCCD.AC", "C..DAAAD..C", "....CCC...."
    }, new Color(255, 225, 105), 1);
    static final BufferedImage depthCharge = seaShot(new String[]{
        "...CCC...", "..CWWCC..", ".CWWCCCD.", "CWCCAAACD", "CWCACACCD",
        "DCCCAAACD", ".DCCCCDD.", ".CADDDAC.", "CC.AAA.CC"
    }, new Color(185, 150, 255), 2);
    static final BufferedImage wakeBubble = make(new String[]{".W.", "C.C", ".C."},
            new char[]{'W', 'C'}, new Color[]{Color.WHITE, new Color(135, 245, 255, 180)}, 1);

    static {
        coin = make(COIN, new char[]{'Y', 'W', 'O'}, new Color[]{
            new Color(255, 200, 40), new Color(255, 250, 200), new Color(200, 130, 20)
        }, 3);

        pearl = make(PEARL, new char[]{'S', 'P', 'W', 'C'}, new Color[]{
            new Color(120, 175, 210), new Color(220, 240, 255), Color.WHITE, new Color(175, 215, 240)
        }, 3);

        Color[] bodies = {new Color(230, 70, 160), new Color(160, 80, 235), new Color(60, 120, 255)};
        char[] ufoKeys = {'C', 'W', 'P', 'Y', 'D'};
        for (int i = 0; i < 3; i++) {
            ufo[i][0] = make(UFO, ufoKeys, new Color[]{
                new Color(110, 230, 255), Color.WHITE, bodies[i], new Color(255, 230, 80), bodies[i].darker()
            }, 3);
            ufo[i][1] = make(UFO, ufoKeys, new Color[]{
                new Color(110, 230, 255), Color.WHITE, bodies[i], new Color(255, 120, 40), bodies[i].darker()
            }, 3);
            ufoWhite[i] = white(UFO, 3);

            Color jellyTop = i == 0 ? new Color(255, 150, 215) : (i == 1 ? new Color(200, 145, 255) : new Color(120, 235, 255));
            sea[i][0] = make(JELLY_A, ufoKeys, new Color[]{
                jellyTop, Color.WHITE, bodies[i], new Color(255, 240, 130), jellyTop.darker()
            }, 3);
            sea[i][1] = make(JELLY_B, ufoKeys, new Color[]{
                jellyTop, Color.WHITE, bodies[i], new Color(140, 255, 230), jellyTop.darker()
            }, 3);
            seaWhite[i] = white(JELLY_A, 3);
        }

        ufo[3][0] = make(DIVER, new char[]{'R', 'Y'}, new Color[]{new Color(230, 50, 60), new Color(255, 230, 80)}, 3);
        ufo[3][1] = make(DIVER, new char[]{'R', 'Y'}, new Color[]{new Color(230, 50, 60), new Color(255, 120, 40)}, 3);
        ufoWhite[3] = white(DIVER, 3);

        char[] crabKeys = {'C', 'R', 'W', 'Y'};
        sea[3][0] = make(CRAB_A, crabKeys, new Color[]{
            new Color(255, 110, 65), new Color(225, 48, 55), Color.WHITE, new Color(30, 20, 30)
        }, 3);
        sea[3][1] = make(CRAB_B, crabKeys, new Color[]{
            new Color(255, 140, 75), new Color(225, 48, 55), Color.WHITE, new Color(255, 230, 70)
        }, 3);
        seaWhite[3] = white(CRAB_A, 3);

        char[] armorKeys = {'S', 'L', 'R', 'D'};
        ufo[4][0] = make(ARMOR, armorKeys, new Color[]{
            new Color(130, 140, 165), new Color(210, 220, 235), new Color(230, 60, 60), new Color(70, 75, 95)
        }, 3);
        ufo[4][1] = make(ARMOR, armorKeys, new Color[]{
            new Color(130, 140, 165), new Color(210, 220, 235), new Color(255, 150, 60), new Color(70, 75, 95)
        }, 3);
        ufoWhite[4] = white(ARMOR, 3);

        char[] turtleKeys = {'G', 'L', 'D', 'F', 'W', 'Y'};
        sea[4][0] = make(TURTLE_A, turtleKeys, new Color[]{
            new Color(55, 150, 95), new Color(115, 205, 130), new Color(35, 95, 65),
            new Color(85, 185, 140), Color.WHITE, new Color(255, 220, 90)
        }, 3);
        sea[4][1] = make(TURTLE_B, turtleKeys, new Color[]{
            new Color(55, 150, 95), new Color(115, 205, 130), new Color(35, 95, 65),
            new Color(85, 185, 140), Color.WHITE, new Color(255, 220, 90)
        }, 3);
        seaWhite[4] = white(TURTLE_A, 3);

        char[] shooterKeys = {'G', 'W', 'Y', 'O'};
        ufo[5][0] = make(SHOOTER, shooterKeys, new Color[]{
            new Color(70, 190, 90), Color.WHITE, new Color(255, 230, 80), new Color(255, 140, 40)
        }, 3);
        ufo[5][1] = make(SHOOTER, shooterKeys, new Color[]{
            new Color(70, 190, 90), Color.WHITE, new Color(150, 255, 160), new Color(255, 200, 60)
        }, 3);
        ufoWhite[5] = white(SHOOTER, 3);

        char[] anglerKeys = {'Y', 'O', 'B', 'W'};
        sea[5][0] = make(ANGLER_A, anglerKeys, new Color[]{
            new Color(140, 255, 180), new Color(80, 180, 190), new Color(48, 88, 150), Color.WHITE
        }, 3);
        sea[5][1] = make(ANGLER_B, anglerKeys, new Color[]{
            new Color(255, 250, 110), new Color(110, 210, 210), new Color(48, 88, 150), Color.WHITE
        }, 3);
        seaWhite[5] = white(ANGLER_A, 3);

        char[] spikerKeys = {'R', 'D', 'Y'};
        ufo[6][0] = make(SPIKER, spikerKeys, new Color[]{
            new Color(255, 120, 45), new Color(110, 95, 130), new Color(255, 235, 90)
        }, 3);
        ufo[6][1] = make(SPIKER, spikerKeys, new Color[]{
            new Color(255, 65, 65), new Color(110, 95, 130), new Color(255, 180, 60)
        }, 3);
        ufoWhite[6] = white(SPIKER, 3);

        char[] pufferKeys = {'W', 'Y', 'B', 'O'};
        sea[6][0] = make(PUFFER_A, pufferKeys, new Color[]{
            new Color(245, 250, 255), new Color(245, 195, 65), new Color(25, 35, 55), new Color(220, 135, 45)
        }, 3);
        sea[6][1] = make(PUFFER_B, pufferKeys, new Color[]{
            new Color(255, 255, 200), new Color(255, 210, 80), new Color(25, 35, 55), new Color(230, 145, 50)
        }, 3);
        seaWhite[6] = white(PUFFER_A, 3);

        boss[0] = make(MOTHERSHIP, new char[]{'C', 'W', 'P', 'Y', 'D', 'G', 'R'}, new Color[]{
            new Color(110, 230, 255), Color.WHITE, new Color(215, 60, 170), new Color(255, 230, 80),
            new Color(110, 30, 100), new Color(110, 115, 135), new Color(255, 60, 60)
        }, 5);
        boss[1] = make(QUEEN, new char[]{'O', 'R', 'Y', 'W'}, new Color[]{
            new Color(255, 150, 40), new Color(200, 40, 55), new Color(255, 240, 90), new Color(255, 180, 200, 170)
        }, 5);
        boss[2] = make(FORTRESS, new char[]{'S', 'L', 'D', 'T', 'R', 'Y', 'G'}, new Color[]{
            new Color(130, 140, 160), new Color(200, 210, 225), new Color(60, 65, 85), new Color(95, 100, 120),
            new Color(225, 50, 50), new Color(255, 230, 90), new Color(75, 80, 95)
        }, 5);
        boss[3] = make(EYE, new char[]{'P', 'M', 'W'}, new Color[]{
            new Color(80, 30, 120), new Color(170, 60, 200), new Color(235, 230, 245)
        }, 5);

        String[][] bossRows = {MOTHERSHIP, QUEEN, FORTRESS, EYE};
        for (int i = 0; i < 4; i++) {
            bossWhite[i] = white(bossRows[i], 5);
        }

        seaBoss[0] = make(KING_CLAW, new char[]{'C', 'R', 'O', 'D', 'W', 'Y', 'B'}, new Color[]{
            new Color(255, 115, 55), new Color(215, 45, 50), new Color(255, 175, 80),
            new Color(125, 25, 35), Color.WHITE, new Color(255, 235, 80), new Color(20, 20, 30)
        }, 5);
        seaBoss[1] = make(JELLY_QUEEN, new char[]{'C', 'W', 'P', 'Y', 'M'}, new Color[]{
            new Color(120, 245, 255), Color.WHITE, new Color(230, 75, 190),
            new Color(255, 240, 120), new Color(175, 95, 245)
        }, 5);
        seaBoss[2] = make(IRON_JAW, new char[]{'D', 'B', 'L', 'Y', 'R', 'W'}, new Color[]{
            new Color(50, 75, 105), new Color(80, 120, 160), new Color(155, 195, 220),
            new Color(255, 220, 70), new Color(235, 50, 55), new Color(245, 250, 255)
        }, 5);
        seaBoss[3] = make(KRAKEN_HEAD, new char[]{'D', 'R', 'K', 'W'}, new Color[]{
            new Color(75, 22, 85), new Color(155, 42, 130), new Color(90, 245, 220), new Color(240, 235, 245)
        }, 5);

        String[][] seaBossRows = {KING_CLAW, JELLY_QUEEN, IRON_JAW, KRAKEN_HEAD};
        for (int i = 0; i < 4; i++) {
            seaBossWhite[i] = white(seaBossRows[i], 5);
        }
    }

    public static BufferedImage getCurrency() {
        return Theme.isOcean() ? pearl : coin;
    }

    public static BufferedImage getEnemy(int type, int frameIdx) {
        int t = Math.max(0, Math.min(6, type));
        return Theme.isOcean() ? sea[t][frameIdx % 2] : ufo[t][frameIdx % 2];
    }

    public static BufferedImage getEnemyWhite(int type) {
        int t = Math.max(0, Math.min(6, type));
        return Theme.isOcean() ? seaWhite[t] : ufoWhite[t];
    }

    public static BufferedImage getBoss(int type) {
        return Theme.isOcean() ? seaBoss[type] : boss[type];
    }

    public static BufferedImage getBossWhite(int type) {
        return Theme.isOcean() ? seaBossWhite[type] : bossWhite[type];
    }

    static String[] mirror(String[] half) {
        String[] out = new String[half.length];
        for (int i = 0; i < half.length; i++) {
            String h = half[i];
            String back = new StringBuilder(h.substring(0, h.length() - 1)).reverse().toString();
            out[i] = h + back;
        }
        return out;
    }

    public static BufferedImage white(String[] rows, int scale) {
        int w = 0;
        for (String r : rows) {
            if (r.length() > w) {
                w = r.length();
            }
        }
        BufferedImage img = new BufferedImage(w * scale, rows.length * scale, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE);
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < rows[y].length(); x++) {
                if (rows[y].charAt(x) != '.') {
                    g.fillRect(x * scale, y * scale, scale, scale);
                }
            }
        }
        g.dispose();
        return img;
    }

    public static BufferedImage make(String[] rows, char[] keys, Color[] colors, int scale) {
        int w = 0;
        for (String r : rows) {
            if (r.length() > w) {
                w = r.length();
            }
        }
        int h = rows.length;
        BufferedImage img = new BufferedImage(w * scale, h * scale, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < rows[y].length(); x++) {
                char c = rows[y].charAt(x);
                for (int k = 0; k < keys.length; k++) {
                    if (keys[k] == c) {
                        g.setColor(colors[k]);
                        g.fillRect(x * scale, y * scale, scale, scale);
                    }
                }
            }
        }
        g.dispose();
        return img;
    }
}
