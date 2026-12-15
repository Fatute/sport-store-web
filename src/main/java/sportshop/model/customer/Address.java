package sportshop.model.customer;

import java.io.Serializable;

public class Address implements Serializable {
    private String customerId;
    private String addressId;
    private String recipientName;
    private String phone;
    private String streetAddress;
    private String city;
    private boolean isDefault;

    public Address() {
        addressId = "";
        recipientName = "";
        phone = "";
        streetAddress = "";
        city = "";
        isDefault = false;
    }

    public Address(String addressId,String recipientName,String phone,String streetAddress,String city,boolean isDefault) {
        this.addressId=addressId;
        this.recipientName=recipientName;
        this.phone=phone;
        this.streetAddress=streetAddress;
        this.city=city;
        this.isDefault=isDefault;
    }

    public String getAddressId() {return addressId;}
    public void setAddressId(String addressId) {this.addressId=addressId;}

    public String getRecipientName() {return recipientName;}
    public void setRecipientName(String recipientName) {this.recipientName=recipientName;}

    public String getPhone() {return phone;}
    public void setPhone(String phone) {this.phone=phone;}

    public String getStreetAddress() {return streetAddress;}
    public void setStreetAddress(String streetAddress) {this.streetAddress=streetAddress;}

    public String getCity() {return city;}
    public void setCity(String city) {this.city=city;}

    public boolean isDefault() {return isDefault;}
    public void setDefault(boolean isDefault) {this.isDefault=isDefault;}

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }
}
