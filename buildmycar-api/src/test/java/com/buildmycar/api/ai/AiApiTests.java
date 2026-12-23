package com.buildmycar.api.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.ResultActions;

import com.buildmycar.api.ApiTestSupport;

/** La IA está simulada: se comprueba qué recibe y qué se hace con lo que responde. */
class AiApiTests extends ApiTestSupport {

	private static final String GOAL = "{\"goal\": \"Que frene mejor\"}";

	@MockitoBean
	private AiClient ai;

	@Autowired
	private JdbcClient jdbc;

	private Long owner;
	private Long project;
	private Long part;

	@BeforeEach
	void prepare() throws Exception {
		owner = newUser();
		subscribe(owner, "PREMIUM");
		Long car = create("/api/cars", owner, """
				{"brand": "SEAT", "model": "Ibiza", "year": 2004, "engine": "1.9 TDI",
				 "licensePlate": "1234BCD", "notes": "aparcado en casa"}""");
		project = newProject(owner, car, "Stage 1");
		part = newPart(owner, "Pastillas de prueba", "50.25");
		when(ai.isAvailable()).thenReturn(true);
		answerPlan();
		when(ai.ask(any(), any(), eq(SummaryAnswer.class))).thenReturn(new SummaryAnswer("Vas por buen camino."));
	}

	@Test
	void suggestionsUseTheRealPartAndPrice() throws Exception {
		answerPlan(new PlanAnswer.Choice(part, 2, "Frenan más"));

		suggest(owner, "{\"goal\": \"Que frene mejor\", \"budget\": 90.5}")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.advice").value("Empieza por los frenos."))
				.andExpect(jsonPath("$.suggestions", hasSize(1)))
				.andExpect(jsonPath("$.suggestions[0].part.name").value("Pastillas de prueba"))
				.andExpect(jsonPath("$.suggestions[0].quantity").value(2))
				.andExpect(jsonPath("$.suggestions[0].total").value(100.5))
				.andExpect(jsonPath("$.suggestions[0].reason").value("Frenan más"))
				.andExpect(jsonPath("$.total").value(100.5))
				.andExpect(jsonPath("$.overBudget").value(10.0));
		send(get("/api/projects/{id}/modifications", project), owner).andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void whatTheAiMakesUpIsDiscarded() throws Exception {
		Long strangersPart = newPart(newUser(), "Pieza ajena", "10");
		Long other = newPart(owner, "Otra pieza", "10");
		answerPlan(new PlanAnswer.Choice(-1, 1, "no existe"), new PlanAnswer.Choice(strangersPart, 1, "ajena"),
				new PlanAnswer.Choice(other, 0, "ninguna"), new PlanAnswer.Choice(other, 5000, "demasiadas"),
				new PlanAnswer.Choice(part, 1, "buena"), new PlanAnswer.Choice(part, 1, "repetida"));

		suggest(owner, GOAL)
				.andExpect(jsonPath("$.suggestions[*].reason", contains("buena")))
				.andExpect(jsonPath("$.total").value(50.25))
				.andExpect(jsonPath("$.overBudget").value(0.0));
	}

	@Test
	void theAiReceivesTheProjectButNoPersonalData() throws Exception {
		newPart(newUser(), "Pieza ajena", "10");
		create("/api/projects/" + project + "/modifications", owner, """
				{"name": "Coilovers", "category": "SUSPENSION", "status": "PURCHASED", "quantity": 2,
				 "plannedCost": 450, "actualCost": 500}""");

		suggest(owner, "{\"goal\": \"Que frene mejor\", \"budget\": 300}").andExpect(status().isOk());

		assertThat(question(PlanAnswer.class))
				.contains("SEAT Ibiza, 2004, motor 1.9 TDI", "Stage 1", "Que frene mejor", "300 €",
						"Coilovers | SUSPENSION | comprada | 2 | 900,00 € | 1000,00 €",
						part + " | Pastillas de prueba | BRAKES | 50,25 €")
				.doesNotContain("1234BCD", "aparcado en casa", "@example.com", "Pieza ajena");
	}

	@Test
	void summaryUsesTheFiguresOfTheBudget() throws Exception {
		create("/api/projects/" + project + "/modifications", owner, """
				{"name": "Coilovers", "category": "SUSPENSION", "status": "PURCHASED",
				 "plannedCost": 450, "actualCost": 500}""");

		summarize(owner).andExpect(status().isOk())
				.andExpect(jsonPath("$.summary").value("Vas por buen camino."));

		assertThat(question(SummaryAnswer.class))
				.contains("Total previsto: 450,00 €", "Total gastado: 500,00 €", "Margen del presupuesto: -50,00 €",
						"Falta por comprar: 0,00 €")
				.doesNotContain("1234BCD", "aparcado en casa");
	}

	@Test
	void otherUsersCannotUseTheProject() throws Exception {
		Long stranger = newUser();
		subscribe(stranger, "PREMIUM");

		suggest(stranger, GOAL).andExpect(status().isNotFound());
		summarize(stranger).andExpect(status().isNotFound());

		verify(ai, never()).ask(any(), any(), any());
	}

	@Test
	void statusSaysWhetherItIsActivated() throws Exception {
		send(get("/api/ai"), owner).andExpect(status().isOk()).andExpect(jsonPath("$.available").value(true))
				.andExpect(jsonPath("$.subscriptionRequired").value(true))
				.andExpect(jsonPath("$.subscription.plan").value("PREMIUM"))
				.andExpect(jsonPath("$.subscription.remaining").value(4));
	}

	@Test
	void withoutSubscriptionNothingIsAsked() throws Exception {
		Long other = newUser();
		Long othersProject = newProject(other, newCar(other), "Stage 1");

		send(get("/api/ai"), other).andExpect(jsonPath("$.subscription").value(nullValue()));
		send(post("/api/projects/{id}/ai/summary", othersProject), other).andExpect(status().isPaymentRequired())
				.andExpect(jsonPath("$.detail", containsString("suscriptores")));

		verify(ai, never()).ask(any(), any(), any());
	}

	@Test
	void eachPlanHasItsMonthlyLimit() throws Exception {
		jdbc.sql("UPDATE ai_subscriptions SET plan = 'BASIC' WHERE user_id = ?").param(owner).update();
		suggest(owner, GOAL).andExpect(status().isOk());
		summarize(owner).andExpect(status().isOk());

		summarize(owner).andExpect(status().isTooManyRequests())
				.andExpect(jsonPath("$.detail", containsString("2 peticiones a la IA de este mes")));
		send(get("/api/ai"), owner).andExpect(jsonPath("$.subscription.remaining").value(0));
	}

	@Test
	void eachUserHasADailyLimitSharedByBothHelps() throws Exception {
		suggest(owner, GOAL).andExpect(status().isOk());
		suggest(owner, GOAL).andExpect(status().isOk());
		summarize(owner).andExpect(status().isOk());

		summarize(owner).andExpect(status().isTooManyRequests())
				.andExpect(jsonPath("$.detail", containsString("3 peticiones")));
		suggest(owner, GOAL).andExpect(status().isTooManyRequests());
		send(get("/api/ai"), owner).andExpect(jsonPath("$.subscription.remaining").value(1));

		Long other = newUser();
		subscribe(other, "PREMIUM");
		Long othersProject = newProject(other, newCar(other), "Stage 1");
		send(post("/api/projects/{id}/ai/summary", othersProject), other).andExpect(status().isOk());
	}

	@Test
	void invalidRequestsDoNotSpendAnything() throws Exception {
		for (int i = 0; i < 4; i++) {
			suggest(owner, "{\"goal\": \" \"}").andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.errors.goal").isNotEmpty());
		}
		suggest(owner, GOAL).andExpect(status().isOk());
	}

	@ParameterizedTest
	@ValueSource(strings = { "0", "-5", "10.001" })
	void budgetMustBeAnAmount(String budget) throws Exception {
		suggest(owner, "{\"goal\": \"Que frene mejor\", \"budget\": " + budget + "}")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.budget").isNotEmpty());
	}

	@Test
	void withoutKeyItSaysSo() throws Exception {
		when(ai.isAvailable()).thenReturn(false);

		send(get("/api/ai"), owner).andExpect(jsonPath("$.available").value(false));
		summarize(owner).andExpect(status().isServiceUnavailable())
				.andExpect(jsonPath("$.detail", containsString("todavía no están activadas")));
	}

	@Test
	void failuresOfTheAiAreExplained() throws Exception {
		when(ai.ask(any(), any(), eq(SummaryAnswer.class))).thenThrow(new AiUnavailableException());

		summarize(owner).andExpect(status().isServiceUnavailable())
				.andExpect(jsonPath("$.detail", containsString("no ha podido responder")));
		send(get("/api/ai"), owner).andExpect(jsonPath("$.subscription.remaining").value(4));
	}

	@Test
	void everythingRequiresLogin() throws Exception {
		mockMvc.perform(get("/api/ai")).andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/projects/1/ai/summary")).andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/projects/1/ai/suggestions").contentType(MediaType.APPLICATION_JSON).content(GOAL))
				.andExpect(status().isUnauthorized());
	}

	private void subscribe(Long userId, String plan) {
		LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
		jdbc.sql("""
				INSERT INTO ai_subscriptions
				(user_id, purchase_token, plan, order_id, access_until, renews, requests, checked_at)
				VALUES (?, ?, ?, 'pago-1', ?, TRUE, 0, ?)""")
				.params(userId, "compra-" + userId, plan, now.plusDays(20), now).update();
	}

	private void answerPlan(PlanAnswer.Choice... choices) {
		when(ai.ask(any(), any(), eq(PlanAnswer.class)))
				.thenReturn(new PlanAnswer("Empieza por los frenos.", List.of(choices)));
	}

	private String question(Class<?> answerType) {
		ArgumentCaptor<String> question = ArgumentCaptor.forClass(String.class);
		verify(ai).ask(any(), question.capture(), eq(answerType));
		return question.getValue();
	}

	private Long newPart(Long userId, String name, String price) throws Exception {
		return create("/api/parts", userId,
				"{\"name\": \"" + name + "\", \"category\": \"BRAKES\", \"price\": " + price + "}");
	}

	private ResultActions suggest(Long userId, String body) throws Exception {
		return send(post("/api/projects/{id}/ai/suggestions", project), userId, body);
	}

	private ResultActions summarize(Long userId) throws Exception {
		return send(post("/api/projects/{id}/ai/summary", project), userId);
	}
}
