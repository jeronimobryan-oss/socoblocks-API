package com.socoblocks.socoblocks.controller;

import com.socoblocks.socoblocks.dto.ProductResponse;
import com.socoblocks.socoblocks.dto.ReviewResponse;
import com.socoblocks.socoblocks.model.Category;
import com.socoblocks.socoblocks.service.ReviewService;
import com.socoblocks.socoblocks.service.CatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/catalogo")
@RequiredArgsConstructor
public class CatalogController {
    private final CatalogService catalogService;
    private final ReviewService reviewService;

    // Devuelve todos los sets activos
    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllActives() {
        return ResponseEntity.ok(catalogService.listActive());
    }

    // Endpoint para buscar por nombre o descripción
    @GetMapping("/buscar")
    public ResponseEntity<List<ProductResponse>> search(@RequestParam(defaultValue = "") String q) {
        return ResponseEntity.ok(catalogService.search(q));
    }

    // GET /api/catalogo/filtrar?category=&minPrice=&maxPrice=&available=
    @GetMapping("/filtrar")
    public ResponseEntity<List<ProductResponse>> filter(
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean available) {

        return ResponseEntity.ok(catalogService.filter(category, minPrice, maxPrice, available));
    }

    // GET /api/catalogo/{id}/resenas (público; con token marca cuáles son tuyas)
    @GetMapping("/{id}/resenas")
    public ResponseEntity<List<ReviewResponse>> getReviews(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        String username = jwt == null ? null : jwt.getSubject();
        return ResponseEntity.ok(reviewService.listBySet(id, username));
    }

    // Buscar por ID
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(catalogService.getById(id));
    }
}