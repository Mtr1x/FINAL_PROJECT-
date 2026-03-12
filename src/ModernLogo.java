import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

import javax.swing.JPanel;

public class ModernLogo extends JPanel {
    private final int size;

    public ModernLogo(int size) {
        this.size = size;
        setPreferredSize(new Dimension(size, size));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            int centerX = getWidth() / 2;
            int centerY = getHeight() / 2;

            Color color1 = new Color(0x667EEA);
            Color color2 = new Color(0x764BA2);
            GradientPaint gradient = new GradientPaint(
                centerX - size/2, centerY - size/2, color1,
                centerX + size/2, centerY + size/2, color2
            );

            Ellipse2D circle = new Ellipse2D.Float(
                centerX - size/2, centerY - size/2, size, size
            );
            g2.setPaint(gradient);
            g2.fill(circle);

            g2.setColor(Color.WHITE);
            
            Path2D shield = new Path2D.Float();
            float cx = centerX;
            float cy = centerY;
            float w = size * 0.5f;
            float h = size * 0.6f;
            
            shield.moveTo(cx, cy - h/2);
            shield.curveTo(cx + w/2, cy - h/2, cx + w/2, cy - h/3, cx + w/2, cy);
            shield.curveTo(cx + w/2, cy + h/3, cx, cy + h/2, cx, cy + h/2);
            shield.curveTo(cx, cy + h/2, cx - w/2, cy + h/3, cx - w/2, cy);
            shield.curveTo(cx - w/2, cy - h/3, cx - w/2, cy - h/2, cx, cy - h/2);
            shield.closePath();
            
            g2.fill(shield);

            g2.setColor(new Color(0x667EEA));
            Font checkFont = new Font("Arial", Font.BOLD, (int)(size * 0.45));
            g2.setFont(checkFont);
            String check = "✓";
            int textWidth = g2.getFontMetrics().stringWidth(check);
            int textHeight = g2.getFontMetrics().getAscent();
            g2.drawString(check, centerX - textWidth/2, centerY + textHeight/2 - (int)(size * 0.05));
            
        } finally {
            g2.dispose();
        }
    }
}
