package ro.university_ai.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ro.university_ai.exception.BusinessException;
import ro.university_ai.exception.ErrorCode;
import ro.university_ai.model.dto.request.RegisterRequest;
import ro.university_ai.model.entity.User;
import ro.university_ai.model.enums.AuditAction;
import ro.university_ai.model.enums.Role;
import ro.university_ai.repository.UserRepository;
import ro.university_ai.security.Jwt;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository  userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService      jwtService;
    private final CookieService   cookieService;
    private final AuditService    auditService;

    private static final long ACCESS_TOKEN_MAX_AGE  = 15 * 60L;          // 15 min
    private static final long REFRESH_TOKEN_MAX_AGE = 7 * 24 * 60 * 60L; // 7 zile

    public User register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.email()))
            throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS);

        User user = User.builder()
                .email(req.email())
                .password(passwordEncoder.encode(req.password()))
                .firstName(req.firstName())
                .lastName(req.lastName())
                .role(Role.STUDENT)
                .isActive(true)
                .build();

        User saved = userRepository.save(user);
        auditService.log(saved, AuditAction.USER_REGISTERED,
                "Student registered: " + saved.getEmail(), "User", saved.getId().toString());
        return saved;
    }

    public User authenticate(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS));

        if (!user.isActive())
            throw new BusinessException(ErrorCode.ACCOUNT_DISABLED);

        if (!passwordEncoder.matches(password, user.getPassword()))
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);

        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
        auditService.log(user, AuditAction.USER_LOGGED_IN,
                "User logged in: " + user.getEmail(), "User", user.getId().toString());
        return user;
    }

    public void issueTokens(HttpServletResponse response, User user) {
        String access  = jwtService.generateAccessToken(user).getSigned();
        String refresh = jwtService.generateRefreshToken(user).getSigned();

        cookieService.setAccessToken(response, access, ACCESS_TOKEN_MAX_AGE);
        cookieService.setRefreshToken(response, refresh, REFRESH_TOKEN_MAX_AGE);
    }

    public void refresh(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = cookieService.extractCookie(request, "refresh_token");

        if (refreshToken == null || !jwtService.isValid(refreshToken))
            throw new BusinessException(ErrorCode.UNAUTHENTICATED);

        Jwt refresh = jwtService.parse(refreshToken);

        if (!"refresh".equals(refresh.getType()))
            throw new BusinessException(ErrorCode.UNAUTHENTICATED);

        User user = userRepository.findById(UUID.fromString(refresh.getSubject()))
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHENTICATED));

        if (!user.isActive())
            throw new BusinessException(ErrorCode.ACCOUNT_DISABLED);

        issueTokens(response, user);
    }
}
