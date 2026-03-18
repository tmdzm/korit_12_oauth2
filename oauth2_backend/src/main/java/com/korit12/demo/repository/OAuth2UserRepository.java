package com.korit12.demo.repository;

import com.korit12.demo.entity.OAuth2User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.Optional;


@RepositoryRestResource(exported = false)//이 리포지토리를 외부 API로 자동으로 만들지 마라는 의미
public interface OAuth2UserRepository extends JpaRepository<OAuth2User,Long> {
    Optional<OAuth2User> findByProviderAndProviderId(String provider, String providerId);//

    boolean existsByUserIdAndProvider(Long userId, String provider);

}
