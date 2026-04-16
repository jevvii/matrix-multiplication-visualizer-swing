import javax.sound.sampled.*;
import java.util.concurrent.*;

/**
 * Lightweight sound-effect helper — generates simple synthesised tones
 * so the app needs zero external audio files.  All sounds play on a
 * single daemon thread so they never block the Swing EDT and never
 * conflict with the system audio mixer (important on Windows).
 */
final class SoundEffects {

    private SoundEffects() {}   // utility class

    // Single-thread executor ensures tones never overlap on the audio line
    private static final ExecutorService POOL =
            Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "sound-fx");
                t.setDaemon(true);
                return t;
            });

    /* ── public API ── */

    /** Short high tick — played on every step advance. */
    static void tick() {
        POOL.submit(() -> playTone(880, 60, 0.15f));
    }

    /** Bright chime — played when a result cell is fully computed. */
    static void cellComplete() {
        POOL.submit(() -> {
            playTone(1046, 80, 0.25f);   // C6
            delay(60);
            playTone(1318, 100, 0.25f);  // E6
        });
    }

    /** Triplet fanfare — played when all steps finish. */
    static void allDone() {
        POOL.submit(() -> {
            playTone(1046, 100, 0.3f);   // C6
            delay(80);
            playTone(1318, 100, 0.3f);   // E6
            delay(80);
            playTone(1568, 180, 0.3f);   // G6
        });
    }

    /** Soft click for button presses. */
    static void click() {
        POOL.submit(() -> playTone(600, 30, 0.1f));
    }

    /* ── internals ── */

    private static void playTone(int freqHz, int durationMs, float volume) {
        try {
            // 44100 Hz is universally supported (Windows, macOS, Linux)
            float sampleRate = 44100f;
            int samples = (int) (sampleRate * durationMs / 1000);
            byte[] buf = new byte[samples];
            double decay = 1.0 / samples;          // simple linear decay

            for (int i = 0; i < samples; i++) {
                double t = i / sampleRate;
                double amp = Math.sin(2 * Math.PI * freqHz * t) * (1.0 - i * decay);
                buf[i] = (byte) (amp * 127f * volume);
            }

            AudioFormat fmt = new AudioFormat(sampleRate, 8, 1, true, false);
            SourceDataLine line = AudioSystem.getSourceDataLine(fmt);
            line.open(fmt, buf.length);
            line.start();
            line.write(buf, 0, buf.length);
            line.drain();
            line.close();
        } catch (Exception e) {
            // silently ignore — sound is non-essential
        }
    }

    private static void delay(int ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}
