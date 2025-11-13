package org.example.microservicedevice.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configurarea Securității pentru Microserviciul Device.
 * Acest serviciu NU validează token-uri JWT; se bazează pe antetele (headers)
 * injectate de API Gateway, care a validat deja JWT-ul.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final ForwardAuthHeadersFilter forwardAuthHeadersFilter;

    // Injectăm filtrul existent care citește headerele de la Gateway
    public SecurityConfig(ForwardAuthHeadersFilter forwardAuthHeadersFilter) {
        this.forwardAuthHeadersFilter = forwardAuthHeadersFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Dezactivează protecțiile standard
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.disable())
                .httpBasic(basic -> basic.disable()) // Dezactivează Basic Auth
                .formLogin(form -> form.disable())   // Dezactivează autentificarea prin formular

                // Aplicația este stateless
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // NOU: Gestionează excepțiile 401.
                // Acest lucru previne afișarea ferestrei pop-up de Basic Auth.
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, authException) -> {
                            // Trimite un răspuns simplu 401 fără antetul WWW-Authenticate
                            response.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                                    "Unauthorized - Missing or Invalid Auth Headers from Gateway");
                        })
                )

                // Adaugă filtrul nostru personalizat care convertește Headerele
                // (X-User-Id, X-User-Role) în context Spring Security
                .addFilterBefore(forwardAuthHeadersFilter, UsernamePasswordAuthenticationFilter.class)

                // Autorizarea cererilor
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/devices/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/devices/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/devices/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/devices/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                );

        return http.build();
    }
}