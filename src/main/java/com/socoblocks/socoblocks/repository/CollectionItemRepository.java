package com.socoblocks.socoblocks.repository;

import com.socoblocks.socoblocks.model.CollectionItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CollectionItemRepository extends JpaRepository<CollectionItem, Long> {
    List<CollectionItem> findByUserUsernameOrderByAcquiredAtDesc(String username);
    boolean existsByUserUsernameAndProductId(String username, Long productId);
}
