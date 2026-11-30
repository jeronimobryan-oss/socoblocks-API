package com.socoblocks.socoblocks.controller;

import com.socoblocks.socoblocks.dto.OrderResponse;
import com.socoblocks.socoblocks.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coleccionista/ordenes")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    // POST /api/coleccionista/ordenes  (sin body: se usa el carrito del usuario)
    @PostMapping
    public ResponseEntity<OrderResponse> checkout(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.checkout(jwt.getSubject()));
    }

    // GET /api/coleccionista/ordenes
    @GetMapping
    public ResponseEntity<List<OrderResponse>> listMine(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(orderService.listMine(jwt.getSubject()));
    }

    // GET /api/coleccionista/ordenes/{id}
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getMine(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return ResponseEntity.ok(orderService.getMine(jwt.getSubject(), id));
    }
}