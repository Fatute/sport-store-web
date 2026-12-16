package sportshop.model.customer;

import sportshop.model.User;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Customer extends User {
    private List<String> favouriteSport;
    private List<String> favouriteBrand;
    private LocalDate dateOfBirth;

    public Customer() {
        super();
        this.favouriteSport = new ArrayList<>();
        this.favouriteBrand = new ArrayList<>();
        this.dateOfBirth = null;
    }

    public Customer(String userId, String email, String passwordHash, String fullName, String phoneNumber,
                    List<String> favouriteSport,List<String> favouriteBrand,LocalDate dateOfBirth) {
        super(userId,email,passwordHash,fullName,phoneNumber);
        setFavouriteSport(favouriteSport);
        setFavouriteBrand(favouriteBrand);
        this.dateOfBirth = dateOfBirth;
    }

    public List<String> getFavouriteSport() {return favouriteSport;}
    public void setFavouriteSport(List<String> favouriteSport) {this.favouriteSport = favouriteSport == null ? new ArrayList<>() : favouriteSport;}

    public List<String> getFavouriteBrand() {return favouriteBrand;}
    public void setFavouriteBrand(List<String> favouriteBrand) {this.favouriteBrand = favouriteBrand == null ? new ArrayList<>() : favouriteBrand;}

    public LocalDate getDateOfBirth() {return dateOfBirth;}
    public void setDateOfBirth(LocalDate dateOfBirth) {this.dateOfBirth=dateOfBirth;}
}

