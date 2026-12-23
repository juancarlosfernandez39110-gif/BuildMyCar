package com.buildmycar.api.social;

/** Lo que el usuario del token necesita saber de sí mismo; {@code profile} es null si no ha creado su perfil. */
public record OwnProfileResponse(OwnProfile profile, boolean moderator) {

	/** {@code removed} indica que lo ha retirado la moderación. */
	public record OwnProfile(String username, String bio, boolean removed) {

		static OwnProfile from(Profile profile) {
			return new OwnProfile(profile.getUsername(), profile.getBio(), profile.isRemoved());
		}
	}
}
