package com.example.cinechord.Config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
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
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

import static java.nio.file.attribute.AclEntryPermission.DELETE;
import static javax.swing.text.html.FormSubmitEvent.MethodType.POST;
import static org.aspectj.apache.bcel.Constants.PUSH;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserDetailsService userDetailsService;
    private final JwtAuthenticationFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        // 1. PUBLIC AND PROXY-STRIPPED ENDPOINTS (Hər kəs üçün açıq)

                        // CORS pre-flight sorğuları üçün
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Fayllar (FileController: /uploads)
                        .requestMatchers("/uploads/**").permitAll()

                        // Auth (AuthController: /api/auth)
                        .requestMatchers("/api/auth/**").permitAll()

                        // Public API-lər (PublicApiController: /api)
                        // Qeyd: Bu yollarda /api prefiksi qalır, çünki PublicApiController-də @RequestMapping("/api") var.
                        .requestMatchers(HttpMethod.GET, "/api/works/**").permitAll()
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/static/**",
                                "/css/**",
                                "/js/**",
                                "/photos/**",
                                "/images/**",
                                "/admin.css",
                                "/admin.html",
                                "/admin.js",
                                "/favicon.ico"
                        ).permitAll()
                        .requestMatchers("/api/r2/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/archive/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/feature/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/service/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/about/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/createMessage").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/backstage/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/about/getAbout").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/home-slides/**").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/prometheus").permitAll()
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/error"
                        ).permitAll()




                        // Bütün /admin yolları üçün giriş (token) tələb olunur.
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // Qalan hər şey üçün giriş tələb olunur
                        .anyRequest().authenticated()
                )

                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // ✅ Bütün domain-ləri əlavə edin
        configuration.setAllowedOrigins(List.of(
                "https://cinechord.az",
                "https://www.cinechord.az",
                "https://cinechord.vercel.app",
                "https://cinechord-admin-production.up.railway.app", // Backend özü
                "http://localhost:3000",
                "http://localhost:5500",
                "http://localhost:8080",
                "http://127.0.0.1:5500"
        ));

        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setExposedHeaders(List.of("Content-Length", "Content-Range", "Content-Type", "Authorization"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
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
