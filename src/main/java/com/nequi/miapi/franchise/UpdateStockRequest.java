package com.nequi.miapi.franchise;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record UpdateStockRequest(
		@NotNull(message = "stock is required")
		@PositiveOrZero(message = "stock must be zero or greater")
		Integer stock) {
}
