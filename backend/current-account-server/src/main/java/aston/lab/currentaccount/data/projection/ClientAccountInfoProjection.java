package aston.lab.currentaccount.data.projection;

import java.util.UUID;

public interface ClientAccountInfoProjection {
    UUID getClientId();
    String getBic();
    String getSwiftCode();

}
