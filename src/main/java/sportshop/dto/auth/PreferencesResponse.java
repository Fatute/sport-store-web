package sportshop.dto.auth;

import java.util.List;

public record PreferencesResponse(List<String> sports, List<String> brands) {
}
