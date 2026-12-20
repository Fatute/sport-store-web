package sportshop.dto.product;

public record CategoryResponse(
        String categoryId,
        String parentId,
        String categoryName,
        String slug
) {
}
