package com.korit12.demo.service;
//security에 JwtA
import com.korit12.demo.entity.User;
import com.korit12.demo.repository.OAuth2UserRepository;
import com.korit12.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Map;

@Service
@Slf4j // 로그 띄울 수 있음
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {
    private final UserRepository userRepository;
    private final OAuth2UserRepository oAuth2UserRepository;

    // 1. 부모 클래스로 구글 사용자 정보 조회(Access Token 사용)
    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest); // 이건 클래스가 아니라 스프링부트에 내장된 인터페이스다

        String provider = userRequest.getClientRegistration().getRegistrationId(); // google이라는 스트링이 튀어 나와야한다.
        String accessToken = userRequest.getAccessToken().getTokenValue();//
        Map<String , Object> attributes = oAuth2User.getAttributes();

        // 이상의 단계에서 구글에서 받아오는 정보의 예시
        // {"sub" : "123456...","name":"김일","email":"kim1@test.com", "picture": "..."}
        String providerId = (String)attributes.get("sub");
        String email = (String)attributes.get("email");// 구글에서 알아서 주는거라 공식문서를 읽어볼 필요가 있다.
        String name = (String)attributes.get("name");

        // DB에서 소셜 연동 정보 조회
        com.korit12.demo.entity.OAuth2User savedOAth2User = oAuth2UserRepository
                .findByProviderAndProviderId(provider, providerId)
                .orElse(null);

        User user;//이건 왜 선언되었나
        //User는 자료형 user는 변수명, 초기화는 안했다... 근데 그건 당연한거 아닌가
        if(savedOAth2User == null){
            //최초 소셜 로그인 -> 자동 회원 가입으로 넘겨야 한다.
            user = userRepository.findByEmail(email)
                    .orElseGet(() -> userRepository.save(User.createOAuth2User(email,name)));
            //이후 oAuth로 연동, 그렇기에 비밀번호는 널값이어도 된다. 딴곳에서 로그인했으니까
            oAuth2UserRepository.save(com.korit12.demo.entity.OAuth2User.create(user,provider,providerId,accessToken));
        } else {
            // 기존 소셜 로그인이 가능한 사람이라면 -> access Token만 갱신
            savedOAth2User.updateAccessToken(accessToken);
            user = savedOAth2User.getUser(); //우리가 만든 savedOAth2User
        }
        return new DefaultOAuth2User(
                Collections.singleton(new SimpleGrantedAuthority(user.getRole().name()))
                , attributes, "email" // user.getRole().name()에 권한 부여, nameAttributeKey 키가 email
        ); // 자료형이 OAuthUser여야 한다. DefaultOAuth2User는 상속받은 녀석
    }
}
