package com.example.socialapp.security;
import com.example.socialapp.model.AppUser; import io.jsonwebtoken.*; import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey; import java.nio.charset.StandardCharsets; import java.util.Date;
import org.springframework.beans.factory.annotation.Value; import org.springframework.stereotype.Service;
@Service
public class JwtService {
 private final SecretKey key; private final long expiration;
 public JwtService(@Value("${app.jwt.secret}") String secret,@Value("${app.jwt.expiration-ms}") long expiration){
  if(secret.getBytes(StandardCharsets.UTF_8).length<32) throw new IllegalArgumentException("JWT_SECRET must be at least 32 bytes");
  this.key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); this.expiration=expiration;
 }
 public String issue(AppUser u){long now=System.currentTimeMillis();return Jwts.builder().subject(u.getUsername()).issuedAt(new Date(now)).expiration(new Date(now+expiration)).signWith(key).compact();}
 public String subject(String token){return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();}
}
