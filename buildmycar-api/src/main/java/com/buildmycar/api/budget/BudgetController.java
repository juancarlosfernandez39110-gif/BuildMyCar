package com.buildmycar.api.budget;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.buildmycar.api.config.CurrentUserId;

@RestController
@RequestMapping("/api")
public class BudgetController {

	private final BudgetService budgets;

	public BudgetController(BudgetService budgets) {
		this.budgets = budgets;
	}

	@GetMapping("/projects/{projectId}/budget")
	public BudgetResponse ofProject(@CurrentUserId Long userId, @PathVariable Long projectId) {
		return budgets.ofProject(userId, projectId);
	}

	@GetMapping("/cars/{carId}/budget")
	public BudgetResponse ofCar(@CurrentUserId Long userId, @PathVariable Long carId) {
		return budgets.ofCar(userId, carId);
	}
}
