import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

public class ShadowPanel extends RoundedPanel {
    private final int shadowSize;

    public ShadowPanel(int arc, int shadowSize) {
        super(arc);
        this.shadowSize = shadowSize;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int arc = 12;

            for (int i = shadowSize; i > 0; i--) {
                int alpha = (int) (3 * (shadowSize - i + 1));
                g2.setColor(new Color(0, 0, 0, Math.min(alpha, 20)));
                g2.fill(new RoundRectangle2D.Float(
                    i, i, w - i * 2, h - i * 2, arc, arc
                ));
            }

            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Float(
                shadowSize, shadowSize, 
                w - shadowSize * 2, h - shadowSize * 2, 
                arc, arc
            ));
        } finally {
            g2.dispose();
        }
    }
}
