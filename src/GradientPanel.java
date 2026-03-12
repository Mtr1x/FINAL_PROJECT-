import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import javax.swing.JPanel;

public class GradientPanel extends JPanel {
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int width = getWidth();
            int height = getHeight();
            
            Color color1 = new Color(0x0B1730);
            Color color2 = new Color(0x122A4F);
            Color color3 = new Color(0x173B6E);
            Color color4 = new Color(0x1E4D8B);
            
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

            Point2D center = new Point2D.Float(width * 0.38f, height * 0.28f);
            float radius = Math.max(width, height) * 0.60f;
            float[] dist = {0.0f, 0.55f, 1.0f};
            Color[] sunColors = {
                new Color(125, 211, 252, 150),
                new Color(56, 189, 248, 90),
                new Color(0, 0, 0, 0)
            };
            RadialGradientPaint glow = new RadialGradientPaint(center, radius, dist, sunColors);
            g2.setPaint(glow);
            g2.fill(new Ellipse2D.Float(-width * 0.1f, height * 0.02f, width * 1.2f, height * 0.95f));

            Point2D center2 = new Point2D.Float(width * 0.78f, height * 0.18f);
            RadialGradientPaint glow2 = new RadialGradientPaint(
                center2,
                Math.max(width, height) * 0.45f,
                dist,
                new Color[] {
                    new Color(34, 211, 238, 95),
                    new Color(14, 165, 233, 45),
                    new Color(0, 0, 0, 0)
                }
            );
            g2.setPaint(glow2);
            g2.fill(new Ellipse2D.Float(width * 0.25f, -height * 0.2f, width, height));

            g2.setColor(new Color(7, 17, 33, 105));
            g2.fillRect(0, (int) (height * 0.76), width, height);
            
        } finally {
            g2.dispose();
        }
    }
}
