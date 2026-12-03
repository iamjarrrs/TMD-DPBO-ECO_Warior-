package util;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.SourceDataLine;

/**
 * Pengelola musik latar (BGM) dan efek suara (SFX) untuk fitur Bonus.
 * Mendukung file .wav di folder assets/audio/ serta fallback synthesizer bawaan.
 */
public class AudioManager {
    private Clip bgmClip;
    private float volume = 0.7f; // 0.0f - 1.0f
    private final ExecutorService sfxExecutor = Executors.newCachedThreadPool();

    public void playMenuBgm() {
        stopBgm();
        File bgmFile = new File("assets/audio/menu_bgm.wav");
        if (bgmFile.exists()) {
            try {
                AudioInputStream ais = AudioSystem.getAudioInputStream(bgmFile);
                bgmClip = AudioSystem.getClip();
                bgmClip.open(ais);
                applyVolume(bgmClip);
                bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
                bgmClip.start();
            } catch (Exception e) {
                System.err.println("[Audio] Gagal memutar menu_bgm.wav: " + e.getMessage());
            }
        }
    }

    public void stopBgm() {
        if (bgmClip != null) {
            bgmClip.stop();
            bgmClip.close();
            bgmClip = null;
        }
    }

    public void setVolume(float newVolume) {
        this.volume = Math.max(0.0f, Math.min(1.0f, newVolume));
        if (bgmClip != null && bgmClip.isOpen()) {
            applyVolume(bgmClip);
        }
    }

    public float getVolume() {
        return volume;
    }

    private void applyVolume(Clip clip) {
        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            float dB = (volume <= 0.001f) ? gain.getMinimum() : (float) (20.0 * Math.log10(volume));
            dB = Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), dB));
            gain.setValue(dB);
        }
    }

    public void playShootSfx() {
        playSfxOrTone("assets/audio/shoot.wav", 680, 90);
    }

    public void playFireExtinguishSfx() {
        playSfxOrTone("assets/audio/extinguish.wav", 520, 120);
    }

    public void playDestroyerHitSfx() {
        playSfxOrTone("assets/audio/hit.wav", 360, 140);
    }

    public void playGameOverSfx() {
        playSfxOrTone("assets/audio/gameover.wav", 200, 350);
    }

    private void playSfxOrTone(String wavPath, double freqHz, int durationMs) {
        if (volume <= 0.01f) {
            return;
        }
        sfxExecutor.submit(() -> {
            File file = new File(wavPath);
            if (file.exists()) {
                try (AudioInputStream ais = AudioSystem.getAudioInputStream(file)) {
                    Clip clip = AudioSystem.getClip();
                    clip.open(ais);
                    applyVolume(clip);
                    clip.start();
                    return;
                } catch (Exception ignored) {
                    // Fallback ke synthesized tone jika file gagal dibaca
                }
            }
            playSoftTone(freqHz, durationMs);
        });
    }

    private void playSoftTone(double freqHz, int durationMs) {
        try {
            float sampleRate = 16000f;
            AudioFormat format = new AudioFormat(sampleRate, 8, 1, true, false);
            try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                line.open(format);
                line.start();
                int numSamples = (int) ((durationMs / 1000.0) * sampleRate);
                byte[] buffer = new byte[numSamples];
                for (int i = 0; i < numSamples; i++) {
                    double angle = 2.0 * Math.PI * i * freqHz / sampleRate;
                    double env = 1.0 - ((double) i / numSamples);
                    buffer[i] = (byte) (Math.sin(angle) * 45.0 * env * volume);
                }
                line.write(buffer, 0, buffer.length);
                line.drain();
            }
        } catch (Exception ignored) {
            // Abaikan jika perangkat audio tidak tersedia di lingkungan headless
        }
    }
}
