package ru.astondevs.evergreen.scoring_server.config;

import feign.Logger;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.astondevs.evergreen.scoring_server.exception.BkiConnectionException;

@Configuration
public class FeignConfig {

    @Bean
    public okhttp3.OkHttpClient okHttpClient() {
        return new okhttp3.OkHttpClient.Builder()
                .build();
    }

    @Bean
    public ErrorDecoder errorDecoder() {
        return (methodKey, response) -> {
            if (response.status() >= 500) {
                return new BkiConnectionException("Ошибка сервера БКИ: " + response.status());
            }
            return new RuntimeException("Ошибка при вызове API БКИ");
        };
    }

    @Bean
    Logger.Level feignLoggerLevel() {
        return Logger.Level.NONE;
    }

}
