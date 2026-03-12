import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.border.EmptyBorder;

public class PasswordToggleButton extends JButton {
    private boolean passwordVisible = false;
    private final JPasswordField passwordField;

    public PasswordToggleButton(JPasswordField passwordField) {
        this.passwordField = passwordField;
        
        setText("Show");
        setFont(new Font("Segoe UI", Font.BOLD, 11));
        setForeground(new Color(0x93B1B5));
        setBackground(new Color(0x2A5058));
        setBorder(new EmptyBorder(0, 10, 0, 10));
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(true);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(50, 40));
        
        addActionListener(e -> togglePasswordVisibility());
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setForeground(Color.WHITE);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                if (passwordVisible) {
                    setForeground(new Color(0x4F7C82));
                } else {
                    setForeground(new Color(0x93B1B5));
                }
            }
        });
    }
    
    private void togglePasswordVisibility() {
        passwordVisible = !passwordVisible;
        if (passwordVisible) {
            passwordField.setEchoChar((char) 0);
            setText("Hide");
            setForeground(new Color(0x4F7C82));
        } else {
            passwordField.setEchoChar('•');
            setText("Show");
            setForeground(new Color(0x93B1B5));
        }
    }
}
