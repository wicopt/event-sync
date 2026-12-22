package maria.wicopt.user_service.service;

import maria.wicopt.user_service.entity.Friendship;
import maria.wicopt.user_service.entity.FriendshipId;
import maria.wicopt.user_service.exception.ApiException;
import maria.wicopt.user_service.exception.ErrorCode;
import maria.wicopt.user_service.repository.FriendshipRepository;
import maria.wicopt.user_service.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FriendshipServiceTest {

    @Mock FriendshipRepository friendshipRepository;
    @Mock UserRepository userRepository;

    @InjectMocks FriendshipService friendshipService;

    private final UUID me = UUID.randomUUID();
    private final UUID other = UUID.randomUUID();

    @Test
    void sendRequest_toSelf_throwsException() {
        ApiException ex = assertThrows(ApiException.class,
                () -> friendshipService.sendRequest(me, me));

        assertEquals(ErrorCode.FRIENDSHIP_WITH_SELF, ex.getCode());
        verifyNoInteractions(friendshipRepository, userRepository);
    }

    @Test
    void accept_incomingRequest_marksAccepted() {
        Friendship request = new Friendship(other, me);
        when(friendshipRepository.findById(new FriendshipId(other, me)))
                .thenReturn(Optional.of(request));

        friendshipService.accept(me, other);

        assertTrue(request.isAccepted());
    }

    @Test
    void remove_existingFriendship_deletesIt() {
        Friendship friendship = new Friendship(me, other);
        friendship.accept();
        when(friendshipRepository.findBetween(me, other))
                .thenReturn(Optional.of(friendship));

        friendshipService.remove(me, other);

        verify(friendshipRepository).delete(friendship);
    }
}
