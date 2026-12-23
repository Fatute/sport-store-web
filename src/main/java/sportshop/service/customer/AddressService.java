package sportshop.service.customer;

import sportshop.dao.customer.AddressDAO;
import sportshop.dao.customer.CustomerDAO;
import sportshop.dto.auth.AddressRequest;
import sportshop.dto.auth.AddressResponse;
import sportshop.model.customer.Address;
import sportshop.model.customer.Customer;

import java.util.List;
import java.util.UUID;

public class AddressService {

    public List<AddressResponse> list(String customerId) {
        getCustomer(customerId);

        return AddressDAO.findByCustomerId(customerId).stream()
                .map(this::toResponse)
                .toList();
    }

    public AddressResponse save(
            String customerId,
            String addressId,
            AddressRequest request
    ) {
        Customer customer = getCustomer(customerId);
        validateRequest(request);

        boolean isNew = addressId == null || addressId.isBlank();

        Address address;

        if (isNew) {
            address = new Address();
        } else {
            address = findOwnedAddress(customerId, addressId);

            // Địa chỉ đã có đơn thì tạo bản mới để giữ đơn cũ
            if (AddressDAO.isUsedInOrder(addressId)) {
                address = new Address();
                isNew = true;
            }
        }

        if (isNew) {
            address.setAddressId(UUID.randomUUID().toString());
            address.setCustomer(customer);
        }

        address.setRecipientName(request.recipientName().trim());
        address.setPhone(request.phone().trim());
        address.setStreetAddress(request.streetAddress().trim());
        address.setCity(request.city().trim());
        address.setIsDefault(request.isDefault());

        if (isNew) {
            AddressDAO.insert(address);
        } else {
            AddressDAO.update(address);
        }

        return toResponse(address);
    }

    public AddressResponse setDefault(String customerId, String addressId) {
        getCustomer(customerId);

        Address address = findOwnedAddress(customerId, addressId);
        boolean updated = AddressDAO.setDefaultAddress(customerId, addressId);

        if (!updated) {
            throw new IllegalArgumentException("Không thể đặt địa chỉ mặc định");
        }

        address.setIsDefault(true);
        return toResponse(address);
    }

    public void delete(String customerId, String addressId) {
        getCustomer(customerId);
        findOwnedAddress(customerId, addressId);

        boolean deleted = AddressDAO.delete(addressId);
        if (!deleted) {
            throw new IllegalStateException(
                    "Không thể xóa địa chỉ đang được sử dụng trong đơn hàng"
            );
        }
    }

    private Customer getCustomer(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Thiếu customerId");
        }

        Customer customer = CustomerDAO.findById(customerId);
        if (customer == null) {
            throw new IllegalArgumentException("Không tìm thấy khách hàng");
        }

        return customer;
    }

    private Address findOwnedAddress(String customerId, String addressId) {
        if (addressId == null || addressId.isBlank()) {
            throw new IllegalArgumentException("Thiếu addressId");
        }

        Address address = AddressDAO.findById(addressId);
        if (address == null) {
            throw new IllegalArgumentException("Không tìm thấy địa chỉ");
        }

        if (address.getCustomer() == null
                || !customerId.equals(address.getCustomer().getUserId())) {
            throw new SecurityException("Địa chỉ không thuộc khách hàng này");
        }

        return address;
    }

    private void validateRequest(AddressRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Thiếu thông tin địa chỉ");
        }
        if (isBlank(request.recipientName())) {
            throw new IllegalArgumentException("Tên người nhận không được để trống");
        }
        if (isBlank(request.phone())) {
            throw new IllegalArgumentException("Số điện thoại không được để trống");
        }
        if (isBlank(request.streetAddress())) {
            throw new IllegalArgumentException("Địa chỉ không được để trống");
        }
        if (isBlank(request.city())) {
            throw new IllegalArgumentException("Thành phố không được để trống");
        }
        if (request.recipientName().length() > 150 || request.phone().length() > 20
                || request.streetAddress().length() > 255 || request.city().length() > 100) {
            throw new IllegalArgumentException("Thông tin nhận hàng vượt quá độ dài cho phép.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private AddressResponse toResponse(Address address) {
        return new AddressResponse(
                address.getAddressId(),
                address.getRecipientName(),
                address.getPhone(),
                address.getStreetAddress(),
                address.getCity(),
                Boolean.TRUE.equals(address.getIsDefault())
        );
    }
}
