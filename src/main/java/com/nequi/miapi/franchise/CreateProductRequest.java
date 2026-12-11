package com.nequi.miapi.franchise;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CreateProductRequest(
		@NotBlank(message = "name is required")
		@Size(max = 120, message = "name must be at most 120 characters")
		String name,

		@NotNull(message = "stock is required")
		@PositiveOrZero(message = "stock must be zero or greater")
		Integer stock) {
}
