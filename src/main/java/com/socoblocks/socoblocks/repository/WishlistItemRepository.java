package com.socoblocks.socoblocks.repository;

import com.socoblocks.socoblocks.model.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {
    List<WishlistItem> findByUserUsernameOrderByAddedAtDesc(String username);
    Optional<WishlistItem> findByUserUsernameAndProductId(String username, Long productId);
    boolean existsByUserUsernameAndProductId(String username, Long productId);
}
