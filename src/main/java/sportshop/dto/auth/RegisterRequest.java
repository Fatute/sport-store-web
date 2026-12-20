package sportshop.dto.auth;

public record RegisterRequest(String fullName, String email, String phoneNumber, String password) {
}
