package com.example.socialapp.repo;
import com.example.socialapp.model.*; import org.springframework.data.domain.*; import org.springframework.data.jpa.repository.*;
import java.util.*;
public interface PostRepository extends JpaRepository<Post,Long>{
 Page<Post> findAllByOrderByCreatedAtDesc(Pageable p);
 Page<Post> findByAuthorIdInOrderByCreatedAtDesc(Collection<Long> ids,Pageable p);
 Page<Post> findByContentContainingIgnoreCaseOrderByCreatedAtDesc(String q,Pageable p);
}
