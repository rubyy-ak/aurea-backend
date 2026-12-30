package de.htwberlin.aurea.service;

import de.htwberlin.aurea.dto.AuthResponse;
import de.htwberlin.aurea.dto.LoginRequest;
import de.htwberlin.aurea.dto.RegisterRequest;
import de.htwberlin.aurea.entity.AppUser;
import de.htwberlin.aurea.entity.AuthToken;
import de.htwberlin.aurea.exception.ConflictException;
import de.htwberlin.aurea.exception.UnauthorizedException;
import de.htwberlin.aurea.repository.AppUserRepository;
import de.htwberlin.aurea.repository.AuthTokenRepository;
import de.htwberlin.aurea.security.AuthUser;
import de.htwberlin.aurea.security.TokenHasher;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private final AppUserRepository users = mock(AppUserRepository.class);
    private final AuthTokenRepository tokens = mock(AuthTokenRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final AuthService service = new AuthService(users, tokens, encoder, 7);

    @Test
    void registerCreatesUserAndToken() {
        when(users.existsByUsernameIgnoreCase("neo")).thenReturn(false);
        when(encoder.encode("geheim123")).thenReturn("hash");
        when(users.save(any(AppUser.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AuthResponse result = service.register(new RegisterRequest("neo", "geheim123"));

        assertThat(result.username()).isEqualTo("neo");
        assertThat(result.token()).isNotBlank();
        verify(tokens).save(any(AuthToken.class));
    }

    @Test
    void registerWithTakenUsernameThrowsConflict() {
        when(users.existsByUsernameIgnoreCase("neo")).thenReturn(true);

        assertThatThrownBy(() -> service.register(new RegisterRequest("neo", "geheim123")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void loginWithCorrectPasswordReturnsToken() {
        AppUser user = new AppUser("neo", "hash");
        when(users.findByUsernameIgnoreCase("neo")).thenReturn(Optional.of(user));
        when(encoder.matches("geheim123", "hash")).thenReturn(true);

        AuthResponse result = service.login(new LoginRequest("neo", "geheim123"));

        assertThat(result.username()).isEqualTo("neo");
        assertThat(result.token()).isNotBlank();
    }

    @Test
    void loginWithWrongPasswordThrowsUnauthorized() {
        AppUser user = new AppUser("neo", "hash");
        when(users.findByUsernameIgnoreCase("neo")).thenReturn(Optional.of(user));
        when(encoder.matches("falsch123", "hash")).thenReturn(false);

        assertThatThrownBy(() -> service.login(new LoginRequest("neo", "falsch123")))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void logoutDeletesStoredToken() {
        service.logout("abc");

        verify(tokens).deleteById(TokenHasher.hash("abc"));
    }

    @Test
    void resolveTokenFindsValidToken() {
        AuthToken stored = new AuthToken(TokenHasher.hash("abc"), new AppUser("neo", "hash"),
                Instant.now().plusSeconds(3600));
        when(tokens.findById(TokenHasher.hash("abc"))).thenReturn(Optional.of(stored));

        Optional<AuthUser> result = service.resolveToken("abc");

        assertThat(result).isPresent();
        assertThat(result.get().username()).isEqualTo("neo");
    }

    @Test
    void resolveTokenRemovesExpiredToken() {
        AuthToken stored = new AuthToken(TokenHasher.hash("abc"), new AppUser("neo", "hash"),
                Instant.now().minusSeconds(60));
        when(tokens.findById(TokenHasher.hash("abc"))).thenReturn(Optional.of(stored));

        assertThat(service.resolveToken("abc")).isEmpty();
        verify(tokens).delete(stored);
    }

    @Test
    void resolveTokenIgnoresUnknownToken() {
        when(tokens.findById(TokenHasher.hash("unbekannt"))).thenReturn(Optional.empty());

        assertThat(service.resolveToken("unbekannt")).isEmpty();
    }
}