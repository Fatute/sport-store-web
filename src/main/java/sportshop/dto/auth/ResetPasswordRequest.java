package sportshop.dto.auth;

public record ResetPasswordRequest(String newPassword, String repeat) {
    @Override
    public String toString() {
        return "ResetPasswordRequest[redacted]";
    }
}
