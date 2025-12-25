package aston.lab.authorizationserver.generator;

import java.security.SecureRandom;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class NumericResetCodeGenerationStrategy implements ResetCodeGeneratorStrategy {

    @Override
    public String generate(int length) {
        SecureRandom random = new SecureRandom();
        return IntStream.range(0, length)
                .mapToObj(i -> String.valueOf(random.nextInt(10)))
                .collect(Collectors.joining());
    }

}
