package com.bulletinboard.core.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JwtTokenProviderTest {

    private JwtTokenProvider tokenProvider;

    @BeforeEach
    void setUp() {
        tokenProvider = new JwtTokenProvider();
        try {
            var field = JwtTokenProvider.class.getDeclaredField("jwtSecret");
            field.setAccessible(true);
            field.set(tokenProvider, "mySecretKeyForJWTTokenGenerationAndValidation2024");

            var expirationField = JwtTokenProvider.class.getDeclaredField("jwtExpiration");
            expirationField.setAccessible(true);
            expirationField.set(tokenProvider, 86400000);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void generateToken_ReturnsValidToken() {
        UserDetails userDetails = new User("test@example.com", "password", Collections.emptyList());
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(userDetails);

        String token = tokenProvider.generateToken(authentication);

        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
    }

    @Test
    void validateToken_ReturnsTrue_ForValidToken() {
        UserDetails userDetails = new User("test@example.com", "password", Collections.emptyList());
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(userDetails);

        String token = tokenProvider.generateToken(authentication);
        boolean isValid = tokenProvider.validateToken(token);

        assertThat(isValid).isTrue();
    }

    @Test
    void validateToken_ReturnsFalse_ForInvalidToken() {
        boolean isValid = tokenProvider.validateToken("invalid.token.string");

        assertThat(isValid).isFalse();
    }

    @Test
    void getUsernameFromToken_ReturnsCorrectUsername() {
        UserDetails userDetails = new User("test@example.com", "password", Collections.emptyList());
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(userDetails);

        String token = tokenProvider.generateToken(authentication);
        String username = tokenProvider.getUsernameFromToken(token);

        assertThat(username).isEqualTo("test@example.com");
    }
}