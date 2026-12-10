import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.SourceDataLine;

/**
 * Mesin audio synthesizer sederhana berbasis javax.sound.sampled (tanpa library eksternal).
 * Menghasilkan latar melodi/chord lembut yang berbeda untuk tiap jenis Media_Digital
 * agar fitur Play/Pause/Stop/Volume di player terasa nyata seperti Spotify.
 */
public class AudioSynthEngine {
    private static final float SAMPLE_RATE = 44100f;

    private volatile boolean playing = false;
    private volatile boolean muted = false;
    private volatile float volume = 0.45f; // 0.0 - 1.0
    private volatile double[][] activeChords = CHORDS_MUSIK;
    private Thread audioThread;

    // Progresi chord lembut (frekuensi dalam Hz) per jenis media
    private static final double[][] CHORDS_MUSIK = {
            { 261.63, 329.63, 392.00, 493.88 }, // Cmaj7
            { 220.00, 261.63, 329.63, 392.00 }, // Am7
            { 174.61, 220.00, 261.63, 329.63 }, // Fmaj7
            { 196.00, 246.94, 293.66, 392.00 }  // G6
    };

    private static final double[][] CHORDS_FILM = {
            { 146.83, 220.00, 293.66, 349.23 }, // Dm
            { 174.61, 220.00, 261.63, 349.23 }, // F
            { 130.81, 196.00, 261.63, 329.63 }, // C
            { 196.00, 246.94, 293.66, 392.00 }  // G
    };

    private static final double[][] CHORDS_ANIMASI = {
            { 293.66, 369.99, 440.00, 587.33 }, // D
            { 246.94, 293.66, 369.99, 493.88 }, // Bm
            { 196.00, 246.94, 293.66, 440.00 }, // Gadd9
            { 220.00, 277.18, 329.63, 440.00 }  // A
    };

    private static final double[][] CHORDS_PODCAST = {
            { 196.00, 246.94, 293.66, 349.23 }, // G7 lembut
            { 164.81, 246.94, 293.66, 392.00 }, // Em7
            { 220.00, 261.63, 329.63, 392.00 }, // Am7
            { 146.83, 220.00, 261.63, 329.63 }  // D9
    };

    public synchronized void start(Media_Digital media) {
        pilihTemaAudio(media);
        if (playing) {
            return;
        }
        playing = true;
        audioThread = new Thread(this::loopAudio, "MediaAudioSynth");
        audioThread.setDaemon(true);
        audioThread.start();
    }

    public synchronized void stop() {
        playing = false;
        if (audioThread != null) {
            audioThread.interrupt();
            audioThread = null;
        }
    }

    public void setVolume(float vol) {
        this.volume = Math.max(0f, Math.min(1f, vol));
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
    }

    public boolean isMuted() {
        return muted;
    }

    private void pilihTemaAudio(Media_Digital media) {
        if (media instanceof Film) {
            activeChords = CHORDS_FILM;
        } else if (media instanceof Animasi) {
            activeChords = CHORDS_ANIMASI;
        } else if (media instanceof Podcast) {
            activeChords = CHORDS_PODCAST;
        } else {
            activeChords = CHORDS_MUSIK;
        }
    }

    private void loopAudio() {
        AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
        DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
        try (SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info)) {
            line.open(format, 4096);
            line.start();

            byte[] buffer = new byte[2048];
            long sampleIndex = 0;
            int samplesPerChord = (int) (SAMPLE_RATE * 2.4); // ganti chord tiap 2.4 detik

            while (playing && !Thread.currentThread().isInterrupted()) {
                double[][] chords = activeChords;
                for (int i = 0; i < buffer.length; i += 2) {
                    int chordIdx = (int) ((sampleIndex / samplesPerChord) % chords.length);
                    int posInChord = (int) (sampleIndex % samplesPerChord);
                    double progress = (double) posInChord / samplesPerChord;

                    // Envelope halus (fade-in & fade-out per chord) agar tidak ada bunyi klik
                    double env = 1.0;
                    if (progress < 0.08) {
                        env = progress / 0.08;
                    } else if (progress > 0.88) {
                        env = (1.0 - progress) / 0.12;
                    }

                    double t = sampleIndex / SAMPLE_RATE;
                    double[] notes = chords[chordIdx];
                    double mixed = 0.0;
                    for (int n = 0; n < notes.length; n++) {
                        double freq = notes[n];
                        // Arpeggio lembut pada nada atas
                        double noteGate = (n < 2 || progress > n * 0.12) ? 1.0 : 0.25;
                        mixed += Math.sin(2.0 * Math.PI * freq * t) * noteGate;
                    }
                    mixed /= notes.length;

                    float gain = muted ? 0f : (volume * 0.18f);
                    short sample = (short) (mixed * env * gain * Short.MAX_VALUE);
                    buffer[i] = (byte) (sample & 0xFF);
                    buffer[i + 1] = (byte) ((sample >> 8) & 0xFF);
                    sampleIndex++;
                }
                line.write(buffer, 0, buffer.length);
            }

            line.drain();
            line.stop();
        } catch (Exception ignored) {
            // Jika audio device tidak tersedia di lingkungan tertentu, visual player tetap berjalan normal
        }
    }
}
