import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class ValidationIndicator extends JPanel {
    private final IconPanel iconPanel;
    private final JLabel text;
    private boolean valid = false;

    public ValidationIndicator(String message) {
        setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        setOpaque(false);

        iconPanel = new IconPanel();
        add(iconPanel);

        text = new JLabel(message);
        text.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        text.setForeground(UiTheme.MUTED);
        add(text);

        setMaximumSize(new Dimension(500, 24));
    }

    public void setValid(boolean valid) {
        this.valid = valid;
        iconPanel.setValid(valid);
        if (valid) {
            text.setForeground(new Color(0x10B981));
        } else {
            text.setForeground(UiTheme.MUTED);
        }
        repaint();
    }

    public boolean isValid() {
        return valid;
    }
    
    private static class IconPanel extends JPanel {
        private boolean valid = false;
        
        public IconPanel() {
            setPreferredSize(new Dimension(16, 16));
            setOpaque(false);
        }
        
        public void setValid(boolean valid) {
            this.valid = valid;
            repaint();
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int size = 14;
                int x = 1;
                int y = 1;
                
                if (valid) {
                    g2.setColor(new Color(0x10B981));
                    g2.fillOval(x, y, size, size);
                    
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new java.awt.BasicStroke(2, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
                    g2.drawPolyline(new int[]{x + 4, x + 6, x + 10}, new int[]{y + 7, y + 9, y + 5}, 3);
                } else {
                    g2.setColor(UiTheme.MUTED);
                    g2.fillOval(x, y, size, size);
                    
                    g2.setColor(new Color(0x1C1C2E));
                    g2.setStroke(new java.awt.BasicStroke(2, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
                    g2.drawLine(x + 5, y + 5, x + 9, y + 9);
                    g2.drawLine(x + 9, y + 5, x + 5, y + 9);
                }
            } finally {
                g2.dispose();
            }
        }
    }
}
