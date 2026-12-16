package proje;

import java.util.HashMap;

public class Music {

    static final int SR = GalaxyDefender.WEB ? Sound.SR / 2 : Sound.SR;
    static long bootAt = System.currentTimeMillis();
    static HashMap<String, short[]> tracks = new HashMap<String, short[]>();
    static ThreadLocal<Boolean> ocean = new ThreadLocal<Boolean>();
    static java.util.HashSet<String> loading = new java.util.HashSet<String>();
    static String[] ORDER = {"menu", "battle0", "boss", "endless", "clear", "gameover", "battle1", "battle2", "battle3", "victory"};

    static String[] MENU_CH = {"Am", "F", "C", "G", "Am", "F", "G", "E"};
    static String MENU_LEAD =
            "E5 - - - A5 - - - B5 - C6 - B5 - A5 - "
            + "C6 - - - A5 - - - F5 - - - A5 - C6 - "
            + "G5 - - - E5 - - - C5 - E5 - G5 - C6 - "
            + "B5 - - - - - - - D6 - C6 - B5 - G5 - "
            + "E5 - - - A5 - - - B5 - C6 - D6 - E6 - "
            + "F6 - E6 - C6 - - - A5 - - - C6 - F6 - "
            + "E6 - D6 - B5 - - - G5 - - - D6 - B5 - "
            + "G#5 - - - B5 - - - E6 - - - - - - -";

    static String[] BATTLE_CH = {"Am", "Am", "F", "G", "Am", "Am", "Dm", "E"};
    static String BATTLE_LEAD =
            "A4 - C5 - E5 - A5 - G5 - E5 - C5 - E5 - "
            + "A5 - - - G5 - A5 - C6 - - - B5 - A5 - "
            + "F5 - A5 - C6 - A5 - F5 - - - E5 - F5 - "
            + "G5 - - - B5 - - - D6 - - - B5 - G5 - "
            + "A5 - E5 - A5 - C6 - B5 - A5 - G5 - A5 - "
            + "E6 - - - D6 - C6 - D6 - - - C6 - B5 - "
            + "A5 - D6 - F6 - D6 - A5 - F5 - D5 - F5 - "
            + "E5 - G#5 - B5 - E6 - D6 - B5 - G#5 - B5 -";

    static String[] BOSS_CH = {"Em", "Em", "F", "Em", "Em", "Em", "D", "B"};
    static String BOSS_LEAD =
            "E5 - E5 - G5 - E5 - F5 - E5 - D5 - E5 - "
            + "B5 - - - A5 - G5 - F#5 - G5 - A5 - B5 - "
            + "C6 - - - B5 - A5 - F5 - - - A5 - C6 - "
            + "B5 - - - - - - - E5 - - - - - - - "
            + "E6 - D6 - B5 - G5 - E6 - D6 - B5 - G5 - "
            + "F6 - E6 - D6 - B5 - C6 - B5 - A5 - G5 - "
            + "F#5 - A5 - D6 - A5 - F#5 - A5 - D6 - F#6 - "
            + "D#6 - - - B5 - - - F#5 - - - D#5 - - -";

    static String[] END_CH = {"Cm", "G#", "D#", "A#", "Cm", "G#", "A#", "G"};
    static String END_LEAD =
            "C5 - D#5 - G5 - C6 - G5 - D#5 - G5 - C6 - "
            + "C6 - - - D#6 - C6 - G#5 - - - G5 - G#5 - "
            + "G5 - - - A#5 - G5 - D#5 - - - F5 - G5 - "
            + "F5 - - - A#5 - - - D6 - C6 - A#5 - F5 - "
            + "G5 - C6 - D#6 - C6 - G6 - - - F6 - D#6 - "
            + "D#6 - C6 - G#5 - C6 - D#6 - - - C6 - - - "
            + "D6 - A#5 - F5 - A#5 - D6 - F6 - D6 - A#5 - "
            + "B5 - - - D6 - - - G6 - - - F6 - D6 -";

    static String CLEAR_LEAD =
            "C5 E5 G5 C6 - - G5 - C6 - E6 - - - - - "
            + "G6 - - - - - - - - - - - - - - -";

    static String OVER_LEAD =
            "E5 - - - C5 - - - A4 - - - B4 - - - "
            + "A4 - - - - - - - - - - - - - - -";

    static String VICTORY_LEAD =
            "C5 - E5 - G5 - C6 - - - G5 - C6 - E6 - "
            + "F6 - - - E6 - C6 - A5 - - - C6 - F6 - "
            + "G6 - - - F6 - D6 - B5 - - - D6 - G6 - "
            + "C7 - - - - - - - - - - - - - - -";

    public static synchronized short[] get(String k) {
        return tracks.get(k);
    }

    static synchronized void put(String k, short[] d) {
        tracks.put(k, d);
    }

    static boolean hasTrack(String key) {
        for (String name : ORDER) {
            if (name.equals(key)) return true;
        }
        return false;
    }

    static synchronized void request(final String key) {
        if (tracks.containsKey(key) || loading.contains(key)) return;
        loading.add(key);
        Thread t = new Thread(new Runnable() {
            public void run() {
                waitBoot();
                short[] d = obtain(key);
                put(key, d);
                synchronized (Music.class) { loading.remove(key); }
                Sound.trackReady(key);
            }
        }, "ocean-music-loader");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        t.start();
    }

    static boolean isOceanRender() {
        return Boolean.TRUE.equals(ocean.get());
    }

    static void waitBoot() {
        if (GalaxyDefender.WEB) {
            long left = bootAt + 2500 - System.currentTimeMillis();
            if (left > 0) {
                try {
                    Thread.sleep(left);
                } catch (InterruptedException e) {
                }
            }
        }
    }

    static String cacheFile(String key) {
        return "/files/abyss_" + key + "_v2.bin";
    }

    static short[] obtain(String key) {
        short[] d = loadCache(key);
        if (d != null) {
            return d;
        }
        boolean o = key.startsWith("o_");
        ocean.set(o ? Boolean.TRUE : Boolean.FALSE);
        d = make(o ? key.substring(2) : key);
        saveCache(key, d);
        return d;
    }

    static short[] loadCache(String key) {
        if (!GalaxyDefender.WEB) {
            return null;
        }
        try {
            java.io.File f = new java.io.File(cacheFile(key));
            if (!f.exists() || f.length() < 1000) {
                return null;
            }
            byte[] b = new byte[(int) f.length()];
            java.io.FileInputStream in = new java.io.FileInputStream(f);
            int pos = 0;
            while (pos < b.length) {
                int r = in.read(b, pos, Math.min(32768, b.length - pos));
                if (r < 0) {
                    break;
                }
                pos += r;
                breathe();
            }
            in.close();
            if (pos < b.length) {
                return null;
            }
            short[] d = new short[b.length / 2];
            for (int i = 0; i < d.length; i++) {
                d[i] = (short) ((b[2 * i] & 255) | (b[2 * i + 1] << 8));
                if ((i & 16383) == 0) {
                    breathe();
                }
            }
            return d;
        } catch (Exception e) {
            return null;
        }
    }

    static void saveCache(String key, short[] d) {
        if (!GalaxyDefender.WEB) {
            return;
        }
        try {
            byte[] b = new byte[d.length * 2];
            for (int i = 0; i < d.length; i++) {
                b[2 * i] = (byte) d[i];
                b[2 * i + 1] = (byte) (d[i] >> 8);
                if ((i & 16383) == 0) {
                    breathe();
                }
            }
            java.io.File tmp = new java.io.File(cacheFile(key) + ".tmp");
            java.io.FileOutputStream out = new java.io.FileOutputStream(tmp);
            for (int pos = 0; pos < b.length; pos += 32768) {
                out.write(b, pos, Math.min(32768, b.length - pos));
                breathe();
            }
            out.close();
            if (!tmp.renameTo(new java.io.File(cacheFile(key)))) {
                tmp.delete();
            }
        } catch (Exception e) {
        }
    }

    static long lastBreath = 0;

    static void breathe() {
        if (GalaxyDefender.WEB) {
            long now = System.nanoTime();
            if (now - lastBreath > 3000000L) {
                try {
                    Thread.sleep(2);
                } catch (InterruptedException e) {
                }
                lastBreath = System.nanoTime();
            }
        }
    }

    public static void preload() {
        Thread t = new Thread(new Runnable() {
            public void run() {
                waitBoot();
                boolean sea = Theme.isOcean();
                for (int pass = 0; pass < (GalaxyDefender.WEB ? 1 : 2); pass++) {
                    boolean o = (pass == 0) == sea;
                    for (int i = 0; i < ORDER.length; i++) {
                        String key = o ? "o_" + ORDER[i] : ORDER[i];
                        synchronized (Music.class) {
                            if (tracks.containsKey(key) || loading.contains(key)) {
                                continue;
                            }
                            loading.add(key);
                        }
                        short[] d = obtain(key);
                        put(key, d);
                        synchronized (Music.class) {
                            loading.remove(key);
                        }
                        Sound.trackReady(key);
                    }
                }
            }
        }, "music-loader");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        t.start();
    }

    static short[] make(String k) {
        if (k.equals("menu")) {
            return render(MENU_CH, MENU_LEAD, 112, 0, 0.25, 0, 0, 2);
        } else if (k.startsWith("battle")) {
            int n = k.charAt(6) - '0';
            int[] tr = {0, 2, -3, 1};
            int[] bpm = {136, 144, 128, 152};
            double[] duty = {0.25, 0.5, 0.25, 0.125};
            return render(BATTLE_CH, BATTLE_LEAD, bpm[n], tr[n], duty[n], 0, 0, 2);
        } else if (k.equals("boss")) {
            return render(BOSS_CH, BOSS_LEAD, 156, 0, 0.5, 1, 1, 2);
        } else if (k.equals("endless")) {
            return render(END_CH, END_LEAD, 148, 0, 0.25, 1, 0, 2);
        } else if (k.equals("clear")) {
            return render(new String[]{"C", "C"}, CLEAR_LEAD, 150, 0, 0.5, 2, 0, 1);
        } else if (k.equals("gameover")) {
            return render(new String[]{"Am", "Am"}, OVER_LEAD, 96, 0, 0.5, 2, 0, 1);
        } else {
            return render(new String[]{"C", "F", "G", "C"}, VICTORY_LEAD, 140, 0, 0.25, 0, 0, 1);
        }
    }

    static int pitchClass(char c) {
        int[] base = {9, 11, 0, 2, 4, 5, 7};
        return base[c - 'A'];
    }

    static int midi(String n) {
        int pc = pitchClass(n.charAt(0));
        int i = 1;
        if (n.charAt(1) == '#') {
            pc++;
            i = 2;
        }
        int oct = Integer.parseInt(n.substring(i));
        return 12 * (oct + 1) + pc;
    }

    static int rootOf(String c) {
        int pc = pitchClass(c.charAt(0));
        if (c.length() > 1 && c.charAt(1) == '#') {
            pc++;
        }
        return pc % 12;
    }

    static void leadNote(float[] b, int start, int dur, double f, double duty, double vol, boolean vibrato) {
        breathe();
        double ph = 0;
        int rel = (int) (SR * 0.02);
        int att = (int) (SR * 0.004);
        for (int i = 0; i < dur + rel && start + i < b.length; i++) {
            double t = (double) i / SR;
            double env;
            if (i < att) {
                env = (double) i / att;
            } else {
                env = 0.75 + 0.25 * Math.exp(-t * 12);
            }
            if (i >= dur) {
                env *= 1.0 - (double) (i - dur) / rel;
            }
            double ff = f;
            if (vibrato && t > 0.15) {
                ff = f * (1 + 0.006 * Math.sin(2 * Math.PI * 5.5 * t));
            }
            ph += ff / SR;
            b[start + i] += (float) ((isOceanRender() ? Math.sin(ph * 2 * Math.PI) : Synth.square(ph, duty)) * env * vol);
        }
    }

    static void triNote(float[] b, int start, int dur, double f, double vol) {
        breathe();
        double ph = 0;
        for (int i = 0; i < dur && start + i < b.length; i++) {
            double env = 1.0;
            if (i > dur - 200) {
                env = (dur - i) / 200.0;
            }
            ph += f / SR;
            b[start + i] += (float) (Synth.tri(ph) * env * vol);
        }
    }

    static void arpNote(float[] b, int start, int dur, double f, double vol) {
        breathe();
        double ph = 0;
        for (int i = 0; i < dur && start + i < b.length; i++) {
            double env = 1.0 - (double) i / dur;
            ph += f / SR;
            b[start + i] += (float) ((isOceanRender() ? Synth.tri(ph) : Synth.square(ph, 0.125)) * env * vol);
        }
    }

    static void kick(float[] b, int start, double vol) {
        breathe();
        int n = (int) (SR * 0.14);
        double ph = 0;
        for (int i = 0; i < n && start + i < b.length; i++) {
            double t = (double) i / SR;
            double f = 150 * Math.exp(-t * 30) + 45;
            ph += f / SR;
            b[start + i] += (float) (Math.sin(ph * 2 * Math.PI) * Math.exp(-t * 18) * vol);
        }
    }

    static void snare(float[] b, int start, double vol) {
        breathe();
        int n = (int) (SR * 0.13);
        double ph = 0;
        for (int i = 0; i < n && start + i < b.length; i++) {
            double t = (double) i / SR;
            ph += 180.0 / SR;
            double v = Synth.noise() * Math.exp(-t * 25) * 0.7 + Math.sin(ph * 2 * Math.PI) * Math.exp(-t * 30) * 0.4;
            b[start + i] += (float) (v * vol);
        }
    }

    static void hat(float[] b, int start, double vol) {
        breathe();
        int n = (int) (SR * 0.03);
        double prev = 0;
        for (int i = 0; i < n && start + i < b.length; i++) {
            double t = (double) i / SR;
            double x = Synth.noise();
            b[start + i] += (float) ((x - prev) * 0.5 * Math.exp(-t * 120) * vol);
            prev = x;
        }
    }

    static short[] render(String[] chords, String lead, int bpm, int tr, double duty, int drums, int bassStyle, int passes) {
        boolean sea = isOceanRender();
        double step = SR * 60.0 / (sea ? bpm * 0.78 : bpm) / 4;
        int bars = chords.length;
        int spp = bars * 16;
        int len = (int) (spp * passes * step);
        int tail = 0;
        if (passes == 1) {
            tail = SR;
        }
        float[] out = new float[len + tail];
        float[] lb = new float[len + tail];
        String[] tok = lead.trim().split("\\s+");

        for (int p = 0; p < passes; p++) {
            for (int i = 0; i < tok.length; i++) {
                if (i % 4 == 0) {
                    breathe();
                }
                if (tok[i].equals("-") || tok[i].equals(".")) {
                    continue;
                }
                int l = 1;
                while (i + l < tok.length && tok[i + l].equals("-")) {
                    l++;
                }
                int m = midi(tok[i]) + tr;
                int st = (int) ((p * spp + i) * step);
                int du = (int) (l * step * 0.92);
                leadNote(lb, st, du, Synth.freq(m), duty, 0.16, true);
                if (p == 1) {
                    leadNote(out, st, du, Synth.freq(m - 12), 0.5, 0.06, false);
                }
            }
        }
        int d = (int) (step * 3);
        for (int i = d; i < lb.length; i++) {
            lb[i] += lb[i - d] * 0.28f;
        }

        for (int p = 0; p < passes; p++) {
            for (int b = 0; b < bars; b++) {
                breathe();
                int pc = ((rootOf(chords[b]) + tr) % 12 + 12) % 12;
                boolean minor = chords[b].endsWith("m");
                int bn = 40 + ((pc - 4 + 12) % 12) - (sea ? 12 : 0);
                int an = 64 + ((pc - 4 + 12) % 12);
                int bs = (int) ((p * spp + b * 16) * step);
                if (bassStyle == 0) {
                    for (int e = 0; e < 8; e++) {
                        int n = bn;
                        if (e % 2 == 1) {
                            n = bn + 12;
                        }
                        triNote(out, bs + (int) (e * 2 * step), (int) (step * 1.8), Synth.freq(n), 0.3);
                    }
                } else {
                    for (int s = 0; s < 16; s++) {
                        int n = bn;
                        if (s % 4 == 2) {
                            n = bn + 12;
                        }
                        triNote(out, bs + (int) (s * step), (int) (step * 0.85), Synth.freq(n), 0.3);
                    }
                }
                int third = 4;
                if (minor) {
                    third = 3;
                }
                int[] ch = {0, third, 7, 12};
                for (int s = 0; s < 16; s++) {
                    arpNote(out, bs + (int) (s * step), (int) (step * 0.8), Synth.freq(an + ch[s % 4]), 0.045);
                }
                if (drums != 2 && !sea) {
                    for (int s = 0; s < 16; s++) {
                        int ss = bs + (int) (s * step);
                        if (drums == 0) {
                            if (s == 0 || s == 8 || s == 10) {
                                kick(out, ss, 0.55);
                            }
                            if (s == 4 || s == 12) {
                                snare(out, ss, 0.35);
                            }
                            if (s % 2 == 0) {
                                hat(out, ss, 0.1);
                            }
                        } else {
                            if (s % 4 == 0) {
                                kick(out, ss, 0.6);
                            }
                            if (s == 4 || s == 12) {
                                snare(out, ss, 0.38);
                            }
                            if (s % 2 == 0) {
                                hat(out, ss, 0.1);
                            } else {
                                hat(out, ss, 0.05);
                            }
                        }
                    }
                }
            }
        }

        if (sea) {
            for (int p = 0; p < passes; p++) {
                for (int b = 0; b < bars; b += 4) {
                    Synth.tone(out, (int) ((p * spp + b * 16) * step), 1.4 * SR / Sound.SR, 1250.0 * Sound.SR / SR, 0.5, 0.09, 3);
                }
            }
            int delay = (int) (SR * 0.32);
            for (int i = delay; i < out.length; i++) out[i] += out[i - delay] * 0.2f;
        }
        float peak = 0.01f;
        for (int i = 0; i < out.length; i++) {
            if ((i & 4095) == 0) {
                breathe();
            }
            out[i] += lb[i];
            if (Math.abs(out[i]) > peak) {
                peak = Math.abs(out[i]);
            }
        }
        short[] s = new short[out.length];
        double norm = Math.tanh(1.3);
        for (int i = 0; i < out.length; i++) {
            if ((i & 4095) == 0) {
                breathe();
            }
            double v = out[i] * (0.85 / peak);
            s[i] = (short) (Math.tanh(v * 1.3) / norm * 30000);
        }
        return s;
    }
}
