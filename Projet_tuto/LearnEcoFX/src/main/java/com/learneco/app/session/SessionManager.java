package com.learneco.app.session;

import com.learneco.app.model.User;

import java.util.Optional;

public class SessionManager {
    private User currentUser;
    private Long selectedChildId;

    public void open(User user) {
        this.currentUser = user;
        this.selectedChildId = null;
    }

    public Optional<User> getCurrentUser() {
        return Optional.ofNullable(currentUser);
    }

    public boolean isAuthenticated() {
        return currentUser != null;
    }

    public Optional<Long> getSelectedChildId() {
        return Optional.ofNullable(selectedChildId);
    }

    public void setSelectedChildId(Long selectedChildId) {
        this.selectedChildId = selectedChildId;
    }

    public void clear() {
        this.currentUser = null;
        this.selectedChildId = null;
    }
}
