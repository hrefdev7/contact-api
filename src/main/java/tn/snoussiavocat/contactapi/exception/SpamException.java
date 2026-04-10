package tn.snoussiavocat.contactapi.exception;


public class SpamException extends RuntimeException {
    public SpamException(String message) {
        super(message);
    }
}