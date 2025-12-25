package aston.lab.authorizationserver.swagger;

import org.springframework.web.method.HandlerMethod;
import io.swagger.v3.oas.models.Operation;

public interface OperationProcessor {

    void process(Operation operation, HandlerMethod handlerMethod);

}