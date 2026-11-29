package com.socoblocks.socoblocks.exception;

public class PurchaseRequiredException extends RuntimeException {
    public PurchaseRequiredException(String productName) {
        super("No puedes marcar \"" + productName + "\" como adquirido porque no tienes una compra registrada de este set");
    }
}