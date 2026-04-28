package ro.university_ai.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "resend")
public class ResendProperties {

    private String apiKey;
    private String from;
    private String passwordResetTemplateId;
    private String welcomeProfessorTemplateId;
    private String welcomeAuditTemplateId;
    private String vpsActivatedTemplateId;
}
