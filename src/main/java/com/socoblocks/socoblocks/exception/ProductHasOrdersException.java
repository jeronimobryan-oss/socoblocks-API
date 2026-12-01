package com.socoblocks.socoblocks.exception;

public class ProductHasOrdersException extends RuntimeException {
    public ProductHasOrdersException(Long id) {
        super("El set " + id + " tiene órdenes asociadas y no se puede eliminar. Puedes desactivarlo.");
    }
}
