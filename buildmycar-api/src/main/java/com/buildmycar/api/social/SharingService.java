package com.buildmycar.api.social;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.buildmycar.api.project.ProjectNotFoundException;
import com.buildmycar.api.project.ProjectRepository;

/** Compartir y dejar de compartir. Recibe el usuario del token y solo alcanza sus propios proyectos. */
@Service
public class SharingService {

	private final SharedBuildRepository builds;
	private final ProfileRepository profiles;
	private final ProjectRepository projects;

	SharingService(SharedBuildRepository builds, ProfileRepository profiles, ProjectRepository projects) {
		this.builds = builds;
		this.profiles = profiles;
		this.projects = projects;
	}

	public SharingResponse get(Long userId, Long projectId) {
		requireOwnedProject(userId, projectId);
		return builds.findById(projectId).map(SharingResponse::from).orElse(SharingResponse.NOT_SHARED);
	}

	@Transactional
	public SharingResponse share(Long userId, Long projectId, SharingRequest request) {
		requireOwnedProject(userId, projectId);
		Profile profile = profiles.findById(userId).orElseThrow(SocialRuleException::profileNeeded);
		if (profile.isRemoved()) {
			throw SocialRuleException.profileRemoved();
		}
		SharedBuild build = builds.findById(projectId).orElse(null);
		if (build == null) {
			return SharingResponse.from(builds.save(new SharedBuild(projectId, request)));
		}
		requireNotRemoved(build);
		build.update(request);
		return SharingResponse.from(build);
	}

	@Transactional
	public void unshare(Long userId, Long projectId) {
		requireOwnedProject(userId, projectId);
		builds.findById(projectId).ifPresent(build -> {
			requireNotRemoved(build);
			builds.delete(build);
		});
	}

	/** Si se pudiera dejar de compartir lo retirado, bastaría con compartirlo otra vez para volver a publicarlo. */
	private static void requireNotRemoved(SharedBuild build) {
		if (build.isRemoved()) {
			throw SocialRuleException.buildRemoved();
		}
	}

	private void requireOwnedProject(Long userId, Long projectId) {
		if (projects.findOwned(projectId, userId).isEmpty()) {
			throw new ProjectNotFoundException();
		}
	}
}
