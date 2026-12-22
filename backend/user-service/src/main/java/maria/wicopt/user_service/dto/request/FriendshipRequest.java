package maria.wicopt.user_service.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;

public record FriendshipRequest(
    @NotBlank 
    UUID recipientId
) {

}
