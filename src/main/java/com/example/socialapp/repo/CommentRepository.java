package com.example.socialapp.repo;
import com.example.socialapp.model.Comment; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface CommentRepository extends JpaRepository<Comment,Long>{ List<Comment> findTop100ByPostIdOrderByCreatedAtAsc(Long postId); }
