package com.hongik.benppang.domain.verification.dao;

import com.hongik.benppang.domain.user.domain.VerificationStatus;
import com.hongik.benppang.domain.verification.domain.Verification;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VerificationRepository extends JpaRepository<Verification, Long> {

    boolean existsByUser_IdAndStatus(Long userId, VerificationStatus status);

    @Query("select v from Verification v join fetch v.user where v.id = :id")
    Optional<Verification> findByIdFetch(@Param("id") Long id);
}
