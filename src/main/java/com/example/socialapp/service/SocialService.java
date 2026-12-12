package com.example.socialapp.service;
import com.example.socialapp.model.*; import com.example.socialapp.repo.*; import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import org.springframework.web.server.ResponseStatusException;
import java.util.*;
@Service
public class SocialService {
 private final UserRepository users; private final PostRepository posts; private final CommentRepository comments; private final LikeRepository likes; private final FollowRepository follows; private final PasswordEncoder encoder;
 public SocialService(UserRepository u,PostRepository p,CommentRepository c,LikeRepository l,FollowRepository f,PasswordEncoder e){users=u;posts=p;comments=c;likes=l;follows=f;encoder=e;}
 public AppUser user(String name){return users.findByUsername(name).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));}
 public AppUser register(String name,String email,String password){if(users.findByUsername(name).isPresent()||users.findByEmail(email).isPresent())throw new ResponseStatusException(HttpStatus.CONFLICT,"Username or email already exists");return users.save(new AppUser(name,email,encoder.encode(password)));}
 public Post createPost(String who,String content){return posts.save(new Post(user(who),content));}
 public Post editPost(String who,long id,String content){Post p=post(id);if(!p.getAuthor().getUsername().equals(who))throw new ResponseStatusException(HttpStatus.FORBIDDEN);p.setContent(content);return posts.save(p);}
 public void deletePost(String who,long id){Post p=post(id);if(!p.getAuthor().getUsername().equals(who))throw new ResponseStatusException(HttpStatus.FORBIDDEN);posts.delete(p);}
 public Post post(long id){return posts.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Post not found"));}
 public Page<Post> feed(String who,boolean following,int page){Pageable pg=PageRequest.of(Math.max(0,page),20);if(!following)return posts.findAllByOrderByCreatedAtDesc(pg);List<Long> ids=new ArrayList<>();ids.add(user(who).getId());return posts.findByAuthorIdInOrderByCreatedAtDesc(followedIds(user(who)),pg);}
 private List<Long> followedIds(AppUser u){List<Long> ids=new ArrayList<>();ids.add(u.getId());for(Follow f:follows.findByFollowerId(u.getId())) ids.add(f.getFollowed().getId());return ids;}
 @Transactional public boolean toggleLike(String who,long id){AppUser u=user(who);Post p=post(id);var existing=likes.findByPostIdAndUserId(id,u.getId());if(existing.isPresent()){likes.delete(existing.get());return false;}likes.save(new PostLike(p,u));return true;}
 public Comment comment(String who,long id,String content){return comments.save(new Comment(post(id),user(who),content));}
 @Transactional public boolean follow(String who,long target){AppUser a=user(who),b=users.findById(target).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));if(a.getId().equals(b.getId()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Cannot follow yourself");var f=follows.findByFollowerIdAndFollowedId(a.getId(),b.getId());if(f.isPresent()){follows.delete(f.get());return false;}follows.save(new Follow(a,b));return true;}
 public Page<Post> searchPosts(String q,int page){return posts.findByContentContainingIgnoreCaseOrderByCreatedAtDesc(q,PageRequest.of(Math.max(0,page),20));}
 public List<AppUser> searchUsers(String q){return users.findTop20ByUsernameContainingIgnoreCase(q);}
 public List<Comment> comments(long id){return comments.findTop100ByPostIdOrderByCreatedAtAsc(id);}
 public long likeCount(long id){return likes.countByPostId(id);} public long followers(long id){return follows.countByFollowedId(id);} public long following(long id){return follows.countByFollowerId(id);}
}
