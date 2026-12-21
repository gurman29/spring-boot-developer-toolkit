package io.github.gurman29.toolkit.autoconfigure;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
public class ToolkitAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    ToolkitExceptionHandler toolkitExceptionHandler() {
        return new ToolkitExceptionHandler();
    }

    @Bean
    @ConditionalOnMissingBean
    CorrelationIdFilter correlationIdFilter() {
        return new CorrelationIdFilter();
    }
}
