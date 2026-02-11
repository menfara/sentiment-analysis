package myrzabekov.farkhat.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Конфигурация CORS (Cross-Origin Resource Sharing)
 * Разрешает доступ к API из браузеров с других доменов
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

  @Value("${cors.allowed-origins:http://localhost:3000,http://localhost:8080}")
  private String[] allowedOrigins;

  @Value("${cors.max-age:3600}")
  private Long maxAge;

  /**
   * Настройка CORS для всех endpoints
   */
  @Override
  public void addCorsMappings(CorsRegistry registry) {
    registry
        .addMapping("/api/**") // Применяется ко всем /api/* endpoints
        .allowedOrigins(allowedOrigins) // Разрешенные домены
        .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS") // Разрешенные HTTP методы
        .allowedHeaders("*") // Разрешить все заголовки
        .allowCredentials(true) // Разрешить отправку cookies
        .maxAge(maxAge); // Кэширование preflight запросов (в секундах)
  }
}
