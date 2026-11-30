package com.foodrescue.model.delivery;

import com.foodrescue.util.Validator;
import java.util.UUID;

/** A volunteer who picks up donations and delivers food. Belongs to a food bank organization. */
public class Volunteer {
    private final String id = UUID.randomUUID().toString();
    private final String name;
    private final String phone;
    private boolean available = true;

    public Volunteer(String name, String phone) {
        this.name = Validator.requireText(name, "Volunteer name");
        this.phone = Validator.requireText(phone, "Phone");
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() { return name; }
}
