package com.socoblocks.socoblocks.service;

import com.socoblocks.socoblocks.dto.ProductRequest;
import com.socoblocks.socoblocks.dto.ProductResponse;
import com.socoblocks.socoblocks.dto.UpdateActiveRequest;
import com.socoblocks.socoblocks.dto.UpdateStockRequest;
import com.socoblocks.socoblocks.exception.ProductHasOrdersException;
import com.socoblocks.socoblocks.exception.ProductNotFoundException;
import com.socoblocks.socoblocks.mapper.BaseMapper;
import com.socoblocks.socoblocks.model.AppUser;
import com.socoblocks.socoblocks.model.Product;
import com.socoblocks.socoblocks.repository.AppUserRepository;
import com.socoblocks.socoblocks.repository.CartRepository;
import com.socoblocks.socoblocks.repository.OrderRepository;
import com.socoblocks.socoblocks.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SellerService {
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final AppUserRepository appUserRepository;
    private final CartRepository cartRepository;
    private final BaseMapper<Product, ProductResponse> mapper;

    @Value("${app.inventory.low-stock-threshold:5}")
    private int lowStockThreshold;

    // GET /api/vendedor/sets
    public List<ProductResponse> setsList(String username) {
        return productRepository.findBySellerUsername(username)
                .stream()
                .map(mapper::mapEntityToDTO)
                .toList();
    }

    // Busca el set SOLO dentro de los sets del vendedor
    private Product findOwnOrThrow(String username, Long id) {
        return productRepository.findByIdAndSellerUsername(id, username)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public ProductResponse createSet(String username, ProductRequest request) {
        AppUser seller = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // Un set nuevo nace activo
        Product product = new Product(
                request.name().trim(),
                request.price(),
                request.stock(),
                request.description().trim(),
                request.imageUrl().trim(),
                request.pieceCount(),
                true,
                request.category());
        product.setSeller(seller);

        return mapper.mapEntityToDTO(productRepository.save(product));
    }

    // PUT /api/vendedor/sets/{id}
    public ProductResponse update(String username, Long id, ProductRequest request) {
        Product product = findOwnOrThrow(username, id);

        product.setName(request.name().trim());
        product.setDescription(request.description().trim());
        product.setPrice(request.price());
        product.setPieceCount(request.pieceCount());
        product.setImageUrl(request.imageUrl().trim());
        product.setCategory(request.category());
        product.setStock(request.stock());
        // 'active' y 'seller' NO se tocan aquí

        return mapper.mapEntityToDTO(product);
    }

    // PATCH /api/vendedor/sets/{id}/estado
    public ProductResponse changeActive(String username, Long id, UpdateActiveRequest request) {
        Product product = findOwnOrThrow(username, id);
        product.setActive(request.active());
        return mapper.mapEntityToDTO(product);
    }

    // PATCH /api/vendedor/sets/{id}/stock
    public ProductResponse updateStock(String username, Long id, UpdateStockRequest request) {
        Product product = findOwnOrThrow(username, id);
        product.setStock(request.stock());
        return mapper.mapEntityToDTO(product);
    }

    // DELETE /api/vendedor/sets/{id}
    public void delete(String username, Long id) {
        Product product = findOwnOrThrow(username, id);


        if (orderRepository.existsByItemsProductId(id)) {
            throw new ProductHasOrdersException(id);
        }

        cartRepository.deleteItemsByProductId(id);
        productRepository.delete(product);
    }

    // GET /api/vendedor/sets/bajo-inventario
    public List<ProductResponse> lowStock(String username) {
        return productRepository.findBySellerUsernameAndStockLessThanEqual(username, lowStockThreshold)
                .stream()
                .map(mapper::mapEntityToDTO)
                .toList();
    }
}
