package maria.wicopt.user_service.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Persistable;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "friendships")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Friendship implements Persistable<FriendshipId> {

    @EmbeddedId
    private FriendshipId id;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "accepted_at")
    private Instant acceptedAt;

    @Transient
    private boolean isNew = true;

    public Friendship(UUID initiatorId, UUID recipientId) {
        this.id = new FriendshipId(initiatorId, recipientId);
        this.createdAt = Instant.now();
    }

    public void accept() {
        if (acceptedAt == null) {
            acceptedAt = Instant.now();
        }
    }

    public boolean isAccepted() {
        return acceptedAt != null;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }

    @PostLoad
    @PostPersist
    void markNotNew() {
        isNew = false;
    }
}