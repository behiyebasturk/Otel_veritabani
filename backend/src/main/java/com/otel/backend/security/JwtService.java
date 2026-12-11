package com.otel.backend.security;

import com.otel.backend.entity.Rol;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey key;
    private final long sureMs;

    public JwtService(@Value("${jwt.secret}") String secret,
                    @Value("${jwt.expiration-ms}") long sureMs){
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    this.sureMs =sureMs;      
}
public String tokenUret(String kullaniciAdi ,Rol rol){
    Date simdi =new Date();
    return Jwts.builder()
           .subject(kullaniciAdi)
           .claim("rol", rol.name())
           .issuedAt(simdi)
           .expiration(new Date(simdi.getTime() + sureMs))
           .signWith(key)
           .compact();
}
public Claims cozumle(String token){
    return Jwts.parser()
          .verifyWith(key)
          .build()
          .parseSignedClaims(token)
          .getPayload();
}


}
