package com.hongik.benppang.domain.post.dao;

import com.hongik.benppang.domain.post.domain.Post;
import com.hongik.benppang.domain.post.domain.PostStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostRepository extends JpaRepository<Post, Long> {

    Page<Post> findAllByStatus(PostStatus status, Pageable pageable);

    @Query("select p from Post p join fetch p.author where p.id = :id")
    Optional<Post> findByIdFetch(@Param("id") Long id);

    List<Post> findAllByAuthor_IdOrderByCreatedAtDesc(Long authorId);
}
