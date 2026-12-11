package ma.uae.faculte.auth.service;

import java.util.List;

import ma.uae.faculte.auth.config.JwtProperties;
import ma.uae.faculte.auth.dto.LoginRequest;
import ma.uae.faculte.auth.dto.TokenResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Service;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.oauth2.jwt.JwtException;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final JwtDecoder jwtDecoder;
    private final JwtProperties properties;

    public AuthService(
            AuthenticationManager authenticationManager,
            UserDetailsService userDetailsService,
            JwtService jwtService,
            JwtDecoder jwtDecoder,
            JwtProperties properties) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
        this.jwtDecoder = jwtDecoder;
        this.properties = properties;
    }

    public TokenResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(), request.password()));

        UserDetails user = userDetailsService.loadUserByUsername(request.username());

        return createTokenResponse(user);
    }

    public TokenResponse refresh(String refreshToken) {
        try {
            Jwt jwt = jwtDecoder.decode(refreshToken);

            if (!"refresh".equals(jwt.getClaimAsString("type"))) {
                throw new BadCredentialsException("Refresh token required");
            }

            String username = jwt.getSubject();
            UserDetails user = userDetailsService.loadUserByUsername(username);

            return createTokenResponse(user);
        } catch (JwtException ex) {
            throw new BadCredentialsException("Invalid or expired refresh token", ex);
        }
    }

    private TokenResponse createTokenResponse(UserDetails user) {
        return new TokenResponse(
                "Bearer",
                jwtService.generateAccessToken(user),
                jwtService.generateRefreshToken(user),
                properties.getAccessTokenValidity()
        );
    }
}
