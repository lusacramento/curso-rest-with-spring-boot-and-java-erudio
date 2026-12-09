package br.com.erudio.exception.handler;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BadRequestException extends RuntimeException{

    public BadRequestException(){
        super("Bad request! Invalid parameters or malformed request.");
    }
    public BadRequestException(String message){
        super(message);
    }
}
