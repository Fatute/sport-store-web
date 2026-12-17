package sportshop.model.product;

import jakarta.persistence.*;

import java.io.Serializable;
import java.util.*;

@Entity
public class ProductVariant implements Serializable {
    @Id
    @Column(name = "variant_id")
    private String variantId;

    //FK đến Product
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    private String sku;
    private String size;
    private String color;
    private double price;

    //FK ngược đến image
    @OneToMany(mappedBy = "variant")
    private List<ProductImage> productImages;

    public ProductVariant() {
        this.variantId = "";
        this.sku = "";
        this.size = "";
        this.color = "";
        this.price = 0;
        this.productImages = new ArrayList<>();
    }

    public ProductVariant(String variantId, String sku, String size, String color, double price) {
        this.variantId = variantId;
        this.sku = sku;
        this.size = size;
        this.color = color;
        this.price = price;
        this.productImages = new ArrayList<>();
    }

    public ProductVariant(String variantId, String sku, String size, String color, double price, List<ProductImage> productImages) {
        this.variantId = variantId;
        this.sku = sku;
        this.size = size;
        this.color = color;
        this.price = price;
        this.productImages = (productImages != null) ? productImages : new ArrayList<>();
    }

    public String getVariantId() {
        return variantId;
    }

    public void setVariantId(String variantId) {
        this.variantId = variantId;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public List<ProductImage> getProductImages() {
        return productImages;
    }

    public void setProductImages(List<ProductImage> productImages) {
        this.productImages = (productImages != null) ? productImages : new ArrayList<>();
    }
}
