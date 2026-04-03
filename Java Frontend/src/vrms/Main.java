package vrms;
import vrms.ui.LandingScreen;
import vrms.ui.UITheme;
import javax.swing.SwingUtilities;
public class Main {
    public static void main(String[] args) {
        UITheme.apply();
        SwingUtilities.invokeLater(() -> new LandingScreen().setVisible(true));
    }
}
