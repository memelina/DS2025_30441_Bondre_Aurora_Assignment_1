package org.example.auth.utils;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.auth.entities.User;
import org.example.auth.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import io.jsonwebtoken.Claims;

import java.io.IOException;
import java.util.List;

@Component
public class JwtFilter extends OncePerRequestFilter { //se garanteaza ca logica de securitate e executata o singura data pt fiecare cerere HTTP
    //veifica si stabileste intentidatea utilizatorului la fiecare request protejat
    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;

    @Autowired
    public JwtFilter(JwtUtils jwtUtils, UserRepository userRepository) {
        this.jwtUtils = jwtUtils;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            //filtreaza prefixul de 7 caractere pt a obtine tokenul jWT

            // Folosim metoda extractUsername din JwtUtils
            String username = jwtUtils.extractUsername(token);

            // Debug pentru a verifica ce ajunge aici
            System.out.println("AuthHeader: " + authHeader);
            System.out.println("Extracted username: " + username);

            //cauta utilizatorul in baza de date ca sa verific daca inca exista si nu a fost sters recent
            User user = userRepository.findByUsername(username).orElse(null);

            System.out.println("User found: " + (user != null));

            if (user != null && jwtUtils.validateToken(token, user)) {
                var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
                var authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        filterChain.doFilter(request, response);
    }
    /*
    Acest filtru traduce un token JWT (o bucată de text) într-un obiect User live
    și îl plasează în contextul Spring, de unde poate fi folosit pentru autorizare fină (@PreAuthorize)
     */

}
