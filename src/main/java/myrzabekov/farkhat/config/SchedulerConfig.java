package myrzabekov.farkhat.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

/**
 * Конфигурация для планировщика задач (Scheduler)
 * Включает поддержку @Scheduled аннотаций
 */
@Configuration
@EnableScheduling
public class SchedulerConfig {

  /**
   * Настройка пула потоков для планировщика
   * Позволяет выполнять несколько scheduled задач параллельно
   */
  @Bean
  public ThreadPoolTaskScheduler taskScheduler() {
    ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
    
    // Размер пула потоков
    scheduler.setPoolSize(5);
    
    // Префикс имени потоков для удобства отладки
    scheduler.setThreadNamePrefix("scheduler-");
    
    // Ожидать завершения задач при shutdown
    scheduler.setWaitForTasksToCompleteOnShutdown(true);
    
    // Время ожидания завершения задач (в секундах)
    scheduler.setAwaitTerminationSeconds(60);
    
    // Инициализация
    scheduler.initialize();
    
    return scheduler;
  }
}
