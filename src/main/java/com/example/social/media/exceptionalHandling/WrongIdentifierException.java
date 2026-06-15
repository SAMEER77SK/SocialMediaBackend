package com.example.social.media.exceptionalHandling;

public class WrongIdentifierException extends RuntimeException {
    public WrongIdentifierException(String message) {
        super(message);
    }

}
