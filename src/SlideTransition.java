import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Timer;

public class SlideTransition {
    private static final int ANIMATION_DURATION = 400;
    private static final int FRAME_DELAY = 16;

    public static void slideLeft(JPanel container, JComponent from, JComponent to, Runnable onComplete) {
        slide(container, from, to, true, onComplete);
    }

    public static void slideRight(JPanel container, JComponent from, JComponent to, Runnable onComplete) {
        slide(container, from, to, false, onComplete);
    }

    private static void slide(JPanel container, JComponent from, JComponent to, boolean leftToRight, Runnable onComplete) {
        container.removeAll();
        container.setLayout(null);

        int width = container.getWidth();
        int height = container.getHeight();

        from.setBounds(0, 0, width, height);
        to.setBounds(leftToRight ? width : -width, 0, width, height);

        container.add(from);
        container.add(to);
        container.revalidate();

        final long startTime = System.currentTimeMillis();

        Timer timer = new Timer(FRAME_DELAY, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                long elapsed = System.currentTimeMillis() - startTime;
                float progress = Math.min(1.0f, (float) elapsed / ANIMATION_DURATION);
                
                float eased = easeInOutCubic(progress);
                
                int offset = (int) (width * eased);
                
                if (leftToRight) {
                    from.setBounds(-offset, 0, width, height);
                    to.setBounds(width - offset, 0, width, height);
                } else {
                    from.setBounds(offset, 0, width, height);
                    to.setBounds(-width + offset, 0, width, height);
                }
                
                container.repaint();
                
                if (progress >= 1.0f) {
                    ((Timer) e.getSource()).stop();
                    container.removeAll();
                    container.setLayout(null);
                    to.setBounds(0, 0, width, height);
                    container.add(to);
                    container.revalidate();
                    container.repaint();
                    if (onComplete != null) {
                        onComplete.run();
                    }
                }
            }
        });
        
        timer.start();
    }

    private static float easeInOutCubic(float t) {
        return t < 0.5f ? 4 * t * t * t : 1 - (float) Math.pow(-2 * t + 2, 3) / 2;
    }
}
