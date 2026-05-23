package com.hongik.benppang.domain.post.dao;

import com.hongik.benppang.domain.post.domain.Post;
import com.hongik.benppang.domain.post.domain.PostStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Long> {

    Page<Post> findAllByStatus(PostStatus status, Pageable pageable);
}
