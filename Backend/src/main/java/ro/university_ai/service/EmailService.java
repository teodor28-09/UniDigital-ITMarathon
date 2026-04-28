package ro.university_ai.service;

import com.resend.Resend;
import com.resend.core.exception.ResendException;
import com.resend.services.emails.model.CreateEmailOptions;
import com.resend.services.emails.model.Template;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ro.university_ai.config.AppProperties;
import ro.university_ai.config.ResendProperties;

import java.security.SecureRandom;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final Resend resend;
    private final ResendProperties resendProperties;
    private final AppProperties appProperties;

    public void sendWelcomeProfessorEmail(String toEmail, String firstName, String rawPassword) {
        sendEmail(
                toEmail,
                "Welcome to University AI — your professor account is ready",
                resendProperties.getWelcomeProfessorTemplateId(),
                Map.of(
                        "name", firstName,
                        "email", toEmail,
                        "password", rawPassword,
                        "login_link", appProperties.getFrontendUrl() + "/login"
                )
        );
    }

    public void sendWelcomeAuditEmail(String toEmail, String firstName, String rawPassword) {
        sendEmail(
                toEmail,
                "Welcome to University AI — your audit account is ready",
                resendProperties.getWelcomeAuditTemplateId(),
                Map.of(
                        "name", firstName,
                        "email", toEmail,
                        "password", rawPassword,
                        "login_link", appProperties.getFrontendUrl() + "/login"
                )
        );
    }

    public void sendPasswordResetEmail(String toEmail, String firstName, String rawToken) {
        sendEmail(
                toEmail,
                "Reset your password",
                resendProperties.getPasswordResetTemplateId(),
                Map.of(
                        "name", firstName,
                        "reset_link", appProperties.getFrontendUrl() + "/reset-password?token=" + rawToken
                )
        );
    }

    private static final SecureRandom RANDOM = new SecureRandom();

    public void sendVpsActivatedEmail(String toEmail, String studentName, String courseName) {
        String ip       = generateMockIp();
        String username = "student_" + randomHex(4);
        String password = randomHex(8) + "Aa1!";

        sendEmail(
                toEmail,
                "Your VPS subscription is ready — " + courseName,
                resendProperties.getVpsActivatedTemplateId(),
                Map.of(
                        "name",        studentName,
                        "course_name", courseName,
                        "ip",          ip,
                        "username",    username,
                        "password",    password
                )
        );
    }

    private String generateMockIp() {
        return "10." + RANDOM.nextInt(256) + "." + RANDOM.nextInt(256) + "." + (1 + RANDOM.nextInt(254));
    }

    private String randomHex(int bytes) {
        byte[] b = new byte[bytes];
        RANDOM.nextBytes(b);
        StringBuilder sb = new StringBuilder();
        for (byte v : b) sb.append(String.format("%02x", v));
        return sb.toString();
    }

    private void sendEmail(String to, String subject, String templateId, Map<String, Object> variables) {
        CreateEmailOptions params = CreateEmailOptions.builder()
                .from(resendProperties.getFrom())
                .to(to)
                .subject(subject)
                .template(Template.builder()
                        .id(templateId)
                        .variables(variables)
                        .build())
                .build();

        try {
            var response = resend.emails().send(params);
            log.info("Email '{}' sent to {} — id: {}", subject, to, response.getId());
        } catch (ResendException e) {
            log.error("Failed to send email '{}' to {}", subject, to, e);
        }
    }
}
