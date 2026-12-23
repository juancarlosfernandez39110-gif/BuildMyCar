package com.buildmycar.api.power;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.buildmycar.api.car.CarNotFoundException;
import com.buildmycar.api.car.CarRepository;
import com.buildmycar.api.modification.Modification;
import com.buildmycar.api.modification.ModificationNotFoundException;
import com.buildmycar.api.modification.ModificationRepository;
import com.buildmycar.api.project.Project;
import com.buildmycar.api.project.ProjectRepository;

/** Todas las operaciones reciben el usuario del token y solo alcanzan sus propios coches. */
@Service
public class PowerService {

	private final PowerGainRepository gains;
	private final CarRepository cars;
	private final ProjectRepository projects;
	private final ModificationRepository modifications;

	public PowerService(PowerGainRepository gains, CarRepository cars, ProjectRepository projects,
			ModificationRepository modifications) {
		this.gains = gains;
		this.cars = cars;
		this.projects = projects;
		this.modifications = modifications;
	}

	public CarPowerResponse ofCar(Long userId, Long carId) {
		requireOwnedCar(userId, carId);
		Parts parts = partsOf(carId);
		List<PowerGain> all = gains.findByCarIdOrderByMeasuredOnDescIdDesc(carId);
		List<PowerGainResponse> responses = all.stream().map(gain -> response(gain, parts)).toList();
		return new CarPowerResponse(total(all, parts), bestOf(responses), responses);
	}

	/** Las modificaciones del coche, para elegir a cuáles se debe una mejora. */
	public List<PowerPart> parts(Long userId, Long carId) {
		requireOwnedCar(userId, carId);
		Parts parts = partsOf(carId);
		return parts.describe(parts.byId().keySet());
	}

	public PowerGainResponse get(Long userId, Long gainId) {
		PowerGain gain = findOwned(userId, gainId);
		return response(gain, partsOf(gain.getCarId()));
	}

	@Transactional
	public PowerGainResponse create(Long userId, Long carId, PowerGainRequest request) {
		requireOwnedCar(userId, carId);
		Parts parts = requireParts(carId, request);
		return response(gains.save(new PowerGain(carId, request)), parts);
	}

	@Transactional
	public PowerGainResponse update(Long userId, Long gainId, PowerGainRequest request) {
		PowerGain gain = findOwned(userId, gainId);
		Parts parts = requireParts(gain.getCarId(), request);
		gain.update(request);
		return response(gain, parts);
	}

	@Transactional
	public void delete(Long userId, Long gainId) {
		gains.delete(findOwned(userId, gainId));
	}

	/**
	 * De la primera potencia de antes a la última de después. No suma las ganancias: dos mejoras medidas desde la
	 * misma potencia inicial contarían dos veces los mismos CV. Cada pieza cuenta una sola vez.
	 */
	private static PowerPerEuro total(List<PowerGain> newestFirst, Parts parts) {
		List<PowerGain> complete = newestFirst.stream().filter(gain -> gain.getPowerAfter() != null).toList();
		if (complete.isEmpty()) {
			return null;
		}
		return PowerPerEuro.of(complete.getLast().getPowerBefore(), complete.getFirst().getPowerAfter(),
				parts.of(complete.stream().flatMap(gain -> gain.getModificationIds().stream())
						.collect(Collectors.toSet())));
	}

	private static Long bestOf(List<PowerGainResponse> responses) {
		List<PowerGainResponse> comparable = responses.stream()
				.filter(gain -> gain.result().costPerHp() != null)
				.toList();
		return comparable.size() < 2 ? null : comparable.stream()
				.min(Comparator.comparing(gain -> gain.result().costPerHp()))
				.map(PowerGainResponse::id)
				.orElseThrow();
	}

	private static PowerGainResponse response(PowerGain gain, Parts parts) {
		return new PowerGainResponse(gain.getId(), gain.getCarId(), gain.getSource(), gain.getMeasuredOn(),
				PowerPerEuro.of(gain.getPowerBefore(), gain.getPowerAfter(), parts.of(gain.getModificationIds())),
				parts.describe(gain.getModificationIds()));
	}

	private Parts requireParts(Long carId, PowerGainRequest request) {
		Parts parts = partsOf(carId);
		if (!parts.byId().keySet().containsAll(request.modificationIds())) {
			throw new ModificationNotFoundException();
		}
		return parts;
	}

	private Parts partsOf(Long carId) {
		return new Parts(
				modifications.findByCarId(carId).stream()
						.collect(Collectors.toMap(Modification::getId, Function.identity())),
				projects.findByCarIdOrderById(carId).stream()
						.collect(Collectors.toMap(Project::getId, Project::getName)));
	}

	private void requireOwnedCar(Long userId, Long carId) {
		if (!cars.existsByIdAndUserId(carId, userId)) {
			throw new CarNotFoundException();
		}
	}

	private PowerGain findOwned(Long userId, Long gainId) {
		return gains.findOwned(gainId, userId).orElseThrow(PowerGainNotFoundException::new);
	}

	/** Las modificaciones de un coche y los nombres de sus proyectos. */
	private record Parts(Map<Long, Modification> byId, Map<Long, String> projectNames) {

		List<Modification> of(Collection<Long> ids) {
			return ids.stream().sorted().map(byId::get).toList();
		}

		List<PowerPart> describe(Collection<Long> ids) {
			return of(ids).stream()
					.map(part -> PowerPart.of(part, projectNames.get(part.getProjectId())))
					.toList();
		}
	}
}
