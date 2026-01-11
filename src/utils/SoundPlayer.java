package utils;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class SoundPlayer {

    // Track all active clips so we can stop them immediately
    private static final List<Clip> activeClips = new CopyOnWriteArrayList<>();

    public static void play(String path) {
        try {
            File file = new File(path);
            AudioInputStream audio = AudioSystem.getAudioInputStream(file);

            Clip clip = AudioSystem.getClip();
            clip.open(audio);

            // Track it
            activeClips.add(clip);

            // Auto-remove and close when finished
            clip.addLineListener(e -> {
                if (e.getType() == LineEvent.Type.STOP) {
                    clip.close();
                    activeClips.remove(clip);
                }
            });

            clip.start();

        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.out.println("Sound error: " + e.getMessage());
        }
    }


    public static void stopAll() {
        for (Clip clip : activeClips) {
            try {
                clip.stop();
                clip.close();
            } catch (Exception ignored) {}
        }
        activeClips.clear();
    }

    public static void tick() {
        play("sounds/tick.wav");
    }
}
