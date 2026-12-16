package proje;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

public class Sound implements Runnable {

    public static final int SR = 22050;
    static final float MUSIC_VOL = 0.45f;
    static final float SFX_VOL = 0.9f;

    static Sound engine;
    static volatile HashMap<String, short[]> sfx;
    static HashMap<String, Long> last = new HashMap<String, Long>();
    static volatile boolean muted = false;
    static String wanted = null;
    static String current = null;

    volatile boolean ok = true;
    volatile boolean duck = false;
    volatile short[] pendingMusic;
    volatile boolean pendingLoop;
    volatile boolean changeMusic = false;

    ConcurrentLinkedQueue<short[]> queue = new ConcurrentLinkedQueue<short[]>();
    ArrayList<Voice> voices = new ArrayList<Voice>();
    short[] music;
    int musicPos;
    boolean loop;
    float fadeIn = 1;
    short[] old;
    int oldPos;
    float oldFade;
    float duckLevel = 1;

    static class Voice {
        short[] d;
        int p = 0;

        Voice(short[] d) {
            this.d = d;
        }
    }

    public static void init() {
        if (engine != null) {
            return;
        }
        if (GalaxyDefender.WEB) {
            sfx = new HashMap<String, short[]>();
            Thread g = new Thread(new Runnable() {
                public void run() {
                    try {
                        Thread.sleep(1500);
                    } catch (InterruptedException e) {
                    }
                    sfx = Synth.makeSfx();
                }
            }, "sfx-maker");
            g.setDaemon(true);
            g.start();
        } else {
            sfx = Synth.makeSfx();
        }
        engine = new Sound();
        Thread t = new Thread(engine, "audio");
        t.setDaemon(true);
        t.start();
        Music.preload();
    }

    public static void play(String name) {
        if (engine == null || !engine.ok || muted) {
            return;
        }
        String variant = "o_" + name;
        if (Theme.isOcean() && sfx.containsKey(variant)) {
            name = variant;
        }
        short[] d = sfx.get(name);
        if (d == null) {
            return;
        }
        long now = System.currentTimeMillis();
        Long l = last.get(name);
        if (l != null && now - l < 40) {
            return;
        }
        last.put(name, now);
        engine.queue.add(d);
    }

    static boolean isLoop(String k) {
        if (k.startsWith("o_")) {
            k = k.substring(2);
        }
        return !(k.equals("clear") || k.equals("gameover") || k.equals("victory"));
    }

    public static synchronized void music(String key) {
        if (key != null && Music.hasTrack(key)) {
            if (Theme.isOcean()) {
                key = "o_" + key;
            }
            Music.request(key);
        }
        wanted = key;
        if (engine == null) {
            return;
        }
        if (key == null) {
            current = null;
            engine.setMusic(null, false);
            return;
        }
        if (key.equals(current) && isLoop(key)) {
            return;
        }
        short[] d = Music.get(key);
        if (d != null) {
            current = key;
            engine.setMusic(d, isLoop(key));
        }
    }

    public static synchronized void trackReady(String key) {
        if (engine != null && key.equals(wanted) && !key.equals(current)) {
            current = key;
            engine.setMusic(Music.get(key), isLoop(key));
        }
    }

    public static void toggleMute() {
        muted = !muted;
    }

    public static void setDuck(boolean d) {
        if (engine != null) {
            engine.duck = d;
        }
    }

    void setMusic(short[] d, boolean lp) {
        pendingMusic = d;
        pendingLoop = lp;
        changeMusic = true;
    }

    public void run() {
        SourceDataLine line;
        try {
            AudioFormat f = new AudioFormat(SR, 16, 1, true, false);
            line = AudioSystem.getSourceDataLine(f);
            line.open(f, GalaxyDefender.WEB ? 8192 : 4096);
            line.start();
        } catch (Exception e) {
            ok = false;
            System.out.println("Ses cihazi acilamadi");
            return;
        }
        int n = GalaxyDefender.WEB ? 512 : 256;
        int msh = Music.SR == SR ? 0 : 1;
        float[] mix = new float[n];
        byte[] out = new byte[n * 2];
        while (true) {
            short[] q = queue.poll();
            while (q != null) {
                if (voices.size() < 24) {
                    voices.add(new Voice(q));
                }
                q = queue.poll();
            }
            if (changeMusic) {
                changeMusic = false;
                old = music;
                oldPos = musicPos;
                oldFade = 1;
                music = pendingMusic;
                loop = pendingLoop;
                musicPos = 0;
                fadeIn = 0;
            }
            float target = 1f;
            if (duck) {
                target = 0.3f;
            }
            for (int i = 0; i < n; i++) {
                float s = 0;
                if (music != null) {
                    s += music[musicPos >> msh] / 32768f * MUSIC_VOL * fadeIn * duckLevel;
                    musicPos++;
                    if (musicPos >= (music.length << msh)) {
                        if (loop) {
                            musicPos = 0;
                        } else {
                            music = null;
                        }
                    }
                    if (fadeIn < 1) {
                        fadeIn += 1f / (SR * 0.4f);
                        if (fadeIn > 1) {
                            fadeIn = 1;
                        }
                    }
                }
                if (old != null) {
                    s += old[oldPos >> msh] / 32768f * MUSIC_VOL * oldFade * duckLevel;
                    oldPos++;
                    if (oldPos >= (old.length << msh)) {
                        oldPos = 0;
                    }
                    oldFade -= 1f / (SR * 0.5f);
                    if (oldFade <= 0) {
                        old = null;
                    }
                }
                duckLevel += (target - duckLevel) * 0.0005f;
                mix[i] = s;
            }
            for (int v = voices.size() - 1; v >= 0; v--) {
                Voice vo = voices.get(v);
                for (int i = 0; i < n && vo.p < vo.d.length; i++) {
                    mix[i] += vo.d[vo.p] / 32768f * SFX_VOL;
                    vo.p++;
                }
                if (vo.p >= vo.d.length) {
                    voices.remove(v);
                }
            }
            for (int i = 0; i < n; i++) {
                float s = mix[i];
                if (muted) {
                    s = 0;
                }
                s = (float) Math.tanh(s);
                int v = (int) (s * 32000);
                out[i * 2] = (byte) v;
                out[i * 2 + 1] = (byte) (v >> 8);
            }
            line.write(out, 0, out.length);
        }
    }
}
