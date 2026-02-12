package com.yush.mycloset.user.domain;

import com.yush.mycloset.global.domain.BaseEntity;
import com.yush.mycloset.global.domain.ClockHolder;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Getter
@Entity(name = "users")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@ToString
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nickname;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    public User(String nickname, String email, String password, ClockHolder clockHolder) {
        this.nickname = nickname;
        this.email = email;
        this.password = password;
        this.createdAt = clockHolder.now();
    }

    public boolean matchId(Long id) {
        return this.id.equals(id);
    }
}
