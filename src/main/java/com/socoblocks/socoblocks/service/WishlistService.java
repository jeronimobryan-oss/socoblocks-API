package com.socoblocks.socoblocks.service;

import com.socoblocks.socoblocks.dto.WishlistItemResponse;
import com.socoblocks.socoblocks.exception.AlreadyInWishlistException;
import com.socoblocks.socoblocks.exception.ProductNotFoundException;
import com.socoblocks.socoblocks.exception.WishlistItemNotFoundException;
import com.socoblocks.socoblocks.mapper.ProductMapper;
import com.socoblocks.socoblocks.model.AppUser;
import com.socoblocks.socoblocks.model.Product;
import com.socoblocks.socoblocks.model.WishlistItem;
import com.socoblocks.socoblocks.repository.AppUserRepository;
import com.socoblocks.socoblocks.repository.ProductRepository;
import com.socoblocks.socoblocks.repository.WishlistItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistItemRepository wishlistRepository;
    private final ProductRepository productRepository;
    private final AppUserRepository appUserRepository;
    private final ProductMapper productMapper;

    // POST /api/wishlist/{setId}
    @Transactional
    public WishlistItemResponse add(String username, Long productId) {
        // Solo sets disponibles para consulta (activos)
        Product product = productRepository.findByIdAndActiveTrue(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        if (wishlistRepository.existsByUserUsernameAndProductId(username, productId)) {
            throw new AlreadyInWishlistException(product.getName());
        }

        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        try {
            // No requiere compra previa
            WishlistItem saved = wishlistRepository.saveAndFlush(new WishlistItem(user, product));
            return toResponse(saved);
        } catch (DataIntegrityViolationException e) {
            // Dos peticiones simultáneas: la restricción única de la BD lo atrapa
            throw new AlreadyInWishlistException(product.getName());
        }
    }

    // DELETE /api/wishlist/{setId}
    @Transactional
    public void remove(String username, Long productId) {
        WishlistItem item = wishlistRepository.findByUserUsernameAndProductId(username, productId)
                .orElseThrow(() -> new WishlistItemNotFoundException(productId));
        wishlistRepository.delete(item);
    }

    // GET /api/wishlist
    @Transactional(readOnly = true)
    public List<WishlistItemResponse> list(String username) {
        return wishlistRepository.findByUserUsernameOrderByAddedAtDesc(username)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private WishlistItemResponse toResponse(WishlistItem item) {
        return new WishlistItemResponse(
                item.getId(),
                productMapper.mapEntityToDTO(item.getProduct()),
                item.getAddedAt());
    }
}