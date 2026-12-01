package com.socoblocks.socoblocks.exception;

public class AlreadyInCollectionException extends RuntimeException {
    public AlreadyInCollectionException(String productName) {
        super("El set \"" + productName + "\" ya está marcado como adquirido en tu colección");
    }
}