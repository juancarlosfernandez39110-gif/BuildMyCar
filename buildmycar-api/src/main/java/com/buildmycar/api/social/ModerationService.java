package com.buildmycar.api.social;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.buildmycar.api.social.BuildService.VisibleBuild;
import com.buildmycar.api.social.ModerationRequest.Decision;
import com.buildmycar.api.social.ReportedItem.ReportDetail;

/** Cualquier usuario puede denunciar; solo un moderador ve las denuncias y decide. */
@Service
public class ModerationService {

	private final ReportRepository reports;
	private final SharedBuildRepository builds;
	private final ProfileRepository profiles;
	private final BuildService buildService;
	private final ProfileService profileService;
	private final Moderators moderators;

	ModerationService(ReportRepository reports, SharedBuildRepository builds, ProfileRepository profiles,
			BuildService buildService, ProfileService profileService, Moderators moderators) {
		this.reports = reports;
		this.builds = builds;
		this.profiles = profiles;
		this.buildService = buildService;
		this.profileService = profileService;
		this.moderators = moderators;
	}

	public void reportBuild(Long userId, Long projectId, ReportRequest request) {
		Long ownerId = buildService.findVisible(userId, projectId).owner().getUserId();
		requireOther(userId, ownerId);
		if (!reports.existsByReporterIdAndProjectId(userId, projectId)) {
			save(Report.ofBuild(userId, projectId, request));
		}
	}

	public void reportProfile(Long userId, String username, ReportRequest request) {
		Long ownerId = profileService.findVisible(userId, username).getUserId();
		requireOther(userId, ownerId);
		if (!reports.existsByReporterIdAndProfileUserId(userId, ownerId)) {
			save(Report.ofProfile(userId, ownerId, request));
		}
	}

	/** Primero lo que está sin decidir. Lo que su dueño ha dejado de compartir no sale, salvo que lo vuelva a hacer. */
	public List<ReportedItem> list(Long userId) {
		moderators.require(userId);
		Map<Long, List<Report>> ofBuilds = new LinkedHashMap<>();
		Map<Long, List<Report>> ofProfiles = new LinkedHashMap<>();
		for (Report report : reports.findAllByOrderByIdDesc()) {
			boolean ofBuild = report.getProjectId() != null;
			(ofBuild ? ofBuilds : ofProfiles)
					.computeIfAbsent(ofBuild ? report.getProjectId() : report.getProfileUserId(),
							id -> new ArrayList<>())
					.add(report);
		}

		List<ReportedItem> items = new ArrayList<>();
		ofProfiles.forEach((ownerId, itsReports) -> profiles.findById(ownerId).ifPresent(profile -> items.add(
				new ReportedItem(null, null, profile.getUsername(), profile.getBio(), profile.isRemoved(),
						details(itsReports)))));
		ofBuilds.forEach((projectId, itsReports) -> {
			try {
				VisibleBuild visible = buildService.findVisible(userId, projectId);
				items.add(new ReportedItem(projectId, visible.project().getName(), visible.owner().getUsername(),
						visible.build().getDescription(), visible.build().isRemoved(), details(itsReports)));
			}
			catch (BuildNotFoundException ex) {
				// Ya no se comparte.
			}
		});
		items.sort(Comparator.comparing(ReportedItem::removed));
		return items;
	}

	@Transactional
	public void decideBuild(Long userId, Long projectId, Decision decision) {
		moderators.require(userId);
		SharedBuild build = builds.findById(projectId).orElseThrow(BuildNotFoundException::new);
		build.setRemoved(decision == Decision.REMOVE);
		if (decision == Decision.KEEP) {
			reports.deleteByProjectId(projectId);
		}
	}

	@Transactional
	public void decideProfile(Long userId, String username, Decision decision) {
		moderators.require(userId);
		Profile profile = profiles.findByUsername(username).orElseThrow(ProfileNotFoundException::new);
		profile.setRemoved(decision == Decision.REMOVE);
		if (decision == Decision.KEEP) {
			reports.deleteByProfileUserId(profile.getUserId());
		}
	}

	private void save(Report report) {
		try {
			reports.saveAndFlush(report);
		}
		catch (DataIntegrityViolationException ex) {
			// El mismo usuario ha enviado la denuncia dos veces a la vez: con una basta.
		}
	}

	private static void requireOther(Long userId, Long ownerId) {
		if (userId.equals(ownerId)) {
			throw SocialRuleException.ownContent();
		}
	}

	private static List<ReportDetail> details(List<Report> reports) {
		return reports.stream().map(ReportDetail::from).toList();
	}
}
