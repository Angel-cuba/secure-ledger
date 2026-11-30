package dev.angelaraoz.secureledger.exception;

public class BadRequestException extends RuntimeException{
    
    public BadRequestException(String messageString){
        super(messageString);        
    }
}
