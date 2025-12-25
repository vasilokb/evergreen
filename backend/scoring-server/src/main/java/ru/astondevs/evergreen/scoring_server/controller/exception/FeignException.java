package ru.astondevs.evergreen.scoring_server.controller.exception;

public class FeignException extends RuntimeException {

    public FeignException(String message) {
        super(message);
    }

}
