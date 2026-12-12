package com.example.socialapp.config;
import com.example.socialapp.model.*; import com.example.socialapp.repo.*; import org.springframework.boot.CommandLineRunner; import org.springframework.context.annotation.Bean; import org.springframework.context.annotation.Configuration; import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class DataSeeder {
 @Bean CommandLineRunner seed(UserRepository users,PostRepository posts,CommentRepository comments,LikeRepository likes,FollowRepository follows,PasswordEncoder enc){
  return args->{if(users.count()>0)return;
   AppUser maya=users.save(new AppUser("maya","maya@example.com",enc.encode("DemoPass123!")));maya.setBio("Photographer 📷 | Finding small moments.");users.save(maya);
   AppUser arjun=users.save(new AppUser("arjun","arjun@example.com",enc.encode("DemoPass123!")));arjun.setBio("Coffee, code and travel ☕");users.save(arjun);
   Post p=posts.save(new Post(maya,"Hello world! Welcome to SocialApp 🌍 #firstpost"));
   Post p2=posts.save(new Post(arjun,"Building a kinder corner of the internet. ✨ #community"));
   comments.save(new Comment(p,arjun,"Great to see you here! 👋"));likes.save(new PostLike(p,maya));follows.save(new Follow(arjun,maya));
  };
 }
}
