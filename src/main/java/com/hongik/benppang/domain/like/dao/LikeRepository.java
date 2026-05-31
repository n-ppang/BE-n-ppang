package com.hongik.benppang.domain.like.dao;

import com.hongik.benppang.domain.like.domain.Like;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LikeRepository extends JpaRepository<Like, Long> {

    boolean existsByPost_IdAndUser_Id(Long postId, Long userId);

    Optional<Like> findByPost_IdAndUser_Id(Long postId, Long userId);

    void deleteAllByPost_Id(Long postId);
}
