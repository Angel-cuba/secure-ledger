package dev.angelaraoz.secureledger.exception;

public class DuplicateUsernameException extends RuntimeException{
    
    public DuplicateUsernameException() {
        super("Username already exists");
    }
}
