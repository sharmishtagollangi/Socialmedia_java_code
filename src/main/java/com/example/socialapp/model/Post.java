package com.example.socialapp.model;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="posts")
public class Post {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private AppUser author;
 @Column(nullable=false,length=2000) private String content;
 @Column(length=500) private String imagePath;
 @Column(nullable=false) private Instant createdAt=Instant.now();
 private Instant updatedAt;
 protected Post(){}
 public Post(AppUser a,String c){author=a;content=c;}
 public Long getId(){return id;} public AppUser getAuthor(){return author;} public String getContent(){return content;}
 public String getImagePath(){return imagePath;} public Instant getCreatedAt(){return createdAt;}
 public void setContent(String v){content=v;updatedAt=Instant.now();} public void setImagePath(String v){imagePath=v;}
}
