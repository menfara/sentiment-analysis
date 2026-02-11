package myrzabekov.farkhat.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Конфигурация OpenAPI (Swagger) документации
 * Доступна по адресу: http://localhost:8080/swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

  @Value("${spring.application.name:sentiment-analysis}")
  private String applicationName;

  @Bean
  public OpenAPI customOpenAPI() {
    return new OpenAPI()
        .info(apiInfo())
        .servers(serverList());
  }

  /**
   * Метаданные API
   */
  private Info apiInfo() {
    return new Info()
        .title("News Sentiment Analysis API")
        .version("1.0.0")
        .description(
            """
            REST API для системы анализа тональности новостей.
            
            **Основные возможности:**
            - Автоматический сбор новостей из внешних источников
            - Анализ тональности текста (позитивный, негативный, нейтральный)
            - Статистика и аналитика по новостям
            - Асинхронная обработка через Apache Kafka
            
            **Технологии:**
            - Spring Boot 3.x
            - PostgreSQL
            - Apache Kafka
            - Stanford NLP
            """)
        .contact(apiContact())
        .license(apiLicense());
  }

  /**
   * Контактная информация
   */
  private Contact apiContact() {
    return new Contact()
        .name("Farkhat Myrzabekov")
        .email("fmyrzabekov@example.com")
        .url("https://github.com/fmyrzabekov");
  }

  /**
   * Информация о лицензии
   */
  private License apiLicense() {
    return new License()
        .name("MIT License")
        .url("https://opensource.org/licenses/MIT");
  }

  /**
   * Список серверов API
   */
  private List<Server> serverList() {
    Server localServer = new Server()
        .url("http://localhost:8080")
        .description("Local Development Server");

    Server productionServer = new Server()
        .url("https://api.sentiment-analysis.com")
        .description("Production Server");

    return List.of(localServer, productionServer);
  }
}
