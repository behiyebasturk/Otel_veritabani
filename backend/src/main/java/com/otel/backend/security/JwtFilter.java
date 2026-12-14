package com.otel.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.util.Locale;

import java.io.IOException;
import java.util.List;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtFilter(JwtService jwtService){
        this.jwtService=jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String baslik = request.getHeader("Authorization");
        if (baslik != null && baslik.startsWith("Bearer ")) {
            try {
                Claims claims = jwtService.cozumle(baslik.substring(7));
                String rol = claims.get("rol", String.class);
                var kimlik = new UsernamePasswordAuthenticationToken(
                    claims.getSubject(), null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + rol.toUpperCase(Locale.ROOT))));
                SecurityContextHolder.getContext().setAuthentication(kimlik);
            } catch (JwtException | IllegalArgumentException e){
                

            }
        }
        chain.doFilter(request, response);

    }   
}


