/*
Author:         Phologo Motswaledi
Date:           2026
Program Name:   KanaDojo
Class Name:     Audio Utils
 
Function
 *  - Plays short WAV sounds bundled in your resources.
 *  - Caches Clips for instant replay (fast)
 *  Tip: Use WAV (PCM) for best compatibility with Java Sound.
 */
package PM.util;

import javax.sound.sampled.*;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// ChapGPT was heavily used to assist in the creation of this class

public class AudioUtils {

    // Cache: resource path -> ready-to-play Clip
    private static final Map<String, Clip> CLIP_CACHE = new ConcurrentHashMap<>();

    /* Play a short sound from the classpath (e.g., "/resources/hiragana/audio/a.wav").
       If the clip was already loaded before, it reuses it from cache for instant playback.
    */
    public static void playFromResource(String resourcePath) {
        if (resourcePath == null || resourcePath.trim().isEmpty()) {
            DialogUtils.showError("Audio path is missing.");
            return;
        }

        try {
            // Load or reuse existing clip
            Clip clip = CLIP_CACHE.computeIfAbsent(resourcePath, AudioUtils::loadClip);
            if (clip == null) return; // load failed and was already reported

            // If it’s already playing, stop it to avoid overlap
            if (clip.isRunning()) clip.stop();

            // Rewind to the start, then play
            clip.setFramePosition(0);
            clip.start(); // non-blocking: does not freeze the UI

        } catch (Exception ex) {
            // Any unexpected error gets shown using your global dialog style
            DialogUtils.showError(ex);
        }
    }

    // free every cached clip (e.g., on app shutdown).
    public static void closeAll() {
        for (Clip c : CLIP_CACHE.values()) {
            try { c.close(); } catch (Exception ignore) {}
        }
        CLIP_CACHE.clear();
    }

    // Load and prepare a Clip from a classpath resource.
    private static Clip loadClip(String resourcePath) {
        try {
            // Load as classpath resource (works in IDE and when packaged)
            InputStream in = AudioUtils.class.getResourceAsStream(resourcePath);
            if (in == null) {
                DialogUtils.showError("Audio resource not found: " + resourcePath);
                return null;
            }

            // Buffer the stream and decode as AudioInputStream
            try (AudioInputStream ais =
                     AudioSystem.getAudioInputStream(new java.io.BufferedInputStream(in))) {

                Clip clip = AudioSystem.getClip();
                clip.open(ais); // decode + load into memory for instant replay
                return clip;
            }

        } catch (UnsupportedAudioFileException e) {
            DialogUtils.showError("Unsupported audio format. Please use WAV (PCM): " + resourcePath);
        } catch (LineUnavailableException e) {
            DialogUtils.showError("Audio line is unavailable. Please try again.");
        } catch (IOException e) {
            DialogUtils.showError("Problem reading audio: " + e.getMessage());
        }
        return null;
    }
}