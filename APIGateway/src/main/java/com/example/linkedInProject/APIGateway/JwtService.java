package com.example.linkedInProject.APIGateway;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Service
public class JwtService {

    @Value("${jwt.secretKey}")
    private String jwtSecreteKey;

    private SecretKey getSecreteKey(){
        return Keys.hmacShaKeyFor(jwtSecreteKey.getBytes(StandardCharsets.UTF_8));
    }

    public String getUserIdFromToken(String token){

        Claims claims =  Jwts
                .parserBuilder()
                .setSigningKey(getSecreteKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.getSubject();

    }
}
