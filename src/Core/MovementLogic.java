package Core;

import java.awt.Rectangle;
import java.util.Random;

public class MovementLogic {
    private Map gameMap;
    private int Size = 18;
    
    // Tọa độ và vận tốc Pacman
    private int pacX, pacY;
    private int speedX = 0, speedY = 0;
    private int speed = 3;

    // Tọa độ và vận tốc 4 ScaryCats
    private int c1X, c1Y, speedc1X = 0, speedc1Y = 0;
    private int c2X, c2Y, speedc2X = 0, speedc2Y = 0;
    private int c3X, c3Y, speedc3X = 0, speedc3Y = 0;
    private int c4X, c4Y, speedc4X = 0, speedc4Y = 0;
    private int speedC = 2;

    // Tọa độ vật phẩm
    private int cherryX, cherryY;
    private int lightningX, lightningY;
    private int swordX, swordY;

    private Random random = new Random();
    private CollisionManager collisionManager;
    
    private boolean isArmed = false; // Trạng thái cầm kiếm
    private boolean c1Alive = true;  // Trạng thái sống của 4 con mèo
    private boolean c2Alive = true;
    private boolean c3Alive = true;
    private boolean c4Alive = true;
    
    public boolean isArmed() { return isArmed; }
    public void setArmed(boolean armed) { this.isArmed = armed; }

    public boolean isC1Alive() { return c1Alive; } public void setC1Alive(boolean alive) { this.c1Alive = alive; }
    public boolean isC2Alive() { return c2Alive; } public void setC2Alive(boolean alive) { this.c2Alive = alive; }
    public boolean isC3Alive() { return c3Alive; } public void setC3Alive(boolean alive) { this.c3Alive = alive; }
    public boolean isC4Alive() { return c4Alive; } public void setC4Alive(boolean alive) { this.c4Alive = alive; }
    
    private int score = 0;
    public int getScore(){
        return this.score;
    }
    public void addScore(int x){
        this.score += x;
    }
    public void setScore(int x){
        this.score = x;
    }
    
    private boolean isCatsStunned = false; 
    public void setCatsStunned(boolean stunned) {
        this.isCatsStunned = stunned;
    }

    public MovementLogic() {
        gameMap = new Map();
        findPosition();
        collisionManager = new CollisionManager(this);
    }

    // Hàm update gọi mỗi frame để các nhân vật di chuyển
    public void update() {
        movePacman();
        moveScaryCats();
        collisionManager.checkCollisions();
    }

    private void findPosition() {
        int[][] map = gameMap.getMapData();
        for (int i = 0; i < map.length; i++) {
            for (int j = 0; j < map[i].length; j++) {
                int xGrid = j * 25;
                int yGrid = i * 25;
                if (map[i][j] == 6) { pacX = xGrid + (25 - Size) / 2; pacY = yGrid + (25 - Size) / 2; }
                else if (map[i][j] == 2) { c1X = xGrid + (25 - Size) / 2; c1Y = yGrid + (25 - Size) / 2; }
                else if (map[i][j] == 3) { c2X = xGrid + (25 - Size) / 2; c2Y = yGrid + (25 - Size) / 2; }
                else if (map[i][j] == 4) { c3X = xGrid + (25 - Size) / 2; c3Y = yGrid + (25 - Size) / 2; }
                else if (map[i][j] == 5) { c4X = xGrid + (25 - Size) / 2; c4Y = yGrid + (25 - Size) / 2; }
                else if (map[i][j] == 7) { cherryX = xGrid + (25 - Size) / 2; cherryY = yGrid + (25 - Size) / 2; }
                else if (map[i][j] == 8) { lightningX = xGrid + (25 - Size) / 2; lightningY = yGrid + (25 - Size) / 2; }
                else if (map[i][j] == 9) { swordX = xGrid + (25 - Size) / 2; swordY = yGrid + (25 - Size) / 2; }
            }
        }
    }

    private void movePacman() {
        int nextX = pacX + speedX;
        int nextY = pacY + speedY;
        
        if (!checkWallCollision(nextX, nextY)) {
            pacX = nextX; 
            pacY = nextY;
            
            // KHÓA CHẶT TRỤC CÒN LẠI KHI ĐANG DI CHUYỂN
            int tileSize = 25;
            int centerOffset = (tileSize - Size) / 2;
            if (speedX != 0) { 
                // Đang đi ngang -> Ép chặt tọa độ Y vào giữa
                pacY = ((pacY + (Size / 2)) / tileSize) * tileSize + centerOffset;
            } else if (speedY != 0) { 
                // Đang đi dọc -> Ép chặt tọa độ X vào giữa
                pacX = ((pacX + (Size / 2)) / tileSize) * tileSize + centerOffset;
            }
        } else {
            // ĐỤNG TƯỜNG -> Dừng lại và hít thẳng vào giữa ô
            speedX = 0;
            speedY = 0;
            snapToCenter();
        }
    }

    private int[] getRandomDirection(int currentSpeedX, int currentSpeedY) {
        int[] dir = new int[2]; 
        int attempts = 0; 
        while (true) {
            int rand = random.nextInt(4); 
            if (rand == 0) { dir[0] = 0; dir[1] = -speedC; } 
            else if (rand == 1) { dir[0] = 0; dir[1] = speedC; } 
            else if (rand == 2) { dir[0] = -speedC; dir[1] = 0; } 
            else { dir[0] = speedC; dir[1] = 0; }
            attempts++;
            boolean isReversing = (currentSpeedX != 0 && dir[0] == -currentSpeedX) || 
                                  (currentSpeedY != 0 && dir[1] == -currentSpeedY);
            if (!isReversing || attempts > 10) break;
        }
        return dir;
    }

    private void moveScaryCats() {
        if (isCatsStunned) return;
        if (c1Alive) {
            int nextC1X = c1X + speedc1X; int nextC1Y = c1Y + speedc1Y;
            if (!checkWallCollision(nextC1X, nextC1Y) && (speedc1X != 0 || speedc1Y != 0)) { c1X = nextC1X; c1Y = nextC1Y; } 
            else { int[] newDir = getRandomDirection(speedc1X, speedc1Y); speedc1X = newDir[0]; speedc1Y = newDir[1]; }
        }
        if (c2Alive) {
            int nextC2X = c2X + speedc2X; int nextC2Y = c2Y + speedc2Y;
            if (!checkWallCollision(nextC2X, nextC2Y) && (speedc2X != 0 || speedc2Y != 0)) { c2X = nextC2X; c2Y = nextC2Y; } 
            else { int[] newDir = getRandomDirection(speedc2X, speedc2Y); speedc2X = newDir[0]; speedc2Y = newDir[1]; }
        }
        if (c3Alive) {
            int nextC3X = c3X + speedc3X; int nextC3Y = c3Y + speedc3Y;
            if (!checkWallCollision(nextC3X, nextC3Y) && (speedc3X != 0 || speedc3Y != 0)) { c3X = nextC3X; c3Y = nextC3Y; } 
            else { int[] newDir = getRandomDirection(speedc3X, speedc3Y); speedc3X = newDir[0]; speedc3Y = newDir[1]; }
        }
        if (c4Alive) {
            int nextC4X = c4X + speedc4X; int nextC4Y = c4Y + speedc4Y;
            if (!checkWallCollision(nextC4X, nextC4Y) && (speedc4X != 0 || speedc4Y != 0)) { c4X = nextC4X; c4Y = nextC4Y; } 
            else { int[] newDir = getRandomDirection(speedc4X, speedc4Y); speedc4X = newDir[0]; speedc4Y = newDir[1]; }
        }
    }

    private boolean checkWallCollision(int nextX, int nextY) {
        int[][] map = gameMap.getMapData();
        
        // Tạo khoảng đệm (padding) 3 pixel để thu nhỏ hộp va chạm
        int padding = 3; 
        
        // Tính toán lại 4 góc của Pacman sau khi đã ép nhỏ vào trong 3px
        int left = nextX + padding;
        int right = nextX + Size - 1 - padding;
        int top = nextY + padding;
        int bottom = nextY + Size - 1 - padding;

        // Kiểm tra xem 4 góc (đã thu nhỏ) có chạm tường không
        return isTileWall(left, top, map) || 
               isTileWall(right, top, map) || 
               isTileWall(left, bottom, map) || 
               isTileWall(right, bottom, map);
    }

    private boolean isTileWall(int pixelX, int pixelY, int[][] map) {
        int col = pixelX / 25; int row = pixelY / 25;
        if (row < 0 || row >= 24 || col < 0 || col >= 32) return true;
        return map[row][col] == 1;
    }
    
    public boolean isCatched() {
        if (isCatsStunned) return false;
        if (isArmed) return false;
        int size = getSize(); // Lấy kích thước hiện tại của nhân vật

        // 1. Tạo hộp bao quanh Pacman (Hitbox)
        Rectangle pacBox = new Rectangle(getPacX(), getPacY(), size, size);

        if (c1Alive && pacBox.intersects(new Rectangle(getC1X(), getC1Y(), size, size))) return true;
        if (c2Alive && pacBox.intersects(new Rectangle(getC2X(), getC2Y(), size, size))) return true;
        if (c3Alive && pacBox.intersects(new Rectangle(getC3X(), getC3Y(), size, size))) return true;
        if (c4Alive && pacBox.intersects(new Rectangle(getC4X(), getC4Y(), size, size))) return true;
        
        return false;
    } 

    // --- CÁC HÀM GETTER ĐỂ TRUYỀN DỮ LIỆU SANG GAMEPANEL ---
    public Map getGameMap() { return gameMap; }
    public int getSize() { return Size; }
    public int getPacX() { return pacX; }
    public int getPacY() { return pacY; }
    public int getC1X() { return c1X; } public int getC1Y() { return c1Y; }
    public int getC2X() { return c2X; } public int getC2Y() { return c2Y; }
    public int getC3X() { return c3X; } public int getC3Y() { return c3Y; }
    public int getC4X() { return c4X; } public int getC4Y() { return c4Y; }
    public int getCherryX() { return cherryX; } public int getCherryY() { return cherryY; }
    public int getLightningX() { return lightningX; } public int getLightningY() { return lightningY; }
    public int getSwordX() { return swordX; } public int getSwordY() { return swordY; }

    private void snapToCenter() {
        int tileSize = 25;
        int centerOffset = (tileSize - Size) / 2; 
        
        int currentTileX = (pacX + (Size / 2)) / tileSize;
        int currentTileY = (pacY + (Size / 2)) / tileSize;
        
        pacX = currentTileX * tileSize + centerOffset;
        pacY = currentTileY * tileSize + centerOffset;
    }
    
    public void setPacmanSpeed(int dx, int dy) {
        int tileSize = 25;
        int centerOffset = (tileSize - Size) / 2; 
        
        // 1. TỰ ĐỘNG CĂN GIỮA (HÍT GÓC TỪ TÍNH) - Đã sửa lại công thức chuẩn
        if (dx != 0) { 
            // Rẽ Trái/Phải -> Căn giữa trục Y
            // Lấy tâm Y của Pacman để xác định đúng ô đang đứng
            int currentTileY = (pacY + (Size / 2)) / tileSize;
            int targetY = currentTileY * tileSize + centerOffset;
            
            if (Math.abs(pacY - targetY) <= 8) { // Tăng sai số lên 8px cho dễ hít
                pacY = targetY; 
            }
        }
        
        if (dy != 0) { 
            // Rẽ Lên/Xuống -> Căn giữa trục X
            // Lấy tâm X của Pacman để xác định đúng ô đang đứng
            int currentTileX = (pacX + (Size / 2)) / tileSize;
            int targetX = currentTileX * tileSize + centerOffset;
            
            if (Math.abs(pacX - targetX) <= 8) { 
                pacX = targetX;
            }
        }

        // 2. NHÌN TRƯỚC TƯƠNG LAI
        int testX = pacX + (dx * speed);
        int testY = pacY + (dy * speed);
        
        // Chỉ cho phép chuyển hướng khi hướng mới không có tường
        if (!checkWallCollision(testX, testY)) {
            speedX = dx * speed;
            speedY = dy * speed;
        }
    }
    public void stopPacman() { 
        speedX = 0; 
        speedY = 0; 
        snapToCenter(); // Thêm dòng này để tự động hít vào tâm khi dừng
    }
    
    public void setSpeed(int newSpeed) {
        this.speed = newSpeed;
        
        // Nếu pacman đang di chuyển thì phải cập nhật lại speedX, speedY ngay lập tức
        if (speedX > 0) speedX = speed;
        else if (speedX < 0) speedX = -speed;
        
        if (speedY > 0) speedY = speed;
        else if (speedY < 0) speedY = -speed;
    }
    
    public boolean isPacmanMoving() { return speedX != 0 || speedY != 0; }
    public void setCherryPosition(int x, int y) {
        this.cherryX = x;
        this.cherryY = y;
    }

    public void setSwordPosition(int x, int y) {
        this.swordX = x;
        this.swordY = y;
    }

    public void setLightningPosition(int x, int y) {
        this.lightningX = x;
        this.lightningY = y;
    }
}