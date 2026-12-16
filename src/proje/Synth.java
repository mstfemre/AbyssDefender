package proje;

import java.util.HashMap;
import java.util.Random;

public class Synth {

    static final int SR = Sound.SR;
    static Random rnd = new Random(7);

    static double frac(double p) {
        return p - Math.floor(p);
    }

    static double square(double p, double duty) {
        if (frac(p) < duty) {
            return 1;
        }
        return -1;
    }

    static double tri(double p) {
        return 4 * Math.abs(frac(p) - 0.5) - 1;
    }

    static double saw(double p) {
        return 2 * frac(p) - 1;
    }

    static double noise() {
        return rnd.nextDouble() * 2 - 1;
    }

    static double freq(int midi) {
        return 440 * Math.pow(2, (midi - 69) / 12.0);
    }

    static float[] buf(double sec) {
        return new float[(int) (sec * SR)];
    }

    static int at(double sec) {
        return (int) (sec * SR);
    }

    static double wave(int type, double ph, double duty) {
        if (type == 0) {
            return square(ph, duty);
        } else if (type == 1) {
            return tri(ph);
        } else if (type == 2) {
            return saw(ph);
        }
        return Math.sin(ph * 2 * Math.PI);
    }

    static short[] pcm(float[] b, double gain) {
        short[] s = new short[b.length];
        for (int i = 0; i < b.length; i++) {
            double v = b[i] * gain;
            if (v > 1) {
                v = 1;
            }
            if (v < -1) {
                v = -1;
            }
            s[i] = (short) (v * 32000);
        }
        return s;
    }

    static void sweep(float[] b, int start, double dur, double f0, double f1, double duty, double vol, int type) {
        int n = (int) (dur * SR);
        double ph = 0;
        for (int i = 0; i < n && start + i < b.length; i++) {
            double t = (double) i / n;
            double f = f0 * Math.pow(f1 / f0, t);
            ph += f / SR;
            double env = Math.pow(1 - t, 1.6);
            if (i < 40) {
                env *= i / 40.0;
            }
            b[start + i] += (float) (wave(type, ph, duty) * env * vol);
        }
    }

    static void tone(float[] b, int start, double dur, double f, double duty, double vol, int type) {
        int n = (int) (dur * SR);
        double ph = 0;
        for (int i = 0; i < n && start + i < b.length; i++) {
            double t = (double) i / n;
            ph += f / SR;
            double env = 1 - t;
            if (i < 60) {
                env *= i / 60.0;
            }
            b[start + i] += (float) (wave(type, ph, duty) * env * vol);
        }
    }

    static void noiseBurst(float[] b, int start, double dur, double vol, double cut0, double cut1, int crush) {
        int n = (int) (dur * SR);
        double lp = 0;
        double held = 0;
        for (int i = 0; i < n && start + i < b.length; i++) {
            double t = (double) i / n;
            double cut = cut0 + (cut1 - cut0) * t;
            if (crush <= 1 || i % crush == 0) {
                held = noise();
            }
            lp += (held - lp) * cut;
            double env = Math.pow(1 - t, 2);
            if (i < 30) {
                env *= i / 30.0;
            }
            b[start + i] += (float) (lp * env * vol);
        }
    }

    static void notes(float[] b, int[] midi, double step, double dur, double duty, double vol, int type) {
        for (int k = 0; k < midi.length; k++) {
            tone(b, at(k * step), dur, freq(midi[k]), duty, vol, type);
        }
    }

    public static HashMap<String, short[]> makeSfx() {
        HashMap<String, short[]> m = new HashMap<String, short[]>();
        float[] b;

        b = buf(0.1);
        sweep(b, 0, 0.1, 1500, 320, 0.5, 1, 0);
        m.put("shoot0", pcm(b, 0.17));

        b = buf(0.06);
        sweep(b, 0, 0.06, 2400, 1000, 0.25, 1, 0);
        m.put("shoot1", pcm(b, 0.13));

        b = buf(0.14);
        sweep(b, 0, 0.14, 800, 160, 0.5, 1, 0);
        noiseBurst(b, 0, 0.08, 0.6, 0.6, 0.2, 1);
        m.put("shoot2", pcm(b, 0.2));

        b = buf(0.1);
        sweep(b, 0, 0.1, 1100, 360, 0.25, 0.7, 0);
        sweep(b, 0, 0.1, 1150, 380, 0.25, 0.7, 0);
        m.put("shoot3", pcm(b, 0.15));

        b = buf(0.06);
        sweep(b, 0, 0.06, 2000, 700, 0.125, 1, 0);
        m.put("shoot4", pcm(b, 0.14));

        b = buf(0.09);
        sweep(b, 0, 0.09, 420, 900, 0.5, 1, 1);
        m.put("eshoot", pcm(b, 0.14));

        b = buf(0.09);
        sweep(b, 0, 0.09, 300, 650, 0.5, 1, 1);
        m.put("bshoot", pcm(b, 0.1));

        b = buf(0.4);
        noiseBurst(b, 0, 0.4, 1, 0.5, 0.03, 2);
        sweep(b, 0, 0.25, 200, 40, 0.5, 0.6, 3);
        m.put("explode", pcm(b, 0.42));

        b = buf(1.4);
        noiseBurst(b, 0, 1.4, 1, 0.35, 0.01, 3);
        sweep(b, 0, 0.9, 110, 28, 0.5, 1, 3);
        m.put("bigboom", pcm(b, 0.8));

        b = buf(0.2);
        noiseBurst(b, 0, 0.2, 1, 0.4, 0.05, 5);
        m.put("rock", pcm(b, 0.4));

        b = buf(0.08);
        tone(b, 0, 0.08, 1800, 0.5, 0.5, 0);
        tone(b, 0, 0.08, 2750, 0.5, 0.4, 0);
        m.put("clank", pcm(b, 0.14));

        b = buf(0.03);
        tone(b, 0, 0.03, 900, 0.5, 1, 0);
        m.put("tick", pcm(b, 0.09));

        b = buf(0.45);
        sweep(b, 0, 0.45, 700, 110, 0.5, 1, 2);
        noiseBurst(b, 0, 0.3, 0.7, 0.5, 0.05, 2);
        m.put("hurt", pcm(b, 0.45));

        b = buf(0.4);
        tone(b, 0, 0.35, 2093, 0.5, 0.4, 3);
        tone(b, 0, 0.3, 2637, 0.5, 0.35, 3);
        tone(b, 0, 0.25, 3322, 0.5, 0.3, 3);
        noiseBurst(b, 0, 0.12, 0.6, 0.9, 0.5, 1);
        m.put("shieldbreak", pcm(b, 0.35));

        b = buf(0.32);
        notes(b, new int[]{84, 88, 91, 96}, 0.055, 0.1, 0.25, 0.8, 0);
        m.put("powerup", pcm(b, 0.22));

        b = buf(0.45);
        notes(b, new int[]{79, 83, 86, 91, 95, 98}, 0.05, 0.12, 0.25, 0.8, 0);
        m.put("oneup", pcm(b, 0.22));

        b = buf(0.22);
        notes(b, new int[]{88, 93}, 0.08, 0.13, 0.5, 0.7, 1);
        notes(b, new int[]{88, 93}, 0.08, 0.13, 0.25, 0.25, 0);
        m.put("ready", pcm(b, 0.3));

        b = buf(0.45);
        sweep(b, 0, 0.4, 250, 1600, 0.25, 1, 0);
        for (int k = 0; k < 4; k++) {
            tone(b, at(0.25 + k * 0.04), 0.07, freq(84 + k * 4), 0.5, 0.5, 0);
        }
        m.put("ab0", pcm(b, 0.24));

        b = buf(0.5);
        noiseBurst(b, 0, 0.5, 1, 0.05, 0.6, 1);
        sweep(b, 0, 0.45, 300, 1200, 0.5, 0.3, 3);
        m.put("ab1", pcm(b, 0.4));

        b = buf(0.6);
        sweep(b, 0, 0.6, 220, 330, 0.5, 0.5, 1);
        sweep(b, 0, 0.6, 277, 415, 0.5, 0.5, 1);
        sweep(b, 0, 0.6, 330, 495, 0.5, 0.5, 1);
        m.put("ab2", pcm(b, 0.32));

        b = buf(1.0);
        sweep(b, 0, 0.8, 130, 30, 0.5, 1, 3);
        sweep(b, 0, 0.6, 400, 2400, 0.25, 0.25, 0);
        noiseBurst(b, 0, 0.6, 0.6, 0.3, 0.02, 2);
        m.put("ab3", pcm(b, 0.55));

        b = buf(1.45);
        for (int k = 0; k < 8; k++) {
            double f;
            if (k % 2 == 0) {
                f = 660;
            } else {
                f = 880;
            }
            tone(b, at(k * 0.18), 0.18, f, 0.5, 0.8, 0);
        }
        m.put("siren", pcm(b, 0.2));

        b = buf(1.0);
        double ph = 0;
        for (int i = 0; i < b.length; i++) {
            double t = (double) i / SR;
            double f = 85 * (1 + 0.15 * Math.sin(2 * Math.PI * 8 * t));
            ph += f / SR;
            double env = 1 - (double) i / b.length;
            b[i] += (float) (saw(ph) * env * 0.8);
        }
        noiseBurst(b, 0, 0.8, 0.5, 0.2, 0.02, 2);
        m.put("roar", pcm(b, 0.45));

        b = buf(0.5);
        notes(b, new int[]{72, 79, 84, 88, 91}, 0.07, 0.14, 0.5, 0.8, 0);
        m.put("wave", pcm(b, 0.2));

        b = buf(0.04);
        tone(b, 0, 0.04, 1200, 0.5, 1, 0);
        m.put("click", pcm(b, 0.1));

        b = buf(0.02);
        tone(b, 0, 0.02, 2000, 0.5, 1, 1);
        m.put("hover", pcm(b, 0.06));

        b = buf(0.05);
        sweep(b, 0, 0.05, 700, 1000, 0.5, 1, 0);
        m.put("move", pcm(b, 0.1));

        b = buf(0.7);
        sweep(b, 0, 0.6, 150, 1300, 0.5, 0.6, 0);
        noiseBurst(b, 0, 0.7, 0.8, 0.05, 0.5, 1);
        m.put("launch", pcm(b, 0.32));

        b = buf(0.16);
        notes(b, new int[]{81, 76}, 0.07, 0.09, 0.5, 0.8, 0);
        m.put("pause", pcm(b, 0.15));

        b = buf(0.28);
        noiseBurst(b, 0, 0.28, 1, 0.1, 0.7, 1);
        sweep(b, 0, 0.22, 350, 1500, 0.25, 0.5, 0);
        m.put("dash", pcm(b, 0.3));

        b = buf(0.95);
        tone(b, 0, 0.42, 1320, 0.5, 0.75, 3);
        tone(b, at(0.46), 0.45, 1320, 0.5, 0.55, 3);
        m.put("sonar", pcm(b, 0.28));

        b = buf(0.55);
        notes(b, new int[]{76, 79, 83, 88, 91, 96}, 0.06, 0.14, 0.5, 0.8, 1);
        m.put("levelup", pcm(b, 0.28));

        b = buf(0.75);
        noiseBurst(b, 0, 0.75, 1, 0.45, 0.02, 2);
        sweep(b, 0, 0.55, 150, 32, 0.5, 0.9, 3);
        m.put("mineboom", pcm(b, 0.65));

        b = buf(0.5);
        notes(b, new int[]{72, 76, 79, 84}, 0.07, 0.14, 0.5, 0.8, 3);
        m.put("revive", pcm(b, 0.3));

        for (int i = 0; i < 5; i++) {
            b = buf(0.5);
            noiseBurst(b, 0, 0.4, 0.6, 0.08, 0.015, 1);
            sweep(b, 0, 0.4, 260 + i * 45, 75, 0.5, 0.8, 3);
            tone(b, at(0.12), 0.18, 650 + i * 80, 0.5, 0.3, 3);
            m.put("o_shoot" + i, pcm(b, 0.35));
        }
        b = buf(0.45);
        sweep(b, 0, 0.4, 180, 60, 0.5, 0.8, 3);
        noiseBurst(b, 0, 0.4, 0.6, 0.06, 0.01, 1);
        m.put("o_eshoot", pcm(b, 0.35));
        m.put("o_bshoot", pcm(b, 0.35));
        b = buf(0.8);
        noiseBurst(b, 0, 0.8, 1, 0.06, 0.008, 1);
        sweep(b, 0, 0.7, 115, 30, 0.5, 1, 3);
        tone(b, at(0.15), 0.3, 400, 0.5, 0.25, 3);
        m.put("o_explode", pcm(b, 0.55));
        m.put("o_bigboom", pcm(b, 0.7));
        m.put("o_mineboom", pcm(b, 0.65));
        b = buf(0.6);
        notes(b, new int[]{72, 76, 81, 88}, 0.1, 0.3, 0.5, 0.8, 3);
        m.put("o_powerup", pcm(b, 0.3));
        b = buf(0.55);
        sweep(b, 0, 0.5, 180, 45, 0.5, 1, 3);
        noiseBurst(b, 0, 0.5, 0.7, 0.05, 0.01, 1);
        m.put("o_hurt", pcm(b, 0.5));
        return m;
    }
}
