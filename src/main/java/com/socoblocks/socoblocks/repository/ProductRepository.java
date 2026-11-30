package com.socoblocks.socoblocks.repository;

import com.socoblocks.socoblocks.model.Category;
import com.socoblocks.socoblocks.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Regresar todos los productos activos
    List<Product> findByActiveTrue();

    @Query("""
        SELECT p FROM Product p
        WHERE p.active = true
          AND (LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%'))
            OR LOWER(p.description) LIKE LOWER(CONCAT('%', :q, '%')))
        """)
    List<Product> searchActive(@Param("q") String q);

    // RF-006: filtros combinables. Si un parámetro es null, COALESCE compara la columna consigo misma
    @Query("""
        SELECT p FROM Product p
        WHERE p.active = true
          AND p.category = COALESCE(:category, p.category)
          AND p.price >= COALESCE(:minPrice, p.price)
          AND p.price <= COALESCE(:maxPrice, p.price)
          AND p.stock BETWEEN :minStock AND :maxStock
        """)
    List<Product> filterActive(@Param("category") Category category,
                               @Param("minPrice") BigDecimal minPrice,
                               @Param("maxPrice") BigDecimal maxPrice,
                               @Param("minStock") int minStock,
                               @Param("maxStock") int maxStock);

    // Buscar producto Activo por ID
    Optional<Product> findByIdAndActiveTrue(Long id);

    // Todos los sets de un vendedor (activos e inactivos)
    List<Product> findBySellerUsername(String username);

    // Un set SOLO si pertenece al vendedor
    Optional<Product> findByIdAndSellerUsername(Long id, String username);

    // RF-023: sets del vendedor con stock menor o igual al umbral
    List<Product> findBySellerUsernameAndStockLessThanEqual(String username, int threshold);

    // RF-014: descuenta SOLO si alcanza el stock. Devuelve 1 si descontó, 0 si no alcanzó
    @Modifying
    @Query("UPDATE Product p SET p.stock = p.stock - :quantity WHERE p.id = :id AND p.stock >= :quantity")
    int discountStock(@Param("id") Long id, @Param("quantity") int quantity);

    // Stock real en la base de datos (no el del objeto que ya está en memoria)
    @Query("SELECT p.stock FROM Product p WHERE p.id = :id")
    int findStockById(@Param("id") Long id);
}