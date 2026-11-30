package com.foodrescue.model.user;

import java.time.LocalDateTime;

/** One login of one user. Created by AuthService.login and ended by AuthService.logout. */
public class Session {
    private final User user;
    private final LocalDateTime loginTime = LocalDateTime.now();
    private LocalDateTime logoutTime;

    public Session(User user) { this.user = user; }

    public User getUser() { return user; }
    public LocalDateTime getLoginTime() { return loginTime; }
    public LocalDateTime getLogoutTime() { return logoutTime; }
    public boolean isActive() { return logoutTime == null; }

    public void end() {
        if (logoutTime == null) logoutTime = LocalDateTime.now();
    }
}
