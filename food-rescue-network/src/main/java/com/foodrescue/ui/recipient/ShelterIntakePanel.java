/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.foodrescue.ui.recipient;

import com.foodrescue.model.role.WorkAreaContext;

/**
 *
 * @author muykhim
 */
/** Work area of the Shelter Intake Coordinator: a left menu and one screen per menu item. */
public class ShelterIntakePanel extends MenuShellPanel {

    public ShelterIntakePanel(WorkAreaContext context) {
        addScreen("Incoming Deliveries", new IncomingDeliveriesPanel(context));
        addScreen("Delivery History", new DeliveryHistoryPanel(context));
        addScreen("Shelter Inventory", new ShelterInventoryPanel(context));
        addScreen("Reports", new com.foodrescue.ui.ReportsPanel(context.ecosystem()));
        showScreen("Incoming Deliveries");
    }
}
