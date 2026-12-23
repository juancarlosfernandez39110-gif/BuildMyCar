package com.buildmycar.api.budget;

import org.springframework.stereotype.Service;

import com.buildmycar.api.car.CarNotFoundException;
import com.buildmycar.api.car.CarRepository;
import com.buildmycar.api.modification.ModificationRepository;
import com.buildmycar.api.project.ProjectNotFoundException;
import com.buildmycar.api.project.ProjectRepository;

/** Calcula los presupuestos al pedirlos; no se guardan. Solo alcanza coches y proyectos del usuario del token. */
@Service
public class BudgetService {

	private final CarRepository cars;
	private final ProjectRepository projects;
	private final ModificationRepository modifications;

	public BudgetService(CarRepository cars, ProjectRepository projects, ModificationRepository modifications) {
		this.cars = cars;
		this.projects = projects;
		this.modifications = modifications;
	}

	public BudgetResponse ofProject(Long userId, Long projectId) {
		if (projects.findOwned(projectId, userId).isEmpty()) {
			throw new ProjectNotFoundException();
		}
		return BudgetResponse.of(modifications.findByProjectIdOrderById(projectId));
	}

	public BudgetResponse ofCar(Long userId, Long carId) {
		if (!cars.existsByIdAndUserId(carId, userId)) {
			throw new CarNotFoundException();
		}
		return BudgetResponse.of(modifications.findByCarId(carId));
	}
}
