package com.socoblocks.socoblocks.service;

import com.socoblocks.socoblocks.dto.CollectionItemResponse;
import com.socoblocks.socoblocks.exception.AlreadyInCollectionException;
import com.socoblocks.socoblocks.exception.ProductNotFoundException;
import com.socoblocks.socoblocks.exception.PurchaseRequiredException;
import com.socoblocks.socoblocks.mapper.ProductMapper;
import com.socoblocks.socoblocks.model.AppUser;
import com.socoblocks.socoblocks.model.CollectionItem;
import com.socoblocks.socoblocks.model.Product;
import com.socoblocks.socoblocks.repository.AppUserRepository;
import com.socoblocks.socoblocks.repository.CollectionItemRepository;
import com.socoblocks.socoblocks.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CollectionService {

    private final CollectionItemRepository collectionRepository;
    private final ProductRepository productRepository;
    private final AppUserRepository appUserRepository;
    private final PurchaseVerifier purchaseVerifier;
    private final ProductMapper productMapper;

    // POST /api/coleccion/{setId}
    @Transactional
    public CollectionItemResponse markAsAcquired(String username, Long productId) {
        // Se usa findById (no solo activos): un set comprado pudo desactivarse después
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        if (collectionRepository.existsByUserUsernameAndProductId(username, productId)) {
            throw new AlreadyInCollectionException(product.getName());
        }

        // Regla de negocio: debe existir una compra del set asociada al comprador
        if (!purchaseVerifier.hasPurchased(username, productId)) {
            throw new PurchaseRequiredException(product.getName());
        }

        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        try {
            CollectionItem saved = collectionRepository.saveAndFlush(new CollectionItem(user, product));
            return toResponse(saved);
        } catch (DataIntegrityViolationException e) {
            throw new AlreadyInCollectionException(product.getName());
        }
    }

    // GET /api/coleccion
    @Transactional(readOnly = true)
    public List<CollectionItemResponse> list(String username) {
        return collectionRepository.findByUserUsernameOrderByAcquiredAtDesc(username)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private CollectionItemResponse toResponse(CollectionItem item) {
        return new CollectionItemResponse(
                item.getId(),
                productMapper.mapEntityToDTO(item.getProduct()),
                item.getAcquiredAt());
    }
}