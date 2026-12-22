package maria.wicopt.user_service.dto.response;

import java.time.Instant;
import java.util.UUID;

public record FriendshipResponse(
    UUID initiatorId,
    UUID recipientId,
    boolean isAccepted,
    Instant createdAt,
    Instant acceptedAt
) {
}