package aston.lab.authorizationserver.factory;

import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.stereotype.Component;

@Component
public class SecuritySchemeFactory {

    public SecurityScheme createBearerSecurityScheme() {
        return new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .in(SecurityScheme.In.HEADER)
                .scheme("bearer")
                .bearerFormat("JWT");
    }

}
