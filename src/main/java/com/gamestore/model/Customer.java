package com.gamestore.model;

public class Customer extends SystemUser {

    public Customer() {
        this.role = UserRole.CUSTOMER;
    }

    public Customer(int id, String name, String email, String password) {
        super(id, name, email, password, UserRole.CUSTOMER);
    }
}
