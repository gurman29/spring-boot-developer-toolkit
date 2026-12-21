package io.github.gurman29.toolkit.autoconfigure;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
@AutoConfiguration
public class ToolkitAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    ToolkitExceptionHandler toolkitExceptionHandler() {
        return new ToolkitExceptionHandler();
    }
}