package com.project1.backend.auth;

import com.project1.backend.User.Role;
import com.project1.backend.User.Users;
import com.project1.backend.refreshToken.RefreshToken;
import com.project1.backend.refreshToken.RefreshTokenService;
import com.project1.backend.security.JWTService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceImplTest {

    private static final String EMAIL = "test@example.com";

    @Mock
    private JWTService jwtService;
    @Mock
    private AuthenticationManager authManager;
    @Mock
    private RefreshTokenService refreshTokenService;

    @InjectMocks
    private AuthServiceImpl authService;

    private AuthLoginRequest loginRequest(String password) {
        return AuthLoginRequest.builder()
                .email(EMAIL)
                .password(password)
                .build();
    }

    @Test
    void verify_shouldReturnTokensWhenCredentialsAreValid() {
        Authentication authentication = mock(Authentication.class);
        UserDetails userDetails = mock(UserDetails.class);
        RefreshToken refreshToken = RefreshToken.builder().token("refresh-token").build();

        when(authManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn(EMAIL);
        when(jwtService.generateToken(userDetails)).thenReturn("access-token");
        when(refreshTokenService.createRefreshToken(EMAIL)).thenReturn(refreshToken);

        AuthResponse response = authService.verify(loginRequest("secret123"));

        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());


        ArgumentCaptor<UsernamePasswordAuthenticationToken> captor =
                ArgumentCaptor.forClass(UsernamePasswordAuthenticationToken.class);
        verify(authManager).authenticate(captor.capture());
        assertEquals(EMAIL, captor.getValue().getPrincipal());
        assertEquals("secret123", captor.getValue().getCredentials());
    }

    @Test
    void verify_shouldNotIssueTokensWhenCredentialsAreWrong() {
        when(authManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(BadCredentialsException.class,
                () -> authService.verify(loginRequest("wrong")));

        verifyNoInteractions(jwtService, refreshTokenService);
    }

    @Test
    void getRefreshToken_shouldReturnNewTokens() {
        Users user = Users.builder()
                .email(EMAIL)
                .password("hash")
                .role(Role.values()[0])
                .build();
        RefreshToken oldToken = RefreshToken.builder().token("old-refresh").user(user).build();
        RefreshToken newToken = RefreshToken.builder().token("new-refresh").user(user).build();

        when(refreshTokenService.verifyRefreshToken("old-refresh")).thenReturn(oldToken);
        when(jwtService.generateToken(any(UserDetails.class))).thenReturn("new-access");
        when(refreshTokenService.rotateRefreshToken(oldToken)).thenReturn(newToken);

        AuthResponse response = authService.getRefreshToken("old-refresh");

        assertEquals("new-access", response.getAccessToken());
        assertEquals("new-refresh", response.getRefreshToken());
        verify(jwtService).generateToken(argThat((UserDetails details) ->
                EMAIL.equals(details.getUsername())));
        verify(refreshTokenService).rotateRefreshToken(oldToken);
    }

    @Test
    void getRefreshToken_shouldNotIssueTokensWhenTokenIsInvalid() {
        RuntimeException failure = new RuntimeException("Invalid refresh token");
        when(refreshTokenService.verifyRefreshToken("bad-token")).thenThrow(failure);

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> authService.getRefreshToken("bad-token"));

        assertSame(failure, thrown);
        verifyNoInteractions(jwtService);
        verify(refreshTokenService, never()).rotateRefreshToken(any());
    }

    @Test
    void logOut_shouldRevokeRefreshToken() {
        authService.logOut("refresh-token");

        verify(refreshTokenService).revokedRefreshToken("refresh-token");
    }
}