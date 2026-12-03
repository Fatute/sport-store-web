package com.example.sportshop.model;

import java.io.Serializable;

public class User implements Serializable{
    private String userId;
    private String email;
    private String passwordHash;
    private String fullName;
    private String phoneNumber;

    public User() {
        this.userId = "";
        this.email = "";
        this.passwordHash = "";
        this.fullName = "";
        this.phoneNumber = "";
    }

    public User(String userId, String email, String passwordHash, String fullName, String phoneNumber) {
        this.userId = userId;    
        this.email = email;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
    }

    public String getUserId() { return this.userId;}
    public String getEmail() { return this.email;} 
    public String getPasswordHash() { return this.passwordHash;}
    public String getFullName() { return this.fullName;}
    public String getPhoneNumber() { return this.phoneNumber;}

    public void setUserId(String userId) {
        this.userId = userId;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
