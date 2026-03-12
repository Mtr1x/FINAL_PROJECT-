import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

public class StyledButton extends JButton {
    private final int arc;
    private float morphProgress;

    public StyledButton(String text, int arc) {
        super(text);
        this.arc = arc;
        this.morphProgress = 0f;
        setFocusPainted(false);
        setBorder(new EmptyBorder(10, 14, 10, 14));
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(0, 0, 0, 0));
        setPreferredSize(new Dimension(10, 44));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color bg = getModel().isPressed() ? getBackground().darker() : getBackground();
            g2.setColor(bg);
            int w = getWidth();
            int h = getHeight();
            int targetW = h;
            int drawW = w - Math.round((w - targetW) * morphProgress);
            int x = (w - drawW) / 2;
            int drawArc = arc + Math.round((h - arc) * morphProgress);
            g2.fillRoundRect(x, 0, drawW, h, drawArc, drawArc);
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }

    public void setMorphProgress(float progress) {
        this.morphProgress = Math.max(0f, Math.min(1f, progress));
        repaint();
    }
}
