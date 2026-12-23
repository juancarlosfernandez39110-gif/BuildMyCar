package com.buildmycar.api.social;

import java.util.ArrayList;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.buildmycar.api.project.ProjectNotFoundException;
import com.buildmycar.api.project.ProjectRepository;
import com.google.zxing.WriterException;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.google.zxing.qrcode.encoder.ByteMatrix;
import com.google.zxing.qrcode.encoder.Encoder;

/** QR de los builds propios, y qué build abre cada código. */
@Service
public class QrService {

	private final BuildQrRepository codes;
	private final SharedBuildRepository builds;
	private final ProjectRepository projects;
	private final WebAddress web;

	QrService(BuildQrRepository codes, SharedBuildRepository builds, ProjectRepository projects, WebAddress web) {
		this.codes = codes;
		this.builds = builds;
		this.projects = projects;
		this.web = web;
	}

	public QrResponse get(Long userId, Long projectId) {
		requireOwnedProject(userId, projectId);
		return codes.findById(projectId).map(this::toResponse)
				.orElseGet(() -> new QrResponse(false, null, web.isLocal(), null));
	}

	/** Si ya tiene QR, devuelve el mismo: los carteles impresos siguen sirviendo. */
	public QrResponse create(Long userId, Long projectId) {
		requireOwnedProject(userId, projectId);
		SharedBuild build = builds.findById(projectId).orElseThrow(SocialRuleException::notShared);
		if (build.isRemoved()) {
			throw SocialRuleException.buildRemoved();
		}
		return toResponse(codes.findById(projectId).orElseGet(() -> save(projectId)));
	}

	/** Los carteles impresos dejan de servir para siempre. */
	public void delete(Long userId, Long projectId) {
		requireOwnedProject(userId, projectId);
		codes.deleteById(projectId);
	}

	/** El proyecto que abre un código. No comprueba si el build sigue visible. */
	Long projectOf(String code) {
		return codes.findByCode(code).orElseThrow(BuildNotFoundException::new).getProjectId();
	}

	private BuildQr save(Long projectId) {
		try {
			return codes.saveAndFlush(new BuildQr(projectId));
		}
		catch (DataIntegrityViolationException ex) {
			// El dueño lo ha creado dos veces a la vez: vale el primero.
			return codes.findById(projectId).orElseThrow(() -> ex);
		}
	}

	private void requireOwnedProject(Long userId, Long projectId) {
		if (projects.findOwned(projectId, userId).isEmpty()) {
			throw new ProjectNotFoundException();
		}
	}

	private QrResponse toResponse(BuildQr qr) {
		String url = web.ofQr(qr.getCode());
		return new QrResponse(true, url, web.isLocal(), draw(url));
	}

	private static List<String> draw(String url) {
		ByteMatrix matrix;
		try {
			// Nivel Q: se lee aunque el cartel tenga hasta una cuarta parte tapada o sucia.
			matrix = Encoder.encode(url, ErrorCorrectionLevel.Q).getMatrix();
		}
		catch (WriterException ex) {
			throw new IllegalStateException("No se puede dibujar el QR", ex);
		}
		List<String> rows = new ArrayList<>();
		for (int y = 0; y < matrix.getHeight(); y++) {
			StringBuilder row = new StringBuilder();
			for (int x = 0; x < matrix.getWidth(); x++) {
				row.append(matrix.get(x, y) == 1 ? '1' : '0');
			}
			rows.add(row.toString());
		}
		return rows;
	}
}
