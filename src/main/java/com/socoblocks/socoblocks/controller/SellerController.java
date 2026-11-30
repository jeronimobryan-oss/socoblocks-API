package com.socoblocks.socoblocks.controller;

import com.socoblocks.socoblocks.dto.ProductRequest;
import com.socoblocks.socoblocks.dto.ProductResponse;
import com.socoblocks.socoblocks.dto.UpdateActiveRequest;
import com.socoblocks.socoblocks.dto.UpdateStockRequest;
import com.socoblocks.socoblocks.service.SellerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vendedor/sets")
@RequiredArgsConstructor
public class SellerController {
    private final SellerService sellerService;

    // GET /api/vendedor/sets
    @GetMapping
    public ResponseEntity<List<ProductResponse>> listMine(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(sellerService.setsList(jwt.getSubject()));
    }

    // POST /api/vendedor/sets
    @PostMapping
    public ResponseEntity<ProductResponse> create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ProductRequest request) {

        ProductResponse response = sellerService.createSet(jwt.getSubject(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // PUT /api/vendedor/sets/{id}
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> update(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {

        return ResponseEntity.ok(sellerService.update(jwt.getSubject(), id, request));
    }

    // PATCH /api/vendedor/sets/{id}/estado
    @PatchMapping("/{id}/estado")
    public ResponseEntity<ProductResponse> changeActive(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id,
            @Valid @RequestBody UpdateActiveRequest request) {

        return ResponseEntity.ok(sellerService.changeActive(jwt.getSubject(), id, request));
    }

    // PATCH /api/vendedor/sets/{id}/stock
    @PatchMapping("/{id}/stock")
    public ResponseEntity<ProductResponse> updateStock(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id,
            @Valid @RequestBody UpdateStockRequest request) {

        return ResponseEntity.ok(sellerService.updateStock(jwt.getSubject(), id, request));
    }

    // DELETE /api/vendedor/sets/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id) {

        sellerService.delete(jwt.getSubject(), id);
        return ResponseEntity.noContent().build();
    }

    // GET /api/vendedor/sets/bajo-inventario
    @GetMapping("/bajo-inventario")
    public ResponseEntity<List<ProductResponse>> lowStock(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(sellerService.lowStock(jwt.getSubject()));
    }
}