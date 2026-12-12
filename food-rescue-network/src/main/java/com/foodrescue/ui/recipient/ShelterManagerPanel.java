/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.foodrescue.ui.recipient;

import com.foodrescue.model.role.WorkAreaContext;

/** Work area of the Shelter Manager: a left menu and one screen per menu item. */
public class ShelterManagerPanel extends MenuShellPanel {

    public ShelterManagerPanel(WorkAreaContext context) {
        addScreen("Dashboard", new ManagerDashboardPanel(context));
        addScreen("Shelter Inventory", new ShelterInventoryPanel(context));
        addScreen("New Food Request", new NewFoodRequestPanel(context));
        addScreen("My Requests", new MyRequestsPanel(context));
        addScreen("Food Transfers", new TransfersPanel(context));
        addScreen("Reports", new com.foodrescue.ui.ReportsPanel(context.ecosystem()));
        showScreen("Dashboard");
    }
}