package pi.terrainrestore;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.util.Locale;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

/** The startup splash precedes Minecraft's normal sound-engine initialization. */
final class IntroMusic {
    private static final String TRACK = "/assets/pi_terrainrestore/intro/theme.wav";
    private Clip clip;
    private double duration = 2.84;
    private int frames;
    private float sampleRate;
    private long lastFrame, lastAdvance;

    static IntroMusic prepare(float volume) {
        IntroMusic music = new IntroMusic();
        try (var source = IntroMusic.class.getResourceAsStream(TRACK)) {
            if (source == null) throw new IOException("Missing intro soundtrack");
            try (AudioInputStream input = AudioSystem.getAudioInputStream(new BufferedInputStream(source))) {
                AudioFormat format = input.getFormat();
                if (!AudioFormat.Encoding.PCM_SIGNED.equals(format.getEncoding()) ||
                        format.getSampleSizeInBits() != 16 || format.isBigEndian()) {
                    throw new IOException("Expected signed 16-bit little-endian PCM");
                }
                byte[] pcm = input.readAllBytes();
                music.sampleRate = format.getFrameRate();
                music.frames = pcm.length / format.getFrameSize();
                music.duration = music.frames / (double) music.sampleRate;
                if (volume <= 0) {
                    System.out.println("[PL Intro] soundtrack muted by Minecraft volume settings");
                    return music;
                }
                if (volume < 1) {
                    for (int i = 0; i + 1 < pcm.length; i += 2) {
                        short sample = (short) ((pcm[i] & 255) | (pcm[i + 1] << 8));
                        int scaled = Math.round(sample * volume);
                        pcm[i] = (byte) scaled;
                        pcm[i + 1] = (byte) (scaled >> 8);
                    }
                }
                music.clip = AudioSystem.getClip();
                music.clip.open(format, pcm, 0, pcm.length);
            }
        } catch (Exception unavailable) {
            music.close();
            System.err.println("[PL Intro] Soundtrack unavailable: " + unavailable.getClass().getSimpleName());
        }
        return music;
    }

    void start() {
        lastAdvance = System.nanoTime();
        if (clip == null) return;
        try {
            clip.start();
            System.out.println(String.format(Locale.ROOT, "[PL Intro] soundtrack started: %d frames at %.0f Hz", frames, sampleRate));
        } catch (RuntimeException unavailable) {
            close();
            System.err.println("[PL Intro] Soundtrack could not start: " + unavailable.getClass().getSimpleName());
        }
    }

    double duration() { return duration; }

    double playbackTime(long now, double wallSeconds) {
        if (clip == null) return wallSeconds;
        long cursor = Math.min(frames, clip.getLongFramePosition());
        if (cursor != lastFrame) {
            lastFrame = cursor;
            lastAdvance = now;
        }
        if (cursor >= frames) return duration;
        // A disconnected or suspended output device must never hold the loading screen open.
        if (now - lastAdvance > 1_000_000_000L) {
            System.err.println("[PL Intro] Audio output stalled; continuing the visual timeline");
            close();
            return wallSeconds;
        }
        return cursor / (double) sampleRate;
    }

    void close() {
        if (clip == null) return;
        Clip active = clip;
        clip = null;
        try {
            if (active.isOpen()) {
                long position = Math.min(frames, active.getLongFramePosition());
                if (position < frames && active.isRunning()) active.stop();
                System.out.println(String.format(Locale.ROOT, "[PL Intro] soundtrack stopped at %d/%d frames",
                        position, frames));
            }
        } finally {
            // Some Windows mixers take seconds to release the line. Playback has already
            // stopped; let Minecraft present its next frame while the mixer releases it.
            Thread.ofPlatform().daemon().name("PL intro audio cleanup").start(active::close);
        }
    }
}
