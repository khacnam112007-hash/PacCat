package Core;

import java.net.URL;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

public class SoundManager {
    private static Clip backgroundClip;
    public static void playBackgroundMusic(String path, float volume) {
        new Thread(() -> {
            try {
                // Nếu đang có bài nhạc nền nào chạy thì tắt đi trước để tránh bị đè tiếng
                stopBackgroundMusic();

                URL url = SoundManager.class.getResource(path);
                if (url == null) return;

                AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
                backgroundClip = AudioSystem.getClip();
                backgroundClip.open(audioIn);

                // Chỉnh âm lượng nhỏ xuống tí cho vừa tai
                FloatControl gainControl = (FloatControl) backgroundClip.getControl(FloatControl.Type.MASTER_GAIN);
                gainControl.setValue(volume);

                // Lặp liên tục và phát nhạc
                backgroundClip.loop(Clip.LOOP_CONTINUOUSLY);
                backgroundClip.start();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    // 2. Hàm tắt nhạc nền ngay lập tức khi Thắng hoặc Thua
    public static void stopBackgroundMusic() {
        if (backgroundClip != null && backgroundClip.isRunning()) {
            backgroundClip.stop();  // Dừng phát nhạc
            backgroundClip.close(); // Giải phóng bộ nhớ
        }
    }
    
    // Hàm dùng để phát âm thanh hiệu ứng (ngắn, chạy 1 lần rồi tắt)
    public static void playSound(String soundPath, float volume) {
        try {
            URL url = SoundManager.class.getResource(soundPath);
            if (url != null) {
                AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
                Clip clip = AudioSystem.getClip();
                clip.open(audioIn);
                clip.start(); // Phát nhạc
                FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                gainControl.setValue(volume);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}