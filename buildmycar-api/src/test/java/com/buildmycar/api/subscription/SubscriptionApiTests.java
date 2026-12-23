package com.buildmycar.api.subscription;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.ResultActions;

import com.buildmycar.api.ApiTestSupport;

/** Google Play está simulado: nadie paga nada. */
class SubscriptionApiTests extends ApiTestSupport {

	private final Instant nextMonth = Instant.now().plus(Duration.ofDays(30)).truncatedTo(ChronoUnit.SECONDS);
	private final String token = "compra-" + UUID.randomUUID();

	@MockitoBean
	private Store store;

	@Autowired
	private JdbcClient jdbc;

	private Long user;

	@BeforeEach
	void prepare() {
		user = newUser();
		when(store.isAvailable()).thenReturn(true);
	}

	@Test
	void statusOffersBothPlans() throws Exception {
		statusOf(user).andExpect(jsonPath("$.subscription").value(nullValue()))
				.andExpect(jsonPath("$.store.accountId").value(SubscriptionService.accountId(user)))
				.andExpect(jsonPath("$.store.plans[0].productId").value("ai_basic"))
				.andExpect(jsonPath("$.store.plans[1].plan").value("PREMIUM"))
				.andExpect(jsonPath("$.store.plans[1].monthlyLimit").value(4));
	}

	@Test
	void withoutStoreNothingIsOffered() throws Exception {
		when(store.isAvailable()).thenReturn(false);

		statusOf(user).andExpect(jsonPath("$.store").value(nullValue()));
		activate(user, token).andExpect(status().isServiceUnavailable());
	}

	@Test
	void paidPurchaseGivesAccessAndIsAcknowledged() throws Exception {
		storeHas(purchase(user, Plan.BASIC, "pago-1", nextMonth, false));

		activate(user, token).andExpect(status().isOk())
				.andExpect(jsonPath("$.plan").value("BASIC"))
				.andExpect(jsonPath("$.remaining").value(2))
				.andExpect(jsonPath("$.until").value(nextMonth.toString()))
				.andExpect(jsonPath("$.renews").value(true));

		verify(store).acknowledge(Plan.BASIC, token);
		statusOf(user).andExpect(jsonPath("$.subscription.plan").value("BASIC"));
	}

	@Test
	void sendingTheSamePurchaseAgainDoesNotGiveMoreRequests() throws Exception {
		storeHas(purchase(user, Plan.BASIC, "pago-1", nextMonth, true));
		activate(user, token);
		spend(2);

		activate(user, token).andExpect(status().isOk()).andExpect(jsonPath("$.remaining").value(0));

		verify(store, never()).acknowledge(any(), any());
	}

	@Test
	void purchasesOfOtherAccountsAreRejected() throws Exception {
		Long stranger = newUser();
		storeHas(purchase(user, Plan.BASIC, "pago-1", nextMonth, false));
		activate(stranger, token).andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail", containsString("otra cuenta")));
		verify(store, never()).acknowledge(any(), any());

		storeHas(new StorePurchase(null, Plan.BASIC, null, "pago-1", nextMonth, true, true));
		activate(user, token).andExpect(status().isOk());
		activate(stranger, token).andExpect(status().isConflict());
		statusOf(stranger).andExpect(jsonPath("$.subscription").value(nullValue()));
	}

	@Test
	void unknownUnpaidOrEndedPurchasesAreRejected() throws Exception {
		when(store.find(token)).thenReturn(Optional.empty());
		activate(user, token).andExpect(status().isConflict());
		storeHas(purchase(user, Plan.BASIC, null, null, false));
		activate(user, token).andExpect(status().isConflict());
		storeHas(purchase(user, Plan.BASIC, "pago-1", Instant.now().minusSeconds(60), false));
		activate(user, token).andExpect(status().isConflict());

		verify(store, never()).acknowledge(any(), any());
	}

	@Test
	void renewalStartsAnotherMonth() throws Exception {
		storeHas(purchase(user, Plan.BASIC, "pago-1", nextMonth, true));
		activate(user, token);
		spend(2);
		storeHas(purchase(user, Plan.BASIC, "pago-2", nextMonth.plus(Duration.ofDays(30)), true));
		jdbc.sql("UPDATE ai_subscriptions SET access_until = '2026-01-02', checked_at = '2026-01-01' WHERE user_id = ?")
				.param(user).update();

		statusOf(user).andExpect(jsonPath("$.subscription.remaining").value(2));
	}

	@Test
	void extraTimeWithoutPaymentDoesNotStartAnotherMonth() throws Exception {
		storeHas(purchase(user, Plan.BASIC, "pago-1", nextMonth, true));
		activate(user, token);
		spend(2);
		storeHas(purchase(user, Plan.BASIC, "pago-1", nextMonth.plus(Duration.ofDays(3)), true));
		lastCheckedLongAgo();

		statusOf(user).andExpect(jsonPath("$.subscription.remaining").value(0));
	}

	@Test
	void upgradeStartsAnotherMonthButAPendingDowngradeDoesNot() throws Exception {
		storeHas(purchase(user, Plan.BASIC, "pago-1", nextMonth, true));
		activate(user, token);
		spend(2);
		Instant later = nextMonth.plus(Duration.ofDays(10));
		String upgraded = token + "-premium";
		when(store.find(upgraded)).thenReturn(Optional.of(purchase(user, Plan.PREMIUM, "pago-2", later, true)));
		activate(user, upgraded).andExpect(jsonPath("$.plan").value("PREMIUM"))
				.andExpect(jsonPath("$.remaining").value(4));
		spend(3);

		String downgraded = token + "-basico";
		when(store.find(downgraded)).thenReturn(Optional.of(new StorePurchase(SubscriptionService.accountId(user),
				Plan.PREMIUM, Plan.BASIC, "pago-3", later, true, true)));
		activate(user, downgraded).andExpect(jsonPath("$.plan").value("PREMIUM"))
				.andExpect(jsonPath("$.nextPlan").value("BASIC"))
				.andExpect(jsonPath("$.remaining").value(1));
	}

	@Test
	void refundedSubscriptionLosesAccess() throws Exception {
		storeHas(purchase(user, Plan.BASIC, "pago-1", nextMonth, true));
		activate(user, token);
		storeHas(purchase(user, Plan.BASIC, "pago-1", null, true));
		statusOf(user).andExpect(jsonPath("$.subscription.plan").value("BASIC"));
		lastCheckedLongAgo();

		statusOf(user).andExpect(jsonPath("$.subscription").value(nullValue()));
	}

	@Test
	void ifTheStoreFailsWhatWasPaidIsKept() throws Exception {
		storeHas(purchase(user, Plan.BASIC, "pago-1", nextMonth, true));
		activate(user, token);
		lastCheckedLongAgo();
		doThrow(new StoreUnavailableException()).when(store).find(token);

		statusOf(user).andExpect(status().isOk()).andExpect(jsonPath("$.subscription.plan").value("BASIC"));
	}

	@Test
	void purchaseMustBeReadableAndNeedsLogin() throws Exception {
		activate(user, " ").andExpect(status().isBadRequest());
		activate(user, "con espacios").andExpect(status().isBadRequest());
		mockMvc.perform(put("/api/ai/subscription").contentType(MediaType.APPLICATION_JSON)
				.content("{\"purchaseToken\": \"x\"}")).andExpect(status().isUnauthorized());
	}

	private StorePurchase purchase(Long buyer, Plan plan, String orderId, Instant until, boolean acknowledged) {
		return new StorePurchase(SubscriptionService.accountId(buyer), plan, null, orderId, until, true, acknowledged);
	}

	private void storeHas(StorePurchase purchase) {
		when(store.find(token)).thenReturn(Optional.of(purchase));
	}

	private void spend(int requests) {
		jdbc.sql("UPDATE ai_subscriptions SET requests = ? WHERE user_id = ?").params(requests, user).update();
	}

	private void lastCheckedLongAgo() {
		jdbc.sql("UPDATE ai_subscriptions SET checked_at = '2026-01-01' WHERE user_id = ?").param(user).update();
	}

	private ResultActions activate(Long userId, String purchaseToken) throws Exception {
		return send(put("/api/ai/subscription"), userId, "{\"purchaseToken\": \"" + purchaseToken + "\"}");
	}

	private ResultActions statusOf(Long userId) throws Exception {
		return send(get("/api/ai"), userId);
	}
}
