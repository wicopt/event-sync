package maria.wicopt.user_service.service;

import maria.wicopt.user_service.dto.request.LoginRequest;
import maria.wicopt.user_service.dto.request.RegisterRequest;
import maria.wicopt.user_service.dto.response.TokenResponse;
import maria.wicopt.user_service.entity.User;
import maria.wicopt.user_service.exception.ApiException;
import maria.wicopt.user_service.exception.ErrorCode;
import maria.wicopt.user_service.repository.UserRepository;
import maria.wicopt.user_service.security.GoogleTokenVerifier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtService jwtService;
    @Mock RefreshTokenService refreshTokenService;
    @Mock GoogleTokenVerifier googleTokenVerifier;

    @InjectMocks AuthService authService;

    @Test
    void register_newUser_hashesPasswordAndReturnsTokens() {
        var request = new RegisterRequest(
                "maria", "Мария", null, " Maria@Example.com ", "password123");
        UUID userId = UUID.randomUUID();
        when(passwordEncoder.encode("password123")).thenReturn("hashed");
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(userId);
            return user;
        });
        when(refreshTokenService.issueForNewSession(userId)).thenReturn("refresh");
        when(jwtService.generateAccessToken(any(User.class))).thenReturn("access");

        TokenResponse response = authService.register(request);

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).saveAndFlush(saved.capture());
        assertEquals("hashed", saved.getValue().getPasswordHash());
        assertEquals("maria@example.com", saved.getValue().getEmail());
        assertEquals("access", response.accessToken());
        assertEquals("refresh", response.refreshToken());
    }

    @Test
    void register_emailTaken_throwsException() {
        var request = new RegisterRequest(
                "maria", "Мария", null, "maria@example.com", "password123");
        when(userRepository.existsByEmail("maria@example.com")).thenReturn(true);

        ApiException ex = assertThrows(ApiException.class,
                () -> authService.register(request));

        assertEquals(ErrorCode.EMAIL_TAKEN, ex.getCode());
        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void login_wrongPassword_throwsException() {
        User user = new User();
        user.setPasswordHash("hashed");
        when(userRepository.findByUsernameIgnoreCase("maria")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "hashed")).thenReturn(false);

        ApiException ex = assertThrows(ApiException.class,
                () -> authService.login(new LoginRequest("maria", "wrong-password")));

        assertEquals(ErrorCode.INVALID_CREDENTIALS, ex.getCode());
        verifyNoInteractions(jwtService, refreshTokenService);
    }
}
