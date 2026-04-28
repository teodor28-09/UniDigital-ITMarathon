package ro.university_ai.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import ro.university_ai.exception.BusinessException;
import ro.university_ai.exception.ErrorCode;
import ro.university_ai.model.entity.User;
import ro.university_ai.repository.UserRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName()))
            throw new BusinessException(ErrorCode.UNAUTHENTICATED);

        return userRepository.findById(UUID.fromString(auth.getName()))
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHENTICATED));
    }

    public UUID getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName()))
            throw new BusinessException(ErrorCode.UNAUTHENTICATED);

        return UUID.fromString(auth.getName());
    }

    // util pentru admin — găsește orice user după id
    public User findById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }

    // util pentru admin — găsește după email
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }
}
