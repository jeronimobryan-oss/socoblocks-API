package com.socoblocks.socoblocks.dto;

import com.socoblocks.socoblocks.model.Category;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 255, message = "El nombre no puede superar 255 caracteres") String name,

        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 2000, message = "La descripción no puede superar 2000 caracteres") String description,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
        @Digits(integer = 8, fraction = 2, message = "El precio admite máximo 2 decimales") BigDecimal price,

        @NotNull(message = "El número de piezas es obligatorio")
        @Min(value = 1, message = "El set debe tener al menos 1 pieza") Integer pieceCount,

        @NotBlank(message = "La imagen es obligatoria") String imageUrl,

        @NotNull(message = "Selecciona una categoría") Category category,

        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo") Integer stock
) {
}
