package aston.lab.authorizationserver.swagger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import io.swagger.v3.oas.models.Operation;
import java.util.List;

@Component
public class OperationHandler {

    private final List<OperationProcessor> processors;

    @Autowired
    public OperationHandler(List<OperationProcessor> processors) {
        this.processors = processors;
    }

    public void handle(Operation operation, HandlerMethod handlerMethod) {
        processors.forEach(processor -> processor.process(operation, handlerMethod));
    }

}
