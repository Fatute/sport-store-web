package sportshop.service.customer;

import sportshop.dao.customer.CustomerDAO;
import sportshop.dto.auth.PreferencesResponse;
import sportshop.dto.auth.ProfileRequest;
import sportshop.dto.auth.ProfileResponse;
import sportshop.model.customer.Customer;

import java.util.ArrayList;
import java.util.List;

public class ProfileService {

    public ProfileResponse getProfile(String customerId) {
        Customer customer = getCustomer(customerId);

        return new ProfileResponse(
                customer.getFullName(),
                customer.getEmail(),
                customer.getPhoneNumber(),
                customer.getDateOfBirth()
        );
    }

    public ProfileResponse updateProfile(String customerId, ProfileRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Thiếu thông tin cập nhật hồ sơ");
        }

        Customer customer = getCustomer(customerId);

        String fullName = request.fullName() == null
                ? "" : request.fullName().trim();
        String phoneNumber = request.phoneNumber() == null
                ? null : request.phoneNumber().trim();

        if (fullName.isBlank()) {
            throw new IllegalArgumentException("Họ tên không được để trống");
        }

        customer.setFullName(fullName);
        customer.setPhoneNumber(phoneNumber);
        customer.setDateOfBirth(request.dateOfBirth());

        CustomerDAO.update(customer);

        return new ProfileResponse(
                customer.getFullName(),
                customer.getEmail(),
                customer.getPhoneNumber(),
                customer.getDateOfBirth()
        );
    }

    public PreferencesResponse getPreferences(String customerId) {
        Customer customer = getCustomer(customerId);

        return new PreferencesResponse(
                copyList(customer.getFavouriteSport()),
                copyList(customer.getFavouriteBrand())
        );
    }

    public PreferencesResponse updatePreferences(
            String customerId,
            List<String> sports,
            List<String> brands
    ) {
        Customer customer = getCustomer(customerId);

        customer.setFavouriteSport(cleanList(sports));
        customer.setFavouriteBrand(cleanList(brands));

        CustomerDAO.update(customer);

        return new PreferencesResponse(
                copyList(customer.getFavouriteSport()),
                copyList(customer.getFavouriteBrand())
        );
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

    private List<String> cleanList(List<String> values) {
        if (values == null) {
            return new ArrayList<>();
        }

        List<String> cleaned = new ArrayList<>();
        for (String value : values) {
            if (value == null || value.isBlank()) {
                continue;
            }
            String trimmed = value.trim();
            if (!cleaned.contains(trimmed)) {
                cleaned.add(trimmed);
            }
        }
        return cleaned;
    }

    private List<String> copyList(List<String> values) {
        if (values == null) {
            return List.of();
        }

        return List.copyOf(values);
    }
}