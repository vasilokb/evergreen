package aston.lab.authorizationserver.swagger.processor;

import aston.lab.authorizationserver.swagger.OperationProcessor;
import io.swagger.v3.oas.models.Operation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import java.util.Optional;

@Component
public class AuthDescriptionEnhancerProcessor implements OperationProcessor {

    @Override
    public void process(Operation operation, HandlerMethod handlerMethod) {
        PreAuthorize preAuthorize = handlerMethod.getMethodAnnotation(PreAuthorize.class);

        if (preAuthorize == null) {
            return;
        }

        String securityInfo = "**Требование безопасности:** " + preAuthorize.value();
        operation.setDescription(Optional.ofNullable(operation.getDescription())
                .map(desc -> desc + "\n\n" + securityInfo)
                .orElse(securityInfo));
    }

}