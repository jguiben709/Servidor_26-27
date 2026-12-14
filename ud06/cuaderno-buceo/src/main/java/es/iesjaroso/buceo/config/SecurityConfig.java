package es.iesjaroso.buceo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuración de Spring Security.
 *
 * El UserDetailsService (UsuarioDetailsService) y el PasswordEncoder son beans:
 * Spring Boot los detecta y monta con ellos el AuthenticationManager, así que
 * aquí no hace falta declararlo.
 */
@Configuration
@EnableMethodSecurity // activa @PreAuthorize en controladores y servicios
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 1. Autorización por URL: la primera regla que encaja gana, por eso lo general va al final
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/registro", "/acceso-denegado", "/error").permitAll()
                .requestMatchers("/css/**", "/img/**", "/favicon.ico").permitAll()
                .requestMatchers("/h2-console/**").permitAll()   // solo en desarrollo
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )

            // 2. Login con formulario propio (plantilla login.html)
            .formLogin(form -> form
                .loginPage("/login")                       // GET: muestra el formulario
                .loginProcessingUrl("/login")              // POST: lo procesa Spring Security, no un controlador
                .defaultSuccessUrl("/inmersiones", false)  // si venía de una URL protegida, vuelve a ella
                .failureUrl("/login?error")
                .permitAll()
            )

            // 3. Logout: invalida la sesión y borra la cookie JSESSIONID
            .logout(logout -> logout
                .logoutUrl("/logout")                      // solo por POST (con token CSRF)
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )

            // 4. Sesión: al autenticarse se cambia el id de sesión (protección contra fijación de sesión)
            .sessionManagement(session -> session
                .sessionFixation(fixation -> fixation.changeSessionId())
                .invalidSessionUrl("/login?expirada")
            )

            // 5. Usuario autenticado pero sin permiso -> página propia en vez del 403 genérico
            .exceptionHandling(ex -> ex.accessDeniedPage("/acceso-denegado"))

            // 6. CSRF activo para toda la aplicación salvo la consola H2 (que no envía el token)
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))

            // 7. La consola H2 se pinta dentro de <frame>: permitimos frames del mismo origen
            .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin));

        return http.build();
    }

    /** BCrypt: hash lento y con sal aleatoria. Nunca guardar la contraseña en claro ni con MD5/SHA. */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
