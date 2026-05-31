package com.hongik.benppang.domain.share.domain;

import static com.hongik.benppang.global.exception.ErrorCode.*;

import com.hongik.benppang.domain.common.BaseEntity;
import com.hongik.benppang.domain.user.domain.User;
import com.hongik.benppang.global.exception.CustomException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "shares")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Share extends BaseEntity {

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
    private String imageUrl;

    @Column(nullable = false)
    private LocalDate expirationDate;

    private Share(User author, String title, String content, String imageUrl, LocalDate expirationDate) {
        this.author = author;
        this.title = title;
        this.content = content;
        this.imageUrl = imageUrl;
        this.expirationDate = expirationDate;
    }

    public static Share create(User author, String title, String content, String imageUrl, LocalDate expirationDate) {
        return new Share(author, title, content, imageUrl, expirationDate);
    }

    public Long getAuthorId() {
        return author.getId();
    }

    public void update(String title, String content, String imageUrl, LocalDate expirationDate) {
        this.title = title;
        this.content = content;
        this.imageUrl = imageUrl;
        this.expirationDate = expirationDate;
    }

    public void validateOwnedBy(Long userId) {
        if (!author.getId().equals(userId)) {
            throw CustomException.from(SHARE_FORBIDDEN);
        }
    }
}
