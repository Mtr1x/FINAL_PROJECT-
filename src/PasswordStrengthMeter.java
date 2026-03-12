import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

public class PasswordStrengthMeter extends JPanel {
    private int strength = 0;
    private static final Color[] COLORS = {
        new Color(0xE74C3C),
        new Color(0xE67E22),
        new Color(0xF39C12),
        new Color(0x3498DB),
        new Color(0x42B72A)
    };

    public PasswordStrengthMeter() {
        setPreferredSize(new Dimension(10, 8));
        setOpaque(false);
    }

    public void setStrength(int strength) {
        this.strength = Math.max(0, Math.min(4, strength));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int segmentWidth = w / 4;
            int gap = 4;

            for (int i = 0; i < 4; i++) {
                int x = i * segmentWidth;
                if (i < strength) {
                    g2.setColor(COLORS[strength]);
                } else {
                    g2.setColor(new Color(0x404056));
                }
                g2.fillRoundRect(x, 0, segmentWidth - gap, h, h, h);
            }
        } finally {
            g2.dispose();
        }
    }
}
