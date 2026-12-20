package sportshop.service.cart;

import sportshop.dto.cart.ReviewCreateRequest;
import sportshop.dto.cart.ReviewPageResponse;
import sportshop.dto.cart.ReviewResponse;
import sportshop.dto.cart.ReviewUpdateRequest;

public class ReviewService {

    public ReviewPageResponse list(String productId) {
        // TODO: Tính điểm trung bình và số đánh giá, chỉ hiển thị tên tác giả.
        throw new UnsupportedOperationException("Chưa triển khai ReviewService.list");
    }

    public ReviewResponse add(String userId, ReviewCreateRequest input) {
        // TODO: Kiểm tra sản phẩm tồn tại, điểm từ 1 đến 5 và lấy tác giả từ phiên.
        throw new UnsupportedOperationException("Chưa triển khai ReviewService.add");
    }

    public ReviewResponse update(String userId, ReviewUpdateRequest input) {
        // TODO: Kiểm tra tác giả và điểm trước khi cập nhật.
        throw new UnsupportedOperationException("Chưa triển khai ReviewService.update");
    }

    public void delete(String userId, String reviewId) {
        // TODO: Chỉ cho phép tác giả xóa đánh giá.
        throw new UnsupportedOperationException("Chưa triển khai ReviewService.delete");
    }
}
