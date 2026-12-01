package com.socoblocks.socoblocks.exception;

public class WishlistItemNotFoundException extends RuntimeException {
    public WishlistItemNotFoundException(Long productId) {
        super("El set con id " + productId + " no está en tu wishlist");
    }
}