package com.eshop.exception;

/**
 * Levee quand une ressource demandee n'existe pas (produit, commande...).
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
