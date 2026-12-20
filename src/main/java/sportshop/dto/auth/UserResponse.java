package sportshop.dto.auth;

public record UserResponse(String userId, String fullName, String email, String role) {
}
