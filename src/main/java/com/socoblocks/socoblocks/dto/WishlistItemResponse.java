package com.socoblocks.socoblocks.dto;

import java.time.Instant;

public record WishlistItemResponse(Long id, ProductResponse product, Instant addedAt) {
}