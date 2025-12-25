package aston.lab.authorizationserver.generator;

public interface ResetCodeGeneratorStrategy {

    String generate(int resetCodeLength);

}