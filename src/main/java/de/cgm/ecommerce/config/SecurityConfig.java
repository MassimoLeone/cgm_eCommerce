package de.cgm.ecommerce.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable());
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/health").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/**").hasAnyRole("ADMIN", "READER")
                .requestMatchers("/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**").hasAnyRole("ADMIN", "READER")
                .anyRequest().hasRole("ADMIN")
        );
        http.httpBasic(Customizer.withDefaults());
        return http.build();
    }

    // Demo-only in-memory users
    @Bean
    public UserDetailsService users(
            @Value("${app.security.username}") String adminUser,
            @Value("${app.security.password}") String adminPass,
            @Value("${app.security.readerUsername}") String readerUser,
            @Value("${app.security.readerPassword}") String readerPass
    ) {
        return new InMemoryUserDetailsManager(
                User.withUsername(adminUser).password(adminPass).roles("ADMIN").build(),
                User.withUsername(readerUser).password(readerPass).roles("READER").build()
        );
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // For demo only; swap to BCrypt in real deployments
        return NoOpPasswordEncoder.getInstance();
    }
}
