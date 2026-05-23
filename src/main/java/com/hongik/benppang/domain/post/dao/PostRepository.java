package com.hongik.benppang.domain.post.dao;

import com.hongik.benppang.domain.post.domain.Post;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Long> {}
