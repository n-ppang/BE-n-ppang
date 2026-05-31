package com.hongik.benppang.domain.verification.domain;

import static com.hongik.benppang.global.exception.ErrorCode.*;

import com.hongik.benppang.domain.common.BaseEntity;
import com.hongik.benppang.domain.user.domain.User;
import com.hongik.benppang.domain.user.domain.VerificationStatus;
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

@Getter
@Entity
@Table(name = "dormitory_verifications")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Verification extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VerificationStatus status;

    private String rejectReason;

    private Verification(User user, String imageUrl) {
        this.user = user;
        this.imageUrl = imageUrl;
        this.status = VerificationStatus.PENDING;
    }

    public static Verification create(User user, String imageUrl) {
        return new Verification(user, imageUrl);
    }

    public void approve() {
        validatePending();
        this.status = VerificationStatus.APPROVED;
    }

    public void reject(String rejectReason) {
        validatePending();
        this.status = VerificationStatus.REJECTED;
        this.rejectReason = rejectReason;
    }

    private void validatePending() {
        if (this.status != VerificationStatus.PENDING) {
            throw CustomException.from(VERIFICATION_ALREADY_PROCESSED);
        }
    }
}
