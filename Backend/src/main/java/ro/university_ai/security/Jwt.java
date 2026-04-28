package ro.university_ai.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.Getter;
import ro.university_ai.model.enums.Role;

import javax.crypto.SecretKey;
import java.util.Date;

public class Jwt {

    private final Claims claims;
    @Getter
    private final String signed;

    public Jwt(Claims claims, SecretKey secretKey) {
        this.claims = claims;
        this.signed = Jwts.builder()
                .claims(claims)
                .signWith(secretKey)
                .compact();
    }

    public boolean isExpired() { return claims.getExpiration().before(new Date()); }
    public String getSubject() { return claims.getSubject(); }
    public String getId()      { return claims.getId(); }

    public Role getRole() {
        String role = claims.get("role", String.class);
        return role != null ? Role.valueOf(role) : null;
    }

    public String getType() {
        return claims.get("type", String.class);
    }
}
