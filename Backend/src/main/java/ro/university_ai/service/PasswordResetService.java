package ro.university_ai.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.university_ai.exception.BusinessException;
import ro.university_ai.exception.ErrorCode;
import ro.university_ai.model.entity.PasswordResetToken;
import ro.university_ai.model.entity.User;
import ro.university_ai.repository.PasswordResetTokenRepository;
import ro.university_ai.repository.UserRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetService {

    private static final int TOKEN_BYTES    = 32;
    private static final int EXPIRY_MINUTES = 15;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository               userRepository;
    private final PasswordEncoder              passwordEncoder;
    private final EmailService                 emailService;

    @Transactional
    public void requestReset(String email) {
        log.info("Password reset requested for email={}", email);
        userRepository.findByEmail(email).ifPresent(this::issueResetToken);
    }

    private void issueResetToken(User user) {
        tokenRepository.deleteAllByUser(user);

        String rawToken = generateSecureToken();

        tokenRepository.save(PasswordResetToken.builder()
                .user(user)
                .tokenHash(hashToken(rawToken))
                .expiresAt(LocalDateTime.now().plusMinutes(EXPIRY_MINUTES))
                .build());

        emailService.sendPasswordResetEmail(user.getEmail(), user.getFirstName(), rawToken);
    }

    @Transactional(readOnly = true)
    public void validateToken(String rawToken) {
        PasswordResetToken token = findToken(rawToken);
        if (token.isExpired())
            throw new BusinessException(ErrorCode.TOKEN_EXPIRED);
    }

    @Transactional
    public void resetPassword(String rawToken, String newPassword) {
        PasswordResetToken token = findToken(rawToken);
        if (token.isExpired())
            throw new BusinessException(ErrorCode.TOKEN_EXPIRED);

        token.getUser().setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(token.getUser());
        tokenRepository.delete(token);
    }

    private PasswordResetToken findToken(String rawToken) {
        return tokenRepository.findByTokenHash(hashToken(rawToken))
                .orElseThrow(() -> new BusinessException(ErrorCode.TOKEN_INVALID));
    }

    private String generateSecureToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        SECURE_RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}

