package ro.university_ai.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private String frontendUrl;
    private String uploadDir;
    private Cookie cookie = new Cookie();
    private Cors cors = new Cors();
    private Admin admin = new Admin();

    @Getter
    @Setter
    public static class Cookie {
        private boolean secure;
    }

    @Getter
    @Setter
    public static class Cors {
        private String allowedOrigins;
    }

    @Getter
    @Setter
    public static class Admin {
        private String email;
        private String password;
    }
}
