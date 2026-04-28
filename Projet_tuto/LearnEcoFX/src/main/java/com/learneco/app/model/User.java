package com.learneco.app.model;

import com.learneco.app.model.enums.UserRole;

public class User {
    private final long id;
    private final String username;
    private final UserRole role;
    private final boolean premium;
    private final boolean active;

    public User(long id, String username, UserRole role, boolean premium, boolean active) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.premium = premium;
        this.active = active;
    }

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public UserRole getRole() {
        return role;
    }

    public boolean isPremium() {
        return premium;
    }

    public boolean isActive() {
        return active;
    }
}
