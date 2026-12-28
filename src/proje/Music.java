package proje;

import java.util.HashMap;

/** Arka plan muziklerini kodla uretir ve onbellege kaydeder. */
public class Music {

    static final int SAMPLE_RATE = AbyssDefender.WEB ? Sound.SAMPLE_RATE / 2 : Sound.SAMPLE_RATE;
    static long bootAt = System.currentTimeMillis();
    static HashMap<String, short[]> tracks = new HashMap<String, short[]>();
    static java.util.HashSet<String> loading = new java.util.HashSet<String>();
    static String[] ORDER = {"menu", "battle0", "boss", "endless", "clear", "gameover", "battle1", "battle2", "battle3", "battle4", "victory"};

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

    public static synchronized short[] get(String trackName) {
        return tracks.get(trackName);
    }

    static synchronized void put(String trackName, short[] samples) {
        tracks.put(trackName, samples);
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
        Thread thread = new Thread(new Runnable() {
            public void run() {
                waitBoot();
                short[] d = obtain(key);
                put(key, d);
                synchronized (Music.class) { loading.remove(key); }
                Sound.trackReady(key);
            }
        }, "ocean-music-loader");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        thread.start();
    }

    static void waitBoot() {
        if (AbyssDefender.WEB) {
            long left = bootAt + 2500 - System.currentTimeMillis();
            if (left > 0) {
                try {
                    Thread.sleep(left);
                } catch (InterruptedException error) {
                }
            }
        }
    }

    static String cacheFile(String key) {
        return "/files/abyss_" + key + "_v2.bin";
    }

    static short[] obtain(String key) {
        short[] samples = loadCache(key);
        if (samples != null) {
            return samples;
        }
        samples = make(key.substring(2));
        saveCache(key, samples);
        return samples;
    }

    static short[] loadCache(String key) {
        if (!AbyssDefender.WEB) {
            return null;
        }
        try {
            java.io.File cacheFile = new java.io.File(cacheFile(key));
            if (!cacheFile.exists() || cacheFile.length() < 1000) {
                return null;
            }
            byte[] bytes = new byte[(int) cacheFile.length()];
            java.io.FileInputStream input = new java.io.FileInputStream(cacheFile);
            int position = 0;
            while (position < bytes.length) {
                int bytesRead = input.read(bytes, position, Math.min(32768, bytes.length - position));
                if (bytesRead < 0) {
                    break;
                }
                position += bytesRead;
                breathe();
            }
            input.close();
            if (position < bytes.length) {
                return null;
            }
            short[] samples = new short[bytes.length / 2];
            for (int i = 0; i < samples.length; i++) {
                samples[i] = (short) ((bytes[2 * i] & 255) | (bytes[2 * i + 1] << 8));
                if ((i & 16383) == 0) {
                    breathe();
                }
            }
            return samples;
        } catch (Exception error) {
            return null;
        }
    }

    static void saveCache(String key, short[] samples) {
        if (!AbyssDefender.WEB) {
            return;
        }
        try {
            byte[] bytes = new byte[samples.length * 2];
            for (int i = 0; i < samples.length; i++) {
                bytes[2 * i] = (byte) samples[i];
                bytes[2 * i + 1] = (byte) (samples[i] >> 8);
                if ((i & 16383) == 0) {
                    breathe();
                }
            }
            java.io.File tempFile = new java.io.File(cacheFile(key) + ".tmp");
            try (java.io.FileOutputStream output = new java.io.FileOutputStream(tempFile)) {
                for (int position = 0; position < bytes.length; position += 32768) {
                    output.write(bytes, position, Math.min(32768, bytes.length - position));
                    breathe();
                }
            }
            if (!tempFile.renameTo(new java.io.File(cacheFile(key)))) {
                tempFile.delete();
            }
        } catch (Exception error) {
        }
    }

    static long lastBreath = 0;

    static void breathe() {
        if (AbyssDefender.WEB) {
            long currentTime = System.nanoTime();
            if (currentTime - lastBreath > 3000000L) {
                try {
                    Thread.sleep(2);
                } catch (InterruptedException error) {
                }
                lastBreath = System.nanoTime();
            }
        }
    }

    public static void preload() {
        Thread thread = new Thread(new Runnable() {
            public void run() {
                waitBoot();
                for (int i = 0; i < ORDER.length; i++) {
                    String key = "o_" + ORDER[i];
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
        }, "music-loader");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        thread.start();
    }

    static short[] make(String trackName) {
        if (trackName.equals("menu")) {
            return render(MENU_CH, MENU_LEAD, 112, 0, 0.25, 0, 0, 2);
        } else if (trackName.startsWith("battle")) {
            int trackIndex = trackName.charAt(6) - '0';
            int[] transposes = {0, 2, -3, 1, 4};
            int[] tempos = {136, 144, 128, 152, 160};
            double[] duty = {0.25, 0.5, 0.25, 0.125, 0.5};
            return render(BATTLE_CH, BATTLE_LEAD, tempos[trackIndex], transposes[trackIndex], duty[trackIndex], 0, 0, 2);
        } else if (trackName.equals("boss")) {
            return render(BOSS_CH, BOSS_LEAD, 156, 0, 0.5, 1, 1, 2);
        } else if (trackName.equals("endless")) {
            return render(END_CH, END_LEAD, 148, 0, 0.25, 1, 0, 2);
        } else if (trackName.equals("clear")) {
            return render(new String[]{"C", "C"}, CLEAR_LEAD, 150, 0, 0.5, 2, 0, 1);
        } else if (trackName.equals("gameover")) {
            return render(new String[]{"Am", "Am"}, OVER_LEAD, 96, 0, 0.5, 2, 0, 1);
        } else {
            return render(new String[]{"C", "F", "G", "C"}, VICTORY_LEAD, 140, 0, 0.25, 0, 0, 1);
        }
    }

    static int pitchClass(char note) {
        int[] base = {9, 11, 0, 2, 4, 5, 7};
        return base[note - 'A'];
    }

    static int midi(String noteName) {
        int pitch = pitchClass(noteName.charAt(0));
        int i = 1;
        if (noteName.charAt(1) == '#') {
            pitch++;
            i = 2;
        }
        int octave = Integer.parseInt(noteName.substring(i));
        return 12 * (octave + 1) + pitch;
    }

    static int rootOf(String chordName) {
        int pitch = pitchClass(chordName.charAt(0));
        if (chordName.length() > 1 && chordName.charAt(1) == '#') {
            pitch++;
        }
        return pitch % 12;
    }

    static void leadNote(float[] buffer, int start, int duration, double frequency, double duty, double volume, boolean vibrato) {
        breathe();
        double phase = 0;
        int releaseSamples = (int) (SAMPLE_RATE * 0.02);
        int attackSamples = (int) (SAMPLE_RATE * 0.004);
        for (int i = 0; i < duration + releaseSamples && start + i < buffer.length; i++) {
            double time = (double) i / SAMPLE_RATE;
            double envelope;
            if (i < attackSamples) {
                envelope = (double) i / attackSamples;
            } else {
                envelope = 0.75 + 0.25 * Math.exp(-time * 12);
            }
            if (i >= duration) {
                envelope *= 1.0 - (double) (i - duration) / releaseSamples;
            }
            double vibratoFrequency = frequency;
            if (vibrato && time > 0.15) {
                vibratoFrequency = frequency * (1 + 0.006 * Math.sin(2 * Math.PI * 5.5 * time));
            }
            phase += vibratoFrequency / SAMPLE_RATE;
            buffer[start + i] += (float) (Math.sin(phase * 2 * Math.PI) * envelope * volume);
        }
    }

    static void triNote(float[] buffer, int start, int duration, double frequency, double volume) {
        breathe();
        double phase = 0;
        for (int i = 0; i < duration && start + i < buffer.length; i++) {
            double envelope = 1.0;
            if (i > duration - 200) {
                envelope = (duration - i) / 200.0;
            }
            phase += frequency / SAMPLE_RATE;
            buffer[start + i] += (float) (Synth.tri(phase) * envelope * volume);
        }
    }

    static void arpNote(float[] buffer, int start, int duration, double frequency, double volume) {
        breathe();
        double phase = 0;
        for (int i = 0; i < duration && start + i < buffer.length; i++) {
            double envelope = 1.0 - (double) i / duration;
            phase += frequency / SAMPLE_RATE;
            buffer[start + i] += (float) (Synth.tri(phase) * envelope * volume);
        }
    }

    static short[] render(String[] chords, String lead, int tempo, int transpose, double duty, int drums, int bassStyle, int passes) {
        double step = SAMPLE_RATE * 60.0 / (tempo * 0.78) / 4;
        int bars = chords.length;
        int samplesPerStep = bars * 16;
        int totalLength = (int) (samplesPerStep * passes * step);
        int tail = 0;
        if (passes == 1) {
            tail = SAMPLE_RATE;
        }
        float[] output = new float[totalLength + tail];
        float[] leadBuffer = new float[totalLength + tail];
        String[] tokens = lead.trim().split("\\s+");

        for (int position = 0; position < passes; position++) {
            for (int i = 0; i < tokens.length; i++) {
                if (i % 4 == 0) {
                    breathe();
                }
                if (tokens[i].equals("-") || tokens[i].equals(".")) {
                    continue;
                }
                int noteLength = 1;
                while (i + noteLength < tokens.length && tokens[i + noteLength].equals("-")) {
                    noteLength++;
                }
                int midiNote = midi(tokens[i]) + transpose;
                int startSample = (int) ((position * samplesPerStep + i) * step);
                int durationSamples = (int) (noteLength * step * 0.92);
                leadNote(leadBuffer, startSample, durationSamples, Synth.freq(midiNote), duty, 0.16, true);
                if (position == 1) {
                    leadNote(output, startSample, durationSamples, Synth.freq(midiNote - 12), 0.5, 0.06, false);
                }
            }
        }
        int drumStep = (int) (step * 3);
        for (int i = drumStep; i < leadBuffer.length; i++) {
            leadBuffer[i] += leadBuffer[i - drumStep] * 0.28f;
        }

        for (int position = 0; position < passes; position++) {
            for (int bar = 0; bar < bars; bar++) {
                breathe();
                int pitch = ((rootOf(chords[bar]) + transpose) % 12 + 12) % 12;
                boolean minor = chords[bar].endsWith("m");
                int bassNote = 40 + ((pitch - 4 + 12) % 12) - 12;
                int arpNoteNumber = 64 + ((pitch - 4 + 12) % 12);
                int bassStep = (int) ((position * samplesPerStep + bar * 16) * step);
                if (bassStyle == 0) {
                    for (int eighth = 0; eighth < 8; eighth++) {
                        int noteNumber = bassNote;
                        if (eighth % 2 == 1) {
                            noteNumber = bassNote + 12;
                        }
                        triNote(output, bassStep + (int) (eighth * 2 * step), (int) (step * 1.8), Synth.freq(noteNumber), 0.3);
                    }
                } else {
                    for (int stepIndex = 0; stepIndex < 16; stepIndex++) {
                        int noteNumber = bassNote;
                        if (stepIndex % 4 == 2) {
                            noteNumber = bassNote + 12;
                        }
                        triNote(output, bassStep + (int) (stepIndex * step), (int) (step * 0.85), Synth.freq(noteNumber), 0.3);
                    }
                }
                int third = 4;
                if (minor) {
                    third = 3;
                }
                int[] chordNotes = {0, third, 7, 12};
                for (int stepIndex = 0; stepIndex < 16; stepIndex++) {
                    arpNote(output, bassStep + (int) (stepIndex * step), (int) (step * 0.8), Synth.freq(arpNoteNumber + chordNotes[stepIndex % 4]), 0.045);
                }
            }
        }

        for (int position = 0; position < passes; position++) {
            for (int bar = 0; bar < bars; bar += 4) {
                Synth.tone(output, (int) ((position * samplesPerStep + bar * 16) * step), 1.4 * SAMPLE_RATE / Sound.SAMPLE_RATE, 1250.0 * Sound.SAMPLE_RATE / SAMPLE_RATE, 0.5, 0.09, 3);
            }
        }
        int delay = (int) (SAMPLE_RATE * 0.32);
        for (int i = delay; i < output.length; i++) output[i] += output[i - delay] * 0.2f;
        float peak = 0.01f;
        for (int i = 0; i < output.length; i++) {
            if ((i & 4095) == 0) {
                breathe();
            }
            output[i] += leadBuffer[i];
            if (Math.abs(output[i]) > peak) {
                peak = Math.abs(output[i]);
            }
        }
        short[] sampleData = new short[output.length];
        double norm = Math.tanh(1.3);
        for (int i = 0; i < output.length; i++) {
            if ((i & 4095) == 0) {
                breathe();
            }
            double sampleValue = output[i] * (0.85 / peak);
            sampleData[i] = (short) (Math.tanh(sampleValue * 1.3) / norm * 30000);
        }
        return sampleData;
    }
}
