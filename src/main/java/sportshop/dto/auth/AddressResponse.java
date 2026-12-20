package sportshop.dto.auth;

public record AddressResponse(
        String addressId,
        String recipientName,
        String phone,
        String streetAddress,
        String city,
        boolean isDefault
) {
}
