package com.socoblocks.socoblocks.exception;

public class AlreadyInWishlistException extends RuntimeException {
    public AlreadyInWishlistException(String productName) {
        super("El set \"" + productName + "\" ya está en tu wishlist");
    }
}