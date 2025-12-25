package aston.lab.authorizationserver.config;

import aston.lab.authorizationserver.generator.ResetCodeGenerator;
import aston.lab.authorizationserver.generator.ResetCodeGeneratorStrategy;
import aston.lab.authorizationserver.generator.NumericResetCodeGenerationStrategy;
import aston.lab.authorizationserver.validator.validation.NumericResetCodeValidationStrategy;
import aston.lab.authorizationserver.validator.validation.ResetCodeValidation;
import aston.lab.authorizationserver.validator.validation.ResetCodeValidationStrategy;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Getter
@Configuration
@RequiredArgsConstructor
public class ResetCodeConfig {

    private final ResetCodeProperties resetCodeProperties;

    @Bean
    public ResetCodeGeneratorStrategy numericCodeGenerationStrategy() {
        return new NumericResetCodeGenerationStrategy();
    }

    @Bean
    public ResetCodeGenerator codeGenerator(ResetCodeGeneratorStrategy strategy) {
        return new ResetCodeGenerator(strategy, resetCodeProperties.getLength());
    }

    @Bean
    public ResetCodeValidationStrategy numericCodeValidationStrategy() {
        return new NumericResetCodeValidationStrategy();
    }

    @Bean
    public ResetCodeValidation resetCodeValidation(ResetCodeValidationStrategy strategy) {
        return new ResetCodeValidation(strategy, resetCodeProperties.getLength());
    }

}
