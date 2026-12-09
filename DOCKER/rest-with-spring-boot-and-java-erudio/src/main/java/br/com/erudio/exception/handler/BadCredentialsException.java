package br.com.erudio.exception.handler;

public class BadCredentialsException extends RuntimeException{
    public BadCredentialsException(){
        super("Unsupported file extension!");
    }
    public BadCredentialsException(String message){
        super(message);
    }
}
