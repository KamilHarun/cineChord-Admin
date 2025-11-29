package com.example.cinechord.Config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserDetailsService userDetailsService;
    private final JwtAuthenticationFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                // CSRF OFF (Stateless API üçün lazımdır)
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(request -> {
                    CorsConfiguration config = new CorsConfiguration();

                    config.setAllowedOrigins(List.of(
                            "http://localhost:5500",           // Local Frontend
                            "http://127.0.0.1:5500",           // Local Frontend (alternativ)
                            "https://cinechord.netlify.app",   // Netlify
                            "https://cinechord.az",            // Əsas Domen
                            "https://www.cinechord.az"         // WWW Domen
                    ));

                    config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
                    config.setAllowedHeaders(List.of("*"));
                    config.setAllowCredentials(true);

                    return config;
                }))

                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        // -----------------
                        // 2. İCAZƏLƏR (VACİB DÜZƏLİŞ)
                        // -----------------

                        // Preflight sorğularına həmişə icazə ver (CORS üçün)
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Şəkillər və Videolar hamıya açıq olsun
                        .requestMatchers("/uploads/**").permitAll()

                        // Login və Qeydiyyat hamıya açıq olsun
                        .requestMatchers("/api/auth/**").permitAll()

                        // *** DİQQƏT: Ana səhifə üçün lazım olan datalar (Token tələb etməməlidir) ***
                        .requestMatchers(HttpMethod.GET, "/admin/works/getAllWorks").permitAll()
                        .requestMatchers(HttpMethod.GET, "/admin/services/getAll").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/about/getAbout").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/createMessage").permitAll() // Mesaj göndərmək

                        // Swagger (Production-da bağlaya bilərsən, hələlik qalsın)
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()

                        // Digər bütün /admin sorğuları yalnız ADMIN roluna aiddir
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // Qalan hər şey üçün giriş tələb olunur
                        .anyRequest().authenticated()
                )

                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
