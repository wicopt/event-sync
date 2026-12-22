package maria.wicopt.user_service.dto.response;

import maria.wicopt.user_service.entity.User;

import java.util.UUID;

public record PublicUserResponse(UUID id, String username, String firstName, String lastName) {

    public static PublicUserResponse from(User user) {
        return new PublicUserResponse(
                user.getId(), user.getUsername(), user.getFirstName(), user.getLastName());
    }
}