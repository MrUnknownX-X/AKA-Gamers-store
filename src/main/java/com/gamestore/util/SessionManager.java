package com.gamestore.util;

import com.gamestore.model.SystemUser;
import com.gamestore.model.UserRole;

public class SessionManager {

    private static SessionManager instance;
    private SystemUser currentUser;
    private com.gamestore.model.UserSettings userSettings;
    private final com.gamestore.dao.UserSettingsDao settingsDao = new com.gamestore.dao.UserSettingsDao();

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void login(SystemUser user) {
        this.currentUser = user;
        this.userSettings = settingsDao.findByUserId(user.getId());
        
        // Apply theme immediately
        ThemeManager.getInstance().setDarkMode("DARK".equals(userSettings.getTheme()));
    }

    public void logout() {
        this.currentUser = null;
        this.userSettings = null;
    }

    public SystemUser getCurrentUser() {
        return currentUser;
    }

    public com.gamestore.model.UserSettings getUserSettings() {
        return userSettings;
    }

    public void updateSettings(com.gamestore.model.UserSettings newSettings) {
        this.userSettings = newSettings;
        settingsDao.saveOrUpdate(newSettings);
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isCustomer() {
        return isLoggedIn() && currentUser.getRole() == UserRole.CUSTOMER;
    }

    public boolean isCashier() {
        return isLoggedIn() && currentUser.getRole() == UserRole.CASHIER;
    }

    public boolean isManager() {
        return isLoggedIn() && currentUser.getRole() == UserRole.MANAGER;
    }

    public boolean isAdmin() {
        return isCashier() || isManager();
    }
}
