package com.voyagecraft.packageservice;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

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

    // MUST be exactly the same as Auth Service
    private static final String SECRET =
            "VoyageCraftDemoSecretKeyForJwtAuthenticationMustBeAtLeast32BytesLong!";

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .cors(cors -> {})

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth

                // Public endpoints
                .requestMatchers(
                    "/actuator/health",
                    "/h2-console/**"
                ).permitAll()

                // Anyone can view packages
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/packages/**"
                ).permitAll()

                // Logged-in users can reserve packages
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/packages/*/reserve"
                ).authenticated()

                // Logged-in users can release packages
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/packages/*/release"
                ).authenticated()

                // Everything else requires authentication
                .anyRequest().authenticated()
            )

            .headers(headers ->
                headers.frameOptions(frame ->
                    frame.sameOrigin()
                )
            )

            .addFilterBefore(
                new JwtFilter(),
                org.springframework.security.web.authentication
                    .UsernamePasswordAuthenticationFilter.class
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
                HttpServletRequest request,
                HttpServletResponse response,
                FilterChain filterChain)
                throws ServletException, IOException {

            String authorization =
                    request.getHeader("Authorization");

            System.out.println(
                "REQUEST: "
                + request.getMethod()
                + " "
                + request.getRequestURI()
            );

            System.out.println(
                "AUTH HEADER PRESENT: "
                + (authorization != null)
            );

            if (authorization != null &&
                authorization.startsWith("Bearer ")) {

                try {

                    String token =
                            authorization.substring(7);

                    Claims claims =
                            Jwts.parser()
                                .verifyWith(key)
                                .build()
                                .parseSignedClaims(token)
                                .getPayload();

                    String username =
                            claims.getSubject();

                    String role =
                            claims.get("role", String.class);

                    System.out.println("JWT VALID");
                    System.out.println(
                        "USERNAME: " + username
                    );
                    System.out.println(
                        "ROLE: " + role
                    );

                    if (username != null) {

                        if (role == null) {
                            role = "USER";
                        }

                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(
                                    username,
                                    null,
                                    List.of(
                                        new SimpleGrantedAuthority(
                                            "ROLE_" + role
                                        )
                                    )
                                );

                        authentication.setDetails(
                            new WebAuthenticationDetailsSource()
                                .buildDetails(request)
                        );

                        org.springframework.security.core.context
                            .SecurityContextHolder
                            .getContext()
                            .setAuthentication(authentication);
                    }

                } catch (Exception e) {

                    System.out.println(
                        "JWT VALIDATION FAILED"
                    );

                    e.printStackTrace();
                }
            }

            filterChain.doFilter(request, response);
        }
    }
}