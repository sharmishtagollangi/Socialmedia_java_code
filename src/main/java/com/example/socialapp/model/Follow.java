package com.example.socialapp.model;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="follows", uniqueConstraints=@UniqueConstraint(columnNames={"follower_id","followed_id"}))
public class Follow {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="follower_id") private AppUser follower;
 @ManyToOne(optional=false) @JoinColumn(name="followed_id") private AppUser followed;
 private Instant createdAt=Instant.now();
 protected Follow(){} public Follow(AppUser a,AppUser b){follower=a;followed=b;} public AppUser getFollower(){return follower;} public AppUser getFollowed(){return followed;}
}
