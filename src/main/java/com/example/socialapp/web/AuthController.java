package com.example.socialapp.web;
import com.example.socialapp.service.SocialService; import com.example.socialapp.security.JwtService;
import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.springframework.http.ResponseEntity; import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final SocialService social; private final AuthenticationManager manager; private final JwtService jwt;
 public AuthController(SocialService s,AuthenticationManager m,JwtService j){social=s;manager=m;jwt=j;}
 public record RegisterRequest(@NotBlank @Size(min=3,max=30) String username,@Email @NotBlank String email,@Size(min=8,max=72) String password){}
 public record LoginRequest(@NotBlank String username,@NotBlank String password){}
 @PostMapping("/register") public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest r){var u=social.register(r.username(),r.email(),r.password());return ResponseEntity.ok(java.util.Map.of("username",u.getUsername(),"token",jwt.issue(u)));}
 @PostMapping("/login") public ResponseEntity<?> login(@Valid @RequestBody LoginRequest r){Authentication a=manager.authenticate(new UsernamePasswordAuthenticationToken(r.username(),r.password()));var u=social.user(a.getName());return ResponseEntity.ok(java.util.Map.of("username",u.getUsername(),"token",jwt.issue(u)));}
}
