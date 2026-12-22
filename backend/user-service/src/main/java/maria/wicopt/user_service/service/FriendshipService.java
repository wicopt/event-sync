package maria.wicopt.user_service.service;

import lombok.RequiredArgsConstructor;
import maria.wicopt.user_service.dto.response.PublicUserResponse;
import maria.wicopt.user_service.entity.Friendship;
import maria.wicopt.user_service.entity.FriendshipId;
import maria.wicopt.user_service.entity.User;
import maria.wicopt.user_service.exception.ApiException;
import maria.wicopt.user_service.exception.ErrorCode;
import maria.wicopt.user_service.repository.FriendshipRepository;
import maria.wicopt.user_service.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FriendshipService {

    private final FriendshipRepository friendshipRepository;
    private final UserRepository userRepository;

    @Transactional
    public void sendRequest(UUID currentUserId, UUID targetId) {
        if (currentUserId.equals(targetId)) {
            throw new ApiException(ErrorCode.FRIENDSHIP_WITH_SELF);
        }
        if (!userRepository.existsById(targetId)) {
            throw new ApiException(ErrorCode.USER_NOT_FOUND);
        }

        var existing = friendshipRepository.findBetween(currentUserId, targetId);
        if (existing.isPresent()) {
            Friendship f = existing.get();
            // встречная заявка: тот пользователь уже звал нас, значит принимаем
            if (!f.isAccepted() && f.getId().recipientId().equals(currentUserId)) {
                f.accept();
                return;
            }
            throw new ApiException(ErrorCode.FRIENDSHIP_EXISTS);
        }

        friendshipRepository.saveAndFlush(new Friendship(currentUserId, targetId));
    }
    @Transactional
    public void sendRequestByUsername(UUID currentUserId, String username){
        sendRequest(currentUserId, getIdByUsername(username));
    }
    @Transactional
    public void accept(UUID currentUserId, UUID senderId) {
        // принять может только получатель
        find(new FriendshipId(senderId, currentUserId)).accept();
    }

    /** Отклонить входящую, отменить исходящую или удалить из друзей. */
    @Transactional
    public void remove(UUID currentUserId, UUID otherId) {
        Friendship f = friendshipRepository.findBetween(currentUserId, otherId)
                .orElseThrow(() -> new ApiException(ErrorCode.FRIENDSHIP_NOT_FOUND));
        friendshipRepository.delete(f);
    }

    public List<PublicUserResponse> friends(UUID currentUserId) {
        List<UUID> ids = friendshipRepository.findAccepted(currentUserId).stream()
                .map(f -> f.getId().initiatorId().equals(currentUserId)
                        ? f.getId().recipientId()
                        : f.getId().initiatorId())
                .toList();
        return users(ids);
    }

    public List<PublicUserResponse> incoming(UUID currentUserId) {
        return users(friendshipRepository.findByIdRecipientIdAndAcceptedAtIsNull(currentUserId).stream()
                .map(f -> f.getId().initiatorId())
                .toList());
    }

    public List<PublicUserResponse> outgoing(UUID currentUserId) {
        return users(friendshipRepository.findByIdInitiatorIdAndAcceptedAtIsNull(currentUserId).stream()
                .map(f -> f.getId().recipientId())
                .toList());
    }

    private Friendship find(FriendshipId id) {
        return friendshipRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.FRIENDSHIP_NOT_FOUND));
    }

    private List<PublicUserResponse> users(List<UUID> ids) {
        return userRepository.findAllById(ids).stream()
                .map(PublicUserResponse::from)
                .toList();
    }
    private UUID getIdByUsername(String username){
        User u = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(()-> new ApiException(ErrorCode.USER_NOT_FOUND));
        return u.getId();
    }
    
}