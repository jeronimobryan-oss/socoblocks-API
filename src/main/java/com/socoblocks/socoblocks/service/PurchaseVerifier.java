package com.socoblocks.socoblocks.service;

public interface PurchaseVerifier {
    // true si el usuario tiene al menos una compra del set.
    boolean hasPurchased(String username, Long productId);
}