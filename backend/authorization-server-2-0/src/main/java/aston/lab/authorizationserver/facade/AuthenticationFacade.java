package aston.lab.authorizationserver.facade;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.function.Supplier;

@Component
public class AuthenticationFacade {

    private final Supplier<Authentication> authenticationSupplier;

    public AuthenticationFacade() {
        this(() -> SecurityContextHolder.getContext().getAuthentication());
    }

    public AuthenticationFacade(Supplier<Authentication> authenticationSupplier) {
        this.authenticationSupplier = authenticationSupplier;
    }

    public UUID getEmployeeId() {
        return UUID.fromString(getAuthentication().getName());
    }

    public UUID getJWTId() {
        return UUID.fromString(getAuthentication().getCredentials().toString());
    }

    public Authentication getAuthentication() {
        return authenticationSupplier.get();
    }

}
