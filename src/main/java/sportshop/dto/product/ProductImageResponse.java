package sportshop.dto.product;

public record ProductImageResponse(
        String imageId,
        String variantId,
        String imageUrl,
        boolean thumbnail
) {
}
