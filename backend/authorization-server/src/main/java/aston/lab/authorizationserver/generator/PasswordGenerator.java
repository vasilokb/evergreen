package aston.lab.authorizationserver.generator;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@Component
public class PasswordGenerator {

    private static final Random RANDOM = new SecureRandom();
    private static final int ADDITIONAL_PASSWORD_LENGTH = 12;

    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String SPECIAL = "!@#$%^&*";
    private static final String ALL_CHARS = UPPER + LOWER + DIGITS + SPECIAL;

    public String generate() {
        List<Character> mandatoryChars = Stream.of(
                getRandomChar(UPPER),
                getRandomChar(LOWER),
                getRandomChar(DIGITS),
                getRandomChar(SPECIAL)
        ).toList();

        List<Character> additionalChars = IntStream
                .range(0, ADDITIONAL_PASSWORD_LENGTH)
                .mapToObj(i -> getRandomChar(ALL_CHARS))
                .toList();

        List<Character> passwordChars = Stream
                .concat(mandatoryChars.stream(), additionalChars.stream())
                .collect(Collectors.toCollection(ArrayList::new));

        Collections.shuffle(passwordChars, RANDOM);

        return passwordChars.stream()
                .map(String::valueOf)
                .collect(Collectors.joining());
    }

    private char getRandomChar(String pool) {
        return pool.charAt(RANDOM.nextInt(pool.length()));
    }

}
