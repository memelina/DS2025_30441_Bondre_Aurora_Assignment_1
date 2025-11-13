package com.example.demo.config;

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
 * Configurarea Securității pentru Microserviciul Demo.
 * Acest serviciu se bazează pe antetele (headers) injectate de API Gateway.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final ForwardAuthHeadersFilter forwardAuthHeadersFilter;

    // Injectăm filtrul creat anterior
    public SecurityConfig(ForwardAuthHeadersFilter forwardAuthHeadersFilter) {
        this.forwardAuthHeadersFilter = forwardAuthHeadersFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Dezactivează protecțiile standard (CSRF, CORS, Basic Auth)
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.disable())
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())

                // Aplicația este stateless
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Gestionează excepțiile 401 pentru a preveni Basic Auth pop-up
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                                    "Unauthorized - Missing or Invalid Auth Headers from Gateway");
                        })
                )

                // Adaugă filtrul nostru personalizat pentru a citi headerele X-User-Id/Role
                .addFilterBefore(forwardAuthHeadersFilter, UsernamePasswordAuthenticationFilter.class)

                // Autorizarea cererilor
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/people/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/people/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/people/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/people/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                );

        return http.build();
    }
}