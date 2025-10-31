package com.aurionpro.test.config;

import static org.springframework.security.config.http.SessionCreationPolicy.STATELESS;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import com.aurionpro.test.security.JwtAuthenticationEntryPoint;
import com.aurionpro.test.security.JwtAuthenticationFilter;

@Configuration
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private JwtAuthenticationEntryPoint authenticationEntryPoint;

    // Password encoder
    @Bean
    static PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Authentication manager
    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

//    // CORS configuration
//    @Bean
//    public CorsFilter corsFilter() {
//        CorsConfiguration config = new CorsConfiguration();
//        config.setAllowCredentials(true);
//        config.setAllowedOrigins(List.of("http://localhost:4200")); // Angular frontend
//        config.setAllowedHeaders(List.of("*"));
//        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
//
//        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
//        source.registerCorsConfiguration("/**", config);
//
//        return new CorsFilter(source);
//    }
    @Bean
    public org.springframework.web.cors.CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.setAllowedOrigins(List.of("http://localhost:4200"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    // Security filter chain
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/api/auth/register",
                    "/api/auth/login",
                    "/api/auth/login-employee",
                    "api/auth/login-client",
                    "api/auth/login-vendor",
                    "/api/organizations/kyc",
                    "/swagger-ui/**",
                    "/v3/api-docs/**"
                ).permitAll()
//                .requestMatchers("/api/slips/my").hasRole("EMPLOYEE")
//                .requestMatchers("/api/slips/employee/**").hasAnyRole("ORG_ADMIN", "BANK_ADMIN")
//                .requestMatchers("/api/clients/**").hasAnyRole("CLIENT","ORG_ADMIN")
//                .requestMatchers("/api/projects/**").hasAnyRole("CLIENT", "ORG_ADMIN")
//                .requestMatchers("/api/payments/**").hasAnyRole("CLIENT", "ORG_ADMIN","BANK_ADMIN","VENDOR")
//                .requestMatchers("/api/vendors/**").hasAnyRole("VENDOR","ORG_ADMIN","BANK_ADMIN")
//                .requestMatchers("/api/projects/vendor/**").hasAnyRole("VENDOR","ORG_ADMIN","BANK_ADMIN")
//                .requestMatchers("/api/payments/vendor/create").hasRole("VENDOR")
//                .requestMatchers("/api/payments/vendor/**").hasAnyRole("VENDOR", "ORG_ADMIN")
//                .requestMatchers("/api/payments/vendor/approve/**").hasRole("BANK_ADMIN")
//                .requestMatchers("/api/payments/vendor/reject/**").hasRole("BANK_ADMIN")
//               // .requestMatchers("api/payroll/pending").hasRole("BANK_ADMIN")
                
                .requestMatchers("/api/slips/my").hasRole("EMPLOYEE")
               // .requestMatchers("/api/admin/employees/**").hasRole("BANK_ADMIN")
                .requestMatchers("/api/payments/vendor/create").hasRole("VENDOR")
                .requestMatchers("/api/payments/vendor/approve/**").hasRole("BANK_ADMIN")
                .requestMatchers("/api/payments/vendor/reject/**").hasRole("BANK_ADMIN")
                
                // --- BROADER ROLE-BASED ENDPOINTS ---
                .requestMatchers("/api/projects/vendor/**").hasAnyRole("VENDOR", "ORG_ADMIN", "BANK_ADMIN") // Specific projects path
                .requestMatchers("/api/projects/**").hasAnyRole("CLIENT", "ORG_ADMIN") // General projects path
                
                .requestMatchers("/api/payments/**").hasAnyRole("CLIENT", "ORG_ADMIN", "BANK_ADMIN", "VENDOR")
                .requestMatchers("/api/vendors/**").hasAnyRole("VENDOR", "ORG_ADMIN", "BANK_ADMIN")
                .requestMatchers("/api/clients/**").hasAnyRole("CLIENT", "ORG_ADMIN")
                .requestMatchers("/api/slips/employee/**").hasAnyRole("ORG_ADMIN", "BANK_ADMIN")
                .anyRequest().authenticated()
            )
            .exceptionHandling(ex -> ex.authenticationEntryPoint(authenticationEntryPoint))
            .sessionManagement(session -> session.sessionCreationPolicy(STATELESS));

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
