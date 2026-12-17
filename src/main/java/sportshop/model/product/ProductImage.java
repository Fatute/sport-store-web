package sportshop.model.product;

import jakarta.persistence.*;

import java.io.Serializable;

@Entity
public class ProductImage implements Serializable {
    @Id
    @Column(name = "image_id")
    private String imageId;
    private String productId;

    //FK đến ProductVariants
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id")
    private ProductVariant variant;

    private String imageUrl;
    private boolean thumbnail;

    public ProductImage() {
        imageId = "";
        productId = "";
        imageUrl = "";
        thumbnail = false;
    }

    public ProductImage(String imageId, String productId, String imageUrl, boolean thumbnail) {
        this.imageId = imageId;
        this.productId = productId;
        this.imageUrl = imageUrl;
        this.thumbnail = thumbnail;
    }

    public String getImageId() {
        return imageId;
    }

    public void setImageId(String imageId) {
        this.imageId = imageId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public boolean isThumbnail() {
        return thumbnail;
    }

    public void setThumbnail(boolean thumbnail) {
        this.thumbnail = thumbnail;
    }
}