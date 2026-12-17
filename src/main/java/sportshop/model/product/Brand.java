package sportshop.model.product;

import jakarta.persistence.*;

import java.io.Serializable;
import java.util.ArrayList;

@Entity
public class Brand implements Serializable {
    @Id
    @Column(name = "brand_id")
    private String brandId;
    private String brandName;
    private String logoUrl;

    //FK ngược lại cho Product
    @OneToMany(mappedBy = "brand")
    private ArrayList<Product>  products;

    public Brand() {
        this.brandId = "";
        this.brandName = "";
        this.logoUrl = "";
    }

    public Brand(String brandId, String brandName, String logoUrl) {
        this.brandId = brandId;
        this.brandName = brandName;
        this.logoUrl = logoUrl;
    }

    public String getBrandId() {
        return brandId;
    }

    public void setBrandId(String brandId) {
        this.brandId = brandId;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }
}