package smartcanteen;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import smartcanteen.ui.LoginUI;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            installLookAndFeel();
            new LoginUI().setVisible(true);
        });
    }

    private static void installLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }
}
