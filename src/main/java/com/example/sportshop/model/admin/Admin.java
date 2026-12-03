package com.example.sportshop.model.admin;

import com.example.sportshop.model.User;

public class Admin extends User{
    
    public Admin(){
        super();
    }

    public Admin(String userId, String email, String passwordHash, String fullName, String phoneNumber) {
        super(userId, email, passwordHash, fullName, phoneNumber);
    }
}
