package sportshop.service.customer;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import sportshop.dao.admin.AdminDAO;
import sportshop.dao.customer.CustomerDAO;
import sportshop.dao.customer.UserDAO;
import sportshop.dto.auth.RegisterRequest;
import sportshop.dto.auth.UserResponse;
import sportshop.model.User;
import sportshop.model.customer.Customer;

import java.util.Locale;
import java.util.UUID;

public class AuthService {

    public UserResponse register(RegisterRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Thiếu thông tin đăng ký");
        }

        String fullName = request.fullName() == null
                ? "" : request.fullName().trim();
        String email = normalizeEmail(request.email());
        String phoneNumber = request.phoneNumber() == null
                ? null : request.phoneNumber().trim();
        String password = request.password();

        if (fullName.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập họ tên");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Email không hợp lệ");
        }
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Mật khẩu cần ít nhất 8 ký tự");
        }
        if (UserDAO.existsByEmail(email)) {
            throw new IllegalStateException("Email đã được sử dụng");
        }

        String passwordHash = hashPassword(password);

        Customer customer = new Customer(
                UUID.randomUUID().toString(),
                email,
                passwordHash,
                fullName,
                phoneNumber,
                null,
                null,
                null
        );

        CustomerDAO.insert(customer);

        return new UserResponse(
                customer.getUserId(),
                customer.getFullName(),
                customer.getEmail(),
                "CUSTOMER"
        );
    }

    public UserResponse login(String emailInput, String password) {
        String email = normalizeEmail(emailInput);

        // Dùng cùng một thông báo cho email không tồn tại và mật khẩu sai.
        if (email == null || password == null || password.isBlank()) {
            throw new SecurityException("Email hoặc mật khẩu không đúng");
        }

        User user = UserDAO.findByEmail(email);
        if (user == null || !verifyPassword(password, user.getPasswordHash())) {
            throw new SecurityException("Email hoặc mật khẩu không đúng");
        }

        String role;
        if (CustomerDAO.findById(user.getUserId()) != null) {
            role = "CUSTOMER";
        } else if (AdminDAO.findById(user.getUserId()) != null) {
            role = "ADMIN";
        } else {
            throw new SecurityException("Email hoặc mật khẩu không đúng");
        }

        return toResponse(user, role);
    }

    public UserResponse getCurrentUser(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("Thiếu userId");
        }

        User user = UserDAO.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("Không tìm thấy tài khoản");
        }

        String role;
        if (CustomerDAO.findById(userId) != null) {
            role = "CUSTOMER";
        } else if (AdminDAO.findById(userId) != null) {
            role = "ADMIN";
        } else {
            throw new IllegalArgumentException("Không tìm thấy tài khoản");
        }

        return toResponse(user, role);
    }

    private UserResponse toResponse(User user, String role) {
        return new UserResponse(
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                role
        );
    }

    private String normalizeEmail(String email) {
        if (email == null) {
            return null;
        }

        String normalized = email.trim().toLowerCase(Locale.ROOT);
        return normalized.isBlank() ? null : normalized;
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Không hỗ trợ thuật toán SHA-256", e);
        }
    }

    private boolean verifyPassword(String password, String passwordHash) {
        if (password == null || passwordHash == null) {
            return false;
        }

        String inputHash = hashPassword(password);
        return MessageDigest.isEqual(
                inputHash.getBytes(StandardCharsets.US_ASCII),
                passwordHash.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.US_ASCII)
        );
    }
}