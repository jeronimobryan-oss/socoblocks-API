package com.socoblocks.socoblocks.controller;

import com.socoblocks.socoblocks.dto.WishlistItemResponse;
import com.socoblocks.socoblocks.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    // GET /api/wishlist
    @GetMapping
    public ResponseEntity<List<WishlistItemResponse>> list(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(wishlistService.list(jwt.getSubject()));
    }

    // POST /api/wishlist/{setId}
    @PostMapping("/{setId}")
    public ResponseEntity<WishlistItemResponse> add(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long setId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(wishlistService.add(jwt.getSubject(), setId));
    }

    // DELETE /api/wishlist/{setId}
    @DeleteMapping("/{setId}")
    public ResponseEntity<Void> remove(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long setId) {
        wishlistService.remove(jwt.getSubject(), setId);
        return ResponseEntity.noContent().build();
    }
}
