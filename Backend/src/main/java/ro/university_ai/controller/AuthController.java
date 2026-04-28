package ro.university_ai.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ro.university_ai.model.dto.request.LoginRequest;
import ro.university_ai.model.dto.request.RegisterRequest;
import ro.university_ai.model.dto.response.AuthResponse;
import ro.university_ai.model.dto.response.MeResponse;
import ro.university_ai.model.entity.User;
import ro.university_ai.service.AuthService;
import ro.university_ai.service.CookieService;
import ro.university_ai.service.UserService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final CookieService cookieService;

    // Doar studenții se înregistrează singuri
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest req,
                                 HttpServletResponse response) {
        User user = authService.register(req);
        authService.issueTokens(response, user);
        return new AuthResponse(user.getRole());
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req,
                              HttpServletResponse response) {
        User user = authService.authenticate(req.email(), req.password());
        authService.issueTokens(response, user);
        return new AuthResponse(user.getRole());
    }

    @PostMapping("/logout")
    public void logout(HttpServletResponse response) {
        cookieService.clearAll(response);
    }

    @GetMapping("/me")
    public MeResponse me() {
        User user = userService.getCurrentUser();
        return new MeResponse(
                user.getId(), user.getEmail(),
                user.getFirstName(), user.getLastName(),
                user.getRole()
        );
    }

    @PostMapping("/refresh")
    public void refresh(HttpServletRequest request, HttpServletResponse response) {
        authService.refresh(request, response);
    }
}
