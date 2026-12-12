package com.example.socialapp.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="app_users", indexes=@Index(columnList="username", unique=true))
public class AppUser {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false, unique=true, length=30) private String username;
 @Column(nullable=false, unique=true, length=160) private String email;
 @Column(nullable=false) private String passwordHash;
 @Column(length=500) private String bio;
 @Column(length=500) private String avatarPath;
 @Column(nullable=false) private Instant createdAt=Instant.now();
 protected AppUser(){}
 public AppUser(String username,String email,String passwordHash){this.username=username;this.email=email;this.passwordHash=passwordHash;}
 public Long getId(){return id;} public String getUsername(){return username;} public String getEmail(){return email;}
 public String getPasswordHash(){return passwordHash;} public String getBio(){return bio;} public String getAvatarPath(){return avatarPath;}
 public Instant getCreatedAt(){return createdAt;} public void setBio(String v){bio=v;} public void setAvatarPath(String v){avatarPath=v;}
 public void setPasswordHash(String v){passwordHash=v;}
}
