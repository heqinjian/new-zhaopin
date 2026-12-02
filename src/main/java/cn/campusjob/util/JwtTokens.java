package cn.campusjob.util;

import cn.campusjob.common.Dto.Principal;
import cn.campusjob.common.JobTypes.Role;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtTokens {
    private static final String ISSUER = "campus-job";
    private final SecretKey key;

    public JwtTokens(@Value("${campus.jwt-secret}") String secret) {
        key = secret.isBlank() ? Jwts.SIG.HS256.key().build() :
            Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));
    }

    public String sign(Principal principal) {
        Instant now = Instant.now();
        return Jwts.builder().issuer(ISSUER).subject(Long.toString(principal.id()))
            .claim("role", principal.role().name()).issuedAt(Date.from(now))
            .expiration(Date.from(now.plus(Duration.ofHours(8)))).signWith(key).compact();
    }

    public Principal read(String token) {
        var claims = Jwts.parser().verifyWith(key).requireIssuer(ISSUER).build()
            .parseSignedClaims(token).getPayload();
        return new Principal(Long.parseLong(claims.getSubject()), Role.valueOf(claims.get("role", String.class)));
    }
}
