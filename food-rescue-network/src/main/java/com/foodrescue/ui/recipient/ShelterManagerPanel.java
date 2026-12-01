/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.foodrescue.ui.recipient;

import com.foodrescue.model.role.WorkAreaContext;
import com.foodrescue.ui.PlaceholderPanel;
/**
 *
 * @author muykhim
 */
/** Work area of the Shelter Manager: a left menu and one screen per menu item. */
public class ShelterManagerPanel extends MenuShellPanel {

    public ShelterManagerPanel(WorkAreaContext context) {
        addScreen("Dashboard", new ManagerDashboardPanel(context));
        addScreen("Shelter Inventory", new ShelterInventoryPanel(context));
        // Temporary placeholders: each one is replaced when its screen is built.
        addScreen("New Food Request", new PlaceholderPanel("New Food Request", context));
        addScreen("My Requests", new PlaceholderPanel("My Requests", context));
        addScreen("Food Transfers", new PlaceholderPanel("Food Transfers", context));
        showScreen("Dashboard");
    }
}