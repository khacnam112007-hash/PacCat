package Core;

import javax.swing.JPanel;
import javax.swing.ImageIcon;
import java.awt.Graphics;
import java.awt.Image;
import java.net.URL;

public class GetICON extends JPanel {
    private Image backgroundImage;

    public GetICON(String imagePath) {
        // Dùng getResource để đọc ảnh từ trong Source Packages
        URL imgUrl = getClass().getResource(imagePath);
        
        if (imgUrl != null) {
            backgroundImage = new ImageIcon(imgUrl).getImage();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}