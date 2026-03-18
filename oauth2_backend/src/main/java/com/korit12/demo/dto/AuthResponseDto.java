package com.korit12.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthResponseDto {//request는 바깥으로 보낸다면, reponse는 받아오는 역할을 한다.

    private String token;
    private String email;
    private String name;
    private String role;

    public static AuthResponseDto of(String token, String email, String name, String role){
        // 메서드 명이 of라 생각, 객체명으로 부를 수 없다->없으니까
        return new AuthResponseDto(token,email,name,role);
    }
}
