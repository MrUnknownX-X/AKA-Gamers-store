package com.gamestore.model;

public class Manager extends SystemUser {

    public Manager() {
        this.role = UserRole.MANAGER;
    }

    public Manager(int id, String name, String email, String password) {
        super(id, name, email, password, UserRole.MANAGER);
    }
}
