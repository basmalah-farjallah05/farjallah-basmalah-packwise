package com.packwise.exception;

/** Accès à la ressource d'un autre utilisateur : traduit en HTTP 403. */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) { super(message); }
}
