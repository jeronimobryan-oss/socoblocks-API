package com.socoblocks.socoblocks.repository;

import com.socoblocks.socoblocks.model.Cart;
import com.socoblocks.socoblocks.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {
    Optional<Cart> findByUserUsername(String username);

    // Quita el set de todos los carritos (se usa antes de eliminar un set)
    @Modifying
    @Query("DELETE FROM CartItem ci WHERE ci.product.id = :productId")
    void deleteItemsByProductId(@Param("productId") Long productId);
}
