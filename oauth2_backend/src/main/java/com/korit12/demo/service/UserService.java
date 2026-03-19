package com.korit12.demo.service;

import com.korit12.demo.dto.AuthResponseDto;
import com.korit12.demo.dto.LoginRequestDto;
import com.korit12.demo.dto.SignupRequestDto;
import com.korit12.demo.entity.User;
import com.korit12.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;//서비스딴에서 리포지토리 들어감
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponseDto signup(SignupRequestDto dto){// 이 정보 아직 db에 저장 안되어있다.
        if(userRepository.existsByEmail(dto.getEmail())){// true라는 건 db에 있는것과 같다는것 = 이미 가입한 이메일
            throw new IllegalArgumentException("이미 사용중인 email입니다.");
        }
        //비밀번호는 input창 통해서 string으로 넘어왔을 것 -> 암호화
        String encodePassword = passwordEncoder.encode(dto.getPassword());
        User user = User.createLocalUSer(dto.getEmail(), encodePassword, dto.getName()); // 혹은 builder 패턴 도입해도 됨
        //뭐 user.builder.~~
        userRepository.save(user);

        //User field 차례에는 token이 없고 ResponseDto에서 붙여서 보낼것이다.
        String token = jwtService.generateToken(user.getEmail(), user.getRole().name());//requestDto에는 아직 user가 있지 않기에
        //user에서 getRole을 뽑아낸다.

        return AuthResponseDto.of(token, user.getEmail(), user.getName(), user.getRole().name());
    }

    public AuthResponseDto login(LoginRequestDto dto){  //orElseThrow : 없으면 람다식ㄷ
        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new IllegalArgumentException(("email 혹은 비밀번호가 잘못되었습니다.")));
        if(user.getPassword() == null){
            throw new IllegalArgumentException("소셜 로그인 계정입니다. 구글/ 네이버 / 카카오 로그인을 이용해주세요");
        }

        //Bcrypt로 비밀번호 검증
        if(!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {// if(dto.getPassword() == user.getPassword()) {}와 같다.
            throw new IllegalArgumentException("email또는 비밀번호가 잘못되었습니다.");
        }

        String token = jwtService.generateToken(user.getEmail(), user.getRole().name());//AuthResponseDto signup과 같다.
        return AuthResponseDto.of(token, user.getEmail(), user.getName(), user.getRole().name());// 다를 이유가 없으니까
    }
}
