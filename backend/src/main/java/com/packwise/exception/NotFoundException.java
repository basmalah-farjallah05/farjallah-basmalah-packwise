package com.packwise.exception;

/** Ressource introuvable : traduite en HTTP 404. */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) { super(message); }
}
