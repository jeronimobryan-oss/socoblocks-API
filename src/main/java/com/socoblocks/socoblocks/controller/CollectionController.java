package com.socoblocks.socoblocks.controller;

import com.socoblocks.socoblocks.dto.CollectionItemResponse;
import com.socoblocks.socoblocks.service.CollectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coleccion")
@RequiredArgsConstructor
public class CollectionController {

    private final CollectionService collectionService;

    // GET /api/coleccion
    @GetMapping
    public ResponseEntity<List<CollectionItemResponse>> list(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(collectionService.list(jwt.getSubject()));
    }

    // POST /api/coleccion/{setId}
    @PostMapping("/{setId}")
    public ResponseEntity<CollectionItemResponse> markAsAcquired(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long setId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(collectionService.markAsAcquired(jwt.getSubject(), setId));
    }
}