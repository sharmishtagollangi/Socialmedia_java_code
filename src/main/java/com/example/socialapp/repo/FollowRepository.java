package com.example.socialapp.repo;
import com.example.socialapp.model.Follow; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface FollowRepository extends JpaRepository<Follow,Long>{
 Optional<Follow> findByFollowerIdAndFollowedId(Long follower,Long followed);
 List<Follow> findByFollowerId(Long id); long countByFollowedId(Long id); long countByFollowerId(Long id);
}
