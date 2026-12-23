package com.buildmycar.api.project;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.buildmycar.api.car.CarNotFoundException;
import com.buildmycar.api.car.CarRepository;

/** Todas las operaciones reciben el usuario del token y solo alcanzan proyectos de sus propios coches. */
@Service
public class ProjectService {

	private final ProjectRepository projects;
	private final CarRepository cars;

	public ProjectService(ProjectRepository projects, CarRepository cars) {
		this.projects = projects;
		this.cars = cars;
	}

	public List<ProjectResponse> list(Long userId, Long carId) {
		requireOwnedCar(userId, carId);
		return projects.findByCarIdOrderById(carId).stream().map(ProjectResponse::from).toList();
	}

	public List<ProjectOption> listAll(Long userId) {
		return projects.findOptions(userId);
	}

	public ProjectResponse get(Long userId, Long projectId) {
		return ProjectResponse.from(findOwned(userId, projectId));
	}

	public ProjectResponse create(Long userId, Long carId, ProjectRequest request) {
		requireOwnedCar(userId, carId);
		return ProjectResponse.from(projects.save(new Project(carId, request)));
	}

	@Transactional
	public ProjectResponse update(Long userId, Long projectId, ProjectRequest request) {
		Project project = findOwned(userId, projectId);
		project.update(request);
		return ProjectResponse.from(project);
	}

	/** La base de datos borra también sus modificaciones y deja sus fotos en el coche. */
	@Transactional
	public void delete(Long userId, Long projectId) {
		projects.delete(findOwned(userId, projectId));
	}

	private void requireOwnedCar(Long userId, Long carId) {
		if (!cars.existsByIdAndUserId(carId, userId)) {
			throw new CarNotFoundException();
		}
	}

	private Project findOwned(Long userId, Long projectId) {
		return projects.findOwned(projectId, userId).orElseThrow(ProjectNotFoundException::new);
	}
}
