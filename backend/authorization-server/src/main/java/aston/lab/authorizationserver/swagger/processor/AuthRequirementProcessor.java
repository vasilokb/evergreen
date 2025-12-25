package aston.lab.authorizationserver.swagger.processor;

import aston.lab.authorizationserver.config.OpenApiConfig;
import aston.lab.authorizationserver.swagger.OperationProcessor;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.method.HandlerMethod;
import io.swagger.v3.oas.models.Operation;
import org.springframework.stereotype.Component;

@Component
public class AuthRequirementProcessor implements OperationProcessor {

    @Override
    public void process(Operation operation, HandlerMethod handlerMethod) {
        if (handlerMethod.getMethodAnnotation(PreAuthorize.class) == null) {
            return;
        }

        operation.addSecurityItem(new SecurityRequirement().addList(OpenApiConfig.BEARER_SCHEME));
    }

}