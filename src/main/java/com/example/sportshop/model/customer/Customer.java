package com.example.sportshop.model.customer;

import com.example.sportshop.model.User;

import java.time.LocalDate;
import java.util.ArrayList;

public class Customer extends User {
    private ArrayList<String> favouriteSport;
    private ArrayList<String> favouriteBrand;
    private LocalDate dateOfBirth;

    public Customer() {
        super();
        this.favouriteSport = null;
        this.favouriteBrand = null;
        this.dateOfBirth = null;
    }

    public Customer(String userId, String email, String passwordHash, String fullName, String phoneNumber,
                    ArrayList<String> favouriteSport,ArrayList<String> favouriteBrand,LocalDate dateOfBirth) {
        super(userId,email,passwordHash,fullName,phoneNumber);
        this.favouriteSport = favouriteSport;
        this.favouriteBrand = favouriteBrand;
        this.dateOfBirth = dateOfBirth;
    }

    public ArrayList<String> getFavouriteSport() {return favouriteSport;}
    public void setFavouriteSport(ArrayList<String> favouriteSport) {this.favouriteSport=favouriteSport;}

    public ArrayList<String> getFavouriteBrand() {return favouriteBrand;}
    public void setFavouriteBrand(ArrayList<String> favouriteBrand) {this.favouriteBrand=favouriteBrand;}

    public LocalDate getDateOfBirth() {return dateOfBirth;}
    public void setDateOfBirth(LocalDate dateOfBirth) {this.dateOfBirth=dateOfBirth;}
}

