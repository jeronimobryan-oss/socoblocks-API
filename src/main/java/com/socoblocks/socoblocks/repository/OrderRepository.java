package com.socoblocks.socoblocks.repository;

import com.socoblocks.socoblocks.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    // Ordenes del usuario que solicita
    List<Order> findByBuyerUsernameOrderByCreatedAtDesc(String username);

    // Una orden SOLO si es del usuario (si es ajena → 404)
    Optional<Order> findByIdAndBuyerUsername(Long id, String username);

    boolean existsByItemsProductId(Long id);

    // Ordenes con al menos un set del vendedor. Trae TODAS sus líneas en una sola consulta;
    // las ajenas se descartan al mapear (no aquí, para no dejar Order.items incompleta)
    @Query("""
            SELECT DISTINCT o FROM Order o
            JOIN FETCH o.buyer
            JOIN FETCH o.items i
            JOIN FETCH i.product p
            LEFT JOIN FETCH p.seller
            WHERE EXISTS (
                SELECT own.id FROM OrderItem own
                WHERE own.order = o AND own.product.seller.username = :username)
            ORDER BY o.createdAt DESC
            """)
    List<Order> findAllContainingSellerProducts(@Param("username") String username);

    // ¿El usuario compró alguna vez este set?
    boolean existsByBuyerUsernameAndItemsProductId(String username, Long productId);
}