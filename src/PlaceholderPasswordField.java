import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPasswordField;

public class PlaceholderPasswordField extends JPasswordField {
    private final String placeholder;

    public PlaceholderPasswordField(String placeholder) {
        this.placeholder = placeholder;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getPassword().length == 0 && placeholder != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(new Color(0x6B6080));
                g2.setFont(getFont());
                java.awt.Insets ins = getInsets();
                int y = ins.top + (getHeight() - ins.top - ins.bottom) / 2
                        + g2.getFontMetrics().getAscent() / 2 - 2;
                g2.drawString(placeholder, ins.left, y);
            } finally {
                g2.dispose();
            }
        }
    }
}
