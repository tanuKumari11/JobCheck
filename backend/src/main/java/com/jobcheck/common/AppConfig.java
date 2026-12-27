package com.jobcheck.common;

import com.jobcheck.engine.ContactChecker;
import com.jobcheck.engine.RiskEngine;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.LoggingCacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableCaching
@EnableAsync
@EnableScheduling
// Adds the "Authorize" button in Swagger, where a token can be pasted
@OpenAPIDefinition(info = @Info(title = "JobCheck API", version = "1.0"),
        security = @SecurityRequirement(name = "token"))
@SecurityScheme(name = "token", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class AppConfig implements CachingConfigurer {

    /** If Redis is down, write a warning and ask the database instead. A cache must never stop the app. */
    @Override
    public CacheErrorHandler errorHandler() {
        return new LoggingCacheErrorHandler();
    }

    @Bean
    public RiskEngine riskEngine() {
        return new RiskEngine();
    }

    @Bean
    public ContactChecker contactChecker() {
        return new ContactChecker();
    }

    @Bean
    public RateLimiter rateLimiter(@Value("${app.requests-per-minute}") int limit) {
        return new RateLimiter(limit, System::currentTimeMillis);
    }
}
