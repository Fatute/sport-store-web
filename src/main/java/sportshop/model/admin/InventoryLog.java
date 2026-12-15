package sportshop.model.admin;

import java.io.Serializable;

public class InventoryLog implements Serializable{
    
    private String adminId;
    private String logId;
    private String variantId;
    private String actionType;
    private int quantityChange;
    private String note;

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

    public String getAdminId() {
        return adminId;
    }

    public void setAdminId(String adminId) {
        this.adminId = adminId;
    }
}
