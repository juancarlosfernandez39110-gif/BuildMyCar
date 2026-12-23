package com.buildmycar.api.social;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.buildmycar.api.budget.BudgetTotals;
import com.buildmycar.api.car.Car;
import com.buildmycar.api.car.CarNotFoundException;
import com.buildmycar.api.car.CarRepository;
import com.buildmycar.api.modification.Modification;
import com.buildmycar.api.modification.ModificationRepository;
import com.buildmycar.api.modification.ModificationStatus;
import com.buildmycar.api.social.SimilarBuildsResponse.SimilarBuild;

/** Qué han hecho otros usuarios con el mismo coche. */
@Service
public class SimilarBuildsService {

	static final int MAX_RESULTS = 50;

	private final CarRepository cars;
	private final BuildSearch search;
	private final SharedBuildRepository builds;
	private final ModificationRepository modifications;

	SimilarBuildsService(CarRepository cars, BuildSearch search, SharedBuildRepository builds,
			ModificationRepository modifications) {
		this.cars = cars;
		this.search = search;
		this.builds = builds;
		this.modifications = modifications;
	}

	/** El coche debe ser del usuario; sus propios builds no salen. */
	public SimilarBuildsResponse of(Long userId, Long carId) {
		Car car = cars.findByIdAndUserId(carId, userId).orElseThrow(CarNotFoundException::new);
		List<BuildSummary> found = search.sameModel(car.getBrand(), car.getModel(), userId, MAX_RESULTS + 1);
		List<BuildSummary> sent = found.stream().limit(MAX_RESULTS).toList();
		List<Long> ids = sent.stream().map(BuildSummary::id).toList();

		Map<Long, Boolean> showCosts = builds.findAllById(ids).stream()
				.collect(Collectors.toMap(SharedBuild::getProjectId, SharedBuild::isShowCosts));
		Map<Long, List<Modification>> parts = modifications.findByProjectIdInOrderById(ids).stream()
				.filter(modification -> modification.getStatus() != ModificationStatus.DISCARDED)
				.collect(Collectors.groupingBy(Modification::getProjectId));
		return new SimilarBuildsResponse(sent.stream()
				.map(build -> toSimilar(build, parts.getOrDefault(build.id(), List.of()),
						showCosts.getOrDefault(build.id(), false)))
				.toList(), found.size() > MAX_RESULTS);
	}

	private static SimilarBuild toSimilar(BuildSummary build, List<Modification> parts, boolean showCosts) {
		return new SimilarBuild(build.id(), build.name(), build.brand(), build.model(), build.year(),
				build.username(), build.coverPhotoId(), parts.stream().map(Modification::getName).toList(),
				showCosts ? BudgetTotals.of(parts) : null);
	}
}
