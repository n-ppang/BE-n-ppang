package com.hongik.benppang.domain.user.domain;

import com.hongik.benppang.domain.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "users")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String dormitory;

    @Column(nullable = false)
    private String roomNumber;

    @Column(nullable = false, unique = true)
    private String studentId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String nickname;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VerificationStatus verificationStatus;

    private User(
            String dormitory,
            String roomNumber,
            String studentId,
            String name,
            String nickname,
            String encodedPassword,
            Role role,
            VerificationStatus verificationStatus) {
        this.dormitory = dormitory;
        this.roomNumber = roomNumber;
        this.studentId = studentId;
        this.name = name;
        this.nickname = nickname;
        this.password = encodedPassword;
        this.role = role;
        this.verificationStatus = verificationStatus;
    }

    public static User signup(
            String dormitory,
            String roomNumber,
            String studentId,
            String name,
            String nickname,
            String encodedPassword) {
        return new User(
                dormitory,
                roomNumber,
                studentId,
                name,
                nickname,
                encodedPassword,
                Role.ROLE_USER,
                VerificationStatus.PENDING);
    }

    public void update(String nickname, String newEncodedPassword) {
        this.nickname = nickname;
        this.password = newEncodedPassword;
    }

    public void markVerificationPending() {
        this.verificationStatus = VerificationStatus.PENDING;
    }

    public boolean isVerificationApproved() {
        return this.verificationStatus == VerificationStatus.APPROVED;
    }

    public void approveVerification() {
        this.verificationStatus = VerificationStatus.APPROVED;
    }

    public void rejectVerification() {
        this.verificationStatus = VerificationStatus.REJECTED;
    }
}
