package com.example.sportshop.model.auth;

import java.io.Serializable;

public class User implements Serializable {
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

    public String getUserId() {return userId;}
    public void setUserId(String userId) {this.userId = userId;}

    public String getEmail() {return email;}
    public void setEmail(String email) {this.email = email;}

    public String getFullName() {return fullName;}
    public void setFullName(String fullName) {this.fullName = fullName;}

    public String getPasswordHash() {return passwordHash;}
    public void setPasswordHash(String passwordHash) {this.passwordHash = passwordHash;}

    public String getPhoneNumber() {return phoneNumber;}
    public void setPhoneNumber(String phoneNumber) {this.phoneNumber = phoneNumber;}

}