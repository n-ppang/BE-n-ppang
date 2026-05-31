package com.hongik.benppang.domain.participation.dao;

import com.hongik.benppang.domain.participation.domain.Participation;
import com.hongik.benppang.domain.post.domain.Post;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ParticipationRepository extends JpaRepository<Participation, Long> {

    boolean existsByPost_IdAndUser_Id(Long postId, Long userId);

    Optional<Participation> findByPost_IdAndUser_Id(Long postId, Long userId);

    @Query("select po from Participation p join p.post po join p.user u "
            + "where u.id = :userId order by p.createdAt desc")
    List<Post> findParticipatedPostsByUserId(@Param("userId") Long userId);
}
