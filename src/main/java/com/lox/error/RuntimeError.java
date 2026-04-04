package com.lox.error;

import com.lox.scanner.Token;

public class RuntimeError extends RuntimeException{
    public final Token token;
    public RuntimeError(Token token, String message){
        super(message);
        this.token = token;
    }
}
