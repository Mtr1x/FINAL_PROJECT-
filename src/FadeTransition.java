import javax.swing.JComponent;
import javax.swing.Timer;

public class FadeTransition {
    
    public static void fadeIn(JComponent component, Runnable onComplete) {
        component.setVisible(true);
        
        final float[] alpha = {0.0f};
        Timer timer = new Timer(15, null);
        
        timer.addActionListener(e -> {
            alpha[0] += 0.05f;
            if (alpha[0] >= 1.0f) {
                alpha[0] = 1.0f;
                timer.stop();
                component.repaint();
                if (onComplete != null) {
                    onComplete.run();
                }
            } else {
                component.repaint();
            }
        });
        
        component.setOpaque(false);
        timer.start();
    }
    
    public static void fadeOut(JComponent component, Runnable onComplete) {
        final float[] alpha = {1.0f};
        Timer timer = new Timer(15, null);
        
        timer.addActionListener(e -> {
            alpha[0] -= 0.05f;
            if (alpha[0] <= 0.0f) {
                alpha[0] = 0.0f;
                timer.stop();
                component.setVisible(false);
                if (onComplete != null) {
                    onComplete.run();
                }
            } else {
                component.repaint();
            }
        });
        
        timer.start();
    }
}
