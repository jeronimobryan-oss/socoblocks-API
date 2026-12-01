package com.socoblocks.socoblocks.exception;

public class EmptyCartException extends RuntimeException {
    public EmptyCartException() {
        super("Tu carrito está vacío");
    }
}