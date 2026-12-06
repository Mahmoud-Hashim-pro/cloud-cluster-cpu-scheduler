import javax.swing.SwingUtilities;

/**
 * Standalone Launcher for Part 5: Bonus Graphical User Interface (GUI).
 */
public class MainGUI {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SimulatorGUI gui = new SimulatorGUI();
            gui.setVisible(true);
        });
    }
}
