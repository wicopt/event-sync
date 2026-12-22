package maria.wicopt.user_service.service;

import maria.wicopt.user_service.entity.RefreshToken;
import maria.wicopt.user_service.exception.ApiException;
import maria.wicopt.user_service.exception.ErrorCode;
import maria.wicopt.user_service.repository.RefreshTokenRepository;
import maria.wicopt.user_service.security.JwtProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {

    @Mock RefreshTokenRepository repository;

    @Test
    void rotate_reusedToken_revokesTokenFamily() {
        var props = new JwtProperties("secret", Duration.ofMinutes(15), Duration.ofDays(30));
        var service = new RefreshTokenService(repository, props);
        UUID familyId = UUID.randomUUID();
        RefreshToken token = new RefreshToken();
        token.setTokenHash(RefreshTokenService.hash("old-token"));
        token.setFamilyId(familyId);
        token.setExpiresAt(Instant.now().plusSeconds(3600));
        when(repository.findById(any(byte[].class))).thenReturn(Optional.of(token));
        // 0 обновлённых строк: токен уже был отозван раньше
        when(repository.revoke(any(), any())).thenReturn(0);

        ApiException ex = assertThrows(ApiException.class,
                () -> service.rotate("old-token"));

        assertEquals(ErrorCode.INVALID_REFRESH_TOKEN, ex.getCode());
        verify(repository).revokeFamily(eq(familyId), any(Instant.class));
        verify(repository, never()).save(any());
    }
}
