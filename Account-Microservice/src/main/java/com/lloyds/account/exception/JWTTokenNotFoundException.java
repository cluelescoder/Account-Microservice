package com.lloyds.account.exception;

public class JWTTokenNotFoundException extends RuntimeException{
    public JWTTokenNotFoundException(String message){
        super(message);
    }
}
