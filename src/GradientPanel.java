import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

public class GradientPanel extends JPanel {
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            
            int width = getWidth();
            int height = getHeight();
            
            Color color1 = new Color(0x2C1E3F);
            Color color2 = new Color(0x6B2D5C);
            Color color3 = new Color(0xE84A5F);
            Color color4 = new Color(0xFF6F61);
            
            int third = height / 3;
            
            GradientPaint gp1 = new GradientPaint(0, 0, color1, 0, third, color2);
            g2.setPaint(gp1);
            g2.fillRect(0, 0, width, third);
            
            GradientPaint gp2 = new GradientPaint(0, third, color2, 0, third * 2, color3);
            g2.setPaint(gp2);
            g2.fillRect(0, third, width, third);
            
            GradientPaint gp3 = new GradientPaint(0, third * 2, color3, 0, height, color4);
            g2.setPaint(gp3);
            g2.fillRect(0, third * 2, width, height - third * 2);
            
        } finally {
            g2.dispose();
        }
    }
}
