package com.projeto.sol_de_verao.exception;

public class RequiredObjectNullException extends RuntimeException {
    public RequiredObjectNullException(String message) {
        super(message);
    }

    public RequiredObjectNullException() {
        super("it is not allowed to persist a null objects");
    }
}
