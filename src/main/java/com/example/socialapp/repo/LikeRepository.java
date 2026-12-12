package com.example.socialapp.repo;
import com.example.socialapp.model.PostLike; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface LikeRepository extends JpaRepository<PostLike,Long>{
 Optional<PostLike> findByPostIdAndUserId(Long postId,Long userId); long countByPostId(Long postId);
}
