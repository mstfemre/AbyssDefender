package proje;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.Random;

public class Asteroid {

    static Random rnd = new Random();

    double x, y, vx, vy;
    int size;
    int px;
    int hp;
    BufferedImage img;

    public Asteroid(int size, double x, double y, double vx, double vy) {
        this.size = size;
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        if (size == 0) {
            px = 24;
            hp = 10;
        } else if (size == 1) {
            px = 39;
            hp = 18;
        } else {
            px = 63;
            hp = 28;
        }
        img = makeImage();
    }

    public int contactDamage() {
        return 12 + size * 9;
    }

    public boolean hit(int dmg) {
        hp -= dmg;
        return hp <= 0;
    }

    BufferedImage makeImage() {
        int n = px / 3;
        BufferedImage im = new BufferedImage(px, px, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = im.createGraphics();

        boolean ocean = Theme.isOcean();
        int r, gr, b;
        if (ocean) {
            if (rnd.nextBoolean()) {
                r = 68;
                gr = 112;
                b = 118;
            } else {
                r = 82;
                gr = 102;
                b = 92;
            }
        } else if (rnd.nextBoolean()) {
            r = 125;
            gr = 88;
            b = 60;
        } else {
            r = 118;
            gr = 112;
            b = 108;
        }

        double a1 = rnd.nextDouble() * 6.28;
        double a2 = rnd.nextDouble() * 6.28;
        double[] cx = new double[3];
        double[] cy = new double[3];
        double[] cr = new double[3];
        for (int i = 0; i < 3; i++) {
            cx[i] = n * (0.3 + rnd.nextDouble() * 0.4);
            cy[i] = n * (0.3 + rnd.nextDouble() * 0.4);
            cr[i] = n * (0.08 + rnd.nextDouble() * 0.1);
        }

        double c = (n - 1) / 2.0;
        for (int yy = 0; yy < n; yy++) {
            for (int xx = 0; xx < n; xx++) {
                double dx = xx - c;
                double dy = yy - c;
                double dist = Math.sqrt(dx * dx + dy * dy);
                double ang = Math.atan2(dy, dx);
                double edge = c * (0.82 + 0.1 * Math.sin(ang * 3 + a1) + 0.07 * Math.sin(ang * 5 + a2));
                if (dist > edge) {
                    continue;
                }
                double light = 1.0 - (dx + dy) / (2.5 * c);
                if (dist > edge - 1.2) {
                    light -= 0.35;
                }
                boolean mossSpot = false;
                for (int i = 0; i < 3; i++) {
                    double ex = xx - cx[i];
                    double ey = yy - cy[i];
                    if (ex * ex + ey * ey < cr[i] * cr[i]) {
                        if (ocean) {
                            mossSpot = true;
                        } else {
                            light -= 0.3;
                        }
                    }
                }
                if (rnd.nextInt(9) == 0) {
                    light -= 0.12;
                }
                if (light < 0.3) {
                    light = 0.3;
                }
                if (light > 1.4) {
                    light = 1.4;
                }
                if (ocean && mossSpot) {
                    if ((xx + yy) % 3 == 0) {
                        g.setColor(new Color(clamp(220 * light), clamp(105 * light), clamp(135 * light)));
                    } else {
                        g.setColor(new Color(clamp(45 * light), clamp(165 * light), clamp(120 * light)));
                    }
                } else {
                    g.setColor(new Color(clamp(r * light), clamp(gr * light), clamp(b * light)));
                }
                g.fillRect(xx * 3, yy * 3, 3, 3);
            }
        }
        g.dispose();
        return im;
    }

    int clamp(double v) {
        if (v > 255) {
            return 255;
        }
        if (v < 0) {
            return 0;
        }
        return (int) v;
    }

    public void update(double f) {
        x += vx * f;
        y += vy * f;
        if (x < 0 && vx < 0) {
            vx = -vx;
        }
        if (x + px > GalaxyDefender.W && vx > 0) {
            vx = -vx;
        }
    }

    public boolean isOut() {
        return y > GalaxyDefender.H + 10;
    }

    public Rectangle getBounds() {
        int m = px / 6;
        return new Rectangle((int) x + m, (int) y + m, px - 2 * m, px - 2 * m);
    }

    public Color getColor() {
        return new Color(img.getRGB(px / 2, px / 2));
    }

    public void draw(Graphics2D g) {
        g.drawImage(img, (int) x, (int) y, null);
    }
}
