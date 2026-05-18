package com.gamestore.model;

public class Cashier extends SystemUser {

    public Cashier() {
        this.role = UserRole.CASHIER;
    }

    public Cashier(int id, String name, String email, String password) {
        super(id, name, email, password, UserRole.CASHIER);
    }
}
