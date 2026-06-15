package pharmacy;

import pharmacy.ui.LoginFrame;

import javax.swing.*;
import java.awt.*;

/**
 * Pharmacy Management — Main Entry Point
 *
 * PRE-REQUISITES:
 *   1. MySQL installed and running
 *   2. Run database_setup.sql to create DB and tables
 *   3. Add mysql-connector-java.jar to classpath
 *   4. Update DatabaseConnection.java with your MySQL password
 *
 * Run with:
 *   javac -cp .;mysql-connector-java.jar src/**\/*.java -d out
 *   java  -cp out;mysql-connector-java.jar pharmacy.Main
 */
public class Main {
    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            // Override key defaults for custom theme
            UIManager.put("OptionPane.background", Color.WHITE);
            UIManager.put("Panel.background", Color.WHITE);
            UIManager.put("Button.focusPainted", false);
            UIManager.put("ScrollBar.width", 8);
        } catch (Exception ignored) {}

        // Enable anti-aliasing for text
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
        });
    }
}
