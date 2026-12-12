package com.example.socialapp.config;
import com.example.socialapp.repo.UserRepository; import org.springframework.context.annotation.*; import org.springframework.security.authentication.*; import org.springframework.security.core.userdetails.*; import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class AuthManagerConfig {
 @Bean UserDetailsService userDetailsService(UserRepository users){return name->users.findByUsername(name).map(u->User.withUsername(u.getUsername()).password(u.getPasswordHash()).roles("USER").build()).orElseThrow(()->new UsernameNotFoundException("User not found"));}
 @Bean AuthenticationManager authenticationManager(org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration c)throws Exception{return c.getAuthenticationManager();}
}
