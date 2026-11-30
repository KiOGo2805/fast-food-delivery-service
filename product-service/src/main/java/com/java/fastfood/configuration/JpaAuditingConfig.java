package com.java.fastfood.configuration;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@ConditionalOnProperty(
        name = "org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTestContextBootstrapper",
        havingValue = "false",
        matchIfMissing = true
)
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
public class JpaAuditingConfig {
}