import java.awt.*;
import java.awt.geom.*;
import javax.swing.JPanel;

public class GradientPanel extends JPanel {
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();

            // Deep dark base
            g2.setColor(new Color(0x07091A));
            g2.fillRect(0, 0, w, h);

            float[] d2 = {0f, 1f};
            // Blue glow – upper left
            g2.setPaint(new RadialGradientPaint(
                new Point2D.Float(w*0.22f, h*0.18f), Math.max(w,h)*0.65f, d2,
                new Color[]{new Color(59,130,246,105), new Color(0,0,0,0)}));
            g2.fill(new Ellipse2D.Float(-w*0.22f,-h*0.18f, w*1.3f, h));

            // Purple glow – lower right
            g2.setPaint(new RadialGradientPaint(
                new Point2D.Float(w*0.80f, h*0.82f), Math.max(w,h)*0.52f, d2,
                new Color[]{new Color(139,92,246,100), new Color(0,0,0,0)}));
            g2.fill(new Ellipse2D.Float(w*0.15f, h*0.35f, w, h*0.9f));

            // Cyan accent – upper right
            g2.setPaint(new RadialGradientPaint(
                new Point2D.Float(w*0.88f, h*0.12f), Math.max(w,h)*0.38f, d2,
                new Color[]{new Color(34,211,238,70), new Color(0,0,0,0)}));
            g2.fill(new Ellipse2D.Float(w*0.45f,-h*0.12f, w*0.9f, h*0.65f));

            // Dot grid
            g2.setColor(new Color(255,255,255,13));
            for (int x=14; x<w; x+=26) for (int y=14; y<h; y+=26) g2.fillOval(x-1,y-1,2,2);

        } finally {
            g2.dispose();
        }
    }

}
