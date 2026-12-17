package sportshop.model.admin;

import jakarta.persistence.*;

import java.io.Serializable;
import java.util.Date;

@Entity
public class InventoryLog implements Serializable{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "log_id")
    private String logId;

    //Quan he 1 Nhieu log duoc ghi boi 1 admin
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id")
    private Admin admin;

    //Quan he 2 tro toi variantId la khoa ngoai
    @Column(name = "variant_id")
    private String variantId;
    @Column(name = "action_type")
    private String actionType;
    @Column(name = "quantity_change")
    private int quantityChange;
    @Column(name = "note")
    private String note;

    //Luu ca ngay va gio (Annotation để báo cho JPA biết kiểu thời gian tương ứng trong SQL)
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_at")
    private Date createdAt;

    public InventoryLog() {
        this.logId = "";
        this.variantId = "";
        this.actionType = "";
        this.quantityChange = 0;
        this.note = "";
    }

    public InventoryLog(String logId, String variantId, String actionType, int quantityChange, String note) {
        this.logId = logId;
        this.variantId = variantId;
        this.actionType = actionType;
        this.quantityChange = quantityChange;
        this.note = note;
    }

    public String getLogId() { return this.logId;}
    public String getVariantId() { return this.variantId;}
    public String getActionType() { return this.actionType;}
    public int getQuantityChange() { return this.quantityChange;}
    public String getNote() { return this.note; }

    public void setLogId(String logId) {
        this.logId = logId;
    }
    public void setVariantId(String variantId) {
        this.variantId = variantId;
    }
    public void setActionType(String actionType) {
        this.actionType = actionType;
    }
    public void setQuantityChange(int quantityChange) {
        this.quantityChange = quantityChange;
    }
    public void setNote(String note) {
        this.note = note;
    }

    public Admin getAdmin() {
        return admin;
    }

    public void setAdmin(Admin admin) {
        this.admin = admin;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
