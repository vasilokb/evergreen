package aston.lab.loanrequest.demo.util;

import lombok.experimental.UtilityClass;
import org.mapstruct.Named;
import java.util.Random;
import java.util.UUID;

@Named("MapperUtil")
@UtilityClass
public class MapperUtil {

    @Named("generateMainRequestId")
    public static long generateMainRequestId() {
        return System.currentTimeMillis() + new Random().nextInt(1000);
    }

    @Named("generateRequestId")
    public static UUID generateRequestId() {
        return UUID.randomUUID();
    }

}
