package aston.lab.authorizationserver.generator;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ResetCodeGenerator {

    private final ResetCodeGeneratorStrategy strategy;
    private final int resetCodeLength;

    public String generate() {
        return strategy.generate(resetCodeLength);
    }

}
