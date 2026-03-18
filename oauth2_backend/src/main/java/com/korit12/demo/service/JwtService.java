package com.korit12.demo.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Slf4j
@Service // 클래스 단위가 컴포넌트 등록
public class JwtService {
    private final SecretKey secretKey;
    private final long expiration;

    //밑에 SecretKey secretKey, long expiration대신 value
    public JwtService(
            @Value("${jwt.secret}") String secret, //application.properties의 비번가져오는것
            @Value("${jwt.expiration}") long expiration
    ) {
        this.secretKey =Keys.hmacShaKeyFor(secret.getBytes());
        this.expiration = expiration;
    }

    // JWT 생성 , 로그인 전
    public String generateToken(String email, String role) {
        return Jwts.builder()
                .subject(email)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis()+expiration))
                .signWith(secretKey)
                .compact();
    }

    //Token 상에서 email 추출, 로그인 후, 그렇기에 이때만 email이 추출 가능하다 로그인도 전에 불러올 수 없으니까
    public String extractEmail(String token){
        return parseClaims(token).getSubject();
    }

    //Token 상에서 role 추출
    public String extractRole(String token) {//extract는 추출이라는 뜻
        return parseClaims(token).get("role",String.class);
    }

    //토큰 유효성 '검증'
    public boolean validateToken(String token){//검증하는 로직이지 호출은 JwtAuthenticationFilter에서 호출
        try {
            parseClaims(token);
            return true;
        } catch (ExpiredJwtException e){//만료된것만 포함
            log.warn("만료된 JWT : {}", e.getMessage());
        } catch (JwtException e){// 그외 다 포함
            log.warn("유효하지 않은 JWT : {}",e.getMessage());
        }
        return false;
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey) // 시크릿 키 가지고 검증
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
