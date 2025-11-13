package org.example.auth.config;

import org.example.auth.utils.JwtFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.core.annotation.Order;

/**
 * Configuration
 *fara Spring nu ar sti să incarce si sa foloseasca aceasta configuratie.
 * EnableWebSecurity
 * adnotarea principala care declanseaza comportamentul de securitate
 * EnableMethodSecurity
 * permite securitatea la nivel de metoda
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final JwtFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    /**
     * Definește lanțul de filtre de securitate.
     * Această configurație este ideală pentru un API Gateway sau microserviciul de autentificare
     * care folosește JWT și este stateless.
     */
    @Bean
    @Order(0)
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                //dezactiveaza autentificarea HTTP Basic, autentificarea bazata de formulare
                //deoarece trimit un token
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.disable())
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())

                //Spring nu va crea sau folosi sesiuni, trateaza fiecare cerere independent prin token
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Definirea regulilor de autorizare pe baza cererilor
                .authorizeHttpRequests(auth -> auth
                        // Permite pre-flight requests (necesare pentru CORS)
                        //sunt cereri trimite automat de browser inainte de cererile POST, DELETE ..
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Permite accesul public la endpoint-urile de autentificare
                        .requestMatchers("/auth/register", "/auth/login").permitAll()
                        //te inregistrezi, te loghezi si obti un token

                        // Permite accesul public la documentația Swagger/OpenAPI
                        .requestMatchers(
                                "/auth-api/api-docs/**",
                                "/auth-api/swagger-ui/**",
                                "/auth-api/swagger-ui.html"
                        ).permitAll()

                        // Regulile de autorizare pentru resursele Device
                        // ADMIN poate face POST, PUT, DELETE pe dispozitive
                        .requestMatchers(HttpMethod.POST, "/devices").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/devices/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/devices/**").hasRole("ADMIN")

                        // ADMIN și CLIENT pot citi datele despre dispozitive
                        .requestMatchers(HttpMethod.GET, "/devices/**").authenticated()

                        .requestMatchers(HttpMethod.POST, "/people").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/people/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/people/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/people").hasRole("ADMIN")

                        // Orice altă cerere necesită un utilizator autentificat
                        .anyRequest().authenticated()
                )
                // Adaugă filtrul JWT înainte de filtrul standard de autentificare
                .addFilterBefore(jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class);
//inainte ca sprig sa incerce sa efectueze o autentificare standad
// flitrul meu intercepteaza cererea, valideaza token ul, extrage identitatea utilizatorului
//seteaza contextul de securitate si permite cererii sa continue

        return http.build();
    }

    /**
     * Definește Bean-ul pentru criptarea parolelor folosind BCrypt.
     * pentru a cripta parolele inainte de a fi stocate in baza de date
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}