package com.socoblocks.socoblocks.dto;

import java.time.Instant;

public record CollectionItemResponse(Long id, ProductResponse product, Instant acquiredAt) {
}