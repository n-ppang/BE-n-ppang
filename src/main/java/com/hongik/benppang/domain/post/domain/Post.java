package com.hongik.benppang.domain.post.domain;

import static com.hongik.benppang.global.exception.ErrorCode.*;

import com.hongik.benppang.domain.common.BaseEntity;
import com.hongik.benppang.domain.user.domain.User;
import com.hongik.benppang.global.exception.CustomException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Getter
@Entity
@Table(name = "posts")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Post extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false, length = 1000)
    private String thumbnailUrl;

    @Column(nullable = false)
    private Long totalPrice;

    @Column(nullable = false)
    private Integer maxParticipants;

    @Column(nullable = false)
    private Integer currentParticipants;

    @Column(nullable = false)
    private Integer likeCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PostStatus status;

    private String openChatLink;

    private Post(
            User author,
            String title,
            String content,
            String thumbnailUrl,
            Long totalPrice,
            Integer maxParticipants,
            Integer currentParticipants,
            Integer likeCount,
            PostStatus status,
            String openChatLink) {
        this.author = author;
        this.title = title;
        this.content = content;
        this.thumbnailUrl = thumbnailUrl;
        this.totalPrice = totalPrice;
        this.maxParticipants = maxParticipants;
        this.currentParticipants = currentParticipants;
        this.likeCount = likeCount;
        this.status = status;
        this.openChatLink = openChatLink;
    }

    public static Post create(
            User author,
            String title,
            String content,
            String thumbnailUrl,
            Long totalPrice,
            Integer maxParticipants,
            String openChatLink) {
        if (maxParticipants < 1) {
            throw CustomException.from(POST_MAX_PARTICIPANTS_INVALID);
        }
        return new Post(
                author,
                title,
                content,
                thumbnailUrl,
                totalPrice,
                maxParticipants,
                1,
                0,
                PostStatus.IN_PROGRESS,
                openChatLink);
    }

    public Long getAuthorId() {
        return author.getId();
    }

    public void update(String title, String content, String thumbnailUrl, Long totalPrice, Integer maxParticipants) {
        if (status == PostStatus.CLOSED) {
            throw CustomException.from(POST_ALREADY_CLOSED);
        }
        if (maxParticipants < currentParticipants) {
            throw CustomException.from(POST_MAX_PARTICIPANTS_INVALID);
        }
        this.title = title;
        this.content = content;
        this.thumbnailUrl = thumbnailUrl;
        this.totalPrice = totalPrice;
        this.maxParticipants = maxParticipants;
    }

    public void close() {
        if (status == PostStatus.CLOSED) {
            throw CustomException.from(POST_ALREADY_CLOSED);
        }
        this.status = PostStatus.CLOSED;
    }

    public void validateOwnedBy(Long userId) {
        if (!author.getId().equals(userId)) {
            throw CustomException.from(POST_FORBIDDEN);
        }
    }

    public void validateDeletable() {
        if (currentParticipants > 1) {
            throw CustomException.from(POST_HAS_PARTICIPANTS);
        }
    }

    public boolean isAuthor(Long userId) {
        return author.getId().equals(userId);
    }

    public void increaseParticipants() {
        if (status == PostStatus.CLOSED) {
            throw CustomException.from(POST_ALREADY_CLOSED);
        }
        if (currentParticipants >= maxParticipants) {
            throw CustomException.from(POST_MAX_PARTICIPANTS_REACHED);
        }
        this.currentParticipants += 1;
    }

    public void decreaseParticipants() {
        if (status == PostStatus.CLOSED) {
            throw CustomException.from(POST_ALREADY_CLOSED);
        }
        if (currentParticipants <= 1) {
            throw CustomException.from(POST_HAS_NO_PARTICIPANTS_TO_DECREASE);
        }
        this.currentParticipants -= 1;
    }

    public void increaseLikeCount() {
        this.likeCount += 1;
    }

    public void decreaseLikeCount() {
        if (this.likeCount <= 0) {
            log.warn("likeCount가 이미 0인데 decreaseLikeCount가 호출됨: postId={}", id);
            return;
        }
        this.likeCount -= 1;
    }

    public Long getPricePerPerson() {
        return totalPrice / maxParticipants;
    }
}
