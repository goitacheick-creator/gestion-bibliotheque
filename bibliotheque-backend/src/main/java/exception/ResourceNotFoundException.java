package com.suptechnology.bibliotheque.exception;

/**
 * Exception déclenchée lorsqu'une ressource demandée
 * n'existe pas dans la base de données.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}