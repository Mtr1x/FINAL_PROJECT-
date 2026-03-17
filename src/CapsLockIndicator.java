import java.awt.Color;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;

/**
 * Caps Lock Indicator for Password Fields
 * Shows an alert when Caps Lock is on while typing in password fields
 */
public class CapsLockIndicator extends JLabel implements KeyListener {
    private static final Color WARNING_COLOR = new Color(255, 193, 7);  // Amber/Yellow
    private static final Color NORMAL_COLOR = new Color(108, 117, 125);  // Gray
    private static final Border BORDER = new EmptyBorder(2, 0, 2, 0);
    
    public CapsLockIndicator() {
        super("⚠️ Caps Lock is on");
        setForeground(WARNING_COLOR);
        setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 11));
        setBorder(BORDER);
        setVisible(false);  // Initially hidden
    }
    
    @Override
    public void keyTyped(KeyEvent e) {
        checkCapsLock();
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        checkCapsLock();
    }
    
    @Override
    public void keyReleased(KeyEvent e) {
        checkCapsLock();
    }
    
    private void checkCapsLock() {
        boolean capsLockOn = Toolkit.getDefaultToolkit().getLockingKeyState(KeyEvent.VK_CAPS_LOCK);
        setVisible(capsLockOn);
    }
    
    /**
     * Attach this indicator to a password field
     */
    public static CapsLockIndicator attachToPasswordField(JPasswordField passwordField) {
        CapsLockIndicator indicator = new CapsLockIndicator();
        indicator.setPreferredSize(new Dimension(passwordField.getWidth(), 20));
        
        // Add the indicator as a key listener to the password field
        passwordField.addKeyListener(indicator);
        
        // Check caps lock state on focus
        passwordField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                indicator.checkCapsLock();
            }
        });
        
        return indicator;
    }
}
