package com.buildmycar.api.modification;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.buildmycar.api.car.CarNotFoundException;
import com.buildmycar.api.car.CarRepository;
import com.buildmycar.api.project.ProjectNotFoundException;
import com.buildmycar.api.project.ProjectRepository;

/** Todas las operaciones reciben el usuario del token y solo alcanzan modificaciones de sus propios coches. */
@Service
public class ModificationService {

	private final ModificationRepository modifications;
	private final ProjectRepository projects;
	private final CarRepository cars;

	public ModificationService(ModificationRepository modifications, ProjectRepository projects,
			CarRepository cars) {
		this.modifications = modifications;
		this.projects = projects;
		this.cars = cars;
	}

	public List<ModificationResponse> list(Long userId, Long projectId) {
		requireOwnedProject(userId, projectId);
		return modifications.findByProjectIdOrderById(projectId).stream().map(ModificationResponse::from).toList();
	}

	/** Las de todos los proyectos del coche, por orden de creación. */
	public List<ModificationResponse> listOfCar(Long userId, Long carId) {
		if (!cars.existsByIdAndUserId(carId, userId)) {
			throw new CarNotFoundException();
		}
		return modifications.findByCarId(carId).stream().map(ModificationResponse::from).toList();
	}

	public ModificationResponse get(Long userId, Long modificationId) {
		return ModificationResponse.from(findOwned(userId, modificationId));
	}

	public ModificationResponse create(Long userId, Long projectId, ModificationRequest request) {
		requireOwnedProject(userId, projectId);
		return ModificationResponse.from(modifications.save(new Modification(projectId, request)));
	}

	@Transactional
	public ModificationResponse update(Long userId, Long modificationId, ModificationRequest request) {
		Modification modification = findOwned(userId, modificationId);
		modification.update(request);
		return ModificationResponse.from(modification);
	}

	@Transactional
	public void delete(Long userId, Long modificationId) {
		modifications.delete(findOwned(userId, modificationId));
	}

	private void requireOwnedProject(Long userId, Long projectId) {
		if (projects.findOwned(projectId, userId).isEmpty()) {
			throw new ProjectNotFoundException();
		}
	}

	private Modification findOwned(Long userId, Long modificationId) {
		return modifications.findOwned(modificationId, userId).orElseThrow(ModificationNotFoundException::new);
	}
}
