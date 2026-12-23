package com.buildmycar.api.subscription;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Identificador que Google Play da a la app al comprar. */
public record PurchaseRequest(
		@NotBlank(message = "Falta la compra")
		@Size(max = 1000, message = "La compra no es válida")
		@Pattern(regexp = "[!-~]*", message = "La compra no es válida")
		String purchaseToken) {
}
