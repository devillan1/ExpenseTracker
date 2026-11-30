import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            ExpenseTrackerGUI app = new ExpenseTrackerGUI();
            app.setVisible(true);
        });
    }
}
