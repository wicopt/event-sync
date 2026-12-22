package maria.wicopt.user_service.service;

import maria.wicopt.user_service.dto.response.UserResponse;
import maria.wicopt.user_service.entity.User;
import maria.wicopt.user_service.exception.ApiException;
import maria.wicopt.user_service.exception.ErrorCode;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock UserRepository userRepository;

    @InjectMocks UserService userService;

    @Test
    void getById_unknownId_throwsException() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        ApiException ex = assertThrows(ApiException.class,
                () -> userService.getById(id));

        assertEquals(ErrorCode.USER_NOT_FOUND, ex.getCode());
    }

    @Test
    void getById_existingUser_returnsUser() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.of(user(id)));

        UserResponse response = userService.getById(id);

        assertEquals(id, response.id());
        assertEquals("maria", response.username());
        assertEquals("maria@example.com", response.email());
    }

    @Test
    void getMe_existingUser_returnsCurrentUser() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.of(user(id)));

        UserResponse response = userService.getMe(id);

        assertEquals(id, response.id());
        assertEquals("maria", response.username());
    }

    @Test
    void getMe_unknownId_throwsException() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        ApiException ex = assertThrows(ApiException.class,
                () -> userService.getMe(id));

        assertEquals(ErrorCode.USER_NOT_FOUND, ex.getCode());
    }

    private User user(UUID id) {
        User user = new User();
        user.setId(id);
        user.setUsername("maria");
        user.setEmail("maria@example.com");
        return user;
    }
}
