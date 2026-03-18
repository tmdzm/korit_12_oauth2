package com.korit12.demo.repository;

import com.korit12.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.Optional;


@RepositoryRestResource(exported=false)
public interface UserRepository extends JpaRepository<User,Long> {
    Optional<User> findByEmail(String email);//프론트 엔드에서 ? 처럼 있어도 되고 없어도 되는 것

    boolean exitstsByEmail(String email);//같은 이메일로 중복 가입 못하게 막기 위해 , 존재하는지 찾는 코드
}
