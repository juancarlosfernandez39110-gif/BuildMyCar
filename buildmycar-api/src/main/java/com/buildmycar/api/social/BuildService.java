package com.buildmycar.api.social;

import java.util.List;

import org.springframework.stereotype.Service;

import com.buildmycar.api.budget.BudgetTotals;
import com.buildmycar.api.car.Car;
import com.buildmycar.api.car.CarRepository;
import com.buildmycar.api.modification.Modification;
import com.buildmycar.api.modification.ModificationRepository;
import com.buildmycar.api.modification.ModificationStatus;
import com.buildmycar.api.photo.PhotoNotFoundException;
import com.buildmycar.api.photo.PhotoRepository;
import com.buildmycar.api.project.Project;
import com.buildmycar.api.project.ProjectRepository;
import com.buildmycar.api.social.BuildResponse.BuildModification;
import com.buildmycar.api.social.BuildResponse.BuildPhoto;

/** Lo que cualquier usuario puede ver de los proyectos compartidos por otros. */
@Service
public class BuildService {

	static final int MAX_RESULTS = 100;

	private final SharedBuildRepository builds;
	private final BuildSearch search;
	private final ProfileRepository profiles;
	private final ProjectRepository projects;
	private final CarRepository cars;
	private final ModificationRepository modifications;
	private final PhotoRepository photos;
	private final Moderators moderators;

	BuildService(SharedBuildRepository builds, BuildSearch search, ProfileRepository profiles,
			ProjectRepository projects, CarRepository cars, ModificationRepository modifications,
			PhotoRepository photos, Moderators moderators) {
		this.builds = builds;
		this.search = search;
		this.profiles = profiles;
		this.projects = projects;
		this.cars = cars;
		this.modifications = modifications;
		this.photos = photos;
		this.moderators = moderators;
	}

	public BuildSearchResponse search(String text) {
		List<String> words = text == null || text.isBlank() ? List.of() : List.of(text.strip().split("\\s+"));
		List<BuildSummary> found = search.containing(words, MAX_RESULTS + 1);
		return new BuildSearchResponse(found.stream().limit(MAX_RESULTS).toList(), found.size() > MAX_RESULTS);
	}

	/**
	 * Las piezas descartadas no se enseñan ni cuentan en los totales: así las cifras cuadran con la lista.
	 * {@code viewerId} es null si quien mira no tiene sesión porque ha escaneado el QR del build.
	 */
	public BuildResponse get(Long viewerId, Long projectId) {
		VisibleBuild visible = findVisible(viewerId, projectId);
		Project project = visible.project();
		Car car = visible.car();
		boolean showCosts = visible.build().isShowCosts();
		List<Modification> shown = modifications.findByProjectIdOrderById(projectId).stream()
				.filter(modification -> modification.getStatus() != ModificationStatus.DISCARDED)
				.toList();
		return new BuildResponse(projectId, project.getName(), visible.build().getDescription(),
				visible.owner().getUsername(), visible.owner().getUserId().equals(viewerId), car.getBrand(),
				car.getModel(), car.getYear(), car.getEngine(), project.getCoverPhotoId(),
				showCosts ? BudgetTotals.of(shown) : null,
				shown.stream().map(modification -> BuildModification.from(modification, showCosts)).toList(),
				photos.findByProjectIdOrderByTakenOnDescIdDesc(projectId).stream().map(BuildPhoto::from).toList());
	}

	public byte[] image(Long viewerId, Long projectId, Long photoId) {
		findVisible(viewerId, projectId);
		return builds.findImage(projectId, photoId).orElseThrow(PhotoNotFoundException::new);
	}

	public byte[] thumbnail(Long viewerId, Long projectId, Long photoId) {
		findVisible(viewerId, projectId);
		return builds.findThumbnail(projectId, photoId).orElseThrow(PhotoNotFoundException::new);
	}

	/** Está compartido y su dueño tiene perfil. Lo retirado solo lo ve un moderador, para revisar su decisión. */
	VisibleBuild findVisible(Long viewerId, Long projectId) {
		SharedBuild build = builds.findById(projectId).orElseThrow(BuildNotFoundException::new);
		Project project = projects.findById(projectId).orElseThrow(BuildNotFoundException::new);
		Car car = cars.findById(project.getCarId()).orElseThrow(BuildNotFoundException::new);
		Profile owner = profiles.findById(car.getUserId()).orElseThrow(BuildNotFoundException::new);
		if ((build.isRemoved() || owner.isRemoved()) && !moderators.includes(viewerId)) {
			throw new BuildNotFoundException();
		}
		return new VisibleBuild(build, project, car, owner);
	}

	record VisibleBuild(SharedBuild build, Project project, Car car, Profile owner) {
	}
}
