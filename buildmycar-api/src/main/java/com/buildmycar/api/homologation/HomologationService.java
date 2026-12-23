package com.buildmycar.api.homologation;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import com.buildmycar.api.modification.ModificationService;
import com.buildmycar.api.modification.ModificationStatus;

/** Orientación sobre homologación e ITV. No se guarda: se busca por el nombre de cada pieza al pedirla. */
@Service
public class HomologationService {

	private final HomologationGuide guide;
	private final ModificationService modifications;

	public HomologationService(@Value("classpath:catalog/homologation.json") Resource file,
			ModificationService modifications) throws IOException {
		this.guide = HomologationFile.parse(file.getContentAsString(StandardCharsets.UTF_8));
		this.modifications = modifications;
	}

	public HomologationResponse guide() {
		return guide.content();
	}

	public PartHomologationResponse ofPart(String name) {
		return new PartHomologationResponse(guide.topicOf(name).orElse(null));
	}

	/** Solo alcanza proyectos del usuario del token: lo comprueba el servicio de modificaciones. */
	public ProjectHomologationResponse ofProject(Long userId, Long projectId) {
		return new ProjectHomologationResponse(modifications.list(userId, projectId).stream()
				.filter(modification -> modification.status() != ModificationStatus.DISCARDED)
				.map(modification -> new ProjectHomologationResponse.Item(modification.id(), modification.name(),
						modification.category(), guide.topicOf(modification.name()).orElse(null)))
				.toList());
	}
}
