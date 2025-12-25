package aston.lab.authorizationserver.config;

import aston.lab.authorizationserver.factory.SecuritySchemeFactory;
import aston.lab.authorizationserver.swagger.OperationHandler;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.method.HandlerMethod;

import java.util.ArrayList;

@Configuration
public class OpenApiConfig {

    public final static String BEARER_SCHEME = "Bearer";

    public OpenApiConfig(MappingJackson2HttpMessageConverter converter) {
        var supportedMediaTypes = new ArrayList<>(converter.getSupportedMediaTypes());
        supportedMediaTypes.add(new MediaType("application", "octet-stream"));
        converter.setSupportedMediaTypes(supportedMediaTypes);
    }

    @Bean
    public OpenAPI customOpenAPI(SecuritySchemeFactory securitySchemeFactory) {
        return new OpenAPI()
                .info(new Info().title("API Documentation").version("1.0"))
                .components(new Components()
                        .addSecuritySchemes(BEARER_SCHEME, securitySchemeFactory.createBearerSecurityScheme())
                );
    }

    @Bean
    public OperationCustomizer customizeOperation(OperationHandler operationHandler) {
        return (Operation operation, HandlerMethod handlerMethod) -> {
            operationHandler.handle(operation, handlerMethod);
            return operation;
        };
    }

}