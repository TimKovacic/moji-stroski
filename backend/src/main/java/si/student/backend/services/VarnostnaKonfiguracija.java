package si.student.backend.services;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;

@Configuration
public class VarnostnaKonfiguracija {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration konfiguracija = new CorsConfiguration();

        konfiguracija.setAllowedOrigins(List.of("http://localhost:5173"));
        konfiguracija.setAllowedMethods(
                List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
        );
        konfiguracija.setAllowedHeaders(List.of("*"));
        konfiguracija.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource vir =
                new UrlBasedCorsConfigurationSource();

        vir.registerCorsConfiguration("/**", konfiguracija);

        return vir;
    }

    @Bean
    public SecurityFilterChain varnostnaVeriga(HttpSecurity http) throws Exception {

        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(avtorizacija -> avtorizacija
                        .requestMatchers(
                                "/api/prijava/registracija",
                                "/api/prijava/prijava",
                                "/api/prijava/odjava",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        .anyRequest().permitAll()
                )

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                );

        return http.build();
    }
}