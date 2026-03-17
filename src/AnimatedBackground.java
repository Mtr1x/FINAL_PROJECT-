import java.awt.*;
import java.util.Random;
import javax.swing.*;

public class AnimatedBackground {

    private static final int   COUNT    = 70;
    private static final float SPEED    = 0.4f;
    private static final float LINK_DIST = 130f;
    private static final Color BG_COL  = new Color(0x0B0C1A);
    private static final Color C_PUR   = new Color(0x7B61FF);
    private static final Color C_CYAN  = new Color(0x00C9B1);
    private static final Color C_PINK  = new Color(0xFF3D9A);

    private final float[] px = new float[COUNT];
    private final float[] py = new float[COUNT];
    private final float[] vx = new float[COUNT];
    private final float[] vy = new float[COUNT];
    private final Color[] pc = new Color[COUNT];
    private final float[] ps = new float[COUNT]; // particle size
    private final Random rng = new Random();
    private Timer timer;
    private boolean initialised = false;

    private static final Color[] PALETTE = { C_PUR, C_CYAN, C_PINK };

    // ── Call this once the panel has a valid size ──────────────────────────
    public void init(int w, int h) {
        for (int i = 0; i < COUNT; i++) {
            px[i] = rng.nextFloat() * w;
            py[i] = rng.nextFloat() * h;
            float angle = rng.nextFloat() * (float)(2 * Math.PI);
            float speed = SPEED * (0.4f + rng.nextFloat() * 0.6f);
            vx[i] = (float) Math.cos(angle) * speed;
            vy[i] = (float) Math.sin(angle) * speed;
            pc[i] = PALETTE[i % PALETTE.length];
            ps[i] = 2f + rng.nextFloat() * 2f;
        }
        initialised = true;
    }

    // ── Advance particle positions ──────────────────────────────────────────
    public void update(int w, int h) {
        if (!initialised) init(w, h);
        for (int i = 0; i < COUNT; i++) {
            px[i] += vx[i];
            py[i] += vy[i];
            // wrap edges
            if (px[i] < 0)  px[i] += w;
            if (px[i] > w)  px[i] -= w;
            if (py[i] < 0)  py[i] += h;
            if (py[i] > h)  py[i] -= h;
        }
    }

    // ── Paint background + particles + links ──────────────────────────────
    public void paint(Graphics2D g2, int w, int h) {
        if (!initialised) init(w, h);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // deep dark gradient background
        GradientPaint bgGrad = new GradientPaint(0, 0, BG_COL, w, h, new Color(0x0E0A22));
        g2.setPaint(bgGrad);
        g2.fillRect(0, 0, w, h);

        // subtle grid lines
        g2.setColor(new Color(0x7B61FF, false) {});
        g2.setColor(new Color(123, 97, 255, 8));
        g2.setStroke(new BasicStroke(0.5f));
        int gridSize = 60;
        for (int x = 0; x < w; x += gridSize) g2.drawLine(x, 0, x, h);
        for (int y = 0; y < h; y += gridSize) g2.drawLine(0, y, w, y);

        // connection lines between close particles
        for (int i = 0; i < COUNT; i++) {
            for (int j = i + 1; j < COUNT; j++) {
                float dx = px[i] - px[j];
                float dy = py[i] - py[j];
                float dist = (float) Math.sqrt(dx * dx + dy * dy);
                if (dist < LINK_DIST) {
                    float alpha = 1f - dist / LINK_DIST;
                    Color base = pc[i];
                    g2.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(),
                                         (int)(alpha * 60)));
                    g2.setStroke(new BasicStroke(alpha * 1.2f));
                    g2.drawLine((int) px[i], (int) py[i], (int) px[j], (int) py[j]);
                }
            }
        }

        // particle dots with glow
        for (int i = 0; i < COUNT; i++) {
            Color col = pc[i];
            int r = (int) ps[i];
            // outer glow
            g2.setColor(new Color(col.getRed(), col.getGreen(), col.getBlue(), 30));
            g2.fillOval((int) px[i] - r * 2, (int) py[i] - r * 2, r * 4, r * 4);
            // core dot
            g2.setColor(new Color(col.getRed(), col.getGreen(), col.getBlue(), 200));
            g2.fillOval((int) px[i] - r, (int) py[i] - r, r * 2, r * 2);
        }
    }

    // ── Attach a 60fps repaint timer to any component ─────────────────────
    public void startTimer(JComponent comp) {
        if (timer != null && timer.isRunning()) return;
        if (!initialised && comp.getWidth() > 0) init(comp.getWidth(), comp.getHeight());
        timer = new Timer(16, e -> {
            update(comp.getWidth() > 0 ? comp.getWidth() : 800,
                   comp.getHeight() > 0 ? comp.getHeight() : 600);
            comp.repaint();
        });
        timer.start();
    }

    public void stopTimer() {
        if (timer != null) { timer.stop(); timer = null; }
    }
}
