package sportshop.service.product;

import sportshop.dao.product.BrandDAO;
import sportshop.dao.product.CategoryDAO;
import sportshop.dto.product.BrandResponse;
import sportshop.dto.product.CategoryResponse;
import sportshop.model.product.Brand;
import sportshop.model.product.Category;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class CatalogService {

    public List<CategoryResponse> listCategories() {
        List<Category> categories = CategoryDAO.findAll();
        List<CategoryResponse> result = new ArrayList<>(categories.size());
        for (Category c : categories) {
            result.add(new CategoryResponse(
                    c.getCategoryId(),
                    c.getParentId(),
                    c.getCategoryName(),
                    c.getSlug()
            ));
        }
        result.sort(Comparator.comparing(CategoryResponse::categoryId, Comparator.nullsLast(String::compareTo)));
        return result;
    }

    public List<BrandResponse> listBrands() {
        List<Brand> brands = BrandDAO.findAll();
        List<BrandResponse> result = new ArrayList<>(brands.size());
        for (Brand b : brands) {
            result.add(new BrandResponse(
                    b.getBrandId(),
                    b.getBrandName(),
                    b.getLogoUrl()
            ));
        }
        result.sort(Comparator.comparing(BrandResponse::brandId, Comparator.nullsLast(String::compareTo)));
        return result;
    }
}
