package com.example.roomvoice.filter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.graphql.GraphQlProperties.Http;

import com.example.roomvoice.config.JwtConfig;
import com.example.roomvoice.dto.ApiResponse;
import com.example.roomvoice.exceptions.AuthorizationException;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.io.IOException;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.security.core.GrantedAuthority;

@Component
public class AuthenticationFilter implements Filter {
    @Autowired
    private JwtConfig jwtConfig;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Initialization logic, if needed
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException, java.io.IOException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String path = httpRequest.getRequestURI();
        String fullUrl = httpRequest.getRequestURL().toString();
        System.out.println(fullUrl);
        if (path.startsWith("/roomvoice/public")) {
            chain.doFilter(request, response);
            return;
        }
        String authHeader = httpRequest.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            Map<String, Object> data = new HashMap<>();
            data.put("msg", "Missing or invalid Authorization header");
            ApiResponse dataAuth = ApiResponse.builder()
                    .Data(data)
                    .success(false)
                    .build();
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.setContentType("application/json;charset=UTF-8");
            ObjectMapper mapper = new ObjectMapper();
            res.getWriter().write(mapper.writeValueAsString(dataAuth));
            return;
        }
        String token = authHeader.substring(7);
        Claims claims = JwtConfig.extractClaims(token);

        if (jwtConfig.isTokenValid(token) && claims != null) {
            List<GrantedAuthority> authorities = List.of(() -> claims.get("role", String.class));
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(claims, null,
                    authorities);
            SecurityContextHolder.getContext().setAuthentication(authToken);
        } else {
            Map<String, Object> data = new HashMap<>();
            data.put("msg", "token invalid or expired");
            ApiResponse dataAuth = ApiResponse.builder()
                    .Data(data)
                    .success(false)
                    .build();
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.setContentType("application/json;charset=UTF-8");
            ObjectMapper mapper = new ObjectMapper();
            res.getWriter().write(mapper.writeValueAsString(dataAuth));
            return;
        }
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // Cleanup logic, if needed
    }
}
