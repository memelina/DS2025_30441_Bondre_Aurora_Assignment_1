package com.example.demo.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Filter for Demo Microservice.
 * Reads X-User-Id and X-User-Role headers injected by the API Gateway
 * after successful JWT validation and populates the Spring Security Context.
 */
@Component
public class ForwardAuthHeadersFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String userId = request.getHeader("X-User-Id");
        String role = request.getHeader("X-User-Role");

        // Daca exista un rol valid, populam contextul de securitate
        if (role != null) {
            // Asigura ca rolul incepe cu 'ROLE_' pentru Spring Security
            String springRole = role.startsWith("ROLE_") ? role : "ROLE_" + role;

            var authorities = List.of(new SimpleGrantedAuthority(springRole));

            // Folosim userId ca Principal (identitate)
            var principal = (userId != null) ? userId : "GatewayAuthenticatedUser";

            var authentication = new UsernamePasswordAuthenticationToken(principal, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Optiional, setam atributele pe request pentru a fi accesibile in Controller
            request.setAttribute("userId", userId);
            request.setAttribute("role", role);
        }

        filterChain.doFilter(request, response);
    }
}