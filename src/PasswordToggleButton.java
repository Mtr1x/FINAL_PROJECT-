import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class PasswordToggleButton extends JButton {
    private boolean passwordVisible = false;
    private boolean hovered = false;
    private final JPasswordField passwordField;

    public PasswordToggleButton(JPasswordField passwordField) {
        this.passwordField = passwordField;
        setText("");
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(44, 44));
        setBorder(new EmptyBorder(0, 8, 0, 8));

        addActionListener(e -> togglePasswordVisibility());
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
            @Override public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        int w = getWidth(), h = getHeight();
        // Fill background to match the adjacent field
        g.setColor(getBackground());
        g.fillRect(0, 0, w, h);

        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            int cx = w / 2, cy = h / 2;
            // Better colors that work on both dark and light backgrounds
            Color col = hovered ? new Color(0x00D4FF)  // Bright cyan on hover
                    : passwordVisible ? new Color(0x00FF88)  // Bright green when visible
                    : new Color(0x7A76A0);  // Muted purple when hidden
            g2.setColor(col);

            float stroke = 2.2f;  // Thicker stroke for better visibility
            g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Eye almond outline (two quadratic bezier curves)
            int ew = 11, eh = 6;
            Path2D eye = new Path2D.Float();
            eye.moveTo(cx - ew, cy);
            eye.quadTo(cx, cy - eh, cx + ew, cy);
            eye.quadTo(cx, cy + eh, cx - ew, cy);
            eye.closePath();
            g2.draw(eye);

            if (passwordVisible) {
                // Solid pupil = eye open
                g2.fill(new Ellipse2D.Float(cx - 3.5f, cy - 3.5f, 7, 7));
            } else {
                // Hollow pupil + diagonal slash = eye off
                g2.draw(new Ellipse2D.Float(cx - 3f, cy - 3f, 6, 6));
                g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(cx - ew + 2, cy + eh, cx + ew - 2, cy - eh);
            }
        } finally {
            g2.dispose();
        }
    }

    private void togglePasswordVisibility() {
        passwordVisible = !passwordVisible;
        passwordField.setEchoChar(passwordVisible ? (char) 0 : '\u2022');
        repaint();
    }
}
