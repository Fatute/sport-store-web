package sportshop.model.admin;

import sportshop.model.User;

public class Admin extends User{
    
    public Admin(){
        super();
    }

    public Admin(String userId, String email, String passwordHash, String fullName, String phoneNumber) {
        super(userId, email, passwordHash, fullName, phoneNumber);
    }
}
