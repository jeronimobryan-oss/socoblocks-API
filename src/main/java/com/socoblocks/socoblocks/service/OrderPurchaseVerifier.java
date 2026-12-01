package com.socoblocks.socoblocks.service;

import org.springframework.stereotype.Service;

@Service
public class OrderPurchaseVerifier implements PurchaseVerifier {

    @Override
    public boolean hasPurchased(String username, Long productId) {
        //Mientras no existan los modulos de ordenes, ningun set ppodra marcase como adquitrido

        return false;
    }
}