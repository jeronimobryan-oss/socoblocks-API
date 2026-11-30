package com.socoblocks.socoblocks.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateActiveRequest(
        @NotNull(message = "Indica si el set está activo") Boolean active
) {
}