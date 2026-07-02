package com.mycompany.alograthemp;

import com.mycompany.alograthemp.io.DataManager;
import com.mycompany.alograthemp.ui.MainMenuGUI;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Alograthemp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) { e.printStackTrace(); }

            Library library = new Library();
            DataManager.loadLibrary(library);
            new MainMenuGUI(library);
        });
    }
}
