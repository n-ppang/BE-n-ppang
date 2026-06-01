package com.hongik.benppang.domain.comment.dao;

import com.hongik.benppang.domain.comment.domain.Comment;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    @Query("select c from Comment c join fetch c.author left join fetch c.taggedUser join c.post p "
            + "where p.id = :postId order by c.createdAt asc")
    List<Comment> findAllByPostIdFetch(@Param("postId") Long postId);

    Optional<Comment> findByIdAndPost_Id(Long id, Long postId);

    void deleteAllByPost_Id(Long postId);
}
