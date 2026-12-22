package maria.wicopt.user_service.service;

import lombok.RequiredArgsConstructor;
import maria.wicopt.user_service.dto.request.GoogleLoginRequest;
import maria.wicopt.user_service.dto.request.LoginRequest;
import maria.wicopt.user_service.dto.request.RefreshRequest;
import maria.wicopt.user_service.dto.request.RegisterRequest;
import maria.wicopt.user_service.dto.response.TokenResponse;
import maria.wicopt.user_service.dto.response.UserResponse;
import maria.wicopt.user_service.entity.User;
import maria.wicopt.user_service.exception.ApiException;
import maria.wicopt.user_service.exception.ErrorCode;
import maria.wicopt.user_service.repository.UserRepository;
import maria.wicopt.user_service.security.GoogleTokenVerifier;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final GoogleTokenVerifier googleTokenVerifier;
    private static final String DUMMY_HASH = "$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5BHoRJvYiXk2Oq3pP1dQ0nQ1y5y6K";

    @Transactional
    public TokenResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByUsernameIgnoreCase(request.username())) {
            throw new ApiException(ErrorCode.USERNAME_TAKEN);
        }
        if (userRepository.existsByEmail(email)) {
            throw new ApiException(ErrorCode.EMAIL_TAKEN);
        }

        User user = new User();
        user.setUsername(request.username());
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName() == null ? null : request.lastName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        // saveAndFlush, чтобы нарушение уникальности вылетело здесь, а не при коммите
        user = userRepository.saveAndFlush(user);

        return issueTokens(user);
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        String login = request.login().trim();
        Optional<User> found = login.contains("@")
                ? userRepository.findByEmail(login.toLowerCase(Locale.ROOT))
                : userRepository.findByUsernameIgnoreCase(login);

        User user = found.orElse(null);
        String hash = user != null ? user.getPasswordHash() : DUMMY_HASH;

        boolean matches = passwordEncoder.matches(request.password(), hash);
        if (user == null || !matches) {
            throw new ApiException(ErrorCode.INVALID_CREDENTIALS);
        }
        return issueTokens(user);
    }

    @Transactional(noRollbackFor = ApiException.class)
    public TokenResponse refresh(RefreshRequest request) {
        RefreshTokenService.Rotation rotation = refreshTokenService.rotate(request.refreshToken());
        User user = userRepository.findById(rotation.userId())
                .orElseThrow(() -> new ApiException(ErrorCode.INVALID_REFRESH_TOKEN));
        return response(user, rotation.refreshToken());
    }

    private TokenResponse issueTokens(User user) {
        return response(user, refreshTokenService.issueForNewSession(user.getId()));
    }

    private TokenResponse response(User user, String refreshToken) {
        return new TokenResponse(
                jwtService.generateAccessToken(user),
                refreshToken,
                "Bearer",
                jwtService.accessTtlSeconds(),
                UserResponse.from(user));
    }

    @Transactional
    public TokenResponse loginWithGoogle(GoogleLoginRequest request) {
        var google = googleTokenVerifier.verify(request.idToken());

        User user = userRepository.findByGoogleSub(google.sub())
                .orElseGet(() -> createGoogleUser(google));

        return issueTokens(user);
    }

    private User createGoogleUser(GoogleTokenVerifier.GoogleUser google) {
        String email = google.email().trim().toLowerCase(Locale.ROOT);

        // намеренно не привязываем к существующему аккаунту автоматически
        if (userRepository.existsByEmail(email)) {
            throw new ApiException(ErrorCode.EMAIL_TAKEN);
        }

        User user = new User();
        user.setGoogleSub(google.sub());
        user.setEmail(email);
        user.setUsername(email.split("@")[0]);
        user.setFirstName(google.firstName() != null ? google.firstName() : "User");
        user.setLastName(google.lastName());
        return userRepository.saveAndFlush(user);
    }
}