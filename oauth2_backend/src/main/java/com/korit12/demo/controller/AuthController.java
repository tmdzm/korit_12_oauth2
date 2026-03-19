package com.korit12.demo.controller;

import com.korit12.demo.dto.AuthResponseDto;
import com.korit12.demo.dto.LoginRequestDto;
import com.korit12.demo.dto.SignupRequestDto;
import com.korit12.demo.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor

public class AuthController {

    private final UserService userService;

    // Post /api/auth/signup
    @PostMapping("/signup")
    public ResponseEntity<AuthResponseDto> signup(@Valid @RequestBody SignupRequestDto dto) {
        //request body = 프론트에서 받아온 json을 역직렬화해서 받아오게 해줌
        return  ResponseEntity.ok(userService.signup(dto));
    }

    //웹 -> 컨트롤러 -> 서비스 -> 레파지토리라는 기본적인 순서

    // POST api/auth/login
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody LoginRequestDto dto){
        return  ResponseEntity.ok(userService.login(dto));
    }

//기능별로 제작 추천
//엔티티랑 리포지토리는 같이 만들어야한다.

    // 구글 로그인 시작 URL 안내(실제 시작은 /oauth2/authorization/google)
    @GetMapping("/oauth2/google/url")
    public ResponseEntity<String> getGoogleLoginUrl(){
        return ResponseEntity.ok("http://localhost:8080/oauth2/oauthrization/google");
    }

    // OAuth2 로ㅓ그인 실패시
    @GetMapping("/oauth2/failure")
    public ResponseEntity<String> oauth2Failure(){
        return ResponseEntity.badRequest().body("소셜 로그인에 실패했습니다.");
    }
}

