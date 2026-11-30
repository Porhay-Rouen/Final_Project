package com.foodrescue.model.role;

import com.foodrescue.model.org.Ecosystem;
import com.foodrescue.model.org.Enterprise;
import com.foodrescue.model.org.Organization;
import com.foodrescue.model.user.User;

/** Everything a work area panel needs to know about who is logged in and where. */
public record WorkAreaContext(User user, Organization organization, Enterprise enterprise, Ecosystem ecosystem) { }
