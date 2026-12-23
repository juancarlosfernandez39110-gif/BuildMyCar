package com.buildmycar.api.social;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.buildmycar.api.social.OwnProfileResponse.OwnProfile;

@Service
public class ProfileService {

	private final ProfileRepository profiles;
	private final SharedBuildRepository builds;
	private final BuildSearch search;
	private final Moderators moderators;

	ProfileService(ProfileRepository profiles, SharedBuildRepository builds, BuildSearch search,
			Moderators moderators) {
		this.profiles = profiles;
		this.builds = builds;
		this.search = search;
		this.moderators = moderators;
	}

	public OwnProfileResponse getOwn(Long userId) {
		return new OwnProfileResponse(profiles.findById(userId).map(OwnProfile::from).orElse(null),
				moderators.includes(userId));
	}

	@Transactional
	public OwnProfile save(Long userId, ProfileRequest request) {
		Profile profile = profiles.findById(userId).orElse(null);
		if (profile != null && profile.isRemoved()) {
			throw SocialRuleException.profileRemoved();
		}
		if (profiles.existsByUsernameAndUserIdNot(request.username(), userId)) {
			throw SocialRuleException.usernameTaken();
		}
		if (profile == null) {
			profile = new Profile(userId, request);
		}
		else {
			profile.update(request);
		}
		try {
			return OwnProfile.from(profiles.saveAndFlush(profile));
		}
		catch (DataIntegrityViolationException ex) {
			// Dos usuarios eligen el mismo nombre a la vez: la restricción única rechaza el segundo.
			throw SocialRuleException.usernameTaken();
		}
	}

	/** Deja también de compartir todos sus proyectos. Los proyectos no se borran. */
	@Transactional
	public void delete(Long userId) {
		Profile profile = profiles.findById(userId).orElseThrow(ProfileNotFoundException::new);
		if (profile.isRemoved()) {
			throw SocialRuleException.profileRemoved();
		}
		builds.unshareAllOf(userId);
		profiles.delete(profile);
	}

	public ProfileResponse get(Long viewerId, String username) {
		Profile profile = findVisible(viewerId, username);
		return new ProfileResponse(profile.getUsername(), profile.getBio(), profile.getUserId().equals(viewerId),
				search.ofUser(profile.getUserId()));
	}

	/** Lo retirado solo lo ve un moderador, para poder revisar su decisión. */
	Profile findVisible(Long viewerId, String username) {
		return profiles.findByUsername(username)
				.filter(profile -> !profile.isRemoved() || moderators.includes(viewerId))
				.orElseThrow(ProfileNotFoundException::new);
	}
}
