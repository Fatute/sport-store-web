package sportshop.service.customer;

import jakarta.mail.MessagingException;
import sportshop.dao.customer.UserDAO;
import sportshop.dto.auth.ResetPasswordRequest;
import sportshop.model.User;
import sportshop.util.MailUtilGmail;
import sportshop.util.PasswordUtil;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Locale;

public class PasswordRecoveryService {
    private static final SecureRandom RANDOM = new SecureRandom();

    // Mỗi phiên HTTP có một yêu cầu riêng. Chỉ giữ quyền đặt lại tối đa 5 phút.
    public static class Recovery {
        private String userId;
        private String originalHash;
        private String otp;
        private Instant expiresAt = Instant.MIN;
        private Instant resendAt = Instant.MIN;
        private int attempts;
        private boolean verified;

        public boolean canReset() {
            return verified && Instant.now().isBefore(expiresAt);
        }

        public boolean waitingForOtp() {
            return otp != null && Instant.now().isBefore(expiresAt);
        }
    }

    public void sendEmailChangePassword(Recovery recovery, String email) throws MessagingException {
        if (email == null || !email.trim().matches("[^@\\s]+@[^@\\s]+") || email.length() > 150) {
            throw new IllegalArgumentException("Vui lòng nhập email hợp lệ.");
        }
        if (Instant.now().isBefore(recovery.resendAt)) {
            throw new IllegalArgumentException("Vui lòng đợi 60 giây giữa hai lần gửi mã.");
        }

        User user = UserDAO.findByEmail(email.trim().toLowerCase(Locale.ROOT));
        recovery.resendAt = Instant.now().plusSeconds(60);
        recovery.verified = false;
        recovery.attempts = 0;
        recovery.otp = String.valueOf(100000 + RANDOM.nextInt(900000));
        recovery.expiresAt = Instant.now().plusSeconds(300);
        recovery.userId = null;
        recovery.originalHash = null;
        // Luôn hiện cùng bước nhập OTP, kể cả khi email không tồn tại.
        if (user == null) return;

        String body = "Mã OTP đặt lại mật khẩu NEWSPORTS của bạn là " + recovery.otp
                + ".\nMã có hiệu lực 5 phút. Không chia sẻ mã này với bất kỳ ai."
                + "\nNếu bạn không yêu cầu đặt lại mật khẩu, hãy bỏ qua email này.";
        MailUtilGmail.sendMail(user.getEmail(), System.getenv("MAIL_FROM"),
                "NEWSPORTS - Mã đặt lại mật khẩu", body, false);
        recovery.userId = user.getUserId();
        recovery.originalHash = user.getPasswordHash();
    }

    public void verifyOTP(Recovery recovery, String inputOtp) {
        if (!recovery.waitingForOtp()) {
            throw new IllegalArgumentException("Mã đã hết hạn hoặc không còn hiệu lực. Hãy yêu cầu mã mới.");
        }
        if (!recovery.otp.equals(inputOtp) || recovery.userId == null) {
            if (++recovery.attempts >= 5) {
                recovery.otp = null;
                throw new IllegalArgumentException("Đã nhập sai 5 lần. Hãy yêu cầu mã mới.");
            }
            throw new IllegalArgumentException("Mã OTP chưa đúng.");
        }
        recovery.otp = null;
        recovery.verified = true;
    }

    public void resetPassword(Recovery recovery, ResetPasswordRequest request) {
        if (!recovery.canReset()) throw new IllegalArgumentException("Vui lòng xác thực lại OTP.");
        String password = request.newPassword();
        if (password == null || password.isBlank() || password.length() < 12 || password.length() > 128) {
            throw new IllegalArgumentException("Mật khẩu phải có từ 12 đến 128 ký tự.");
        }
        if (!password.equals(request.repeat())) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
        }
        if (PasswordUtil.verifyPassword(password, recovery.originalHash)) {
            throw new IllegalArgumentException("Hãy chọn mật khẩu khác mật khẩu cũ.");
        }
        String hash = PasswordUtil.hashPassword(password);
        recovery.verified = false;
        if (!UserDAO.updatePassword(recovery.userId, recovery.originalHash, hash)) {
            throw new IllegalArgumentException("Tài khoản đã thay đổi. Hãy yêu cầu mã mới.");
        }
    }
}
