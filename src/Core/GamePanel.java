package Core;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import javax.swing.ImageIcon;
import javax.swing.Timer;

public class GamePanel extends JPanel implements KeyListener {
    
    // Nạp toàn bộ logic tính toán từ class MovementLogic sang đây
    private MovementLogic logic;
    // Thêm biến này ở đầu class
    private javax.swing.JLabel scoreLabel;

    // Thêm hàm này để nhận dữ liệu từ GamePlay
    public void setScoreLabel(javax.swing.JLabel label) {
        this.scoreLabel = label;
        // Set text hiển thị lần đầu tiên luôn
        this.scoreLabel.setText("Score: 0"); 
    }
    
    private Image PacImage = new ImageIcon(getClass().getResource("/Background/RizzCat.jpg")).getImage();
    private Image ScaryCat1 = new ImageIcon(getClass().getResource("/Background/ScaryCat1.png")).getImage();
    private Image ScaryCat2 = new ImageIcon(getClass().getResource("/Background/ScaryCat2.png")).getImage();
    private Image ScaryCat3 = new ImageIcon(getClass().getResource("/Background/ScaryCat3.png")).getImage();
    private Image ScaryCat4 = new ImageIcon(getClass().getResource("/Background/ScaryCat4.png")).getImage();
    private Image cherry = new ImageIcon(getClass().getResource("/Background/cherry.png")).getImage();
    private Image lightning = new ImageIcon(getClass().getResource("/Background/lightning.png")).getImage();
    private Image sword = new ImageIcon(getClass().getResource("/Background/sword.png")).getImage();

    public GamePanel() {
        this.setBackground(Color.BLACK);
        this.setPreferredSize(new java.awt.Dimension(800, 600));
        SoundManager.playBackgroundMusic("/sound/hachimi.wav", -15.0f);
        logic = new MovementLogic(); 
        logic.setScore(0);
        
        this.setFocusable(true);
        this.addKeyListener(this);
        
        Timer timer = new Timer(24, e -> {
            logic.update(); // Gọi class Logic tính toán tọa độ mới
            repaint(); 
            // Cập nhật giao diện điểm số liên tục
            if (scoreLabel != null) {
            // "movementLogic" là tên biến logic của anh (tùy anh đặt tên là gì nhé)
                scoreLabel.setText("Score: " + logic.getScore());
            }// Vẽ lại màn hình
            if (logic.getScore() == 381) {
                ((Timer)e.getSource()).stop();
                SoundManager.stopBackgroundMusic();
                java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);
                window.dispose();
                Win w = new Win();
                w.setVisible(true);
            }
            if (logic.isCatched()) {
                ((Timer)e.getSource()).stop();
                SoundManager.stopBackgroundMusic();
                java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);
                window.dispose();
                Die d = new Die();
                d.setVisible(true);
            }
        });
        timer.start();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        // Vẽ bản đồ
        logic.getGameMap().draw(g); 
        
        int size = logic.getSize();
        g.drawImage(PacImage, logic.getPacX(), logic.getPacY(), size, size, null);
        
        // --- SỬA ĐOẠN NÀY: CHỈ VẼ KHI MÈO CÒN SỐNG ---
        if (logic.isC1Alive()) g.drawImage(ScaryCat1, logic.getC1X(), logic.getC1Y(), size, size, null);
        if (logic.isC2Alive()) g.drawImage(ScaryCat2, logic.getC2X(), logic.getC2Y(), size, size, null);
        if (logic.isC3Alive()) g.drawImage(ScaryCat3, logic.getC3X(), logic.getC3Y(), size, size, null);
        if (logic.isC4Alive()) g.drawImage(ScaryCat4, logic.getC4X(), logic.getC4Y(), size, size, null);
        
        g.drawImage(cherry, logic.getCherryX(), logic.getCherryY(), size + 5, size + 5, null);
        g.drawImage(lightning, logic.getLightningX(), logic.getLightningY(), size + 5, size + 5, null);
        g.drawImage(sword, logic.getSwordX(), logic.getSwordY(), size + 5, size + 5, null);
        
        long currentTime = System.currentTimeMillis();
        int startY = 50; // Vị trí Y bắt đầu vẽ dòng đầu tiên

        // 1. Vẽ thanh đếm ngược của CHERRY (Tăng tốc)
        if (currentTime < CollisionManager.cherryEndTime) {
            long timeLeft = CollisionManager.cherryEndTime - currentTime;
            int barWidth = (int) ((timeLeft * 100) / CollisionManager.CHERRY_DURATION); // Quy đổi ra độ dài tối đa 100px
            
            g.setColor(Color.RED);
            g.drawString("Speed Up:", 15, startY);
            g.fillRect(90, startY - 10, barWidth, 10); // Vẽ thanh màu đỏ co ngắn lại dần
            startY += 20; // Dòng tiếp theo dịch xuống dưới 20px
        }

        // 2. Vẽ thanh đếm ngược của KIẾM (Armed)
        if (currentTime < CollisionManager.swordEndTime) {
            long timeLeft = CollisionManager.swordEndTime - currentTime;
            int barWidth = (int) ((timeLeft * 100) / CollisionManager.SWORD_DURATION);
            
            g.setColor(Color.YELLOW);
            g.drawString("Sword Mode:", 15, startY);
            g.fillRect(90, startY - 10, barWidth, 10); // Vẽ thanh màu vàng
            startY += 20;
        }

        // 3. Vẽ thanh đếm ngược của SẤM SÉT (Mèo bị choáng)
        if (currentTime < CollisionManager.lightningEndTime) {
            long timeLeft = CollisionManager.lightningEndTime - currentTime;
            int barWidth = (int) ((timeLeft * 100) / CollisionManager.LIGHTNING_DURATION);
            
            g.setColor(Color.CYAN);
            g.drawString("Cats Stun:", 15, startY);
            g.fillRect(90, startY - 10, barWidth, 10);
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        
        if (key == KeyEvent.VK_SPACE){
            logic.stopPacman();
        }
        
        if (logic.isPacmanMoving()) return;

        if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) {
            logic.setPacmanSpeed(-1, 0); 
        }
        if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) {
            logic.setPacmanSpeed(1, 0);       
        }
        if (key == KeyEvent.VK_UP || key == KeyEvent.VK_W) { 
            logic.setPacmanSpeed(0, -1);
        }
        if (key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S) {
            logic.setPacmanSpeed(0, 1); 
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }
}