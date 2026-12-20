package sportshop.dto.auth;

public record AddressRequest(
        String recipientName,
        String phone,
        String streetAddress,
        String city,
        boolean isDefault
) {
}
