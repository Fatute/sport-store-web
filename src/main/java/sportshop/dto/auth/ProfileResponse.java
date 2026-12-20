package sportshop.dto.auth;

import java.time.LocalDate;

public record ProfileResponse(
        String fullName,
        String email,
        String phoneNumber,
        LocalDate dateOfBirth
) {
}
