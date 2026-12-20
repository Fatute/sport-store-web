package sportshop.dto.auth;

import java.time.LocalDate;

public record ProfileRequest(String fullName, String phoneNumber, LocalDate dateOfBirth) {
}
