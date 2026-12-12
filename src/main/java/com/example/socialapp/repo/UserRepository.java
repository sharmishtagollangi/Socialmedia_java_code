package com.example.socialapp.repo;
import com.example.socialapp.model.AppUser; import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface UserRepository extends JpaRepository<AppUser,Long>{
 Optional<AppUser> findByUsername(String username); Optional<AppUser> findByEmail(String email);
 List<AppUser> findTop20ByUsernameContainingIgnoreCase(String q);
}
