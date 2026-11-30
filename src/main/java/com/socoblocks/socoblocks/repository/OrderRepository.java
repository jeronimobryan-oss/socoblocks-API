package com.socoblocks.socoblocks.repository;

import com.socoblocks.socoblocks.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    // Ordenes del usuario que solicita
    List<Order> findByBuyerUsernameOrderByCreatedAtDesc(String username);

    // Una orden SOLO si es del usuario (si es ajena → 404)
    Optional<Order> findByIdAndBuyerUsername(Long id, String username);

    boolean existsByItemsProductId(Long id);
}