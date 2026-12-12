package com.example.socialapp.web;
import com.example.socialapp.model.*; import com.example.socialapp.service.SocialService;
import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api")
public class SocialApiController {
 private final SocialService s; public SocialApiController(SocialService s){this.s=s;}
 public record PostRequest(@NotBlank @Size(max=2000) String content){}
 public record CommentRequest(@NotBlank @Size(max=1000) String content){}
 public record ProfileRequest(@Size(max=500) String bio){}
 private String me(Authentication a){return a.getName();}
 @GetMapping("/feed") public Page<Post> feed(Authentication a,@RequestParam(defaultValue="false") boolean following,@RequestParam(defaultValue="0") int page){return s.feed(me(a),following,page);}
 @PostMapping("/posts") public Post create(Authentication a,@Valid @RequestBody PostRequest r){return s.createPost(me(a),r.content());}
 @PutMapping("/posts/{id}") public Post edit(Authentication a,@PathVariable long id,@Valid @RequestBody PostRequest r){return s.editPost(me(a),id,r.content());}
 @DeleteMapping("/posts/{id}") public void delete(Authentication a,@PathVariable long id){s.deletePost(me(a),id);}
 @PostMapping("/posts/{id}/like") public Map<String,Object> like(Authentication a,@PathVariable long id){return Map.of("liked",s.toggleLike(me(a),id),"count",s.likeCount(id));}
 @PostMapping("/posts/{id}/comments") public Comment comment(Authentication a,@PathVariable long id,@Valid @RequestBody CommentRequest r){return s.comment(me(a),id,r.content());}
 @GetMapping("/posts/{id}/comments") public List<Comment> comments(@PathVariable long id){return s.comments(id);}
 @PostMapping("/users/{id}/follow") public Map<String,Object> follow(Authentication a,@PathVariable long id){return Map.of("following",s.follow(me(a),id));}
 @GetMapping("/users/{id}/counts") public Map<String,Long> counts(@PathVariable long id){return Map.of("followers",s.followers(id),"following",s.following(id));}
 @GetMapping("/search/posts") public Page<Post> searchPosts(@RequestParam String q,@RequestParam(defaultValue="0") int page){return s.searchPosts(q,page);}
 @GetMapping("/search/users") public List<AppUser> searchUsers(@RequestParam String q){return s.searchUsers(q);}
 @GetMapping("/me") public Map<String,Object> getMe(Authentication a){AppUser u=s.user(me(a));return Map.of("username",u.getUsername(),"email",u.getEmail(),"bio",Objects.toString(u.getBio(),""),"followers",s.followers(u.getId()),"following",s.following(u.getId()));}
 @PutMapping("/me") public Map<String,Object> profile(Authentication a,@Valid @RequestBody ProfileRequest r){AppUser u=s.user(me(a));u.setBio(r.bio());return Map.of("username",u.getUsername(),"bio",Objects.toString(u.getBio(),""));}
}
