package com.socoblocks.socoblocks.service;

import com.socoblocks.socoblocks.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderPurchaseVerifier implements PurchaseVerifier {

    private final OrderRepository orderRepository;

    @Override
    public boolean hasPurchased(String username, Long productId) {
        // Toda orden se crea en el checkout, así que cualquier orden del usuario con el set cuenta como compra
        return orderRepository.existsByBuyerUsernameAndItemsProductId(username, productId);
    }
}
