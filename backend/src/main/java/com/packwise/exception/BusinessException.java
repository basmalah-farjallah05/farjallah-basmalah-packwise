package com.packwise.exception;

/** Règle métier non respectée (email déjà utilisé, poids max dépassé...) : HTTP 400 ou 409. */
public class BusinessException extends RuntimeException {
    private final int status;

    public BusinessException(String message) { this(400, message); }

    public BusinessException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() { return status; }
}
