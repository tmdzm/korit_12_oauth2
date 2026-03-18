package com.korit12.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class LoginRequestDto {//로그인시 아이디와 비번만 치면 되니까 2개, 이 정보를 바깥에 보낸다.

    @NotBlank(message = "email을 입력해주세요.")
    @Email(message = "올바른 email 형식이 아닙니다.")
    private String email;

    @NotBlank(message = "비밀번호를 입력해주세요")
    @Size(message = "비밀번호는 8자 이상이어야 한다.")//최소길이는 회원가입시 이미 지정됐으니 여기서 할 필요는 없다.
    private  String password;
}
