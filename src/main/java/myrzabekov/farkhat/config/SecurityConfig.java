package myrzabekov.farkhat.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.http.SessionCreationPolicy;

/**
 * Конфигурация Spring Security
 * Настраивает безопасность для REST API
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

  /**
   * Настройка цепочки фильтров безопасности
   * Все endpoints public (без аутентификации) для упрощения разработки
   * В production можно добавить JWT или OAuth2
   */
  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        // Отключаем CSRF так как это stateless REST API
        .csrf(AbstractHttpConfigurer::disable)
        
        // Разрешаем CORS (настройки из CorsConfig)
        .cors(cors -> cors.configure(http))
        
        // Настройка авторизации
        .authorizeHttpRequests(auth -> auth
            // Swagger / OpenAPI endpoints (должны быть первыми!)
            .requestMatchers("/swagger-ui/**", "/swagger-ui.html").permitAll()
            .requestMatchers("/v3/api-docs/**", "/v3/api-docs").permitAll()
            .requestMatchers("/swagger-resources/**").permitAll()
            .requestMatchers("/webjars/**").permitAll()
            
            // Публичные endpoints (доступны без аутентификации)
            .requestMatchers("/api/**").permitAll()           // Все API endpoints
            .requestMatchers("/actuator/**").permitAll()      // Spring Actuator
            .requestMatchers("/error").permitAll()            // Error endpoint
            
            // Все остальные запросы требуют аутентификации
            .anyRequest().authenticated()
        )
        
        // Stateless сессии (не храним состояние на сервере)
        .sessionManagement(session -> 
            session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        );

    return http.build();
  }
}
