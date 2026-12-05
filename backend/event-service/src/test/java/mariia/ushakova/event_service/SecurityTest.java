package mariia.ushakova.event_service;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import mariia.ushakova.event_service.infrastructure.security.JwtTokenProvider;
import mariia.ushakova.event_service.infrastructure.security.SecurityUtils;

class SecurityTest {

    private static final String SECRET = "test-secret-key-for-unit-tests-1234567890";
    private final JwtTokenProvider tokenProvider = new JwtTokenProvider();

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(tokenProvider, "jwtSecret", SECRET);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private String createToken(String userId) {
        return Jwts.builder()
                .claim("id", userId)
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
                .compact();
    }

    @Test
    void getUserIdFromToken_returnsIdFromValidToken() {
        String userId = UUID.randomUUID().toString();
        String token = createToken(userId);

        assertTrue(tokenProvider.validateToken(token));
        assertEquals(userId, tokenProvider.getUserIdFromToken(token));
    }

    @Test
    void validateToken_rejectsBrokenToken() {
        assertFalse(tokenProvider.validateToken("not-a-token"));
    }

    @Test
    void getCurrentUserId_returnsAuthenticatedUser() {
        UUID userId = UUID.randomUUID();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(userId.toString(), null, List.of()));

        assertEquals(userId, SecurityUtils.getCurrentUserId());
    }

    @Test
    void getCurrentUserId_throwsWithoutAuthentication() {
        assertThrows(RuntimeException.class, SecurityUtils::getCurrentUserId);
    }
}
