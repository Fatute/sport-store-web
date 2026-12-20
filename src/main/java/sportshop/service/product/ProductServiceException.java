package sportshop.service.product;

public class ProductServiceException extends RuntimeException {
    private final int status;
    private final String code;

    public ProductServiceException(int status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public int getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }

    public static ProductServiceException badRequest(String code, String message) {
        return new ProductServiceException(400, code, message);
    }

    public static ProductServiceException notFound(String code, String message) {
        return new ProductServiceException(404, code, message);
    }

    public static ProductServiceException conflict(String code, String message) {
        return new ProductServiceException(409, code, message);
    }
}
