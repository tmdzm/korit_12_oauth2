package com.korit12.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class SignupRequestDto {//input창이 3개임을 예상가능
    //레코드가 아니라 클래스로 만든 이유는 NotBlank같은 커스텀을 하기 위해서다.
    @NotBlank(message = "email을 입력해주세요") // 비울수 없게 만든다.
    @Email(message = "올바른 email 형식이 아닙니다.")
    private String email;

    @NotBlank(message = "비밀번호를 입력해주세요")
    @Size(min = 8, message = "비밀번호는 8자 이상이어야 한다.")
    private  String password;

    @NotBlank(message = "이름을 입력해주세요")
    private String name;
}
