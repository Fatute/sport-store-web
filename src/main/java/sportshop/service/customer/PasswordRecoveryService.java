package sportshop.service.customer;

import jakarta.mail.MessagingException;
import sportshop.model.User;
import sportshop.util.MailUtilGmail;
import sportshop.dao.customer.UserDAO;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Random;

public class PasswordRecoveryService {
    public static class Recovery {

        private final String userId;
        private String otp;
        private final LocalDateTime expiredAt;
        private int attempts;
        private boolean verified;

        private Recovery(String userId, String otp) {
            this.userId = userId;
            this.otp = otp;
            this.expiredAt = LocalDateTime.now().plusMinutes(5);
            this.attempts = 0;
            this.verified = false;
        }
    }

    public boolean verifyOTP(){
        return false;
    }

    public Recovery sendEmailChangePassword(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Vui lòng nhập email"
            );
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        User user = UserDAO.findByEmail(email);

        if (user == null) {
            return null;
        }

        String code = generateCode();

        String from = System.getenv("MAIL_FROM");
        String to = user.getEmail();

        String subject = "NEWSPORTS - Mã xác nhận đổi mật khẩu";

        String body = "Xin chào bạn,\n\n"
                + "Mã OTP đổi mật khẩu của bạn là: " + code
                + "\nMã có hiệu lực trong 5 phút."
                + "\nKhông chia sẻ mã này cho bất kỳ ai."
                + "\n\nNEWSPORTS";

        try {
            MailUtilGmail.sendMail(to, from, subject, body, false);
        } catch (MessagingException e) {
            throw new IllegalStateException("Không thể gửi email", e);
        }

        return new Recovery(user.getUserId(), code);
    }

    public void resetPassword(String email) {

    }

    public String generateCode() {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }
}
