package com.socoblocks.socoblocks.service;

import com.socoblocks.socoblocks.dto.ProductResponse;
import com.socoblocks.socoblocks.exception.ProductNotFoundException;
import com.socoblocks.socoblocks.mapper.BaseMapper;
import com.socoblocks.socoblocks.model.Category;
import com.socoblocks.socoblocks.model.Product;
import com.socoblocks.socoblocks.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CatalogService {
    private final ProductRepository productRepository;
    private final BaseMapper<Product, ProductResponse> mapper;

    // Regresa la lista de productos activos
    public List<ProductResponse> listActive() {
        return productRepository.findByActiveTrue()
                .stream()
                .map(mapper::mapEntityToDTO)
                .toList();
    }

    // Buscar un producto por nombre o descripción
    public List<ProductResponse> search(String q) {
        String text = q == null ? "" : q.trim();

        if (text.isEmpty()) {
            return List.of();
        }

        return productRepository.searchActive(text)
                .stream()
                .map(mapper::mapEntityToDTO)
                .toList();
    }

    // RF-006: filtrar por categoría, precio y disponibilidad
    public List<ProductResponse> filter(Category category, BigDecimal minPrice,
                                        BigDecimal maxPrice, Boolean available) {
        validatePriceRange(minPrice, maxPrice);

        // La disponibilidad se traduce a un rango de stock:
        // null → cualquiera, true → 1 o más, false → exactamente 0
        int minStock = Boolean.TRUE.equals(available) ? 1 : 0;
        int maxStock = Boolean.FALSE.equals(available) ? 0 : Integer.MAX_VALUE;

        return productRepository.filterActive(category, minPrice, maxPrice, minStock, maxStock)
                .stream()
                .map(mapper::mapEntityToDTO)
                .toList();
    }

    // Buscar producto por ID
    public ProductResponse getById(Long id) {
        Product product = productRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        return mapper.mapEntityToDTO(product);
    }

    // El GlobalExceptionHandler respeta el código de ResponseStatusException (igual que en AuthService)
    private void validatePriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        if ((minPrice != null && minPrice.signum() < 0) || (maxPrice != null && maxPrice.signum() < 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El precio no puede ser negativo");
        }
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El precio mínimo no puede ser mayor al máximo");
        }
    }
}