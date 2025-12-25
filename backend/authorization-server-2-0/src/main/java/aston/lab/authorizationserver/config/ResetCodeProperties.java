package aston.lab.authorizationserver.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "reset-code")
@Getter
@Setter
public class ResetCodeProperties {

    private long expiration;
    private int length;

}
