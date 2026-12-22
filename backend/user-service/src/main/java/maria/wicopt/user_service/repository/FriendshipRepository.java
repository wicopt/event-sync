package maria.wicopt.user_service.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import maria.wicopt.user_service.entity.Friendship;
import maria.wicopt.user_service.entity.FriendshipId;

public interface FriendshipRepository extends JpaRepository<Friendship, FriendshipId> {

    // связь между двумя пользователями в любом направлении
    @Query("""
            select f from Friendship f
            where (f.id.initiatorId = :a and f.id.recipientId = :b)
               or (f.id.initiatorId = :b and f.id.recipientId = :a)
            """)
    Optional<Friendship> findBetween(UUID a, UUID b);

    // все принятые дружбы пользователя
    @Query("""
            select f from Friendship f
            where f.acceptedAt is not null
              and (f.id.initiatorId = :userId or f.id.recipientId = :userId)
            """)
    List<Friendship> findAccepted(UUID userId);

    List<Friendship> findByIdRecipientIdAndAcceptedAtIsNull(UUID recipientId);

    List<Friendship> findByIdInitiatorIdAndAcceptedAtIsNull(UUID initiatorId);
}