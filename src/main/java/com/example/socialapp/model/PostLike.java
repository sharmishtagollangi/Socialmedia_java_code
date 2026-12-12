package com.example.socialapp.model;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="post_likes", uniqueConstraints=@UniqueConstraint(columnNames={"post_id","user_id"}))
public class PostLike {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private Post post; @ManyToOne(optional=false) private AppUser user;
 private Instant createdAt=Instant.now();
 protected PostLike(){} public PostLike(Post p,AppUser u){post=p;user=u;}
 public Long getId(){return id;}
}
