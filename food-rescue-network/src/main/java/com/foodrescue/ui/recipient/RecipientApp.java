/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.foodrescue.ui.recipient;

import com.foodrescue.ui.MainFrame;
import com.foodrescue.util.DataSeeder;
import com.foodrescue.util.RecipientDemoData;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 *
 * @author muykhim
 */

/** Test launcher for the recipient screens: the normal app, plus sample requests for the shelters. */
public class RecipientApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) { }
            new MainFrame(RecipientDemoData.addSamples(DataSeeder.seed())).setVisible(true);
        });
    }
}
