import java.awt.Color;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;

public final class UiFactory {
    private UiFactory() {
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(UiTheme.TEXT);
        label.setFont(UiTheme.TITLE);
        return label;
    }

    public static JLabel subtitle(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(UiTheme.MUTED);
        label.setFont(UiTheme.SUBTITLE);
        return label;
    }

    public static JLabel messageLabel() {
        JLabel label = new JLabel(" ");
        label.setForeground(UiTheme.ERROR);
        label.setFont(UiTheme.FONT);
        label.setHorizontalAlignment(SwingConstants.LEFT);
        return label;
    }

    public static JTextField textField() {
        JTextField f = new JTextField();
        f.setFont(UiTheme.FONT);
        f.setBackground(new Color(0x2A5058));
        f.setForeground(Color.WHITE);
        f.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(new Color(0x4F7C82), 1, true),
            new EmptyBorder(12, 14, 12, 14)
        ));
        f.setCaretColor(Color.WHITE);
        return f;
    }

    public static JPasswordField passwordField() {
        JPasswordField f = new JPasswordField();
        f.setFont(UiTheme.FONT);
        f.setBackground(new Color(0x2A5058));
        f.setForeground(Color.WHITE);
        f.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(new Color(0x4F7C82), 1, true),
            new EmptyBorder(12, 14, 12, 14)
        ));
        f.setCaretColor(Color.WHITE);
        return f;
    }

    public static JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(0x6B7280));
        label.setForeground(UiTheme.MUTED);
        label.setFont(UiTheme.FONT);
        return label;
    }

    public static StyledButton primaryButton(String text) {
        StyledButton b = new StyledButton(text, 14);
        b.setBackground(UiTheme.ACCENT);
        b.setForeground(Color.WHITE);
        b.setFont(UiTheme.FONT_BOLD);
        return b;
    }

    public static StyledButton secondaryButton(String text) {
        StyledButton b = new StyledButton(text, 14);
        b.setBackground(UiTheme.CARD_2);
        b.setFont(UiTheme.FONT_BOLD);
        return b;
    }

    public static StyledButton greenButton(String text) {
        StyledButton b = new StyledButton(text, 14);
        b.setBackground(new Color(0x06B6D4));
        b.setForeground(Color.WHITE);
        b.setFont(UiTheme.FONT_BOLD);
        b.setPreferredSize(new Dimension(10, 50));
        return b;
    }
}
