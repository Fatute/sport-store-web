package sportshop.dto.auth;

import java.util.List;

public record PreferencesRequest(List<String> sports, List<String> brands) {
}
