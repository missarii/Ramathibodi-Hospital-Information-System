package th.ac.mahidol.rama.his.identity.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import th.ac.mahidol.rama.his.common.exception.BusinessRuleViolationException;
import th.ac.mahidol.rama.his.common.exception.ResourceNotFoundException;
import th.ac.mahidol.rama.his.identity.domain.HisUser;
import th.ac.mahidol.rama.his.identity.repository.HisUserRepository;
import th.ac.mahidol.rama.his.identity.security.JwtTokenProvider;

import java.time.Instant;

/**
 * Authentication service implementing login, token refresh, and account locking.
 * After 5 consecutive failures, the account is locked for 30 minutes.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCK_DURATION_MINUTES = 30;

    private final AuthenticationManager authenticationManager;
    private final HisUserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    /**
     * Authenticates user and returns JWT tokens.
     *
     * @param username employee username
     * @param password plaintext password
     * @return AuthTokens containing access + refresh tokens
     */
    public AuthTokens login(String username, String password) {
        HisUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", username));

        if (user.isLocked()) {
            throw new BusinessRuleViolationException("ACCOUNT_LOCKED",
                    "Account is locked until: " + user.getLockedUntil());
        }

        if (user.getStatus() != HisUser.UserStatus.ACTIVE) {
            throw new BusinessRuleViolationException("ACCOUNT_INACTIVE",
                    "Account is not active. Status: " + user.getStatus());
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password));
        } catch (AuthenticationException e) {
            handleFailedLogin(user);
            throw new BusinessRuleViolationException("AUTH_FAILED", "Invalid credentials");
        }

        // Successful login – reset counters
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        user.setLastLoginAt(Instant.now());
        userRepository.save(user);

        log.info("Successful login for user: {} from service: identity-service", username);

        String accessToken = jwtTokenProvider.generateAccessToken(user);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user);

        return new AuthTokens(accessToken, refreshToken, user.isPasswordChangeRequired());
    }

    private void handleFailedLogin(HisUser user) {
        int attempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(attempts);

        if (attempts >= MAX_FAILED_ATTEMPTS) {
            user.setLockedUntil(Instant.now().plusSeconds(LOCK_DURATION_MINUTES * 60));
            log.warn("Account locked due to {} failed login attempts: {}", attempts, user.getUsername());
        }
        userRepository.save(user);
    }

    public record AuthTokens(String accessToken, String refreshToken, boolean passwordChangeRequired) {}
}
