import java.awt.*;
import java.awt.geom.*;
import javax.swing.JPanel;

public class SignupShowcasePanel extends JPanel {
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();

            // Background gradient: deep indigo
            g2.setPaint(new GradientPaint(0, 0, new Color(0x13103A), w, h, new Color(0x1E1544)));
            g2.fillRect(0, 0, w, h);

            float[] d2 = {0f, 1f};
            // Purple glow centre-right
            g2.setPaint(new RadialGradientPaint(
                new Point2D.Float(w*0.75f, h*0.35f), Math.max(w,h)*0.55f, d2,
                new Color[]{new Color(123,97,255,90), new Color(0,0,0,0)}));
            g2.fill(new Ellipse2D.Float(w*0.1f, -h*0.1f, w*1.2f, h*0.9f));

            // Cyan glow bottom-left
            g2.setPaint(new RadialGradientPaint(
                new Point2D.Float(w*0.18f, h*0.88f), Math.max(w,h)*0.45f, d2,
                new Color[]{new Color(0,212,200,75), new Color(0,0,0,0)}));
            g2.fill(new Ellipse2D.Float(-w*0.15f, h*0.5f, w*0.9f, h*0.75f));

            // Dot grid
            g2.setColor(new Color(255,255,255,11));
            for (int x=12; x<w; x+=24) for (int y=12; y<h; y+=24) g2.fillOval(x-1,y-1,2,2);

            // Decorative ring top-right
            g2.setColor(new Color(255,255,255,18));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawOval((int)(w*0.62f), (int)(-h*0.05f), (int)(h*0.38f), (int)(h*0.38f));
            g2.setColor(new Color(255,255,255,9));
            g2.drawOval((int)(w*0.54f), (int)(-h*0.10f), (int)(h*0.52f), (int)(h*0.52f));

            // Shield icon - larger and better positioned
            int sx = w/2 - 35, sy = (int)(h*0.06f);
            drawShield(g2, sx, sy, 70);

            // Brand title - larger and more prominent
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 32));
            FontMetrics fm = g2.getFontMetrics();
            String brand = "SecureVault";
            g2.drawString(brand, (w - fm.stringWidth(brand))/2, sy + 100);

            // Tagline - updated
            g2.setColor(new Color(190,180,255,200));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            fm = g2.getFontMetrics();
            String tag = "Join thousands securing their data";
            g2.drawString(tag, (w - fm.stringWidth(tag))/2, sy + 128);

            // Divider
            int dy = sy + 148;
            g2.setColor(new Color(255,255,255,25));
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine((int)(w*0.08f), dy, (int)(w*0.92f), dy);

            // Feature cards
            int fy = dy + 22, fh = 52, fgap = 14;
            int fx = (int)(w*0.07f), fw = (int)(w*0.86f);
            drawFeatureCard(g2, "Secure Registration",  "Your data is encrypted end-to-end",    fx, fy,          fw, fh, new Color(123,97,255));
            drawFeatureCard(g2, "Private by Design",    "Zero third-party data sharing",        fx, fy+fh+fgap, fw, fh, new Color(0,212,200));
            drawFeatureCard(g2, "Always Protected",     "PBKDF2 + salted password hashing",     fx, fy+(fh+fgap)*2, fw, fh, new Color(236,72,153));

            // Bottom tagline strip
            int ty = h - 38;
            g2.setColor(new Color(255,255,255,14));
            g2.fillRoundRect((int)(w*0.07f), ty, (int)(w*0.86f), 28, 8, 8);
            g2.setColor(new Color(255,255,255,110));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            fm = g2.getFontMetrics();
            String foot = "Privacy first  ·  Fast  ·  Reliable";
            g2.drawString(foot, (w - fm.stringWidth(foot))/2, ty + 19);

        } finally {
            g2.dispose();
        }
    }

    private void drawShield(Graphics2D g2, int x, int y, int size) {
        float cx = x + size/2f, cy = y + size/2f;
        float sw = size*0.54f, sh = size*0.66f;
        Path2D shield = new Path2D.Float();
        shield.moveTo(cx, cy - sh/2);
        shield.curveTo(cx+sw/2, cy-sh/2, cx+sw/2, cy-sh/4, cx+sw/2, cy);
        shield.curveTo(cx+sw/2, cy+sh/3, cx, cy+sh/2, cx, cy+sh/2);
        shield.curveTo(cx, cy+sh/2, cx-sw/2, cy+sh/3, cx-sw/2, cy);
        shield.curveTo(cx-sw/2, cy-sh/4, cx-sw/2, cy-sh/2, cx, cy-sh/2);
        shield.closePath();
        g2.setPaint(new GradientPaint(x, y, new Color(123,97,255,200), x+size, y+size, new Color(0,212,200,200)));
        g2.fill(shield);
        g2.setColor(new Color(255,255,255,230));
        g2.setFont(new Font("Segoe UI", Font.BOLD, (int)(size*0.42f)));
        FontMetrics fm = g2.getFontMetrics();
        String lk = "\u2713";
        g2.drawString(lk, cx - fm.stringWidth(lk)/2f, cy + fm.getAscent()/2f - 2);
    }

    private void drawFeatureCard(Graphics2D g2, String title, String sub, int x, int y, int w, int h, Color accent) {
        g2.setColor(new Color(255,255,255,11));
        g2.fillRoundRect(x, y, w, h, 12, 12);
        g2.setColor(new Color(255,255,255,28));
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(x, y, w, h, 12, 12);
        // Accent dot
        g2.setColor(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),230));
        g2.fillOval(x+12, y+h/2-5, 10, 10);
        // Title
        g2.setColor(new Color(240,235,255,230));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g2.drawString(title, x+30, y+h/2-4);
        // Subtitle
        g2.setColor(new Color(170,160,210,170));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g2.drawString(sub, x+30, y+h/2+12);
    }
}
