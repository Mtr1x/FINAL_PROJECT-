import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;

public class SignupShowcasePanel extends JPanel {
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            GradientPaint bg = new GradientPaint(0, 0, new Color(0x3E3761), 0, h, new Color(0x2A2644));
            g2.setPaint(bg);
            g2.fillRect(0, 0, w, h);

            int cardX = (int) (w * 0.10);
            int cardY = (int) (h * 0.08);
            int cardW = (int) (w * 0.80);
            int cardH = (int) (h * 0.78);

            g2.setColor(new Color(0, 0, 0, 55));
            g2.fill(new RoundRectangle2D.Float(cardX + 8, cardY + 8, cardW, cardH, 18, 18));

            GradientPaint imageBg = new GradientPaint(cardX, cardY, new Color(0x4E4680), cardX, cardY + cardH, new Color(0x2F2A52));
            g2.setPaint(imageBg);
            g2.fill(new RoundRectangle2D.Float(cardX, cardY, cardW, cardH, 16, 16));

            g2.setColor(new Color(255, 255, 255, 30));
            g2.fillOval(cardX - 40, cardY + 20, 220, 220);

            g2.setColor(new Color(255, 255, 255, 220));
            g2.setFont(UiTheme.BRAND);
            g2.drawString("SecureVault", cardX + 24, cardY + 44);

            g2.setColor(new Color(255, 255, 255, 210));
            g2.setFont(UiTheme.FONT_BOLD);
            g2.drawString("Create account", cardX + 24, cardY + 82);

            g2.setColor(new Color(255, 255, 255, 160));
            g2.setFont(UiTheme.FONT);
            g2.drawString("Securely store and protect your data", cardX + 24, cardY + 108);

            int footerY = cardY + cardH - 70;
            g2.setColor(new Color(255, 255, 255, 160));
            g2.drawString("Privacy first. Fast. Reliable.", cardX + 24, footerY);

            g2.setColor(new Color(255, 255, 255, 120));
            g2.fillRoundRect(cardX + 24, footerY + 20, 74, 3, 3, 3);
        } finally {
            g2.dispose();
        }
    }
}
