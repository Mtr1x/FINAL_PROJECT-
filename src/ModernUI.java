import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * ModernUI - Utility class for enhanced UI components with modern design patterns
 * Features: glassmorphism, micro-interactions, smooth animations, hover effects
 */
public class ModernUI {
    
    // Modern color palette with glassmorphism support
    public static final Color GLASS_BG = new Color(255, 255, 255, 25);
    public static final Color GLASS_BORDER = new Color(255, 255, 255, 40);
    public static final Color GLASS_HOVER = new Color(255, 255, 255, 35);
    public static final Color ACCENT_HOVER = new Color(0x8B7DFF);
    public static final Color SUCCESS = new Color(0x10B981);
    public static final Color ERROR = new Color(0xEF4444);
    public static final Color WARNING = new Color(0xF59E0B);
    
    /**
     * Creates a modern glassmorphism panel with backdrop blur effect
     */
    public static class GlassPanel extends JPanel {
        private float opacity = 0.25f;
        private int cornerRadius = 16;
        
        public GlassPanel() {
            setOpaque(false);
            setBackground(GLASS_BG);
        }
        
        public GlassPanel(int cornerRadius) {
            this();
            this.cornerRadius = cornerRadius;
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            
            // Create glassmorphism effect
            int w = getWidth(), h = getHeight();
            
            // Background with transparency
            g2.setColor(new Color(255, 255, 255, (int)(opacity * 255)));
            g2.fillRoundRect(0, 0, w, h, cornerRadius, cornerRadius);
            
            // Border
            g2.setColor(new Color(255, 255, 255, 60));
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, w-1, h-1, cornerRadius, cornerRadius);
            
            // Subtle inner glow
            GradientPaint glow = new GradientPaint(
                0, 0, new Color(255, 255, 255, 10),
                w, h, new Color(255, 255, 255, 5)
            );
            g2.setPaint(glow);
            g2.fillRoundRect(2, 2, w-4, h-4, cornerRadius-2, cornerRadius-2);
            
            g2.dispose();
        }
        
        public void setOpacity(float opacity) {
            this.opacity = Math.max(0.1f, Math.min(1.0f, opacity));
            repaint();
        }
    }
    
    /**
     * Enhanced button with smooth hover animations and modern styling
     */
    public static class ModernButton extends JButton {
        private Color hoverColor;
        private Color pressedColor;
        private float animationProgress = 0f;
        private Timer animationTimer;
        private boolean isHovered = false;
        private boolean isPressed = false;
        private int cornerRadius = 12;
        
        public ModernButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setForeground(Color.WHITE);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            // Default colors
            setBackground(new Color(0x7B61FF));
            hoverColor = new Color(0x8B7DFF);
            pressedColor = new Color(0x6B51EF);
            
            setupAnimation();
            setupMouseListeners();
        }
        
        private void setupAnimation() {
            animationTimer = new Timer(16, e -> {
                float target = isHovered ? 1.0f : 0.0f;
                if (isPressed) target = 0.5f;
                
                float diff = target - animationProgress;
                animationProgress += diff * 0.2f;
                
                if (Math.abs(diff) < 0.01f) {
                    animationProgress = target;
                    animationTimer.stop();
                }
                repaint();
            });
        }
        
        private void setupMouseListeners() {
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    if (!animationTimer.isRunning()) {
                        animationTimer.start();
                    }
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    isPressed = false;
                    if (!animationTimer.isRunning()) {
                        animationTimer.start();
                    }
                }
                
                @Override
                public void mousePressed(MouseEvent e) {
                    isPressed = true;
                    if (!animationTimer.isRunning()) {
                        animationTimer.start();
                    }
                }
                
                @Override
                public void mouseReleased(MouseEvent e) {
                    isPressed = false;
                    if (!animationTimer.isRunning()) {
                        animationTimer.start();
                    }
                }
            });
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int w = getWidth(), h = getHeight();
            
            // Interpolate colors based on animation state
            Color currentBg = interpolateColor(getBackground(), hoverColor, animationProgress);
            if (isPressed) {
                currentBg = pressedColor;
            }
            
            // Draw button background with rounded corners
            g2.setColor(currentBg);
            g2.fillRoundRect(0, 0, w, h, cornerRadius, cornerRadius);
            
            // Add subtle gradient overlay
            GradientPaint gradient = new GradientPaint(
                0, 0, new Color(255, 255, 255, isHovered ? 30 : 20),
                0, h, new Color(255, 255, 255, 5)
            );
            g2.setPaint(gradient);
            g2.fillRoundRect(0, 0, w, h, cornerRadius, cornerRadius);
            
            // Draw border
            g2.setColor(new Color(255, 255, 255, isHovered ? 60 : 40));
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, w-1, h-1, cornerRadius, cornerRadius);
            
            // Draw text
            FontMetrics fm = g2.getFontMetrics();
            int textX = (w - fm.stringWidth(getText())) / 2;
            int textY = (h - fm.getHeight()) / 2 + fm.getAscent();
            
            g2.setColor(getForeground());
            g2.setFont(getFont());
            g2.drawString(getText(), textX, textY);
            
            g2.dispose();
        }
        
        private Color interpolateColor(Color c1, Color c2, float t) {
            int r = (int)(c1.getRed() + (c2.getRed() - c1.getRed()) * t);
            int g = (int)(c1.getGreen() + (c2.getGreen() - c1.getGreen()) * t);
            int b = (int)(c1.getBlue() + (c2.getBlue() - c1.getBlue()) * t);
            return new Color(r, g, b);
        }
        
        public void setCornerRadius(int radius) {
            this.cornerRadius = radius;
            repaint();
        }
    }
    
    /**
     * Modern text field with floating label and focus animations
     */
    public static class ModernTextField extends JTextField {
        private String placeholder;
        private boolean hasFocus = false;
        private float focusAnimation = 0f;
        private Timer focusTimer;
        
        public ModernTextField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setBackground(new Color(0x1E1B35));
            setForeground(new Color(0xF3EEFF));
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setBorder(new EmptyBorder(12, 16, 12, 16));
            setCaretColor(new Color(0xC0B8F0));
            
            setupFocusAnimation();
            setupFocusListener();
        }
        
        private void setupFocusAnimation() {
            focusTimer = new Timer(16, e -> {
                float target = hasFocus ? 1.0f : 0.0f;
                float diff = target - focusAnimation;
                focusAnimation += diff * 0.15f;
                
                if (Math.abs(diff) < 0.01f) {
                    focusAnimation = target;
                    focusTimer.stop();
                }
                repaint();
            });
        }
        
        private void setupFocusListener() {
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    hasFocus = true;
                    if (!focusTimer.isRunning()) {
                        focusTimer.start();
                    }
                }
                
                @Override
                public void focusLost(FocusEvent e) {
                    hasFocus = false;
                    if (!focusTimer.isRunning()) {
                        focusTimer.start();
                    }
                }
            });
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int w = getWidth(), h = getHeight();
            
            // Background with rounded corners
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, w, h, 12, 12);
            
            // Focus glow effect
            if (focusAnimation > 0) {
                int alpha = (int)(100 * focusAnimation);
                g2.setColor(new Color(0x7B61FF >> 16 & 0xFF, 0x7B61FF >> 8 & 0xFF, 0x7B61FF & 0xFF, alpha));
                g2.setStroke(new BasicStroke(2f * focusAnimation));
                g2.drawRoundRect(1, 1, w-2, h-2, 11, 11);
            }
            
            // Border
            Color borderColor = hasFocus ? 
                new Color(0x7B61FF) : new Color(0x4E476A);
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(hasFocus ? 2f : 1f));
            g2.drawRoundRect(0, 0, w-1, h-1, 12, 12);
            
            // Draw placeholder if empty
            if (getText().isEmpty() && placeholder != null) {
                g2.setColor(new Color(0x9E96BF));
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int textX = 16;
                int textY = (h - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(placeholder, textX, textY);
            }
            
            g2.dispose();
            
            super.paintComponent(g);
        }
        
        @Override
        protected void paintBorder(Graphics g) {
            // Border is painted in paintComponent
        }
    }
    
    /**
     * Toast notification component for modern feedback messages
     */
    public static class Toast extends JDialog {
        private static final int TOAST_DURATION = 3000;
        
        public Toast(Frame owner, String message, ToastType type) {
            super(owner, false);
            setUndecorated(true);
            setAlwaysOnTop(true);
            setLayout(new BorderLayout());
            setBackground(new Color(0, 0, 0, 0));
            
            JPanel content = new GlassPanel(12);
            content.setLayout(new BorderLayout());
            content.setBorder(new EmptyBorder(12, 16, 12, 16));
            
            JLabel label = new JLabel(message);
            label.setForeground(Color.WHITE);
            label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            
            Color bgColor = switch (type) {
                case SUCCESS -> new Color(0x10B981);
                case ERROR -> new Color(0xEF4444);
                case WARNING -> new Color(0xF59E0B);
                default -> new Color(0x6B7280);
            };
            
            content.setBackground(new Color(bgColor.getRed(), bgColor.getGreen(), bgColor.getBlue(), 200));
            content.add(label, BorderLayout.CENTER);
            
            add(content);
            pack();
            
            // Position toast at bottom center of parent
            if (owner != null) {
                Dimension ownerSize = owner.getSize();
                Dimension toastSize = getSize();
                setLocation(
                    owner.getX() + (ownerSize.width - toastSize.width) / 2,
                    owner.getY() + ownerSize.height - toastSize.height - 50
                );
            }
        }
        
        public static void showToast(Frame owner, String message, ToastType type) {
            Toast toast = new Toast(owner, message, type);
            toast.setVisible(true);
            
            Timer timer = new Timer(TOAST_DURATION, e -> {
                toast.dispose();
            });
            timer.setRepeats(false);
            timer.start();
        }
        
        public enum ToastType {
            SUCCESS, ERROR, WARNING, INFO
        }
    }
    
    /**
     * Loading spinner with smooth rotation animation
     */
    public static class LoadingSpinner extends JComponent {
        private float rotation = 0f;
        private Timer animationTimer;
        private Color spinnerColor = new Color(0x7B61FF);
        
        public LoadingSpinner() {
            setPreferredSize(new Dimension(24, 24));
            setupAnimation();
        }
        
        private void setupAnimation() {
            animationTimer = new Timer(16, e -> {
                rotation += 5f;
                if (rotation >= 360f) {
                    rotation = 0f;
                }
                repaint();
            });
        }
        
        public void start() {
            if (!animationTimer.isRunning()) {
                animationTimer.start();
            }
        }
        
        public void stop() {
            animationTimer.stop();
            rotation = 0f;
            repaint();
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int w = getWidth(), h = getHeight();
            int cx = w / 2, cy = h / 2;
            
            g2.translate(cx, cy);
            g2.rotate(Math.toRadians(rotation));
            
            // Draw spinner arcs
            for (int i = 0; i < 8; i++) {
                float angle = i * 45f;
                float alpha = 1.0f - (i * 0.1f);
                
                g2.setColor(new Color(
                    spinnerColor.getRed(),
                    spinnerColor.getGreen(),
                    spinnerColor.getBlue(),
                    (int)(255 * alpha)
                ));
                
                Arc2D arc = new Arc2D.Float(
                    -8, -8, 16, 16,
                    angle, 30, Arc2D.PIE
                );
                g2.fill(arc);
            }
            
            g2.dispose();
        }
    }
}
