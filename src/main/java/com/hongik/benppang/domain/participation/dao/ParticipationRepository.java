package com.hongik.benppang.domain.participation.dao;

import com.hongik.benppang.domain.participation.domain.Participation;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParticipationRepository extends JpaRepository<Participation, Long> {

    boolean existsByPost_IdAndUser_Id(Long postId, Long userId);

    Optional<Participation> findByPost_IdAndUser_Id(Long postId, Long userId);
}
