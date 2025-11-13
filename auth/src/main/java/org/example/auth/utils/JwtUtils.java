package org.example.auth.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.example.auth.entities.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtils {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expirat}")
    private long jwtExpirationMs;

    private SecretKey key;

    @PostConstruct
    public void init() {
        key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        //ia cheia din application.properties
        //transformă șirul de text  într-un obiect SecretKey
        //utilizabil pentru semnarea tokenurilor folosind algoritmul HMAC SHA-256
    }

    // Generare token
    //metoda apelata din AuthService dupa o logare reuista
    public String generateToken(User user) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        return Jwts.builder()
                .setSubject(user.getUsername())
                .claim("role", user.getRole())
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // Extrage toate claims din token
    public Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    /*
    Jwts.parserBuilder().setSigningKey(key) pentru a valida semnătura tokenului.
    Dacă tokenul este alterat sau cheia nu se potrivește, această metodă va eșua (aruncă o excepție).
     */

    // Extrage username din token
    public String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }

    // Validare token
    public boolean validateToken(String token, User user) {
        String username = extractUsername(token);
        return username.equals(user.getUsername()) && !isTokenExpired(token);
    }
    //Această metodă este apelată de JwtFilter pentru a confirma dacă un token este valabil pentru o anumită cerere.

    private boolean isTokenExpired(String token) {
        return extractClaims(token).getExpiration().before(new Date());
    }
}
