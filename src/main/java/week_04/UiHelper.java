package week_04;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.UIManager;

/** Thiết lập Nimbus LookAndFeel (chuẩn NetBeans GUI Builder) và hàng ngang không lệch lề. */
final class UiHelper {

    private static boolean initialized;

    private UiHelper() {
    }

    static synchronized void initNimbus() {
        if (initialized) {
            return;
        }
        initialized = true;
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    UIManager.getLookAndFeelDefaults().put("defaultFont", new Font("Segoe UI", Font.PLAIN, 12));
                    break;
                }
            }
        } catch (Exception ignored) {
        }
    }

    static JPanel hRow(int gap, Component... components) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
        for (int i = 0; i < components.length; i++) {
            if (i > 0 && gap > 0) {
                p.add(Box.createHorizontalStrut(gap));
            }
            Component c = components[i];
            Dimension pref = c.getPreferredSize();
            c.setMaximumSize(pref);
            p.add(c);
        }
        return p;
    }
}
