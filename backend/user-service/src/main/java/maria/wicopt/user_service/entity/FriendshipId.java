package maria.wicopt.user_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
public record FriendshipId(
    @Column(name = "initiator_id", nullable = false) 
    UUID initiatorId,
    @Column(name = "recipient_id", nullable = false) 
    UUID recipientId
) implements Serializable {
}