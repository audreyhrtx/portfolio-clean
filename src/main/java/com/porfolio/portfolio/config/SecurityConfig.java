package com.porfolio.portfolio.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration)
                        throws Exception {
                return configuration.getAuthenticationManager();
        }

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
                http
                                // Le token CSRF est stocké en session et récupéré via GET /api/auth/csrf
                                // (le cookie est cross-site, le front ne peut pas le lire). Il doit être
                                // envoyé dans l'en-tête X-CSRF-TOKEN pour les requêtes admin.
                                // Le panier anonyme, le login/register et le logout n'en ont pas besoin.
                                .csrf(csrf -> csrf
                                                .csrfTokenRepository(new HttpSessionCsrfTokenRepository())
                                                .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
                                                .ignoringRequestMatchers("/api/auth/login", "/api/auth/register",
                                                                "/api/auth/logout", "/api/cart/**"))
                                .cors(Customizer.withDefaults())
                                .formLogin(AbstractHttpConfigurer::disable)
                                .httpBasic(AbstractHttpConfigurer::disable)
                                .logout(AbstractHttpConfigurer::disable)

                                // La première règle qui correspond gagne : l'ordre compte.
                                .authorizeHttpRequests(authz -> authz
                                                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                                                .requestMatchers("/error").permitAll()

                                                .requestMatchers("/api/auth/login", "/api/auth/register",
                                                                "/api/auth/logout", "/api/auth/csrf")
                                                .permitAll()
                                                .requestMatchers("/api/auth/me").authenticated()

                                                .requestMatchers("/admin/**", "/api/admin/**", "/users/**")
                                                .hasRole("ADMIN")

                                                .requestMatchers("/api/cart/**").permitAll()
                                                .requestMatchers(HttpMethod.GET, "/paints/**").permitAll()

                                                .anyRequest().authenticated())

                                .exceptionHandling(ex -> ex
                                                .authenticationEntryPoint(
                                                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)));

                return http.build();
        }
}
