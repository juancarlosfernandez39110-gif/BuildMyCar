package com.buildmycar.api.subscription;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.buildmycar.api.config.CurrentUserId;

@RestController
public class SubscriptionController {

	private final SubscriptionService subscriptions;

	public SubscriptionController(SubscriptionService subscriptions) {
		this.subscriptions = subscriptions;
	}

	/** Se puede repetir con la misma compra: la app la reenvía si no sabe si llegó. */
	@PutMapping("/api/ai/subscription")
	public SubscriptionResponse activate(@CurrentUserId Long userId, @Valid @RequestBody PurchaseRequest request) {
		return subscriptions.activate(userId, request.purchaseToken());
	}
}
