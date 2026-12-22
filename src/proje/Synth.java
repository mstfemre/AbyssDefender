package proje;

import java.util.HashMap;
import java.util.Random;

/** Ses efektlerini kodla uretir (ses dosyasi kullanilmaz). */
public class Synth {

    static final int SAMPLE_RATE = Sound.SAMPLE_RATE;
    static Random random = new Random(7);

    static double frac(double phase) {
        return phase - Math.floor(phase);
    }

    static double square(double phase, double duty) {
        if (frac(phase) < duty) {
            return 1;
        }
        return -1;
    }

    static double tri(double phase) {
        return 4 * Math.abs(frac(phase) - 0.5) - 1;
    }

    static double saw(double phase) {
        return 2 * frac(phase) - 1;
    }

    static double noise() {
        return random.nextDouble() * 2 - 1;
    }

    static double freq(int midi) {
        return 440 * Math.pow(2, (midi - 69) / 12.0);
    }

    static float[] buf(double seconds) {
        return new float[(int) (seconds * SAMPLE_RATE)];
    }

    static int at(double seconds) {
        return (int) (seconds * SAMPLE_RATE);
    }

    static double wave(int type, double phase, double duty) {
        if (type == 0) {
            return square(phase, duty);
        } else if (type == 1) {
            return tri(phase);
        } else if (type == 2) {
            return saw(phase);
        }
        return Math.sin(phase * 2 * Math.PI);
    }

    static short[] pcm(float[] buffer, double gain) {
        short[] samples = new short[buffer.length];
        for (int i = 0; i < buffer.length; i++) {
            double value = buffer[i] * gain;
            if (value > 1) {
                value = 1;
            }
            if (value < -1) {
                value = -1;
            }
            samples[i] = (short) (value * 32000);
        }
        return samples;
    }

    static void sweep(float[] buffer, int start, double duration, double startFrequency, double endFrequency, double duty, double volume, int type) {
        int sampleCount = (int) (duration * SAMPLE_RATE);
        double phase = 0;
        for (int i = 0; i < sampleCount && start + i < buffer.length; i++) {
            double progress = (double) i / sampleCount;
            double frequency = startFrequency * Math.pow(endFrequency / startFrequency, progress);
            phase += frequency / SAMPLE_RATE;
            double envelope = Math.pow(1 - progress, 1.6);
            if (i < 40) {
                envelope *= i / 40.0;
            }
            buffer[start + i] += (float) (wave(type, phase, duty) * envelope * volume);
        }
    }

    static void tone(float[] buffer, int start, double duration, double frequency, double duty, double volume, int type) {
        int sampleCount = (int) (duration * SAMPLE_RATE);
        double phase = 0;
        for (int i = 0; i < sampleCount && start + i < buffer.length; i++) {
            double time = (double) i / sampleCount;
            phase += frequency / SAMPLE_RATE;
            double envelope = 1 - time;
            if (i < 60) {
                envelope *= i / 60.0;
            }
            buffer[start + i] += (float) (wave(type, phase, duty) * envelope * volume);
        }
    }

    static void noiseBurst(float[] buffer, int start, double duration, double volume, double cut0, double cut1, int crush) {
        int sampleCount = (int) (duration * SAMPLE_RATE);
        double lowPass = 0;
        double held = 0;
        for (int i = 0; i < sampleCount && start + i < buffer.length; i++) {
            double progress = (double) i / sampleCount;
            double cutoff = cut0 + (cut1 - cut0) * progress;
            if (crush <= 1 || i % crush == 0) {
                held = noise();
            }
            lowPass += (held - lowPass) * cutoff;
            double envelope = Math.pow(1 - progress, 2);
            if (i < 30) {
                envelope *= i / 30.0;
            }
            buffer[start + i] += (float) (lowPass * envelope * volume);
        }
    }

    static void notes(float[] buffer, int[] midi, double step, double duration, double duty, double volume, int type) {
        for (int noteIndex = 0; noteIndex < midi.length; noteIndex++) {
            tone(buffer, at(noteIndex * step), duration, freq(midi[noteIndex]), duty, volume, type);
        }
    }

    public static HashMap<String, short[]> makeSfx() {
        HashMap<String, short[]> effects = new HashMap<String, short[]>();
        float[] buffer;

        buffer = buf(0.2);
        noiseBurst(buffer, 0, 0.2, 1, 0.4, 0.05, 5);
        effects.put("rock", pcm(buffer, 0.4));

        buffer = buf(0.08);
        tone(buffer, 0, 0.08, 1800, 0.5, 0.5, 0);
        tone(buffer, 0, 0.08, 2750, 0.5, 0.4, 0);
        effects.put("clank", pcm(buffer, 0.14));

        buffer = buf(0.03);
        tone(buffer, 0, 0.03, 900, 0.5, 1, 0);
        effects.put("tick", pcm(buffer, 0.09));

        buffer = buf(0.4);
        tone(buffer, 0, 0.35, 2093, 0.5, 0.4, 3);
        tone(buffer, 0, 0.3, 2637, 0.5, 0.35, 3);
        tone(buffer, 0, 0.25, 3322, 0.5, 0.3, 3);
        noiseBurst(buffer, 0, 0.12, 0.6, 0.9, 0.5, 1);
        effects.put("shieldbreak", pcm(buffer, 0.35));

        buffer = buf(0.45);
        notes(buffer, new int[]{79, 83, 86, 91, 95, 98}, 0.05, 0.12, 0.25, 0.8, 0);
        effects.put("oneup", pcm(buffer, 0.22));

        buffer = buf(0.22);
        notes(buffer, new int[]{88, 93}, 0.08, 0.13, 0.5, 0.7, 1);
        notes(buffer, new int[]{88, 93}, 0.08, 0.13, 0.25, 0.25, 0);
        effects.put("ready", pcm(buffer, 0.3));

        buffer = buf(0.45);
        sweep(buffer, 0, 0.4, 250, 1600, 0.25, 1, 0);
        for (int noteIndex = 0; noteIndex < 4; noteIndex++) {
            tone(buffer, at(0.25 + noteIndex * 0.04), 0.07, freq(84 + noteIndex * 4), 0.5, 0.5, 0);
        }
        effects.put("ab0", pcm(buffer, 0.24));

        buffer = buf(0.5);
        noiseBurst(buffer, 0, 0.5, 1, 0.05, 0.6, 1);
        sweep(buffer, 0, 0.45, 300, 1200, 0.5, 0.3, 3);
        effects.put("ab1", pcm(buffer, 0.4));

        buffer = buf(0.6);
        sweep(buffer, 0, 0.6, 220, 330, 0.5, 0.5, 1);
        sweep(buffer, 0, 0.6, 277, 415, 0.5, 0.5, 1);
        sweep(buffer, 0, 0.6, 330, 495, 0.5, 0.5, 1);
        effects.put("ab2", pcm(buffer, 0.32));

        buffer = buf(1.0);
        sweep(buffer, 0, 0.8, 130, 30, 0.5, 1, 3);
        sweep(buffer, 0, 0.6, 400, 2400, 0.25, 0.25, 0);
        noiseBurst(buffer, 0, 0.6, 0.6, 0.3, 0.02, 2);
        effects.put("ab3", pcm(buffer, 0.55));

        buffer = buf(1.0);
        double phase = 0;
        for (int i = 0; i < buffer.length; i++) {
            double progress = (double) i / SAMPLE_RATE;
            double frequency = 85 * (1 + 0.15 * Math.sin(2 * Math.PI * 8 * progress));
            phase += frequency / SAMPLE_RATE;
            double envelope = 1 - (double) i / buffer.length;
            buffer[i] += (float) (saw(phase) * envelope * 0.8);
        }
        noiseBurst(buffer, 0, 0.8, 0.5, 0.2, 0.02, 2);
        effects.put("roar", pcm(buffer, 0.45));

        buffer = buf(0.5);
        notes(buffer, new int[]{72, 79, 84, 88, 91}, 0.07, 0.14, 0.5, 0.8, 0);
        effects.put("wave", pcm(buffer, 0.2));

        buffer = buf(0.04);
        tone(buffer, 0, 0.04, 1200, 0.5, 1, 0);
        effects.put("click", pcm(buffer, 0.1));

        buffer = buf(0.02);
        tone(buffer, 0, 0.02, 2000, 0.5, 1, 1);
        effects.put("hover", pcm(buffer, 0.06));

        buffer = buf(0.05);
        sweep(buffer, 0, 0.05, 700, 1000, 0.5, 1, 0);
        effects.put("move", pcm(buffer, 0.1));

        buffer = buf(0.7);
        sweep(buffer, 0, 0.6, 150, 1300, 0.5, 0.6, 0);
        noiseBurst(buffer, 0, 0.7, 0.8, 0.05, 0.5, 1);
        effects.put("launch", pcm(buffer, 0.32));

        buffer = buf(0.16);
        notes(buffer, new int[]{81, 76}, 0.07, 0.09, 0.5, 0.8, 0);
        effects.put("pause", pcm(buffer, 0.15));

        buffer = buf(0.28);
        noiseBurst(buffer, 0, 0.28, 1, 0.1, 0.7, 1);
        sweep(buffer, 0, 0.22, 350, 1500, 0.25, 0.5, 0);
        effects.put("dash", pcm(buffer, 0.3));

        buffer = buf(0.95);
        tone(buffer, 0, 0.42, 1320, 0.5, 0.75, 3);
        tone(buffer, at(0.46), 0.45, 1320, 0.5, 0.55, 3);
        effects.put("sonar", pcm(buffer, 0.28));

        buffer = buf(0.55);
        notes(buffer, new int[]{76, 79, 83, 88, 91, 96}, 0.06, 0.14, 0.5, 0.8, 1);
        effects.put("levelup", pcm(buffer, 0.28));

        buffer = buf(0.5);
        notes(buffer, new int[]{72, 76, 79, 84}, 0.07, 0.14, 0.5, 0.8, 3);
        effects.put("revive", pcm(buffer, 0.3));

        for (int i = 0; i < 5; i++) {
            buffer = buf(0.5);
            noiseBurst(buffer, 0, 0.4, 0.6, 0.08, 0.015, 1);
            sweep(buffer, 0, 0.4, 260 + i * 45, 75, 0.5, 0.8, 3);
            tone(buffer, at(0.12), 0.18, 650 + i * 80, 0.5, 0.3, 3);
            effects.put("o_shoot" + i, pcm(buffer, 0.35));
        }
        buffer = buf(0.45);
        sweep(buffer, 0, 0.4, 180, 60, 0.5, 0.8, 3);
        noiseBurst(buffer, 0, 0.4, 0.6, 0.06, 0.01, 1);
        effects.put("o_eshoot", pcm(buffer, 0.35));
        effects.put("o_bshoot", pcm(buffer, 0.35));
        buffer = buf(0.8);
        noiseBurst(buffer, 0, 0.8, 1, 0.06, 0.008, 1);
        sweep(buffer, 0, 0.7, 115, 30, 0.5, 1, 3);
        tone(buffer, at(0.15), 0.3, 400, 0.5, 0.25, 3);
        effects.put("o_explode", pcm(buffer, 0.55));
        effects.put("o_bigboom", pcm(buffer, 0.7));
        effects.put("o_mineboom", pcm(buffer, 0.65));
        buffer = buf(0.6);
        notes(buffer, new int[]{72, 76, 81, 88}, 0.1, 0.3, 0.5, 0.8, 3);
        effects.put("o_powerup", pcm(buffer, 0.3));
        buffer = buf(0.55);
        sweep(buffer, 0, 0.5, 180, 45, 0.5, 1, 3);
        noiseBurst(buffer, 0, 0.5, 0.7, 0.05, 0.01, 1);
        effects.put("o_hurt", pcm(buffer, 0.5));

        buffer = buf(0.32);
        noiseBurst(buffer, 0, 0.28, 0.55, 0.6, 0.15, 4);
        sweep(buffer, 0, 0.25, 1600, 320, 0.3, 0.45, 0);
        tone(buffer, at(0.02), 0.1, 2400, 0.5, 0.2, 0);
        effects.put("o_zap", pcm(buffer, 0.3));

        buffer = buf(0.9);
        noiseBurst(buffer, 0, 0.6, 0.9, 0.05, 0.4, 2);
        noiseBurst(buffer, at(0.1), 0.7, 0.7, 0.35, 0.02, 3);
        sweep(buffer, at(0.05), 0.6, 900, 120, 0.5, 0.35, 0);
        effects.put("o_thunder", pcm(buffer, 0.5));

        buffer = buf(0.5);
        double prev = 0;
        for (int i = 0; i < buffer.length; i++) {
            double progress = (double) i / buffer.length;
            double noise = noise();
            double envelope = Math.min(1, progress * 6) * Math.pow(1 - progress, 1.5);
            buffer[i] += (float) ((noise - prev) * 0.6 * envelope);
            prev = noise;
        }
        sweep(buffer, 0, 0.45, 260, 90, 0.5, 0.25, 2);
        effects.put("o_hiss", pcm(buffer, 0.35));

        buffer = buf(1.1);
        double ringPhase = 0;
        for (int i = 0; i < buffer.length; i++) {
            double progress = (double) i / SAMPLE_RATE;
            double frequency = 62 * (1 + 0.2 * Math.sin(2 * Math.PI * 5 * progress));
            ringPhase += frequency / SAMPLE_RATE;
            double envelope = Math.min(1, progress * 8) * (1 - (double) i / buffer.length);
            buffer[i] += (float) (saw(ringPhase) * envelope * 0.8);
        }
        noiseBurst(buffer, at(0.05), 1.0, 0.55, 0.3, 0.03, 2);
        effects.put("o_serpentroar", pcm(buffer, 0.5));
        return effects;
    }
}
