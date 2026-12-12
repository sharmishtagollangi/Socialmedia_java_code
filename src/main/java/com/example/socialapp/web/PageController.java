package com.example.socialapp.web;
import com.example.socialapp.service.SocialService; import org.springframework.stereotype.Controller; import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*; import org.springframework.security.core.Authentication;
@Controller
public class PageController {
 private final SocialService s; public PageController(SocialService s){this.s=s;}
 @GetMapping("/") public String home(Authentication a,Model m,@RequestParam(defaultValue="false") boolean following){if(a!=null){m.addAttribute("posts",s.feed(a.getName(),following,0).getContent());m.addAttribute("me",a.getName());}m.addAttribute("following",following);return "index";}
 @GetMapping("/login") public String login(){return "login";}
 @GetMapping("/register") public String register(){return "register";}
}
