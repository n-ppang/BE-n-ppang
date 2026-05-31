package com.hongik.benppang.domain.share.dao;

import com.hongik.benppang.domain.share.domain.Share;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ShareRepository extends JpaRepository<Share, Long> {

    @Query("select s from Share s join fetch s.author where s.id = :id")
    Optional<Share> findByIdFetch(@Param("id") Long id);
}
