import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point for the Java Swing Bank Account & ATM Simulation Engine desktop application.
 * Initializes the cross-platform Look & Feel so custom navy-blue and white banking styles
 * render consistently across operating systems, loads persistent activity history,
 * and launches the GUI on the Swing Event Dispatch Thread.
 */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing Look & Feel if unavailable
        }

        final Bank bank = new Bank();
        final ActivityHistoryManager activityHistory = new ActivityHistoryManager();

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                BankATMFrame frame = new BankATMFrame(bank, activityHistory);
                frame.setVisible(true);
            }
        });
    }
}
