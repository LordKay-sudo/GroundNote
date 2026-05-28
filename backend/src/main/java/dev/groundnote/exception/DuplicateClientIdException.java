package dev.groundnote.exception;

public class DuplicateClientIdException extends RuntimeException {

    public DuplicateClientIdException(String clientId) {
        super("Note with clientId already exists: " + clientId);
    }
}
