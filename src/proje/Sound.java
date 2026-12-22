package proje;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

/** Ses efektlerini ve muzigi calar (karistirici). */
public class Sound implements Runnable {

    public static final int SAMPLE_RATE = 22050;
    static final float MUSIC_VOL = 0.45f;
    static final float SFX_VOL = 0.9f;

    static Sound engine;
    static volatile HashMap<String, short[]> soundEffects;
    static HashMap<String, Long> last = new HashMap<String, Long>();
    static volatile boolean muted = false;
    static String wanted = null;
    static String current = null;

    volatile boolean isReady = true;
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
    short[] previous;
    int oldPos;
    float oldFade;
    float duckLevel = 1;

    static class Voice {
        short[] samples;
        int position = 0;

        Voice(short[] samples) {
            this.samples = samples;
        }
    }

    public static void init() {
        if (engine != null) {
            return;
        }
        if (AbyssDefender.WEB) {
            soundEffects = new HashMap<String, short[]>();
            Thread generatorThread = new Thread(new Runnable() {
                public void run() {
                    try {
                        Thread.sleep(1500);
                    } catch (InterruptedException error) {
                    }
                    soundEffects = Synth.makeSfx();
                }
            }, "sfx-maker");
            generatorThread.setDaemon(true);
            generatorThread.start();
        } else {
            soundEffects = Synth.makeSfx();
        }
        engine = new Sound();
        Thread mixerThread = new Thread(engine, "audio");
        mixerThread.setDaemon(true);
        mixerThread.start();
        Music.preload();
    }

    public static void play(String name) {
        if (engine == null || !engine.isReady || muted) {
            return;
        }
        String variant = "o_" + name;
        if (soundEffects.containsKey(variant)) {
            name = variant;
        }
        short[] samples = soundEffects.get(name);
        if (samples == null) {
            return;
        }
        long currentTime = System.currentTimeMillis();
        Long lastPlayed = last.get(name);
        if (lastPlayed != null && currentTime - lastPlayed < 40) {
            return;
        }
        last.put(name, currentTime);
        engine.queue.add(samples);
    }

    static boolean isLoop(String soundName) {
        if (soundName.startsWith("o_")) {
            soundName = soundName.substring(2);
        }
        return !(soundName.equals("clear") || soundName.equals("gameover") || soundName.equals("victory"));
    }

    public static synchronized void music(String trackName) {
        if (trackName != null && Music.hasTrack(trackName)) {
            trackName = "o_" + trackName;
            Music.request(trackName);
        }
        wanted = trackName;
        if (engine == null) {
            return;
        }
        if (trackName == null) {
            current = null;
            engine.setMusic(null, false);
            return;
        }
        if (trackName.equals(current) && isLoop(trackName)) {
            return;
        }
        short[] samples = Music.get(trackName);
        if (samples != null) {
            current = trackName;
            engine.setMusic(samples, isLoop(trackName));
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

    public static void setDuck(boolean ducked) {
        if (engine != null) {
            engine.duck = ducked;
        }
    }

    void setMusic(short[] samples, boolean loop) {
        pendingMusic = samples;
        pendingLoop = loop;
        changeMusic = true;
    }

    public void run() {
        SourceDataLine line;
        try {
            AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
            line = AudioSystem.getSourceDataLine(format);
            line.open(format, AbyssDefender.WEB ? 8192 : 4096);
            line.start();
        } catch (Exception error) {
            isReady = false;
            System.out.println("Ses cihazi acilamadi");
            return;
        }
        int byteCount = AbyssDefender.WEB ? 512 : 256;
        int musicShort = Music.SAMPLE_RATE == SAMPLE_RATE ? 0 : 1;
        float[] mixBuffer = new float[byteCount];
        byte[] output = new byte[byteCount * 2];
        while (true) {
            short[] queuedSamples = queue.poll();
            while (queuedSamples != null) {
                if (voices.size() < 24) {
                    voices.add(new Voice(queuedSamples));
                }
                queuedSamples = queue.poll();
            }
            if (changeMusic) {
                changeMusic = false;
                previous = music;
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
            for (int i = 0; i < byteCount; i++) {
                float sample = 0;
                if (music != null) {
                    sample += music[musicPos >> musicShort] / 32768f * MUSIC_VOL * fadeIn * duckLevel;
                    musicPos++;
                    if (musicPos >= (music.length << musicShort)) {
                        if (loop) {
                            musicPos = 0;
                        } else {
                            music = null;
                        }
                    }
                    if (fadeIn < 1) {
                        fadeIn += 1f / (SAMPLE_RATE * 0.4f);
                        if (fadeIn > 1) {
                            fadeIn = 1;
                        }
                    }
                }
                if (previous != null) {
                    sample += previous[oldPos >> musicShort] / 32768f * MUSIC_VOL * oldFade * duckLevel;
                    oldPos++;
                    if (oldPos >= (previous.length << musicShort)) {
                        oldPos = 0;
                    }
                    oldFade -= 1f / (SAMPLE_RATE * 0.5f);
                    if (oldFade <= 0) {
                        previous = null;
                    }
                }
                duckLevel += (target - duckLevel) * 0.0005f;
                mixBuffer[i] = sample;
            }
            for (int value = voices.size() - 1; value >= 0; value--) {
                Voice voice = voices.get(value);
                for (int i = 0; i < byteCount && voice.position < voice.samples.length; i++) {
                    mixBuffer[i] += voice.samples[voice.position] / 32768f * SFX_VOL;
                    voice.position++;
                }
                if (voice.position >= voice.samples.length) {
                    voices.remove(value);
                }
            }
            for (int i = 0; i < byteCount; i++) {
                float sample = mixBuffer[i];
                if (muted) {
                    sample = 0;
                }
                sample = (float) Math.tanh(sample);
                int value = (int) (sample * 32000);
                output[i * 2] = (byte) value;
                output[i * 2 + 1] = (byte) (value >> 8);
            }
            line.write(output, 0, output.length);
        }
    }
}
