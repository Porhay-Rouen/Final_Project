
/**
 *
 * @author porhay
 */
package com.foodrescue.ui;

import com.foodrescue.util.DataSeeder;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import com.foodrescue.util.RecipientDemoData;   // add with the other imports

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Metal look and feel respects our button colors on Windows and Mac
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) { }
            new MainFrame(RecipientDemoData.addSamples(DataSeeder.seed())).setVisible(true);
        });
    }
}
