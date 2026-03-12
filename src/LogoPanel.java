import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

public class LogoPanel extends JPanel {
    private final String appName;
    private final int size;

    public LogoPanel(String appName, int size) {
        this.appName = appName;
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

            int centerX = getWidth() / 2;
            int centerY = getHeight() / 2;

            g2.setColor(new Color(0x1877F2));
            g2.fillRoundRect(centerX - size/2, centerY - size/2, size, size, size/4, size/4);

            g2.setColor(Color.WHITE);
            Font logoFont = new Font("Segoe UI", Font.BOLD, (int)(size * 0.5));
            g2.setFont(logoFont);
            
            String initial = appName.isEmpty() ? "P" : String.valueOf(appName.charAt(0)).toUpperCase();
            int textWidth = g2.getFontMetrics().stringWidth(initial);
            int textHeight = g2.getFontMetrics().getAscent();
            
            g2.drawString(initial, centerX - textWidth/2, centerY + textHeight/2 - 2);
        } finally {
            g2.dispose();
        }
    }
}
