package com.example.socialapp.model;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="comments")
public class Comment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private Post post;
 @ManyToOne(optional=false) private AppUser author;
 @Column(nullable=false,length=1000) private String content;
 @Column(nullable=false) private Instant createdAt=Instant.now();
 protected Comment(){}
 public Comment(Post p,AppUser a,String c){post=p;author=a;content=c;}
 public Long getId(){return id;} public Post getPost(){return post;} public AppUser getAuthor(){return author;}
 public String getContent(){return content;} public Instant getCreatedAt(){return createdAt;}
}
