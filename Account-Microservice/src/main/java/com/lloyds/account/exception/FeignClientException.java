package com.lloyds.account.exception;

public class FeignClientException extends RuntimeException{
    public FeignClientException(String message){
        super(message);
    }
}
