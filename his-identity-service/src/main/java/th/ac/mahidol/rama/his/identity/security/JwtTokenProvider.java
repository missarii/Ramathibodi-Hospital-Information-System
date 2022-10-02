package th.ac.mahidol.rama.his.identity.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import th.ac.mahidol.rama.his.identity.domain.HisUser;
import th.ac.mahidol.rama.his.identity.domain.Role;

import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * JWT token provider for HIS.
 * Issues signed JWTs containing user identity, roles, and department.
 * Validated by all downstream microservices via shared public key / JWKS endpoint.
 */
@Slf4j
@Component
public class JwtTokenProvider {

    @Value("${his.jwt.secret}")
    private String jwtSecret;

    @Value("${his.jwt.expiration-ms:3600000}")
    private long jwtExpirationMs;  // 1 hour default

    @Value("${his.jwt.refresh-expiration-ms:86400000}")
    private long refreshExpirationMs;  // 24 hours default

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }

    /**
     * Generates an access JWT token for the authenticated user.
     */
    public String generateAccessToken(HisUser user) {
        List<String> roles = user.getRoles().stream()
                .map(r -> r.getName().name())
                .collect(Collectors.toList());

        List<String> permissions = user.getRoles().stream()
                .flatMap(r -> r.getPermissions().stream())
                .map(p -> p.getName())
                .distinct()
                .collect(Collectors.toList());

        return Jwts.builder()
                .setSubject(user.getUsername())
                .claim("userId", user.getId())
                .claim("employeeId", user.getEmployeeId())
                .claim("fullName", user.getFullName())
                .claim("email", user.getEmail())
                .claim("departmentCode", user.getDepartmentCode())
                .claim("roles", roles)
                .claim("permissions", permissions)
                .claim("tokenType", "ACCESS")
                .setIssuedAt(Date.from(Instant.now()))
                .setExpiration(Date.from(Instant.now().plusMillis(jwtExpirationMs)))
                .setIssuer("ramathibodi-his")
                .setAudience("his-services")
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    /**
     * Generates a refresh token.
     */
    public String generateRefreshToken(HisUser user) {
        return Jwts.builder()
                .setSubject(user.getUsername())
                .claim("tokenType", "REFRESH")
                .setIssuedAt(Date.from(Instant.now()))
                .setExpiration(Date.from(Instant.now().plusMillis(refreshExpirationMs)))
                .setIssuer("ramathibodi-his")
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    public String getUsernameFromToken(String token) {
        return parseClaims(token).getSubject();
    }

    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("JWT token expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.warn("Unsupported JWT: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.warn("Malformed JWT: {}", e.getMessage());
        } catch (Exception e) {
            log.warn("JWT validation error: {}", e.getMessage());
        }
        return false;
    }

    private Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
