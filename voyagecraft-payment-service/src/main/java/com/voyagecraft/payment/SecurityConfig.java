package com.voyagecraft.payment;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import javax.crypto.SecretKey;

@Configuration
public class SecurityConfig {

    private static final String SECRET =
            "VoyageCraftDemoSecretKeyForJwtAuthenticationMustBeAtLeast32BytesLong!";

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .csrf(c -> c.disable())
            .cors(c -> {})
            .sessionManagement(s ->
                s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(a -> a
                .requestMatchers(
                    "/actuator/health",
                    "/h2-console/**"
                ).permitAll()
                .anyRequest().authenticated()
            )
            .headers(h ->
                h.frameOptions(f -> f.sameOrigin())
            )
            .addFilterBefore(
                new JwtFilter(),
                org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    static class JwtFilter extends OncePerRequestFilter {

        private final SecretKey key =
                Keys.hmacShaKeyFor(
                    SECRET.getBytes(StandardCharsets.UTF_8)
                );

        @Override
        protected void doFilterInternal(
                HttpServletRequest req,
                HttpServletResponse res,
                FilterChain chain)
                throws ServletException, IOException {

            String h = req.getHeader("Authorization");

            if (h != null && h.startsWith("Bearer ")) {

                try {

                    Claims c = Jwts.parser()
                            .verifyWith(key)
                            .build()
                            .parseSignedClaims(h.substring(7))
                            .getPayload();

                    String user = c.getSubject();
                    String role = c.get("role", String.class);

                    if (user != null) {

                        var auth =
                                new UsernamePasswordAuthenticationToken(
                                    user,
                                    null,
                                    List.of(
                                        new SimpleGrantedAuthority(
                                            "ROLE_" +
                                            (role == null ? "USER" : role)
                                        )
                                    )
                                );

                        auth.setDetails(
                            new WebAuthenticationDetailsSource()
                                .buildDetails(req)
                        );

                        org.springframework.security.core.context
                            .SecurityContextHolder
                            .getContext()
                            .setAuthentication(auth);
                    }

                } catch (Exception ignored) {
                    // Invalid JWT will simply remain unauthenticated
                }
            }

            chain.doFilter(req, res);
        }
    }
}