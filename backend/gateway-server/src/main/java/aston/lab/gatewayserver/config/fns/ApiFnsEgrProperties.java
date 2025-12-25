package aston.lab.gatewayserver.config.fns;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "api-fns")
public record ApiFnsEgrProperties(

        String key,
        String egrUrl
) {

}
