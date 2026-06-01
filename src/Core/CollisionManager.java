package Core;

import javax.sound.sampled.FloatControl;
import javax.swing.Timer;

public class CollisionManager {
    
    // Khai báo MovementLogic để lấy tọa độ các nhân vật
    private MovementLogic logic; 
    private int collisionRange = 5; // Khoảng cách để xác định là va chạm (ăn được)
    private Map map;
    public static long cherryEndTime = 0;
    public static long swordEndTime = 0;
    public static long lightningEndTime = 0;
    public static final long CHERRY_DURATION = 7000;
    public static final long SWORD_DURATION = 10000;
    public static final long LIGHTNING_DURATION = 7000;
    public CollisionManager(MovementLogic logic) {
        this.logic = logic;
    }

    // Hàm này sẽ được gọi liên tục mỗi frame
    public void checkCollisions() {
        int pacX = logic.getPacX();
        int pacY = logic.getPacY();

        // 1. Kiểm tra ăn Cherry
        if (Math.abs(pacX - logic.getCherryX()) < collisionRange && Math.abs(pacY - logic.getCherryY()) < collisionRange) {
            logic.setCherryPosition(-100, -100); // Giấu Cherry ra ngoài bản đồ
            SoundManager.playSound("/sound/cherry.wav", 0.0f);
            logic.addScore(5);
            logic.setSpeed(7); // Tăng tốc độ lên 7
            
            cherryEndTime = System.currentTimeMillis() + CHERRY_DURATION;

            Timer speedTimer = new Timer((int)CHERRY_DURATION, e -> {
                logic.setSpeed(3);
            });
            speedTimer.setRepeats(false); // Quan trọng: Chỉ chạy 1 lần rồi tắt, không lặp lại
            speedTimer.start();
        }

        // 2. Kiểm tra ăn Kiếm
        if (Math.abs(pacX - logic.getSwordX()) < collisionRange && Math.abs(pacY - logic.getSwordY()) < collisionRange) {
            logic.setSwordPosition(-100, -100);
            SoundManager.playSound("/sound/sword.wav", 0.0f);
            logic.addScore(5);
            logic.setArmed(true);
            // Ghi lại mốc thời gian hết hạn kiếm
            swordEndTime = System.currentTimeMillis() + SWORD_DURATION;

            javax.swing.Timer armedTimer = new javax.swing.Timer((int)SWORD_DURATION, e -> {
                logic.setArmed(false); 
            });
            armedTimer.setRepeats(false);
            armedTimer.start();
        }
        
        // 3. Kiểm tra ăn Sấm Sét
        if (Math.abs(pacX - logic.getLightningX()) < collisionRange && Math.abs(pacY - logic.getLightningY()) < collisionRange) {
            logic.setLightningPosition(-100, -100);
            SoundManager.playSound("/sound/lightning.wav", 0.0f);
            logic.addScore(5);
            logic.setCatsStunned(true); // Bật công tắc choáng lên true
            lightningEndTime = System.currentTimeMillis() + LIGHTNING_DURATION;

            javax.swing.Timer stunTimer = new javax.swing.Timer((int)LIGHTNING_DURATION, e -> {
                logic.setCatsStunned(false);
            });
            stunTimer.setRepeats(false); // Chỉ đếm 1 lần
            stunTimer.start();
        }
        int tileSize = 25;
        int pacSize = logic.getSize();
        int pacCenterX = pacX + (pacSize / 2);
        int pacCenterY = pacY + (pacSize / 2);
        int col = pacCenterX / tileSize;
        int row = pacCenterY / tileSize;
        int[][] mapData = logic.getGameMap().getMapData();

        // Bước 3: Kiểm tra tránh lỗi OutOfBounds và kiểm tra xem có con Cá (số 0) ở đó không
        if (row >= 0 && row < mapData.length && col >= 0 && col < mapData[0].length) {
            if (mapData[row][col] == 0) {
                
                // BÍ QUYẾT Ở ĐÂY: Biến số 0 (Cá) thành số -1 (Ô trống)
                // Do trong Map.java anh chỉ cài đặt vẽ hình khi là 1 và 0, 
                // nên số -1 sẽ không vẽ gì cả -> Ảo giác cá đã bị ăn!
                mapData[row][col] = -1; 
                
                // Phát âm thanh tiếng ăn cá (chép chép)
                SoundManager.playSound("/sound/fish.wav", -15.0f);
                logic.addScore(1);
            }
        }
        if (logic.isArmed()) {
            java.awt.Rectangle pacBox = new java.awt.Rectangle(pacX, pacY, pacSize, pacSize);
            
            // Nếu mèo 1 còn sống và chạm vào Pacman -> Cho mèo 1 chết
            if (logic.isC1Alive() && pacBox.intersects(new java.awt.Rectangle(logic.getC1X(), logic.getC1Y(), pacSize, pacSize))) {
                logic.setC1Alive(false);
                SoundManager.playSound("/sound/Die.wav", 0.0f); // Thêm âm thanh chém (nếu có)
            }
            if (logic.isC2Alive() && pacBox.intersects(new java.awt.Rectangle(logic.getC2X(), logic.getC2Y(), pacSize, pacSize))) {
                logic.setC2Alive(false);
                SoundManager.playSound("/sound/Die.wav", 0.0f);
            }
            if (logic.isC3Alive() && pacBox.intersects(new java.awt.Rectangle(logic.getC3X(), logic.getC3Y(), pacSize, pacSize))) {
                logic.setC3Alive(false);
                SoundManager.playSound("/sound/Die.wav", 0.0f);
            }
            if (logic.isC4Alive() && pacBox.intersects(new java.awt.Rectangle(logic.getC4X(), logic.getC4Y(), pacSize, pacSize))) {
                logic.setC4Alive(false);
                SoundManager.playSound("/sound/Die.wav", 0.0f);
            }
        }
    }
}