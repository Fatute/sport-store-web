package sportshop.model.admin;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import sportshop.model.User;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "admins")
@PrimaryKeyJoinColumn(name = "user_id")
public class Admin extends User {

    @OneToMany(mappedBy = "admin", fetch = FetchType.LAZY)
    private List<InventoryLog> inventoryLogs = new ArrayList<>();

    public Admin() {
        super();
    }

    public Admin(String userId, String email, String passwordHash, String fullName, String phoneNumber) {
        super(userId, email, passwordHash, fullName, phoneNumber);
    }

    public List<InventoryLog> getInventoryLogs() {
        return inventoryLogs;
    }

    public void setInventoryLogs(List<InventoryLog> inventoryLogs) {
        this.inventoryLogs = (inventoryLogs != null) ? inventoryLogs : new ArrayList<>();
    }
}
