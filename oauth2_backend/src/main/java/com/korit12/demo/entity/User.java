package com.korit12.demo.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(exclude = "oAuth2Users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = true)
    private String password;

    @Column(nullable = false)
    @Enumerated
    private Role role = Role.Role_USER;//import Role하지 않는다.

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt; //가입시점

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true) // 구글, 카카오, 깃허브 등 여러개가 연결될 수 있으니까
    private List<OAuth2User> oAuth2Users = new ArrayList<>();

    @Column(nullable = false, length = 50)
    private String name;

    @PrePersist
    protected void onCreate(){
        this.createdAt = LocalDateTime.now();
    }

    //일반 회원 가입용, 메서드를 통해 유저 객체 생성
    public static User createLocalUSer(String email, String encodedPassword, String name){
        User user = new User();
        user.email = email;
        user.password = encodedPassword;
        user.name = name;
        user.role = Role.Role_USER;
        return user;
    }

    //소셜 로그인 용(password 없음)
    public static User createOAuth2User(String email, String name){
        User user = new User();
        user.email = email;
        user.password = null;
        user.name = name;
        user.role = Role.Role_USER;
        return user;
    }

    public enum Role {
        Role_USER, ROLE_ADMIN
    }
}
