package aston.lab.authorizationserver.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import org.bouncycastle.crypto.params.Argon2Parameters;

@Component
@ConfigurationProperties(prefix = "argon2-hash")
@Getter
@Setter
public class Argon2Properties {

    private String type;
    private int memory;
    private int iterations;
    private int parallelism;
    private int hashLength;
    private int saltLength;

    public int getArgonType() {
        return switch (type.toLowerCase()) {
            case "i" -> Argon2Parameters.ARGON2_i;
            case "d" -> Argon2Parameters.ARGON2_d;
            case "id" -> Argon2Parameters.ARGON2_id;
            default -> throw new IllegalArgumentException("Invalid Argon2 type: " + type);
        };
    }

}
