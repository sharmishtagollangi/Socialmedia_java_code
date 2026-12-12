package com.example.socialapp.config;
import com.example.socialapp.security.JwtFilter; import org.springframework.context.annotation.*; import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain; import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
@Configuration
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean SecurityFilterChain security(HttpSecurity http,JwtFilter jwt)throws Exception{
  return http.csrf(c->c.ignoringRequestMatchers("/api/**"))
   .authorizeHttpRequests(a->a.requestMatchers("/","/login","/register","/css/**","/uploads/**","/api/auth/**","/error").permitAll().anyRequest().authenticated())
   .formLogin(f->f.loginPage("/login").defaultSuccessUrl("/",true).permitAll())
   .logout(l->l.logoutSuccessUrl("/"))
   .addFilterBefore(jwt,UsernamePasswordAuthenticationFilter.class).build();
 }
}
