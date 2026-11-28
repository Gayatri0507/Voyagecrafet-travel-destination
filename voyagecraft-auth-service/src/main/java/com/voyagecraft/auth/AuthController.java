package com.voyagecraft.auth;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private static final String SECRET="VoyageCraftDemoSecretKeyForJwtAuthenticationMustBeAtLeast32BytesLong!";
 private final SecretKey key=Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
 @PostMapping("/login")
 ResponseEntity<?> login(@RequestBody LoginRequest r){
  boolean ok=("student".equals(r.username())||"admin".equals(r.username()))&&"password".equals(r.password());
  if(!ok)return ResponseEntity.status(401).body(Map.of("error","Invalid username or password"));
  String role = "admin".equals(r.username()) ? "ADMIN" : "USER";

  String token = Jwts.builder()
      .subject(r.username())
      .claim("role", role)
      .issuedAt(Date.from(Instant.now()))
      .expiration(Date.from(Instant.now().plusSeconds(3600)))
      .signWith(key)
      .compact();
  return ResponseEntity.ok(Map.of("token",token,"type","Bearer","expiresInSeconds",3600));
 }
 public record LoginRequest(String username,String password){}
}