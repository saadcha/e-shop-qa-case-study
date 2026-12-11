package com.eshop.exception;

/**
 * Levee quand une regle metier n'est pas respectee (panier vide, email deja
 * utilise...).
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
