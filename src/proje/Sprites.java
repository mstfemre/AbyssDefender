package proje;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/** Piksel cizimlerini resme donusturur. */
public class Sprites {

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

    static String[] RAY_A = {
        "....CCC....",
        "..CCWWWCC..",
        ".CBBBBBBBC.",
        "CBWBBBBBWBC",
        ".C.BBBBB.C.",
        ".....B....."
    };

    static String[] RAY_B = {
        "....CCC....",
        "..CCWWWCC..",
        ".CBBBBBBBC.",
        "CBYBBBBBYBC",
        "C..BBBBB..C",
        "....B.B...."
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

    static String[] KING_CLAW = mirror(new String[]{
        ".CCC.........",
        "CC.CC........",
        "CC..C...W....",
        "CCC.C...B....",
        ".CCCC...Y....",
        "..CC...RRRRRR",
        "...CC.RROROOR",
        "....CRRRRRRRR",
        "D..RRRRDRRRRR",
        ".DD.RRRRRRDRR",
        "D..DRRRRRRRRR",
        ".DD..DRRRRRRR",
        "D...D..DDDDDD",
        "....D........"
    });

    static String[] SERPENT = mirror(new String[]{
        "......D...",
        "......DD..",
        "F....GGGGG",
        "FF..GGDGGG",
        ".FFFGGYDGG",
        "..FFGGGGGG",
        ".FFFGGGGLG",
        "FF..GGGLLL",
        "F....GLLDL",
        ".....GWRRR",
        "......GRRR",
        ".......WRW",
        ".......GLL",
        ".......GGG"
    });

    static String[] SERPENT_BIG = {
        "...GGG...",
        ".GGGGGGG.",
        ".GGLLLGG.",
        "GGLLFLLGG",
        "GGLFFFLGG",
        "GGLLFLLGG",
        ".GGLLLGG.",
        ".GGGGGGG.",
        "...GGG..."
    };

    static String[] SERPENT_MID = {
        "..GGG..",
        ".GGLGG.",
        "GGLFLGG",
        "GLFFFLG",
        "GGLFLGG",
        ".GGLGG.",
        "..GGG.."
    };

    static String[] SERPENT_TAIL = {
        ".F.F.",
        "FGGGF",
        ".GLG.",
        "FGGGF",
        ".F.F."
    };

    static String[] VOLT_RAY = mirror(new String[]{
        "..........C..",
        ".........CC..",
        "........CBBLL",
        ".......CBWBLL",
        "C.....CBBBBLL",
        "CC..CCBBYBBLL",
        ".CCCBBBYBYBLL",
        "..CBBBBBYBBLL",
        "...CCBBBBBBLL",
        ".....CCBBDBLL",
        ".......CCBDLL",
        ".........CBDL",
        "............D",
        "............Y"
    });

    static String[] IRON_JAW = mirror(new String[]{
        "...........DD",
        "..........DBB",
        ".........DBBB",
        "......DDDBBBB",
        "....DDBBBBBBB",
        "..DDBBBLLBBBB",
        "DDBBBBLLLLLLL",
        ".DDBYRBLLLLLL",
        "..DDBBBDDDDDD",
        "...DDBDWDWDWD",
        "....DDRRRRRRR",
        ".....DDWDWDWD",
        ".......DDDDDD"
    });

    static String[] KRAKEN_HEAD = mirror(new String[]{
        "........DDDDD",
        "......DDRRRRR",
        ".....DRRKRRRR",
        "....DRRRRRRRR",
        "...DRRRDDDDDD",
        "..DRRRDWWWWWW",
        "..DRRDWWWWWWW",
        ".DRKRDWWWWWWW",
        ".DRRRDWWWWWWW",
        "..DRRDWWWWWWW",
        "..DRRRDWWWWWW",
        "...DRRRDDDDDD",
        "....DDRRRRRRR",
        "......DDDDDDD"
    });

    public static BufferedImage pearl;
    public static BufferedImage[][] sea = new BufferedImage[8][2];
    public static BufferedImage[] seaWhite = new BufferedImage[8];

    public static BufferedImage[] seaBoss = new BufferedImage[5];
    public static BufferedImage[] seaBossWhite = new BufferedImage[5];
    public static BufferedImage[] serpentSeg = new BufferedImage[3];
    public static BufferedImage[] serpentSegWhite = new BufferedImage[3];

    static final BufferedImage poisonBubble = make(new String[]{
        "...gggg...", "..grrrrg..", ".grhhhhrg.",
        ".rhWWtttr.", "grWWttttrg", "grWtttttrg",
        "grttttttrg", "grttttthrg", ".rtttthhr.",
        ".grhhhhrg.", "..grrrrg..", "...gggg..."
    }, new char[]{'g', 'r', 'h', 't', 'W'}, new Color[]{
        new Color(255, 45, 105, 105), new Color(255, 60, 110), new Color(255, 180, 185),
        new Color(220, 15, 90, 125), Color.WHITE
    }, 1);

    static final BufferedImage[] electricOrb = {makeElectricOrb(22), makeElectricOrb(18)};

    private static BufferedImage makeElectricOrb(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        int center = size / 2;
        graphics.setColor(new Color(80, 235, 255, 130));
        graphics.fillOval(0, 0, size, size);
        graphics.setColor(new Color(200, 250, 255));
        graphics.fillOval(center - 5, center - 5, 10, 10);
        graphics.setColor(new Color(255, 95, 210));
        graphics.fillOval(center - 2, center - 2, 4, 4);
        graphics.dispose();
        return image;
    }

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
        pearl = make(PEARL, new char[]{'S', 'P', 'W', 'C'}, new Color[]{
            new Color(120, 175, 210), new Color(220, 240, 255), Color.WHITE, new Color(175, 215, 240)
        }, 3);

        Color[] bodies = {new Color(230, 70, 160), new Color(160, 80, 235), new Color(60, 120, 255)};
        char[] jellyKeys = {'C', 'W', 'P', 'Y', 'D'};
        for (int i = 0; i < 3; i++) {
            Color jellyTop = i == 0 ? new Color(255, 150, 215) : (i == 1 ? new Color(200, 145, 255) : new Color(120, 235, 255));
            sea[i][0] = make(JELLY_A, jellyKeys, new Color[]{
                jellyTop, Color.WHITE, bodies[i], new Color(255, 240, 130), jellyTop.darker()
            }, 3);
            sea[i][1] = make(JELLY_B, jellyKeys, new Color[]{
                jellyTop, Color.WHITE, bodies[i], new Color(140, 255, 230), jellyTop.darker()
            }, 3);
            seaWhite[i] = white(JELLY_A, 3);
        }

        char[] crabKeys = {'C', 'R', 'W', 'Y'};
        sea[3][0] = make(CRAB_A, crabKeys, new Color[]{
            new Color(255, 110, 65), new Color(225, 48, 55), Color.WHITE, new Color(30, 20, 30)
        }, 3);
        sea[3][1] = make(CRAB_B, crabKeys, new Color[]{
            new Color(255, 140, 75), new Color(225, 48, 55), Color.WHITE, new Color(255, 230, 70)
        }, 3);
        seaWhite[3] = white(CRAB_A, 3);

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

        char[] anglerKeys = {'Y', 'O', 'B', 'W'};
        sea[5][0] = make(ANGLER_A, anglerKeys, new Color[]{
            new Color(140, 255, 180), new Color(80, 180, 190), new Color(48, 88, 150), Color.WHITE
        }, 3);
        sea[5][1] = make(ANGLER_B, anglerKeys, new Color[]{
            new Color(255, 250, 110), new Color(110, 210, 210), new Color(48, 88, 150), Color.WHITE
        }, 3);
        seaWhite[5] = white(ANGLER_A, 3);

        char[] pufferKeys = {'W', 'Y', 'B', 'O'};
        sea[6][0] = make(PUFFER_A, pufferKeys, new Color[]{
            new Color(245, 250, 255), new Color(245, 195, 65), new Color(25, 35, 55), new Color(220, 135, 45)
        }, 3);
        sea[6][1] = make(PUFFER_B, pufferKeys, new Color[]{
            new Color(255, 255, 200), new Color(255, 210, 80), new Color(25, 35, 55), new Color(230, 145, 50)
        }, 3);
        seaWhite[6] = white(PUFFER_A, 3);

        char[] rayKeys = {'C', 'W', 'B', 'Y'};
        sea[7][0] = make(RAY_A, rayKeys, new Color[]{
            new Color(110, 245, 255), Color.WHITE, new Color(55, 115, 225), new Color(255, 230, 80)
        }, 3);
        sea[7][1] = make(RAY_B, rayKeys, new Color[]{
            new Color(165, 255, 255), Color.WHITE, new Color(75, 145, 245), new Color(255, 160, 60)
        }, 3);
        seaWhite[7] = white(RAY_A, 3);

        seaBoss[0] = make(KING_CLAW, new char[]{'C', 'R', 'O', 'D', 'W', 'Y', 'B'}, new Color[]{
            new Color(255, 115, 55), new Color(215, 45, 50), new Color(255, 175, 80),
            new Color(125, 25, 35), Color.WHITE, new Color(255, 235, 80), new Color(20, 20, 30)
        }, 5);
        char[] serpentKeys = {'G', 'L', 'D', 'F', 'Y', 'W', 'R'};
        Color[] serpentColors = {
            new Color(40, 150, 125), new Color(150, 225, 175), new Color(20, 65, 60),
            new Color(235, 95, 60), new Color(255, 230, 70), new Color(245, 250, 255), new Color(190, 35, 60)
        };
        seaBoss[1] = make(SERPENT, serpentKeys, serpentColors, 5);
        String[][] segRows = {SERPENT_BIG, SERPENT_MID, SERPENT_TAIL};
        for (int i = 0; i < 3; i++) {
            serpentSeg[i] = make(segRows[i], serpentKeys, serpentColors, 5);
            serpentSegWhite[i] = white(segRows[i], 5);
        }
        seaBoss[2] = make(IRON_JAW, new char[]{'D', 'B', 'L', 'Y', 'R', 'W'}, new Color[]{
            new Color(50, 75, 105), new Color(80, 120, 160), new Color(155, 195, 220),
            new Color(255, 220, 70), new Color(235, 50, 55), new Color(245, 250, 255)
        }, 5);
        seaBoss[3] = make(KRAKEN_HEAD, new char[]{'D', 'R', 'K', 'W'}, new Color[]{
            new Color(75, 22, 85), new Color(155, 42, 130), new Color(90, 245, 220), new Color(240, 235, 245)
        }, 5);

        seaBoss[4] = make(VOLT_RAY, new char[]{'C', 'B', 'L', 'W', 'Y', 'D'}, new Color[]{
            new Color(110, 245, 255), new Color(55, 115, 225), new Color(95, 165, 245), Color.WHITE,
            new Color(255, 230, 80), new Color(25, 45, 110)
        }, 5);

        String[][] seaBossRows = {KING_CLAW, SERPENT, IRON_JAW, KRAKEN_HEAD, VOLT_RAY};
        for (int i = 0; i < 5; i++) {
            seaBossWhite[i] = white(seaBossRows[i], 5);
        }
    }

    public static BufferedImage getCurrency() {
        return pearl;
    }

    public static BufferedImage getEnemy(int type, int frameIdx) {
        int enemyType = Math.max(0, Math.min(7, type));
        return sea[enemyType][frameIdx % 2];
    }

    public static BufferedImage getEnemyWhite(int type) {
        int enemyType = Math.max(0, Math.min(7, type));
        return seaWhite[enemyType];
    }

    public static BufferedImage getBoss(int type) {
        return seaBoss[type];
    }

    public static BufferedImage getBossWhite(int type) {
        return seaBossWhite[type];
    }

    static String[] mirror(String[] half) {
        String[] result = new String[half.length];
        for (int i = 0; i < half.length; i++) {
            String leftHalf = half[i];
            String back = new StringBuilder(leftHalf.substring(0, leftHalf.length() - 1)).reverse().toString();
            result[i] = leftHalf + back;
        }
        return result;
    }

    public static BufferedImage white(String[] rows, int scale) {
        int width = 0;
        for (String row : rows) {
            if (row.length() > width) {
                width = row.length();
            }
        }
        BufferedImage image = new BufferedImage(width * scale, rows.length * scale, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(Color.WHITE);
        for (int drawY = 0; drawY < rows.length; drawY++) {
            for (int drawX = 0; drawX < rows[drawY].length(); drawX++) {
                if (rows[drawY].charAt(drawX) != '.') {
                    graphics.fillRect(drawX * scale, drawY * scale, scale, scale);
                }
            }
        }
        graphics.dispose();
        return image;
    }

    public static BufferedImage make(String[] rows, char[] keys, Color[] colors, int scale) {
        int width = 0;
        for (String row : rows) {
            if (row.length() > width) {
                width = row.length();
            }
        }
        int height = rows.length;
        BufferedImage image = new BufferedImage(width * scale, height * scale, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        for (int drawY = 0; drawY < height; drawY++) {
            for (int drawX = 0; drawX < rows[drawY].length(); drawX++) {
                char symbol = rows[drawY].charAt(drawX);
                for (int keyIndex = 0; keyIndex < keys.length; keyIndex++) {
                    if (keys[keyIndex] == symbol) {
                        graphics.setColor(colors[keyIndex]);
                        graphics.fillRect(drawX * scale, drawY * scale, scale, scale);
                    }
                }
            }
        }
        graphics.dispose();
        return image;
    }
}
