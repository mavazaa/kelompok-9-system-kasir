package toko.app;

import toko.gui.KasirGUI;
import javax.swing.SwingUtilities;

public class MainApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new KasirGUI().setVisible(true));
    }
}