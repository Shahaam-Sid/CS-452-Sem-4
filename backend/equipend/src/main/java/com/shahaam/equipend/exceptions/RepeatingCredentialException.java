package com.shahaam.equipend.exceptions;

public class RepeatingCredentialException extends RuntimeException {
    public RepeatingCredentialException(String credential) {
        super("New " + credential + " cannot be same as current");
    }
}
