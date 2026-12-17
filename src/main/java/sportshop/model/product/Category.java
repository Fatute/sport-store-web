package sportshop.model.product;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

import java.io.Serializable;
import java.util.ArrayList;

@Entity
public class Category implements Serializable {
    @Id
    private String categoryId;
    private String parentId;
    private String categoryName;
    private String slug;

    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    private ArrayList<Product> products;

    public Category() {
        this.categoryId = "";
        this.parentId = "";
        this.categoryName = "";
        this.slug = "";
    }

    public Category(String categoryId, String parentId, String categoryName, String slug) {
        this.categoryId = categoryId;
        this.parentId = parentId;
        this.categoryName = categoryName;
        this.slug = slug;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }
}