package com.buildmycar.api.ai;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.buildmycar.api.ai.SuggestionsResponse.Suggestion;
import com.buildmycar.api.budget.BudgetService;
import com.buildmycar.api.car.CarResponse;
import com.buildmycar.api.car.CarService;
import com.buildmycar.api.modification.ModificationResponse;
import com.buildmycar.api.modification.ModificationService;
import com.buildmycar.api.part.PartResponse;
import com.buildmycar.api.part.PartService;
import com.buildmycar.api.project.ProjectResponse;
import com.buildmycar.api.project.ProjectService;
import com.buildmycar.api.subscription.SubscriptionService;

/**
 * Ayudas de IA sobre un proyecto del usuario del token. No cambian nada: el usuario decide qué añade.
 * Sin transacción, para no ocupar una conexión con la base de datos mientras responde la IA.
 */
@Service
public class AiService {

	private static final int MAX_QUANTITY = 20;

	private final AiClient ai;
	private final AiUsage usage;
	private final SubscriptionService subscriptions;
	private final ProjectService projects;
	private final CarService cars;
	private final ModificationService modifications;
	private final BudgetService budgets;
	private final PartService parts;

	AiService(AiClient ai, AiUsage usage, SubscriptionService subscriptions, ProjectService projects,
			CarService cars, ModificationService modifications, BudgetService budgets, PartService parts) {
		this.ai = ai;
		this.usage = usage;
		this.subscriptions = subscriptions;
		this.projects = projects;
		this.cars = cars;
		this.modifications = modifications;
		this.budgets = budgets;
		this.parts = parts;
	}

	public AiStatusResponse status(Long userId) {
		return new AiStatusResponse(ai.isAvailable(), subscriptions.isRequired(),
				subscriptions.find(userId).orElse(null), subscriptions.store(userId).orElse(null));
	}

	public SuggestionsResponse suggest(Long userId, Long projectId, SuggestionsRequest request) {
		ProjectResponse project = projects.get(userId, projectId);
		CarResponse car = cars.get(userId, project.carId());
		List<ModificationResponse> current = modifications.list(userId, projectId);
		Map<Long, PartResponse> available = new LinkedHashMap<>();
		parts.listForSuggestions(userId).forEach(part -> available.put(part.id(), part));

		PlanAnswer answer = ask(userId, ProjectPrompts.PLAN,
				ProjectPrompts.planQuestion(car, project, current, List.copyOf(available.values()), request),
				PlanAnswer.class);
		return SuggestionsResponse.of(answer.advice(), toSuggestions(answer, available), request.budget());
	}

	public SummaryResponse summarize(Long userId, Long projectId) {
		ProjectResponse project = projects.get(userId, projectId);
		CarResponse car = cars.get(userId, project.carId());
		String question = ProjectPrompts.summaryQuestion(car, project, modifications.list(userId, projectId),
				budgets.ofProject(userId, projectId).total());
		return new SummaryResponse(ask(userId, ProjectPrompts.SUMMARY, question, SummaryAnswer.class).summary());
	}

	private <T> T ask(Long userId, String instructions, String question, Class<T> answerType) {
		if (!ai.isAvailable()) {
			throw new AiUnavailableException("El preparador virtual todavía no está activado en este servidor");
		}
		Runnable giveBack = subscriptions.use(userId);
		try {
			usage.count(userId);
			return ai.ask(instructions, question, answerType);
		} catch (RuntimeException ex) {
			giveBack.run();
			throw ex;
		}
	}

	/** La IA puede equivocarse: se descarta lo que no esté entre las piezas ofrecidas, lo repetido y las cantidades absurdas. */
	private static List<Suggestion> toSuggestions(PlanAnswer answer, Map<Long, PartResponse> available) {
		Map<Long, PartResponse> pending = new LinkedHashMap<>(available);
		List<Suggestion> suggestions = new ArrayList<>();
		for (PlanAnswer.Choice choice : answer.choices()) {
			if (choice.quantity() < 1 || choice.quantity() > MAX_QUANTITY) {
				continue;
			}
			PartResponse part = pending.remove(choice.partId());
			if (part != null) {
				suggestions.add(new Suggestion(part, choice.quantity(),
						part.price().multiply(BigDecimal.valueOf(choice.quantity())), choice.reason()));
			}
		}
		return suggestions;
	}
}
